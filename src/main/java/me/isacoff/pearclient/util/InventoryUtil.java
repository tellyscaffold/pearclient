package me.isacoff.pearclient.util;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

import static me.isacoff.pearclient.util.traits.Util.mc;

public class InventoryUtil {

    public static int getItemSlot(Item item) {
        if (mc.player == null)
            return -1;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) {
                return i;
            }
        }
        return -1;
    }

    // Find item including offhand check if needed, but usually we search main inv
    public static int findItemInventorySlot(Item item, boolean offHand) {
        // Not used yet
        return -1;
    }

    public static void moveItemToOffhand(int slot) {
        if (slot != -1) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0, SlotActionType.PICKUP,
                    mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP,
                    mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0, SlotActionType.PICKUP,
                    mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP,
                    mc.player);
        }
    }

    // Better method for offhand swap
    public static void swapToOffhand(int slot) {
        if (slot == -1)
            return;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0, SlotActionType.PICKUP,
                mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP, mc.player);
        if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0, SlotActionType.PICKUP,
                    mc.player);
        }
    }

    public static int getTotemCount() {
        if (mc.player == null)
            return 0;
        int count = 0;
        if (mc.player.getOffHandStack().getItem().toString().contains("totem"))
            count++;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem().toString().contains("totem"))
                count++;
        }
        return count;
    }
}
