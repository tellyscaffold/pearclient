package me.isacoff.pearclient.features.modules.misc;

import me.isacoff.pearclient.features.modules.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

public class Respawn extends Module {
    private boolean respawned;

    public Respawn() {
        super("Respawn", "Instantly Respawns", Category.MISC);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        if (client.currentScreen instanceof DeathScreen && !respawned) {
            client.player.requestRespawn();
            client.setScreen(null);
            respawned = true;
        }

        if (!(client.currentScreen instanceof DeathScreen)) {
            respawned = false;
        }
    }
}


