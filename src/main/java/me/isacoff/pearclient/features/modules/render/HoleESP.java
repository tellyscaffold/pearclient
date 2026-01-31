package me.isacoff.pearclient.features.modules.render;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.manager.HoleManager;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.awt.*;

public class HoleESP extends Module {

    public Setting<Color> bedrockColor = color("BedrockOutline", 0, 255, 0, 120);
    public Setting<Color> bedrockFill = color("BedrockFill", 0, 255, 0, 60);
    public Setting<Color> unsafeColor = color("UnsafeOutline", 255, 0, 0, 120);
    public Setting<Color> unsafeFill = color("UnsafeFill", 255, 0, 0, 60);
    public Setting<Color> mixedColor = color("MixedOutline", 255, 165, 0, 120); // orange
    public Setting<Color> mixedFill = color("MixedFill", 255, 165, 0, 60);
    public Setting<Float> lineWidth = num("LineWidth", 1.5f, 0.0f, 5.0f);
    public Setting<Float> height = num("Height", 0.0f, 0.0f, 10.0f);
    public Setting<Boolean> gradient = bool("Gradient", false);
    public Setting<Color> bedrockTop = color("BedrockTop", 0, 255, 0, 120);
    public Setting<Color> bedrockBottom = color("BedrockBottom", 0, 255, 0, 0);
    public Setting<Color> unsafeTop = color("UnsafeTop", 255, 0, 0, 120);
    public Setting<Color> unsafeBottom = color("UnsafeBottom", 255, 0, 0, 0);
    public Setting<Color> mixedTop = color("MixedTop", 255, 165, 0, 120);
    public Setting<Color> mixedBottom = color("MixedBottom", 255, 165, 0, 0);

    public HoleESP() {
        super("HoleESP", "Render safe, unsafe, and mixed holes", Category.RENDER);
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {

        for (HoleManager.Hole hole : Pear.holeManager.getHoles()) {

            BlockPos pos = hole.pos();
            HoleManager.HoleType type = hole.holeType();
            boolean is2x1 = false;
            BlockPos second = null;
            for (var dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                BlockPos offset = pos.offset(dir);
                if (Pear.holeManager.isHole(offset)) {
                    is2x1 = true;
                    second = offset;
                    break;
                }
            }
            Box box;
            if (is2x1 && second != null) {
                box = new Box(
                        Math.min(pos.getX(), second.getX()),
                        pos.getY(),
                        Math.min(pos.getZ(), second.getZ()),
                        Math.max(pos.getX(), second.getX()) + 1,
                        pos.getY() + height.getValue(),
                        Math.max(pos.getZ(), second.getZ()) + 1
                );
            } else {
                box = new Box(
                        pos.getX(), pos.getY(), pos.getZ(),
                        pos.getX() + 1, pos.getY() + height.getValue(), pos.getZ() + 1
                );
            }
            Color outline;Color fill;Color top;Color bottom;

            switch (type) {
                case BEDROCK -> {
                    outline = bedrockColor.getValue();
                    fill = bedrockFill.getValue();
                    top = bedrockTop.getValue();
                    bottom = bedrockBottom.getValue();
                }
                case UNSAFE -> {
                    outline = unsafeColor.getValue();
                    fill = unsafeFill.getValue();
                    top = unsafeTop.getValue();
                    bottom = unsafeBottom.getValue();
                }
                default -> {
                    outline = mixedColor.getValue();
                    fill = mixedFill.getValue();
                    top = mixedTop.getValue();
                    bottom = mixedBottom.getValue();
                }
            }
            if (gradient.getValue()) {
                RenderUtil.drawGradientBox(event.getMatrix(), box, top, bottom);
            } else {
                RenderUtil.drawBoxFilled(event.getMatrix(), box, fill);
            }
            RenderUtil.drawBox(event.getMatrix(), box, outline, lineWidth.getValue());
        }
    }
}

