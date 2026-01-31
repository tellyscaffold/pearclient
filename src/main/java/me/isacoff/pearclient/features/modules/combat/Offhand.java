package me.isacoff.pearclient.features.modules.combat;

import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.InventoryUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;

public class Offhand extends Module {

    public enum OffhandItem {
        TOTEM(Items.TOTEM_OF_UNDYING),
        GAPPLE(Items.ENCHANTED_GOLDEN_APPLE),
        CRYSTAL(Items.END_CRYSTAL);

        private final Item item;

        OffhandItem(Item item) {
            this.item = item;
        }

        public Item getItem() {
            return item;
        }
    }

    private final Setting<OffhandItem> itemMode = register(new Setting<>("Item", OffhandItem.TOTEM));
    private final Setting<Float> health = register(new Setting<>("Health", 14.0f, 0.0f, 20.0f));
    private final Setting<Boolean> gapple = register(new Setting<>("OffhandGapple", true));
    private final Setting<Boolean> crapple = register(new Setting<>("Crapple", true));
    private final Setting<Boolean> lethal = register(new Setting<>("Lethal", false));
    private final Setting<Boolean> alternative = register(new Setting<>("Alternative", false));

    private int lastHotbarSlot = -1;
    private Item lastHotbarItem;
    private Item offhandItem;
    private boolean replacing;

    public Offhand() {
        super("Offhand", "Automatically manages your offhand items", Category.COMBAT);
    }

    @Override
    public String getDisplayInfo() {
        return String.valueOf(InventoryUtil.getTotemCount());
    }

    @Override
    public void onDisable() {
        lastHotbarSlot = -1;
        lastHotbarItem = null;
        offhandItem = null;
        replacing = false;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        offhandItem = itemMode.getValue().getItem();

        if (checkLethal()) {
            offhandItem = Items.TOTEM_OF_UNDYING;
        } else {
            final Item mainHandItem = mc.player.getMainHandStack().getItem();
            if (gapple.getValue() && mc.options.useKey.isPressed()
                    && (isSword(mainHandItem)
                            || mainHandItem instanceof TridentItem
                            || mainHandItem instanceof AxeItem)
                    && getPlayerHealth() >= health.getValue()) {

                if (mc.crosshairTarget instanceof BlockHitResult result) {
                    if (!isSneakBlock(mc.world.getBlockState(result.getBlockPos()))) {
                        offhandItem = getGoldenAppleType();
                    }
                } else {
                    offhandItem = getGoldenAppleType();
                }
            }
        }

        if (mc.player.getOffHandStack().getItem() == offhandItem) {
            return;
        }

        int slot = findItemSlot(offhandItem);
        if (slot == -1) {
            return;
        }

        swapToOffhand(slot);
    }

    private int findItemSlot(Item item) {
        if (lastHotbarSlot != -1 && lastHotbarItem != null) {
            ItemStack stack = mc.player.getInventory().getStack(lastHotbarSlot);
            if (stack.getItem() == item && lastHotbarItem == mc.player.getOffHandStack().getItem()) {
                int tmp = lastHotbarSlot;
                lastHotbarSlot = -1;
                lastHotbarItem = null;
                return tmp;
            }
        }

        for (int i = 35; i >= 0; i--) {
            if (mc.player.getInventory().getStack(i).getItem() == item) {
                if (i < 9) {
                    lastHotbarItem = item;
                    lastHotbarSlot = i;
                }
                return i;
            }
        }
        return -1;
    }

    private void swapToOffhand(int slot) {
        if (slot == -1)
            return;

        int screenSlot = slot < 9 ? slot + 36 : slot;

        replacing = true;
        if (alternative.getValue()) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, 40, SlotActionType.SWAP,
                    mc.player);
            replacing = false;
        } else {
            if (mc.player.currentScreenHandler.getCursorStack().getItem() != offhandItem) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, 0,
                        SlotActionType.PICKUP, mc.player);
            }
            if (mc.player.currentScreenHandler.getCursorStack().getItem() == offhandItem) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP,
                        mc.player);
            }
            replacing = false;
            if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()
                    && mc.player.getOffHandStack().getItem() == offhandItem) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, screenSlot, 0,
                        SlotActionType.PICKUP, mc.player);
            }
        }
    }

    private boolean checkLethal() {
        float playerHealth = getPlayerHealth();

        if (playerHealth <= health.getValue()) {
            return true;
        }

        float fallDamage = computeFallDamage(mc.player.fallDistance);
        if (fallDamage + 0.5f > mc.player.getHealth()) {
            return true;
        }

        if (lethal.getValue()) {
            return checkLethalCrystal(playerHealth);
        }

        return false;
    }

    private boolean checkLethalCrystal(float playerHealth) {
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity) || !entity.isAlive()) {
                continue;
            }
            if (mc.player.squaredDistanceTo(entity) > 144.0) {
                continue;
            }

            double distance = mc.player.distanceTo(entity);
            if (distance <= 1.0) {
                return true;
            }
            double damage = (1.0 - (distance / 12.0)) * 12.0;
            if (playerHealth + 0.5 <= damage) {
                return true;
            }
        }
        return false;
    }

    private Item getGoldenAppleType() {
        if (crapple.getValue()
                && hasItem(Items.GOLDEN_APPLE)
                && (mc.player.hasStatusEffect(StatusEffects.ABSORPTION)
                        || !hasItem(Items.ENCHANTED_GOLDEN_APPLE))) {
            return Items.GOLDEN_APPLE;
        }
        return Items.ENCHANTED_GOLDEN_APPLE;
    }

    private float getPlayerHealth() {
        return mc.player.getHealth() + mc.player.getAbsorptionAmount();
    }

    private float computeFallDamage(double fallDistance) {
        return (float) Math.max(0, fallDistance - 3.0);
    }

    private boolean hasItem(Item item) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == item) {
                return true;
            }
        }
        return mc.player.getOffHandStack().getItem() == item;
    }

    private boolean isSneakBlock(net.minecraft.block.BlockState state) {
        return state.getBlock() instanceof net.minecraft.block.ChestBlock
                || state.getBlock() instanceof net.minecraft.block.EnderChestBlock
                || state.getBlock() instanceof net.minecraft.block.ShulkerBoxBlock
                || state.getBlock() instanceof net.minecraft.block.CraftingTableBlock
                || state.getBlock() instanceof net.minecraft.block.AnvilBlock
                || state.getBlock() instanceof net.minecraft.block.EnchantingTableBlock;
    }

    public boolean isReplacing() {
        return replacing;
    }

    private boolean isSword(Item item) {
        return item == Items.WOODEN_SWORD
                || item == Items.STONE_SWORD
                || item == Items.IRON_SWORD
                || item == Items.GOLDEN_SWORD
                || item == Items.DIAMOND_SWORD
                || item == Items.NETHERITE_SWORD;
    }
}
