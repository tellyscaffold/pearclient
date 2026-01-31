package me.isacoff.pearclient.features.modules.hud;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.Render2DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.modules.other.HudModule;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.GradientTextUtil;

import java.awt.*;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleList extends HudModule {

    public enum Mode { Up, Down }
    public enum Side { Left, Right }

    public Setting<Mode> mode = mode("Mode", Mode.Down);
    public Setting<Side> side = mode("Side", Side.Right);
    public Setting<Boolean> suffix = bool("Suffix", false);
    public Setting<Boolean> background = bool("Background", false);
    public Setting<Color> bgColor = color("BackgroundColor", new Color(0, 0, 0, 53));

    public Setting<Color> startColor = color("StartColor", 155, 246, 173, 255);
    public Setting<Color> endColor = color("EndColor", 80, 200, 255, 255);

    public ModuleList() {
        super("ModuleList", "Displays enabled modules", 100, 100);
    }

    @Override
    @Subscribe
    public void onRender2D(Render2DEvent e) {
        super.onRender2DHud(e);

        List<Module> enabledModules = Pear.moduleManager.getModules().stream()
                .filter(Module::isEnabled)
                .filter(Module::isDrawn)
                .sorted(Comparator.comparingInt(m -> -mc.textRenderer.getWidth(getModuleName(m))))
                .collect(Collectors.toList());

        float x = getX();
        float y = getY();
        float maxWidth = 0;
        float totalHeight = 0;

        double timeOffset = System.currentTimeMillis() * 0.006;

        for (Module module : enabledModules) {
            String name = getModuleName(module);
            int width = mc.textRenderer.getWidth(name);
            int height = mc.textRenderer.fontHeight + 2;

            float curX = side.getValue() == Side.Right
                    ? x + getWidth() - width
                    : x;
            float curY = mode.getValue() == Mode.Down
                    ? y + totalHeight
                    : y + getHeight() - totalHeight - height;

            if (background.getValue()) {
                int bg = bgColor.getValue().getRGB();
                e.getContext().fill(
                        (int) curX - 2,
                        (int) curY - 1,
                        (int) curX + width + 2,
                        (int) curY + height - 1,
                        bg
                );
            }

            GradientTextUtil.drawAnimatedGradientTextWithShadow(
                    e.getContext(),
                    name,
                    (int) curX,
                    (int) curY,
                    timeOffset,
                    startColor.getValue(),
                    endColor.getValue()
            );

            maxWidth = Math.max(maxWidth, width);
            totalHeight += height;
        }

        setWidth(maxWidth);
        setHeight(totalHeight);
    }

    private String getModuleName(Module module) {
        String name = module.getDisplayName();
        String info = module.getDisplayInfo();
        if (suffix.getValue() && info != null && !info.isEmpty()) {
            name += " §7" + info;
        }
        return name;
    }
}