package me.isacoff.pearclient.features.modules.hud;

import me.isacoff.pearclient.event.impl.Render2DEvent;
import me.isacoff.pearclient.features.modules.other.HudModule;
import me.isacoff.pearclient.features.settings.Setting;
import net.minecraft.registry.tag.FluidTags;
import com.google.common.eventbus.Subscribe;

import java.awt.*;

public class Condition extends HudModule {
    public Setting<Color> Color = color("Color", new Color(155, 246, 173));

    public Condition() {
        super("Condition", "Displays player movement state", 150, 20);
    }

    @Subscribe
    public void onRender2D(Render2DEvent e) {
        if (nullCheck()) return;

        String state = "standing";

        if (mc.player.getAbilities().flying) {
            state = "flying";
        } else if (mc.player.isGliding()) {
            state = "elytra";
        } else if (mc.player.isSubmergedIn(FluidTags.WATER)) {
            if (mc.player.isSwimming()) {
                state = "swimming";
            } else {
                state = "underwater";
            }
        } else if (!mc.player.isOnGround()) {
            state = "air";
        } else {
            if (mc.player.isSprinting()) {
                state = "sprinting";
            } else {
                double deltaX = mc.player.getX() - mc.player.lastX;
                double deltaZ = mc.player.getZ() - mc.player.lastZ;
                double horizontalSpeed = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

                if (horizontalSpeed > 0.001) {
                    state = "walking";
                }
            }
        }

        if (mc.player.isClimbing()) {
            state = "climbing";
        }

        if (mc.player.hasVehicle()) {
            state = "riding";
        }

        int textWidth = mc.textRenderer.getWidth(state);
        int textHeight = mc.textRenderer.fontHeight;

        int x = (int) getX() - textWidth / 2;
        int y = (int) getY();

        e.getContext().drawTextWithShadow(mc.textRenderer, state, x, y, Color.getValue().getRGB());

        setWidth(textWidth);
        setHeight(textHeight);
    }
}