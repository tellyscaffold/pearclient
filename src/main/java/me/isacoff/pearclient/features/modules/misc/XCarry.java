package me.isacoff.pearclient.features.modules.misc;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.PacketEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;

public class XCarry extends Module {

    private final Setting<Boolean> forceCancel = register(new Setting<>("ForceCancel", false));

    public XCarry() {
        super("XCarry", "Carry items in crafting slots", Category.MISC);
    }

    @Subscribe
    private void onPacketSend(PacketEvent.Send event) {
        if (mc.player == null)
            return;

        if (event.getPacket() instanceof CloseHandledScreenC2SPacket packet) {
            if (packet.getSyncId() == mc.player.playerScreenHandler.syncId || forceCancel.getValue()) {
                event.cancel();
            }
        }
    }
}
