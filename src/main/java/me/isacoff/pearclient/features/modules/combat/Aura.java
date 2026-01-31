package me.isacoff.pearclient.features.modules.combat;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.InteractionUtil;
import me.isacoff.pearclient.util.TimeUtil;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.RaycastContext;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Aura extends Module {

    public enum TargetMode {
        CLOSEST, FURTHEST, LOWEST_HEALTH, HIGHEST_DAMAGE
    }

    public enum PriorityMode {
        PLAYERS, MOBS, BOTH
    }

    public enum MobType {
        HOSTILE, PASSIVE, NEUTRAL, ANIMALS, ALL
    }

    public enum RotationMode {
        NONE, SILENT
    }

    public enum SwingMode {
        NORMAL, PACKET, NONE
    }

    public enum AutoCritMode {
        NONE, MINI_JUMP
    }

    private final Setting<Boolean> players = register(new Setting<>("Players", true));
    private final Setting<Boolean> ignoreFriends = register(new Setting<>("IgnoreFriends", true));
    private final Setting<Boolean> ignoreTeammates = register(new Setting<>("IgnoreTeammates", true));
    private final Setting<Boolean> ignoreCreative = register(new Setting<>("IgnoreCreative", true));
    private final Setting<Boolean> ignoreSpectators = register(new Setting<>("IgnoreSpectators", true));
    private final Setting<Boolean> ignoreInvisible = register(new Setting<>("IgnoreInvisible", false));

    private final Setting<PriorityMode> priority = register(new Setting<>("Priority", PriorityMode.PLAYERS));
    private final Setting<MobType> mobType = register(new Setting<>("MobType", MobType.HOSTILE));
    private final Setting<Boolean> wither = register(new Setting<>("Wither", true));
    private final Setting<Boolean> enderDragon = register(new Setting<>("EnderDragon", false));

    private final Setting<Float> range = register(new Setting<>("Range", 4.5f, 1.0f, 6.0f));
    private final Setting<Float> wallsRange = register(new Setting<>("WallsRange", 3.0f, 1.0f, 6.0f));
    private final Setting<Boolean> throughWalls = register(new Setting<>("ThroughWalls", false));
    private final Setting<Integer> cpsMin = register(new Setting<>("CPS-Min", 8, 1, 20));
    private final Setting<Integer> cpsMax = register(new Setting<>("CPS-Max", 12, 1, 20));
    private final Setting<Boolean> randomCps = register(new Setting<>("RandomCPS", true));

    private final Setting<TargetMode> targetMode = register(new Setting<>("TargetMode", TargetMode.CLOSEST));
    private final Setting<Boolean> multiTarget = register(new Setting<>("MultiTarget", false));
    private final Setting<Integer> maxTargets = register(new Setting<>("MaxTargets", 3, 1, 10));
    private final Setting<Boolean> switchDelay = register(new Setting<>("SwitchDelay", true));
    private final Setting<Integer> switchDelayMs = register(new Setting<>("SwitchDelayMs", 300, 0, 2000));

    private final Setting<RotationMode> rotation = register(new Setting<>("Rotation", RotationMode.SILENT));
    private final Setting<Boolean> keepRotation = register(new Setting<>("KeepRotation", false));
    private final Setting<Integer> rotationTime = register(new Setting<>("RotationTime", 500, 0, 2000));

    private final Setting<SwingMode> swing = register(new Setting<>("Swing", SwingMode.NORMAL));
    private final Setting<AutoCritMode> autoCrit = register(new Setting<>("AutoCrit", AutoCritMode.MINI_JUMP));
    private final Setting<Boolean> autoBlock = register(new Setting<>("AutoBlock", false));
    private final Setting<Boolean> shieldBreaker = register(new Setting<>("ShieldBreaker", true));
    private final Setting<Float> shieldBreakerDamage = register(new Setting<>("ShieldBreakDamage", 3.0f, 0.1f, 10.0f));
    private final Setting<Boolean> onlySharp = register(new Setting<>("OnlySharp", false));

    private final Setting<Boolean> renderTarget = register(new Setting<>("RenderTarget", true));
    private final Setting<Color> targetColor = register(new Setting<>("TargetColor", new Color(255, 0, 0, 50)));
    private final Setting<Color> targetOutline = register(new Setting<>("OutlineColor", new Color(255, 0, 0, 255)));
    private final Setting<Float> lineWidth = register(new Setting<>("LineWidth", 1.5f, 0.5f, 5.0f));

    private final TimeUtil attackTimer = new TimeUtil();
    private final TimeUtil switchTimer = new TimeUtil();
    private final TimeUtil rotationTimer = new TimeUtil();
    private LivingEntity currentTarget = null;
    private List<LivingEntity> validTargets = new ArrayList<>();
    private float nextAttackDelay = calculateNextDelay();
    private boolean shouldCritNext = false;

    public Aura() {
        super("Aura", "Advanced entity targeting and attacking system", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (nullCheck()) return;
        if (mc.player.isUsingItem() && !isConsumingAllowed()) return;
        if (mc.currentScreen != null) {
            currentTarget = null;
            validTargets.clear();
            return;
        }

        findValidTargets();
        selectTarget();

        if (currentTarget != null && attackTimer.passed((long) nextAttackDelay)) {
            handleAttack();
            nextAttackDelay = calculateNextDelay();
            attackTimer.reset();
        }

        handleRotations();
        handleAutoBlock();
    }

    private void findValidTargets() {
        validTargets.clear();
        Box searchBox = mc.player.getBoundingBox().expand(range.getValue());

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity living && isValidTarget(entity) && isInAttackRange(living)) {
                validTargets.add(living);
            }
        }

        validTargets.sort(this::compareTargets);
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == mc.player || entity == mc.getCameraEntity() || !entity.isAlive() || entity.isRemoved()) {
            return false;
        }

        if (entity instanceof PlayerEntity player) {
            if (!players.getValue()) return false;
            if (ignoreFriends.getValue() && Pear.friendManager.isFriend(player.getName().getString())) return false;
            if (ignoreTeammates.getValue() && isTeammate(player)) return false;
            if (ignoreCreative.getValue() && player.isCreative()) return false;
            if (ignoreSpectators.getValue() && player.isSpectator()) return false;
            if (ignoreInvisible.getValue() && player.isInvisible()) return false;
            return true;
        }

        if (priority.getValue() == PriorityMode.PLAYERS) return false;
        return isMobValid((LivingEntity) entity);
    }

    private boolean isMobValid(LivingEntity entity) {
        EntityType<?> type = entity.getType();

        if (type == EntityType.WITHER) return wither.getValue();
        if (type == EntityType.ENDER_DRAGON) return enderDragon.getValue();

        if (mobType.getValue() == MobType.ALL) return true;

        boolean isHostile = type.getSpawnGroup() == SpawnGroup.MONSTER;
        boolean isPassive = type.getSpawnGroup() == SpawnGroup.CREATURE;
        boolean isAmbient = type.getSpawnGroup() == SpawnGroup.AMBIENT;
        boolean isWaterCreature = type.getSpawnGroup() == SpawnGroup.WATER_CREATURE;
        boolean isWaterAmbient = type.getSpawnGroup() == SpawnGroup.WATER_AMBIENT;

        boolean isNeutral =
                type == EntityType.BEE ||
                        type == EntityType.POLAR_BEAR ||
                        type == EntityType.WOLF ||
                        type == EntityType.LLAMA ||
                        type == EntityType.PANDA ||
                        type == EntityType.ZOMBIFIED_PIGLIN;

        boolean isAnimal = isPassive || isWaterCreature || isWaterAmbient || isAmbient;

        return switch (mobType.getValue()) {
            case HOSTILE -> isHostile;
            case PASSIVE -> isPassive;
            case NEUTRAL -> isNeutral;
            case ANIMALS -> isAnimal;
            default -> false;
        };
    }

    private boolean isInAttackRange(LivingEntity entity) {
        double distance = mc.player.getEyePos().distanceTo(entity.getEyePos());
        boolean throughWall = mc.world.raycast(new RaycastContext(
                mc.player.getEyePos(),
                entity.getEyePos(),
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        )).getType() == HitResult.Type.MISS;

        return throughWall ? distance <= wallsRange.getValue() : distance <= range.getValue();
    }

    private int compareTargets(LivingEntity a, LivingEntity b) {
        return switch (targetMode.getValue()) {
            case CLOSEST -> Double.compare(mc.player.distanceTo(a), mc.player.distanceTo(b));
            case FURTHEST -> Double.compare(mc.player.distanceTo(b), mc.player.distanceTo(a));
            case LOWEST_HEALTH ->
                    Float.compare(a.getHealth() + a.getAbsorptionAmount(), b.getHealth() + b.getAbsorptionAmount());
            case HIGHEST_DAMAGE -> Double.compare(calculatePotentialDamage(b), calculatePotentialDamage(a));
        };
    }

    private void selectTarget() {
        if (validTargets.isEmpty()) {
            currentTarget = null;
            return;
        }

        if (multiTarget.getValue() && switchDelay.getValue() && switchTimer.passed(switchDelayMs.getValue())) {
            currentTarget = validTargets.get(0);
            switchTimer.reset();
            return;
        }

        currentTarget = validTargets.get(0);
    }

    private void handleAttack() {
        if (currentTarget == null || !currentTarget.isAlive()) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return;
        if (onlySharp.getValue() && !hasSharpWeapon()) return;

        handleAutoCrits();

        if (shieldBreaker.getValue() && currentTarget.isBlocking() && calculatePotentialDamage(currentTarget) >= shieldBreakerDamage.getValue()) {
            mc.options.sneakKey.setPressed(true);
            shouldCritNext = false;
        }

        mc.interactionManager.attackEntity(mc.player, currentTarget);
        handleSwing();

        if (shieldBreaker.getValue() && currentTarget.isBlocking()) {
            mc.options.sneakKey.setPressed(false);
        }
    }

    private void handleAutoCrits() {
        if (autoCrit.getValue() == AutoCritMode.NONE) return;
        if (mc.player.isOnGround() && shouldCritNext) {
            switch (autoCrit.getValue()) {
                case MINI_JUMP -> {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.42f, mc.player.getVelocity().z);
                    mc.player.velocityDirty = true;
                }
            }
        }
        shouldCritNext = !mc.player.isOnGround();
    }

    private void handleSwing() {
        switch (swing.getValue()) {
            case NORMAL -> mc.player.swingHand(Hand.MAIN_HAND);
            case PACKET ->
                    mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(Hand.MAIN_HAND));
            case NONE -> {
            }
        }
    }

    private void handleRotations() {
        if (rotation.getValue() == RotationMode.NONE || currentTarget == null) {
            if (keepRotation.getValue() && rotationTimer.passed(rotationTime.getValue())) {
                Pear.rotationManager.resetSpoofedRotations();
            }
            return;
        }

        float[] rotations = InteractionUtil.calcRotations(currentTarget.getEyePos());
        Pear.rotationManager.setSpoofedRotations(rotations[0], rotations[1]);

        if (keepRotation.getValue()) {
            rotationTimer.reset();
        }
    }

    private void handleAutoBlock() {
        if (!autoBlock.getValue() || currentTarget == null) return;
        ItemStack offhand = mc.player.getOffHandStack();
        if (offhand.isIn(ItemTags.SWORDS) || offhand.isIn(ItemTags.AXES)) {
            mc.options.useKey.setPressed(true);
        }
    }

    private boolean hasSharpWeapon() {
        ItemStack mainHand = mc.player.getMainHandStack();
        return mainHand.isIn(ItemTags.SWORDS) || mainHand.isIn(ItemTags.AXES);
    }

    private boolean isTeammate(PlayerEntity player) {
        return mc.player.getScoreboardTeam() != null &&
                mc.player.getScoreboardTeam().isEqual(player.getScoreboardTeam()) &&
                mc.player.getScoreboardTeam().isFriendlyFireAllowed();
    }

    private double calculatePotentialDamage(LivingEntity entity) {
        ItemStack weapon = mc.player.getMainHandStack();
        double baseDamage = 1.0;

        if (weapon.isIn(ItemTags.SWORDS)) {
            baseDamage = 6.0;
        } else if (weapon.isIn(ItemTags.AXES)) {
            baseDamage = 9.0;
        }

        if (!mc.player.isOnGround()) {
            baseDamage *= 1.5;
        }

        float armor = entity.getArmor() / 20.0f;
        return baseDamage * (1.0 - armor * 0.75);
    }

    private long calculateNextDelay() {
        if (!randomCps.getValue()) {
            return 1000L / cpsMax.getValue();
        }
        int min = Math.min(cpsMin.getValue(), cpsMax.getValue());
        int max = Math.max(cpsMin.getValue(), cpsMax.getValue());
        int randomCps = min + (int) (Math.random() * (max - min + 1));
        return 1000L / randomCps;
    }

    private boolean isConsumingAllowed() {
        ItemStack stack = mc.player.getMainHandStack();
        return stack.contains(DataComponentTypes.CONSUMABLE);
    }

    private long lastTargetTime = 0;
    private LivingEntity lastTarget = null;

    @Override
    public void onRender3D(Render3DEvent event) {
        if (!renderTarget.getValue()) return;

        if (currentTarget != null && currentTarget.isAlive()) {
            lastTarget = currentTarget;
            lastTargetTime = System.currentTimeMillis();
        }

        LivingEntity renderTarget = (lastTarget != null && lastTarget.isAlive()) ? lastTarget : null;
        long now = System.currentTimeMillis();
        float age = (now - lastTargetTime) / 1000.0f;

        if (renderTarget == null && age > 1.0f) {
            lastTarget = null;
            return;
        }

        Box box = (renderTarget != null)
                ? renderTarget.getBoundingBox()
                : lastTarget.getBoundingBox();

        float fade = renderTarget != null ? 1.0f : Math.max(0.0f, 1.0f - age);

        Color fill = new Color(
                targetColor.getValue().getRed(),
                targetColor.getValue().getGreen(),
                targetColor.getValue().getBlue(),
                (int) (targetColor.getValue().getAlpha() * fade)
        );

        Color outline = new Color(
                targetOutline.getValue().getRed(),
                targetOutline.getValue().getGreen(),
                targetOutline.getValue().getBlue(),
                (int) (targetOutline.getValue().getAlpha() * fade)
        );

        float width = lineWidth.getValue() * fade;

        renderPulseBox(event.getMatrix(), box, fill, outline, width);
    }

    @Override
    public void onDisable() {
        Pear.rotationManager.resetSpoofedRotations();
        if (autoBlock.getValue()) {
            mc.options.useKey.setPressed(false);
        }
        if (shieldBreaker.getValue()) {
            mc.options.sneakKey.setPressed(false);
        }
        currentTarget = null;
        validTargets.clear();
    }

    private void renderPulseBox(MatrixStack matrices, Box box, Color fillColor, Color outlineColor, float lineWidth) {
        if (fillColor.getAlpha() > 0) {
            RenderUtil.drawBoxFilled(matrices, box, fillColor);
        }
        if (outlineColor.getAlpha() > 0 && lineWidth > 0.01f) {
            long time = System.currentTimeMillis() % 1000;
            float pulse = 0.02f * (float) Math.sin(time * 0.01f);
            Box pulsedBox = box.expand(pulse, pulse, pulse);

            Color top = outlineColor;
            Color bottom = new Color(
                    outlineColor.getRed(),
                    outlineColor.getGreen(),
                    outlineColor.getBlue(),
                    Math.max(0, outlineColor.getAlpha() / 3)
            );

            RenderUtil.drawGradientOutlineBox(matrices, pulsedBox, top, bottom, lineWidth);
        }
    }

    @Override
    public String getDisplayInfo() {
        return currentTarget != null ? currentTarget.getName().getString() : null;
    }
}