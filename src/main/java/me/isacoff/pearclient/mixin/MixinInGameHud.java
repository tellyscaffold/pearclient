package me.isacoff.pearclient.mixin;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.Render2DEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static me.isacoff.pearclient.util.traits.Util.EVENT_BUS;
import me.isacoff.pearclient.features.modules.render.NoRender;
import net.minecraft.util.Identifier;

@Mixin(InGameHud.class)
public class MixinInGameHud {

    @Inject(method = "render", at = @At("RETURN"))
    public void render(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (MinecraftClient.getInstance().inGameHud.getDebugHud().shouldShowDebugHud())
            return;

        Render2DEvent event = new Render2DEvent(context, tickCounter.getTickProgress(true));
        EVENT_BUS.post(event);
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderStatusEffectOverlay(CallbackInfo info) {
        NoRender noRender = Pear.moduleManager.getModuleByClass(NoRender.class);
        if (noRender.isEnabled() && noRender.potions.getValue()) info.cancel();
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderPortalOverlay(DrawContext context, float nauseaStrength, CallbackInfo ci) {
        if (NoRender.INSTANCE != null && NoRender.INSTANCE.isEnabled() && NoRender.INSTANCE.portal.getValue())
            ci.cancel();
    }

    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderOverlay(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (NoRender.INSTANCE != null && NoRender.INSTANCE.isEnabled()) {
            if (NoRender.INSTANCE.pumpkin.getValue() && texture.getPath().contains("pumpkinblur")) {
                ci.cancel();
            }
            if (NoRender.INSTANCE.fire.getValue() && texture.getPath().contains("fire")) {
                ci.cancel();
            }
        }
    }
}