package me.isacoff.pearclient.features.modules.combat;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.InventoryUtil;
import me.isacoff.pearclient.util.TimeUtil;
import me.isacoff.pearclient.util.InteractionUtil;
import me.isacoff.pearclient.mixin.accessor.AccessorPlayerInventory;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RaycastContext;

import java.awt.Color;
import java.util.*;

public class AutoCrystal extends Module {

    public enum AntiWeaknessMode {
        None, Normal, Silent
    }

    public enum PlacementMode {
        Native, Protocol
    }

    public enum SwitchMode {
        None, Normal, Silent, AltSwap
    }

    public enum SequentialMode {
        None, Strict, Strong
    }

    public enum RotateMode {
        None, Normal, Silent
    }

    public enum SwingMode {
        Default, None, Packet, Mainhand, Offhand, Both
    }

    public enum WhileEatingMode {
        None, Attack, Place, Both
    }

    public enum GodSwingMode {
        None, Normal, Strict
    }

    public enum FacePlaceMode {
        None, Dynamic, Always
    }

    public enum FacePlaceSpeedMode {
        Normal, Custom
    }

    public enum RenderAnimation {
        Static, Slide
    }

    public enum RenderMode {
        None, Both
    }

    public enum RenderShape {
        Fade, Shrink
    }

    public Setting<Boolean> attack = bool("Attack", true);
    public Setting<Float> attackSpeed = num("AttackSpeed", 20f, 0.1f, 20f);
    public Setting<Double> attackRange = num("AttackRange", 4.5, 0.0, 8.0);
    public Setting<Double> attackWallsRange = num("AttackWallsRange", 4.5, 0.0, 8.0);
    public Setting<AntiWeaknessMode> antiWeakness = mode("AntiWeakness", AntiWeaknessMode.None);
    public Setting<Boolean> instant = bool("Instant", true);
    public Setting<Boolean> inhibit = bool("Inhibit", true);


    public Setting<Boolean> place = bool("Place", true);
    public Setting<Float> placeSpeed = num("PlaceSpeed", 20f, 0.1f, 20f);
    public Setting<Double> placeRange = num("PlaceRange", 4.5, 0.0, 8.0);
    public Setting<Double> placeWallsRange = num("PlaceWallsRange", 4.5, 0.0, 8.0);
    public Setting<PlacementMode> placements = mode("Placements", PlacementMode.Native);
    public Setting<Boolean> blockDestruction = bool("BlockDestruction", true);
    public Setting<SwitchMode> autoSwitch = mode("Switch", SwitchMode.None);


    public Setting<RotateMode> rotate = mode("Rotate", RotateMode.Silent);
    public Setting<SwingMode> swing = mode("Swing", SwingMode.Default);
    public Setting<Double> enemyRange = num("EnemyRange", 10.0, 0.0, 24.0);
    public Setting<Boolean> chestBreak = bool("ChestBreak", false);
    public Setting<Boolean> asynchronous = bool("Asynchronous", true);
    public Setting<Boolean> gameLoop = bool("GameLoop", false);
    public Setting<Integer> loopDelay = num("LoopDelay", 50, 0, 1000);
    public Setting<WhileEatingMode> whileEating = mode("WhileEating", WhileEatingMode.Both);

    public Setting<Boolean> godSync = bool("GodSync", false);
    public Setting<Integer> predictions = num("Predictions", 10, 1, 20);
    public Setting<Integer> offset = num("Offset", 0, 0, 2);
    public Setting<GodSwingMode> godSwing = mode("GodSwing", GodSwingMode.Normal);
    public Setting<Boolean> fast = bool("Fast", false);
    public Setting<Boolean> antiKick = bool("AntiKick", false);
    public Setting<Integer> kickThreshold = num("KickThreshold", 5, 1, 10);

