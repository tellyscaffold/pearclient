package me.isacoff.pearclient.features.modules.combat;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.movement.PredictMovementUtils;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

public class PredictEnemies extends Module {
    public Setting<Color> color = color("Color", 255, 0, 0, 100);
    public Setting<Float> lineWidth = num("LineWidth", 3.0f, 0.1f, 5.0f);
    public Setting<Integer> ticks = num("Ticks", 5, 1, 20);
    public Setting<Boolean> useVelocity = bool("UseVelocity", true); // better for strafe

    public PredictEnemies() {
        super("PredictEnemies", "Advanced enemy position prediction with physics & collisions", Category.COMBAT);
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;

        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || isFriend(player)) continue;

            PredictMovementUtils.PredictedEntity pred = PredictMovementUtils.toPredicted((LivingEntity) player);

            pred.isSprinting = player.isSprinting();
            pred.touchingWater = player.isTouchingWater();
            pred.inLava = player.isInLava();
            pred.movementSpeed = player.getMovementSpeed();
            pred.waterMovementEfficiency = player.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.WATER_MOVEMENT_EFFICIENCY);
            pred.finalGravity = player.getFinalGravity();
            pred.hasLevitation = player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.LEVITATION);
            pred.levitationAmplifier = pred.hasLevitation ? player.getStatusEffect(net.minecraft.entity.effect.StatusEffects.LEVITATION).getAmplifier() : 0;
            pred.hasSlowFalling = player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOW_FALLING);

            Vec3d lastInput;
            if (useVelocity.getValue() && player.getVelocity().length() > 0.01) {
                Vec3d vel2d = new Vec3d(player.getVelocity().x, 0, player.getVelocity().z);
                lastInput = vel2d.lengthSquared() > 0 ? vel2d.normalize() : Vec3d.ZERO;
            } else {

                float yaw = player.getYaw();
                double rad = Math.toRadians(-yaw);
                lastInput = new Vec3d(Math.sin(rad), 0, Math.cos(rad));
            }

            java.util.function.IntFunction<Vec3d> inputProvider = tick -> {
                double speedFactor = pred.isSprinting ? 1.0 : 0.8;
                return lastInput.multiply(speedFactor);
            };

            PredictMovementUtils.PredictedEntity future = PredictMovementUtils.predict(pred, ticks.getValue(), inputProvider);

            RenderUtil.drawBox(event.getMatrix(), future.boundingBox, color.getValue(), lineWidth.getValue());
        }
    }

    private boolean isFriend(AbstractClientPlayerEntity player) {
        return false;
    }
}