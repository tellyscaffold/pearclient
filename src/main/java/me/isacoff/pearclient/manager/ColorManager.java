package me.isacoff.pearclient.manager;

import me.isacoff.pearclient.features.modules.other.Interface;
import me.isacoff.pearclient.util.ColorUtil;

import java.awt.*;

public class ColorManager {
    private Color color = new Color(0, 0, 255, 180);

    public void init() {
        Interface ui = Interface.getInstance();
        setColor(ui.color.getValue());
    }

    public Color getColor() {
        return this.color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public int getColorAsInt() {
        return ColorUtil.toRGBA(this.color);
    }

    public int getColorAsIntFullAlpha() {
        return ColorUtil.toRGBA(new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), 255));
    }

    public int getColorWithAlpha(float offset, int alpha) {
        return new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), alpha).getRGB();
    }
}