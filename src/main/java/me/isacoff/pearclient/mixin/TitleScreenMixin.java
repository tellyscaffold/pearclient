package me.isacoff.pearclient.mixin;

import me.isacoff.pearclient.BuildConfig;
import me.isacoff.pearclient.util.GradientTextUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {

    @Inject(method = "render", at = @At("RETURN"))
    private void drawPearText(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        String clientName = "Gaysense";
        String versionInfo = BuildConfig.VERSION + " " + BuildConfig.HASH;

        double timeOffset = System.currentTimeMillis() * 0.006;
        int x = 2;
        int y = 2;

        x = GradientTextUtil.drawAnimatedGradientText(
                context, clientName, x, y, timeOffset,
                new Color(155, 246, 173, 255),
                new Color(80, 200, 255, 255)
        );

        x += MinecraftClient.getInstance().textRenderer.getWidth(" ");
        context.drawText(MinecraftClient.getInstance().textRenderer, versionInfo, x, y, -1, true);
    }
}