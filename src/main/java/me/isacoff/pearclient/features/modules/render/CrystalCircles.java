package me.isacoff.pearclient.features.modules.render;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.Vec3d;

import java.awt.*;
import java.util.*;

public class CrystalCircles extends Module {

    public Setting<Color> color = color("Color", 255, 0, 255, 120);
    public Setting<Float> radius = num("Radius", 0.6f, 0.1f, 2.0f);
    public Setting<Float> lineWidth = num("LineWidth", 2.0f, 0.1f, 5.0f);
    public Setting<Integer> quality = num("Quality", 32, 8, 64);
    public Setting<Float> lifetime = num("Lifetime", 1.0f, 0.1f, 5.0f);
    public Setting<Float> riseSpeed = num("RiseSpeed", 0.03f, 0.00f, 5.00f);
    private final Map<Integer, CircleData> circles = new HashMap<>();

    public CrystalCircles() {
        super("CrystalCircles", "Renders circles under crystals", Category.RENDER);
    }

    private static class CircleData {
        Vec3d pos;
        long startTime;
        CircleData(Vec3d pos) {
            this.pos = pos;
            this.startTime = System.currentTimeMillis();
        }
    }
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        circles.keySet().removeIf(id -> mc.world.getEntityById(id) == null);
        if (mc.world == null) return;
        long now = System.currentTimeMillis();
        for (Entity entity : mc.world.getEntities()) {
            if (entity.getType() == EntityType.END_CRYSTAL) {
                EndCrystalEntity crystal = (EndCrystalEntity) entity;int id = crystal.getId();
                if (!circles.containsKey(id)) {
                    Vec3d pos = new Vec3d(crystal.getX(), crystal.getY(), crystal.getZ());
                    circles.put(id, new CircleData(pos));
                }
            }
        }

        Iterator<Map.Entry<Integer, CircleData>> it = circles.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, CircleData> entry = it.next();
            CircleData c = entry.getValue();

            float age = (now - c.startTime) / 1000f;
            if (age > lifetime.getValue()) {
                it.remove();
                continue;
            }

            float progress = age / lifetime.getValue();
            float alphaMul = 1.0f - progress;
            float yOffset = progress * riseSpeed.getValue() * 100f;

            Vec3d animatedPos = c.pos.add(0, yOffset, 0);

            Color base = color.getValue();
            Color faded = new Color(
                    base.getRed(),
                    base.getGreen(),
                    base.getBlue(),
                    (int) (base.getAlpha() * alphaMul)
            );

            RenderUtil.drawCircleHorizontal(
                    event.getMatrix(),
                    animatedPos,
                    radius.getValue(),
                    faded,
                    lineWidth.getValue(),
                    quality.getValue()
            );
        }
    }
}