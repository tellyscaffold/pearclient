package me.isacoff.pearclient.features.modules.movement;

import me.isacoff.pearclient.features.modules.Module;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", "Automatically sprints", Category.MOVEMENT);
    }

    @Override
    public void onUpdate() {
        if (nullCheck())
            return;
        if (mc.player.forwardSpeed > 0 && !mc.player.horizontalCollision && !mc.player.isSneaking()) {
            mc.player.setSprinting(true);
        }
    }
}
