package me.isacoff.pearclient.features.modules.misc;

import com.mojang.authlib.GameProfile;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.UUID;

public class FakePlayer extends Module {
    private final Setting<String> name = str("Name", "FakePlayer");
    private OtherClientPlayerEntity fakePlayer;
    public FakePlayer() {
        super("FakePlayer", "Spawns a simple FakePlayer for testing", Category.MISC);
    }
    @Override
    public void onEnable() {
        if (mc.world == null || mc.player == null) {
            toggle();
            return;
        }
        GameProfile profile = new GameProfile(UUID.randomUUID(), name.getValue());
        fakePlayer = new OtherClientPlayerEntity(mc.world, profile);
        fakePlayer.copyPositionAndRotation(mc.player);
        fakePlayer.setId(-1337);
        fakePlayer.setHealth(20.0f);
        fakePlayer.setAbsorptionAmount(16.0f);
        fakePlayer.getInventory().clear();
        fakePlayer.getInventory().setStack(0, new ItemStack(Items.NETHERITE_SWORD));
        mc.world.addEntity(fakePlayer);
        super.onEnable();
    }

    @Override
    public void onDisable() {
        if (mc.world != null && fakePlayer != null) {
            mc.world.removeEntity(fakePlayer.getId(), Entity.RemovalReason.DISCARDED);
        }

        fakePlayer = null;
        super.onDisable();
    }
}
