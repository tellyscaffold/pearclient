package me.isacoff.pearclient.features.modules.player;

import me.isacoff.pearclient.features.modules.Module;
import net.minecraft.item.Items;
import me.isacoff.pearclient.features.settings.Setting;

public class FastPlace extends Module {
    public final Setting<Integer> delay = register(new Setting<>("delay", 0, 0, 5));
    public final Setting<Boolean> exp = register(new Setting<>("Exp", false));
    public final Setting<Boolean> eChest = register(new Setting<>("EnderChest", false));
    public final Setting<Boolean> obsidian = register(new Setting<>("Obsidian", false));
    public final Setting<Boolean> snowbal = register(new Setting<>("Snowball", false));

    public FastPlace() {
        super("FastUse", "Makes using certain items and blocks faster", Category.PLAYER);
    }

    @Override
    public void onUpdate() {
        if (nullCheck())
            return;

        if (eChest.getValue() && mc.player.isHolding(Items.ENDER_CHEST)) {
            mc.itemUseCooldown = delay.getValue();
        }
        if (exp.getValue() && mc.player.isHolding(Items.EXPERIENCE_BOTTLE)) {
            mc.itemUseCooldown = delay.getValue();
        }
        if (obsidian.getValue() && mc.player.isHolding(Items.OBSIDIAN)) {
            mc.itemUseCooldown = delay.getValue();
        }
        if (snowbal.getValue() && mc.player.isHolding(Items.SNOWBALL)) {
            mc.itemUseCooldown = delay.getValue();
        }
    }
}
