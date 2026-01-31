package me.isacoff.pearclient.features.modules.hud;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.BuildConfig;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.Render2DEvent;
import me.isacoff.pearclient.features.modules.other.HudModule;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.GradientTextUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class Watermark extends HudModule {
    public Setting<String> text = register(str("Watermark", Pear.NAME));
    public Setting<Color> startColor = color("StartColor", 155, 246, 173, 255);
    public Setting<Color> endColor = color("EndColor", 80, 200, 255, 255);

    public Watermark() {
        super("Watermark", "Display watermark", 100, 10);
    }

    @Override
    @Subscribe
    public void onRender2D(Render2DEvent event) {
        if (mc.textRenderer == null) return;

        String baseText = text.getValue();
        String version = BuildConfig.VERSION;
        int totalWidth = mc.textRenderer.getWidth(baseText + " " + version);
        int height = mc.textRenderer.fontHeight;

        if (getWidth() != totalWidth || getHeight() != height) {
            setWidth(totalWidth);
            setHeight(height);
        }

        DrawContext context = event.getContext();
        double timeOffset = System.currentTimeMillis() * 0.006;
        int x = (int) getX();
        int y = (int) getY();

        x = GradientTextUtil.drawAnimatedGradientTextWithShadow(
                context, baseText, x, y, timeOffset,
                startColor.getValue(), endColor.getValue()
        );

        x += mc.textRenderer.getWidth(" ");
        context.drawTextWithShadow(mc.textRenderer, version, x, y, -1);
    }
}