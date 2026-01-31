package me.isacoff.pearclient.features.modules.other;

import me.isacoff.pearclient.BuildConfig;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.util.discord.DiscordEventHandlers;
import me.isacoff.pearclient.util.discord.DiscordRichPresence;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.AddServerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;

public class RPC extends Module {

    public static me.isacoff.pearclient.util.discord.RPC rpc = me.isacoff.pearclient.util.discord.RPC.INSTANCE;

    public static DiscordRichPresence presence = new DiscordRichPresence();
    public static boolean started;
    public static Thread thread;

    public RPC(){
        super("RPC","Display status in discord",Category.OTHER);
    }

    @Override
    public void onDisable() {
        started = false;
        if (thread != null && !thread.isInterrupted()) {
            thread.interrupt();
        }
        rpc.Discord_Shutdown();
    }

    @Override
    public void onUpdate() {
        startRpc();
    }

    public void startRpc() {
        if (isDisabled()) return;
        if (!started) {
            started = true;
            DiscordEventHandlers handlers = new DiscordEventHandlers();
            rpc.Discord_Initialize("1464975240248561716", handlers, true, "");
            presence.startTimestamp = (System.currentTimeMillis() / 1000L);
            presence.largeImageText = Pear.NAME + " " + BuildConfig.VERSION;
            rpc.Discord_UpdatePresence(presence);
            thread = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    rpc.Discord_RunCallbacks();
                    presence.details = getDetails();
                    presence.state = Pear.NAME + " " + BuildConfig.VERSION;
                    presence.largeImageKey = "https://files.catbox.moe/d5prrb.jpg";
                    rpc.Discord_UpdatePresence(presence);
                    try {
                        Thread.sleep(2000L);
                    } catch (InterruptedException ignored) {
                    }
                }
            }, "RPC-Handler");
            thread.start();
        }
    }

    private String getDetails() {
        String result = "";
        if (mc.currentScreen instanceof TitleScreen) {
            result = "In Title Screen";
        } else if (mc.currentScreen instanceof MultiplayerScreen || mc.currentScreen instanceof AddServerScreen) {
            result = "Picks A Server";
        } else if (mc.getCurrentServerEntry() != null) {
            result = "Playing On " + mc.getCurrentServerEntry().address;
        } else if (mc.isInSingleplayer()) {
            result = "In Singleplayer";
        }
        return result;
    }
}