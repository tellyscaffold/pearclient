package me.isacoff.pearclient.features.modules.render;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.awt.*;
import java.util.*;
import java.util.List;

public class JumpCircle extends Module {

    public Setting<Color> color = color("Color", 0, 255, 255, 100);
    public Setting<Float> radius = num("Radius", 0.4f, 0.1f, 2.0f);
    public Setting<Float> lineWidth = num("LineWidth", 2.0f, 0.1f, 5.0f);
    public Setting<Integer> quality = num("Quality", 32, 8, 64);
    public Setting<Boolean> renderSelf = bool("RenderSelf", true);
    public Setting<Float> lifetime = num("Lifetime", 0.1f, 0.1f, 5.0f);
    public Setting<Float> riseSpeed = num("RiseSpeed", 0.02f, 0.00f, 5.00f);

    private final Map<UUID, Boolean> wasOnGround = new HashMap<>();

    private final List<CircleData> circles = new ArrayList<>();

    public JumpCircle() {
        super("JumpCircle", "Renders circles at jump locations", Category.RENDER);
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
        if (mc.world == null) return;

        long now = System.currentTimeMillis();

        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {

            if (player == mc.player && !renderSelf.getValue()) continue;
            if (isFriend(player)) continue;

            boolean onGround = player.isOnGround();
            boolean wasGround = wasOnGround.getOrDefault(player.getUuid(), true);

            if (wasGround && !onGround) {
                Vec3d jumpPos = new Vec3d(
                        player.getX(),
                        player.getBoundingBox().minY,
                        player.getZ()
                );
                circles.add(new CircleData(jumpPos));
            }

            wasOnGround.put(player.getUuid(), onGround);
        }

        Iterator<CircleData> it = circles.iterator();
        while (it.hasNext()) {
            CircleData c = it.next();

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

    private boolean isFriend(AbstractClientPlayerEntity player) {
        return false;
    }
}
