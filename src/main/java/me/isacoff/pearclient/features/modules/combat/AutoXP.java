package me.isacoff.pearclient.features.modules.combat;

import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.mixin.accessor.AccessorPlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

public class AutoXP extends Module {

    private final Setting<Boolean> multiTask = register(new Setting<>("MultiTask", false));
    private final Setting<Integer> delay = register(new Setting<>("Delay", 1, 1, 10));
    private final Setting<Integer> shiftTicks = register(new Setting<>("ShiftTicks", 1, 1, 64));
    private final Setting<Boolean> durabilityCheck = register(new Setting<>("DurabilityCheck", true));
    private final Setting<Boolean> rotate = register(new Setting<>("Rotate", false));
    private final Setting<Boolean> swing = register(new Setting<>("Swing", false));

    private int tickCounter = 0;

    public AutoXP() {
        super("AutoXP", "Automatically throws XP bottles silently", Category.COMBAT);
    }

    @Override
    public String getDisplayInfo() {
        return String.valueOf(countXPBottles());
    }

    @Override
    public void onDisable() {
        tickCounter = 0;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        tickCounter++;
        if (tickCounter < delay.getValue()) {
            return;
        }

        if (mc.player.isUsingItem() && !multiTask.getValue()) {
            return;
        }

        if (durabilityCheck.getValue() && areItemsFullDura(mc.player)) {
            toggle();
            return;
        }

        int slot = findXPBottleSlot();
        if (slot == -1) {
            toggle();
            return;
        }

        int oldSlot = ((AccessorPlayerInventory) mc.player.getInventory()).getSelectedSlot();

        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(slot);

        if (rotate.getValue()) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    mc.player.getYaw(), 90.0f, mc.player.isOnGround(), mc.player.horizontalCollision));
        }

        for (int i = 0; i < shiftTicks.getValue(); i++) {
            mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(
                    Hand.MAIN_HAND, 0, mc.player.getYaw(), rotate.getValue() ? 90.0f : mc.player.getPitch()));

            if (swing.getValue()) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }

        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
        ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(oldSlot);

        tickCounter = 0;
    }

    private int findXPBottleSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof ExperienceBottleItem) {
                return i;
            }
        }
        return -1;
    }

    private int countXPBottles() {
        if (mc.player == null)
            return 0;
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.EXPERIENCE_BOTTLE) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private boolean areItemsFullDura(PlayerEntity player) {
        if (!isItemFullDura(player.getMainHandStack()) || !isItemFullDura(player.getOffHandStack())) {
            return false;
        }

        if (!isItemFullDura(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD)))
            return false;
        if (!isItemFullDura(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST)))
            return false;
        if (!isItemFullDura(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.LEGS)))
            return false;
        if (!isItemFullDura(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.FEET)))
            return false;

        return true;
    }

    private boolean isItemFullDura(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        int maxDura = stack.getMaxDamage();
        int currentDamage = stack.getDamage();
        return currentDamage == 0 || maxDura == 0;
    }
}
