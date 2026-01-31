package me.isacoff.pearclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.awt.*;

public final class GradientTextUtil {

    private GradientTextUtil() {

    }

    public static int drawAnimatedGradientTextWithShadow(
            DrawContext context,
            String text,
            int x,
            int y,
            double timeOffset,
            Color startColor,
            Color endColor
    ) {
        return drawInternal(context, text, x, y, timeOffset, startColor, endColor, true);
    }

    public static int drawAnimatedGradientText(
            DrawContext context,
            String text,
            int x,
            int y,
            double timeOffset,
            Color startColor,
            Color endColor
    ) {
        return drawInternal(context, text, x, y, timeOffset, startColor, endColor, false);
    }

    private static int drawInternal(
            DrawContext context,
            String text,
            int x,
            int y,
            double timeOffset,
            Color startColor,
            Color endColor,
            boolean shadow
    ) {
        if (text == null || text.isEmpty()) return x;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.textRenderer == null) return x;

        int len = text.length();
        int currentX = x;

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            String s = String.valueOf(c);
            int charWidth = mc.textRenderer.getWidth(s);

            double t = (double) i / Math.max(1, len - 1);
            double wave = Math.sin(timeOffset + t * Math.PI * 2) * 0.5 + 0.5;
            double progress = (t + wave * 0.3) % 1.0;

            int r = (int) (startColor.getRed() * (1 - progress) + endColor.getRed() * progress);
            int g = (int) (startColor.getGreen() * (1 - progress) + endColor.getGreen() * progress);
            int b = (int) (startColor.getBlue() * (1 - progress) + endColor.getBlue() * progress);

            int finalColor = 0xFF000000 | (r << 16) | (g << 8) | b;

            if (shadow) {
                context.drawTextWithShadow(mc.textRenderer, s, currentX, y, finalColor);
            } else {
                context.drawText(mc.textRenderer, s, currentX, y, finalColor, true);
            }

            currentX += charWidth;
        }
        return currentX;
    }
}