    public Setting<FacePlaceMode> facePlaceMode = mode("FaceplaceMode", FacePlaceMode.Dynamic);
    public Setting<FacePlaceSpeedMode> facePlaceSpeed = mode("FaceplaceSpeed", FacePlaceSpeedMode.Normal);
    public Setting<Integer> facePlaceDelay = num("FaceplaceDelay", 11, 0, 20);
    public Setting<Boolean> healthPlace = bool("HealthPlace", true);
    public Setting<Float> health = num("Health", 8f, 0f, 36f);
    public Setting<Integer> percentage = num("Percentage", 10, 1, 100);

    public Setting<Double> minimumDamage = num("MinimumDamage", 6.0, 0.0, 36.0);
    public Setting<Double> maximumSelfDamage = num("MaximumSelfDamage", 10.0, 0.0, 36.0);
    public Setting<Boolean> antiSuicide = bool("AntiSuicide", true);

    public Setting<RenderMode> renderMode = mode("RenderMode", RenderMode.Both);

    public Setting<Color> fillColorUp = color("FillColorUp", new Color(155, 246, 173, 92));
    public Setting<Color> outlineColorUp = color("OutlineColorUp", new Color(155, 246, 173, 255));

    public Setting<Boolean> renderDamage = bool("RenderDamage", true);

    private final TimeUtil attackTimer = new TimeUtil();
    private final TimeUtil placeTimer = new TimeUtil();
    private BlockPos renderPos = null;
    private PlayerEntity target = null;
    private int oldSlot = -1;

    public AutoCrystal() {
        super("AutoCrystal", "Places crystals automatically to kill enemies", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (nullCheck())
            return;

        if (mc.player.isUsingItem() && (whileEating.getValue() == WhileEatingMode.None))
            return;

        doAutoCrystal();
    }

    private void doAutoCrystal() {
        target = getTarget();
        if (target == null) {
            renderPos = null;
            Pear.rotationManager.resetSpoofedRotations();
            return;
        }

        if (attack.getValue() && attackTimer.passed((long) (1000 / attackSpeed.getValue()))) {
            if (!(mc.player.isUsingItem() && whileEating.getValue() == WhileEatingMode.Place)) {
                doBreak();
            }
        }

        if (place.getValue() && placeTimer.passed((long) (1000 / placeSpeed.getValue()))) {
            if (!(mc.player.isUsingItem() && whileEating.getValue() == WhileEatingMode.Attack)) {
                doPlace();
            }
        }
    }

    private void doBreak() {
        EndCrystalEntity bestCrystal = null;
        double maxDamage = 0;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity crystal))
                continue;

            double dist = mc.player.getEyePos().distanceTo(crystal.getEntityPos());
            double range = (mc.world
                    .raycast(new RaycastContext(mc.player.getEyePos(), crystal.getEntityPos(),
                            RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player))
                    .getType() == HitResult.Type.MISS) ? attackRange.getValue() : attackWallsRange.getValue();

            if (dist > range)
                continue;

            double damage = calculateDamage(crystal.getX(), crystal.getY(), crystal.getZ(), target);
            double selfDamage = calculateDamage(crystal.getX(), crystal.getY(), crystal.getZ(), mc.player);

