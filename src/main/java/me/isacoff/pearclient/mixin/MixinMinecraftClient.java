package me.isacoff.pearclient.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(MinecraftClient.class)
public class MixinMinecraftClient {

    /**
     * @author telly
     * @reason because i can
     */
    @Overwrite
    public void updateWindowTitle() {
        MinecraftClient client = (MinecraftClient)(Object)this;
        client.getWindow().setTitle("Gaysense leak");
    }
}