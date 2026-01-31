package me.isacoff.pearclient.features.modules.movement;

import me.isacoff.pearclient.features.modules.Module;

public class FastFall extends Module {
    public FastFall() {
        super("FastFall", "Quickly fall", Category.MOVEMENT);
    }

    @Override
    public void onUpdate() {
        if (nullCheck()) return;
        if (mc.player.isInLava() || mc.player.isTouchingWater() || !mc.player.isOnGround()) return;
        mc.player.addVelocity(0, -1, 0);
    }
}