            if (damage >= getMinDamage(target) && selfDamage <= maximumSelfDamage.getValue()) {
                if (antiSuicide.getValue() && selfDamage >= mc.player.getHealth() + mc.player.getAbsorptionAmount())
                    continue;

                if (damage > maxDamage) {
                    maxDamage = damage;
                    bestCrystal = crystal;
                }
            }
        }

        if (bestCrystal != null) {
            if (rotate.getValue() != RotateMode.None) {
                float[] rotations = InteractionUtil.calcRotations(bestCrystal.getEntityPos());
                if (rotate.getValue() == RotateMode.Silent) {
                    Pear.rotationManager.setSpoofedRotations(rotations[0], rotations[1]);
                } else {
                    Pear.rotationManager.setPlayerRotations(rotations[0], rotations[1]);
                }
            }

            // Anti Weakness
            if (antiWeakness.getValue() != AntiWeaknessMode.None && mc.player.hasStatusEffect(StatusEffects.WEAKNESS)) {
                int swordSlot = findToolSlot();
                if (swordSlot != -1) {
                    oldSlot = ((AccessorPlayerInventory) mc.player.getInventory()).getSelectedSlot();
                    ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(swordSlot);
                }
            }

            mc.interactionManager.attackEntity(mc.player, bestCrystal);
            swingHand(Hand.MAIN_HAND);

            if (oldSlot != -1 && antiWeakness.getValue() == AntiWeaknessMode.Silent) {
                ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(oldSlot);
                oldSlot = -1;
            }

            attackTimer.reset();
        }
    }

    private void doPlace() {
        BlockPos bestPos = null;
        double maxDamage = 0;

        List<BlockPos> blocks = getSphere(mc.player.getBlockPos(), placeRange.getValue().floatValue(),
                placeRange.getValue().intValue(), false, true, 0);

        for (BlockPos pos : blocks) {
            if (!canPlaceCrystal(pos))
                continue;

            Vec3d crystalPos = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            double dist = mc.player.getEyePos().distanceTo(crystalPos);
            double range = (mc.world.raycast(new RaycastContext(mc.player.getEyePos(), crystalPos,
                            RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player))
                    .getType() == HitResult.Type.MISS) ? placeRange.getValue() : placeWallsRange.getValue();

            if (dist > range)
                continue;

            double damage = calculateDamage(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, target);
            double selfDamage = calculateDamage(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, mc.player);

            if (damage >= getMinDamage(target) && selfDamage <= maximumSelfDamage.getValue()) {
                if (antiSuicide.getValue() && selfDamage >= mc.player.getHealth() + mc.player.getAbsorptionAmount())
                    continue;

                if (damage > maxDamage) {
                    maxDamage = damage;
                    bestPos = pos;
                }
            }
        }

        if (bestPos != null) {
            renderPos = bestPos;

            // Auto switch
            int crystalSlot = InventoryUtil.getItemSlot(Items.END_CRYSTAL);
            if (autoSwitch.getValue() != SwitchMode.None && crystalSlot != -1
                    && mc.player.getMainHandStack().getItem() != Items.END_CRYSTAL) {
                if (autoSwitch.getValue() == SwitchMode.Silent) {
                    oldSlot = ((AccessorPlayerInventory) mc.player.getInventory()).getSelectedSlot();
                }
                ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(crystalSlot);
            }

            if (mc.player.getMainHandStack().getItem() == Items.END_CRYSTAL
                    || mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL) {

                Vec3d hitVec = new Vec3d(bestPos.getX() + 0.5, bestPos.getY() + 1.0, bestPos.getZ() + 0.5);

                if (rotate.getValue() != RotateMode.None) {
                    float[] rotations = InteractionUtil.calcRotations(hitVec);
                    if (rotate.getValue() == RotateMode.Silent) {
                        Pear.rotationManager.setSpoofedRotations(rotations[0], rotations[1]);
                    } else {
                        Pear.rotationManager.setPlayerRotations(rotations[0], rotations[1]);
                    }
                }

                Hand hand = mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL ? Hand.OFF_HAND : Hand.MAIN_HAND;
                mc.interactionManager.interactBlock(mc.player, hand,
                        new BlockHitResult(hitVec, Direction.UP, bestPos, false));
                swingHand(hand);

                if (oldSlot != -1 && autoSwitch.getValue() == SwitchMode.Silent) {
                    ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(oldSlot);
                    oldSlot = -1;
                }

                placeTimer.reset();
            }
        } else {
            renderPos = null;
        }
    }

    private void swingHand(Hand hand) {
        switch (swing.getValue()) {
            case Default:
                mc.player.swingHand(hand);
                break;
            case Mainhand:
                mc.player.swingHand(Hand.MAIN_HAND);
                break;
            case Offhand:
                mc.player.swingHand(Hand.OFF_HAND);
                break;
            case Both:
                mc.player.swingHand(Hand.MAIN_HAND);
                mc.player.swingHand(Hand.OFF_HAND);
                break;
            case Packet:
                mc.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.HandSwingC2SPacket(hand));
                break;
            case None:
                break;
        }
    }

    private double getMinDamage(PlayerEntity target) {
        if (facePlaceMode.getValue() == FacePlaceMode.Always)
            return 1.5;
        if (facePlaceMode.getValue() == FacePlaceMode.Dynamic) {
            if (target.getHealth() + target.getAbsorptionAmount() <= health.getValue())
                return 1.5;
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR)
                    continue;
                ItemStack stack = target.getEquippedStack(slot);
                if (stack.isEmpty())
                    continue;
                float pct = ((float) (stack.getMaxDamage() - stack.getDamage()) / (float) stack.getMaxDamage()) * 100f;
                if (pct <= percentage.getValue())
                    return 1.5;
            }
        }
        return minimumDamage.getValue();
    }

    private int findToolSlot() {
        int bestSlot = -1;
        float bestDamage = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            Item item = stack.getItem();
            if (isSword(item) || isTool(item)) {
                // Simplified damage check
                float damage = 5; // Placeholder nigga boy
                if (damage > bestDamage) {
                    bestDamage = damage;
                    bestSlot = i;
                }
            }
        }
        return bestSlot;
    }

    private boolean isSword(Item item) {
        return item == Items.WOODEN_SWORD || item == Items.STONE_SWORD || item == Items.IRON_SWORD
                || item == Items.GOLDEN_SWORD || item == Items.DIAMOND_SWORD || item == Items.NETHERITE_SWORD;
    }

    private boolean isTool(Item item) {
        return item instanceof AxeItem || item.getClass().getSimpleName().endsWith("PickaxeItem")
                || item.getClass().getSimpleName().endsWith("ShovelItem");
    }

    private boolean canPlaceCrystal(BlockPos pos) {
        if (mc.world.getBlockState(pos).getBlock() != Blocks.OBSIDIAN
                && mc.world.getBlockState(pos).getBlock() != Blocks.BEDROCK)
            return false;

        BlockPos boost = pos.up();
        if (!mc.world.isAir(boost))
            return false;

        return mc.world.getEntitiesByClass(Entity.class, new Box(boost), e -> !(e instanceof EndCrystalEntity))
                .isEmpty();
    }

    private PlayerEntity getTarget() {
        PlayerEntity nearest = null;
        double minDist = Double.MAX_VALUE;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player)
                continue;
            if (player.getHealth() <= 0 || player.isDead())
                continue;

            double dist = mc.player.distanceTo(player);
            if (dist < enemyRange.getValue() && dist < minDist) {
                minDist = dist;
                nearest = player;
            }
        }
        return nearest;
    }

    public static double calculateDamage(double x, double y, double z, Entity entity) {
        float doubleExplosionSize = 12.0F;
        double dist = entity.getEntityPos().distanceTo(new Vec3d(x, y, z)) / (double) doubleExplosionSize;

        if (dist > 1.0)
            return 0;

        double exposure = getExposure(new Vec3d(x, y, z), entity);
        double finalDamage = (1.0 - dist) * exposure;

        double damage = (finalDamage * finalDamage + finalDamage) / 2.0 * 7.0 * doubleExplosionSize + 1.0;

        damage = getDamageMultipliedByDifficulty(damage);

        if (entity instanceof LivingEntity living) {
            damage = getDamageLeft((float) damage, (float) living.getArmor(),
                    (float) living.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS));

            int epas = 0;
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR)
                    continue;
                ItemStack stack = living.getEquippedStack(slot);
                epas += me.isacoff.pearclient.util.EnchantmentUtil.getLevel(Enchantments.BLAST_PROTECTION, stack) * 2;
            }
            if (epas > 0) {
                float reduction = Math.min(20.0f, (float) epas) / 25.0f;
                damage *= (1.0f - reduction);
            }
        }

        return damage;
    }

    public static float getExposure(Vec3d source, Entity entity) {
        Box box = entity.getBoundingBox();
        double d0 = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double d1 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double d2 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        double d3 = (1.0 - Math.floor(1.0 / d0) * d0) / 2.0;
        double d4 = (1.0 - Math.floor(1.0 / d2) * d2) / 2.0;
        if (d0 >= 0.0 && d1 >= 0.0 && d2 >= 0.0) {
            int i = 0;
            int j = 0;
            for (float f = 0.0F; f <= 1.0F; f = (float) ((double) f + d0)) {
                for (float f1 = 0.0F; f1 <= 1.0F; f1 = (float) ((double) f1 + d1)) {
                    for (float f2 = 0.0F; f2 <= 1.0F; f2 = (float) ((double) f2 + d2)) {
                        double d5 = MathHelper.lerp((double) f, box.minX, box.maxX);
                        double d6 = MathHelper.lerp((double) f1, box.minY, box.maxY);
                        double d7 = MathHelper.lerp((double) f2, box.minZ, box.maxZ);
                        Vec3d vec3d = new Vec3d(d5 + d3, d6, d7 + d4);
                        if (mc.world.raycast(new RaycastContext(vec3d, source, RaycastContext.ShapeType.COLLIDER,
                                RaycastContext.FluidHandling.NONE, entity)).getType() == HitResult.Type.MISS) {
                            ++i;
                        }
                        ++j;
                    }
                }
            }
            return (float) i / (float) j;
        } else {
            return 0.0F;
        }
    }

    private static double getDamageMultipliedByDifficulty(double damage) {
        if (mc.world.getDifficulty() == Difficulty.PEACEFUL)
            return 0;
        if (mc.world.getDifficulty() == Difficulty.EASY)
            return Math.min(damage / 2.0 + 1.0, damage);
        if (mc.world.getDifficulty() == Difficulty.HARD)
            return damage * 1.5;
        return damage;
    }

    private static float getDamageLeft(float damage, float armor, float armorToughness) {
        float f = 2.0F + armorToughness / 4.0F;
        float f1 = MathHelper.clamp(armor - damage / f, armor * 0.2F, 20.0F);
        return damage * (1.0F - f1 / 25.0F);
    }

    public List<BlockPos> getSphere(BlockPos pos, float r, int h, boolean hollow, boolean sphere, int plus_y) {
        List<BlockPos> circleblocks = new ArrayList<>();
        int cx = pos.getX();
        int cy = pos.getY();
        int cz = pos.getZ();
        for (int x = cx - (int) r; x <= cx + r; x++) {
            for (int z = cz - (int) r; z <= cz + r; z++) {
                for (int y = sphere ? cy - (int) r : cy; y < (sphere ? cy + r : cy + h); y++) {
                    double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? (cy - y) * (cy - y) : 0);
                    if (dist < r * r && (!hollow || dist >= (r - 1) * (r - 1))) {
                        circleblocks.add(new BlockPos(x, y + plus_y, z));
                    }
                }
            }
        }
        return circleblocks;
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        MatrixStack stack = event.getMatrix();

        if (renderPos == null)
            return;

        if (renderMode.getValue() != RenderMode.None) {
            Color fill = fillColorUp.getValue();
            Color outline = outlineColorUp.getValue();

            me.isacoff.pearclient.util.render.RenderUtil.drawBoxFilled(stack, renderPos, fill);
            me.isacoff.pearclient.util.render.RenderUtil.drawBox(stack, renderPos, outline, 1.0);
        }

        if (renderDamage.getValue() && target != null) {
            double dmg = calculateDamage(
                    renderPos.getX() + 0.5,
                    renderPos.getY() + 1.0,
                    renderPos.getZ() + 0.5,
                    target
            );
            String text = String.format("%.1f", dmg);

            Vec3d pos = new Vec3d(
                    renderPos.getX() + 0.5,
                    renderPos.getY() + 1.3,
                    renderPos.getZ() + 0.5
            );

            RenderUtil.drawText3D(stack, text, pos, Color.WHITE.getRGB(), 1.0f);
        }
    }
}