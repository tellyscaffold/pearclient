package me.isacoff.pearclient.features.gui.items.buttons;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.features.gui.Component;
import me.isacoff.pearclient.features.gui.Gui;
import me.isacoff.pearclient.features.gui.items.Item;
import me.isacoff.pearclient.features.modules.other.Interface;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

import java.awt.Color;

public class Button extends Item {

    private boolean state;

    public Button(String name) {
        super(name);
        this.height = 14;
    }

    @Override
    public void drawScreen(DrawContext context, int mouseX, int mouseY, float partialTicks) {

        if (Interface.getInstance().gradient.getValue()) {

            if (Interface.getInstance().gradientDirection.getValue() == Interface.Mode.VERTICAL) {
                RenderUtil.verticalGradient(
                        context,
                        this.x,
                        this.y,
                        this.x + this.width,
                        this.y + this.height,
                        getTopColor(mouseX, mouseY),
                        getBottomColor(mouseX, mouseY)
                );
            } else {
                RenderUtil.horizontalGradient(
                        context,
                        this.x,
                        this.y,
                        this.x + this.width,
                        this.y + this.height,
                        getTopColor(mouseX, mouseY),
                        getBottomColor(mouseX, mouseY)
                );
            }
        } else {
            Color base = getBaseColor(mouseX, mouseY);
            RenderUtil.rect(context, this.x, this.y, this.x + this.width, this.y + this.height, base.getRGB());
        }



        drawString(
                this.getName(),
                this.x + 2.3f,
                this.y - 2.0f - Gui.getClickGui().getTextOffset(),
                this.getState() ? -1 : -5592406
        );
    }

    private Color getTopColor(int mouseX, int mouseY) {
        Color base = getBaseColor(mouseX, mouseY);
        return lighten(base, 0.18f);
    }

    private Color getBottomColor(int mouseX, int mouseY) {
        Color base = getBaseColor(mouseX, mouseY);
        return darken(base, 0.18f);
    }
    private Color getBaseColor(int mouseX, int mouseY) {
        if (getState()) {
            return Interface.getInstance().color.getValue();
        }

        Color base = new Color(60, 60, 60, 120);

        if (isHovering(mouseX, mouseY)) {
            return lighten(base, 0.25f);
        }

        return base;
    }

    private Color lighten(Color c, float amount) {
        int r = Math.min(255, (int)(c.getRed() * (1 + amount)));
        int g = Math.min(255, (int)(c.getGreen() * (1 + amount)));
        int b = Math.min(255, (int)(c.getBlue() * (1 + amount)));
        return new Color(r, g, b, c.getAlpha());
    }

    private Color darken(Color c, float amount) {
        int r = Math.max(0, (int)(c.getRed() * (1 - amount)));
        int g = Math.max(0, (int)(c.getGreen() * (1 - amount)));
        int b = Math.max(0, (int)(c.getBlue() * (1 - amount)));
        return new Color(r, g, b, c.getAlpha());
    }
    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
            this.onMouseClick();
        }
    }

    public void onMouseClick() {
        this.state = !this.state;
        this.toggle();
        mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1f));
    }

    public void toggle() {}

    public boolean getState() {
        return this.state;
    }

    @Override
    public int getHeight() {
        return 14;
    }

    public boolean isHovering(int mouseX, int mouseY) {
        for (Component component : Gui.getClickGui().getComponents()) {
            if (component.drag) return false;
        }
        return mouseX >= this.getX()
                && mouseX <= this.getX() + this.getWidth()
                && mouseY >= this.getY()
                && mouseY <= this.getY() + this.height;
    }
}
