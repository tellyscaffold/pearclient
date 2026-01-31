package me.isacoff.pearclient.features.modules.hud;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.BuildConfig;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.Render2DEvent;
import me.isacoff.pearclient.features.modules.other.HudModule;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.TextUtil;

import java.awt.*;

public class Watermark2 extends HudModule {
    public Setting<String> text = str("Watermark", Pear.NAME);
    public Setting<Color> bgColor = color("BackgroundColor", 100, 100, 100, 180);
    public Setting<Color> textColor = color("Color", 100, 100, 100, 180);

    public Watermark2() {
        super("SexyWatermark", "Display an advanced watermark", 100, 10);
    }

    @Override
    @Subscribe
    public void onRender2D(Render2DEvent e) {
        super.onRender2DHud(e);

        String watermarkString = text.getValue() + " " + BuildConfig.VERSION + " " + BuildConfig.HASH;

        int x = (int) getX();
        int y = (int) getY();
        int textWidth = mc.textRenderer.getWidth(watermarkString);
        int textHeight = mc.textRenderer.fontHeight;

        setWidth(textWidth);
        setHeight(textHeight);

        Color bg = bgColor.getValue();
        e.getContext().fill(
                x - 2,
                y - 2,
                x + textWidth + 2,
                y + textHeight + 2,
                new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), bg.getAlpha()).getRGB()
        );
        e.getContext().drawTextWithShadow(
                mc.textRenderer,
                TextUtil.text("{global} %s {} %s", text.getValue(), BuildConfig.VERSION, BuildConfig.HASH),
                x,
                y,
                textColor.getValue().getRGB()
        );
    }
}