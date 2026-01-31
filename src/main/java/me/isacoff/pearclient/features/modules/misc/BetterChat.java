package me.isacoff.pearclient.features.modules.misc;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.PacketEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.mixin.ChatScreenMixin;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

import java.util.Locale;

/**
 * @see ChatScreenMixin
 */
public class BetterChat extends Module {

    private static final String[] SPAM_KEYWORDS = {
            "https://", "http://", "www.", ".ru", ".com", ".net", ".org",
            ".me", ".xyz", ".tk", ".ga", ".ml", ".cf",
            "discord.gg/", "discord.com/invite"
    };

    public final Setting<Boolean> blockSelf = register(new Setting<>("BlockSelf", false, "Block your own messages if they contain spam"));
    public final Setting<Boolean> suffix = register(new Setting<>("Suffix", true, "Append suffix to chat messages"));
    public final Setting<String> suffixText = register(new Setting<>("SuffixText", "| PearClient", "Text to append"));

    public BetterChat() {
        super("BetterChat", "Blocks spam and adds a suffix to chat", Category.MISC);
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.getPacket() instanceof GameMessageS2CPacket packet) {
            String content = packet.content().getString();
            if (content == null || content.isEmpty()) return;

            String lower = content.toLowerCase(Locale.ROOT);
            for (String keyword : SPAM_KEYWORDS) {
                if (lower.contains(keyword)) {
                    event.cancel();
                    return;
                }
            }
        }
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        if (!blockSelf.getValue()) return;

        if (event.getPacket() instanceof ChatMessageC2SPacket packet) {
            String msg = packet.chatMessage();
            if (msg == null || msg.isEmpty()) return;

            String lower = msg.toLowerCase(Locale.ROOT);
            for (String keyword : SPAM_KEYWORDS) {
                if (lower.contains(keyword)) {
                    event.cancel();
                    return;
                }
            }
        }
    }
}