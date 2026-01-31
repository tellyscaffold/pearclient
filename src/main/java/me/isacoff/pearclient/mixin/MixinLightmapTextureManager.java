package me.isacoff.pearclient.mixin;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.features.modules.render.Fullbright;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightmapTextureManager.class)
public class MixinLightmapTextureManager {
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void getBrightnessHook(CallbackInfoReturnable<Float> cir) {
        if (Pear.moduleManager.getModuleByClass(Fullbright.class).isEnabled()) {
            cir.setReturnValue(15.0f);
        }
    }
}
