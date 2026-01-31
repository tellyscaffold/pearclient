package me.isacoff.pearclient.features.modules.render;

import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Module {
    public enum Mode {
        Gamma,
        Potion
    }

    private final Setting<Mode> mode = mode("Mode", Mode.Potion);

    public Fullbright() {
        super("Fullbright", "Brightens the world", Category.RENDER);
    }

    @Override
    public void onEnable() {
        if (nullCheck())
            return;
        // Clean up illegal gamma values from config
        if (mc.options.getGamma().getValue() > 1.0) {
            mc.options.getGamma().setValue(1.0);
        }
    }

    @Override
    public void onDisable() {
        if (nullCheck())
            return;
        if (mode.getValue() == Mode.Potion) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    @Override
    public void onUpdate() {
        if (nullCheck())
            return;
        if (mode.getValue() == Mode.Potion) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0));
        }
    }
}
