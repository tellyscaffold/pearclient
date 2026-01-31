package me.isacoff.pearclient.features.modules.movement;

import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.MathUtil;
import net.minecraft.entity.effect.StatusEffects;

public class Speed extends Module {
    public enum Mode {
        NCP, Grim, Vanilla
    }

    private final Setting<Mode> mode = mode("Mode", Mode.NCP);
    private final Setting<Float> speed = num("Speed", 1.0f, 0.1f, 2.0f);

    public Speed() {
        super("Speed", "Boosts your movement speed", Category.MOVEMENT);
    }

    @Override
    public void onUpdate() {
        if (nullCheck())
            return;

        if (mc.player.forwardSpeed == 0 && mc.player.sidewaysSpeed == 0)
            return;

        switch (mode.getValue()) {
            case NCP:
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }

                double ncpSpeed = 0.2873;
                if (mc.player.hasStatusEffect(StatusEffects.SPEED)) {
                    int amplifier = mc.player.getStatusEffect(StatusEffects.SPEED).getAmplifier();
                    ncpSpeed *= 1.0 + 0.2 * (amplifier + 1);
                }

                double[] ncpDir = MathUtil.directionSpeed(ncpSpeed);
                mc.player.setVelocity(ncpDir[0], mc.player.getVelocity().y, ncpDir[1]);
                break;

            case Grim:
                if (mc.player.isOnGround()) {
                    mc.player.jump();

                    // Simple Grim bypass: slight speed boost on jump
                    double grimSpeed = 0.28;
                    double[] grimDir = MathUtil.directionSpeed(grimSpeed);
                    mc.player.setVelocity(grimDir[0], mc.player.getVelocity().y, grimDir[1]);
                }
                break;

            case Vanilla:
                double vanillaSpeed = speed.getValue() * 0.2873;
                double[] vanillaDir = MathUtil.directionSpeed(vanillaSpeed);
                mc.player.setVelocity(vanillaDir[0], mc.player.getVelocity().y, vanillaDir[1]);
                break;
        }
    }
}
