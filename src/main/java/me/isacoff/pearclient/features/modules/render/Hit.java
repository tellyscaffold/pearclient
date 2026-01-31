package me.isacoff.pearclient.features.modules.render;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.AttackEvent;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.features.sounds.ModSounds;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.sound.SoundEvent;

public class Hit extends Module {

    /**
     * @see ModSounds
     */
    private final Setting<SoundChoice> sound = register(new Setting<>("Sound", SoundChoice.HIT));

    public Hit() {
        super("Hit", "Plays a sound when you hit an entity", Category.RENDER);
    }

    @Subscribe
    public void onAttack(AttackEvent event) {
        if (event.getPlayer() != Pear.mc.player) return;
        if (event.getEntity() instanceof EndCrystalEntity) return;

        SoundEvent soundEvent = switch (sound.getValue()) {
            case HIT -> ModSounds.HIT;
            case ENABLE -> ModSounds.ENABLE;
            case OPEN -> ModSounds.OPEN;
            case PRIMORDIAL -> ModSounds.PRIMORDIAL;
            case SKEET -> ModSounds.SKEET;
            case NL -> ModSounds.NL;
            case FIRSTOPEN -> ModSounds.FIRSTOPEN;
            case BRUTALITY -> ModSounds.BRUTALITY;
            case DISABLE -> ModSounds.DISABLE;
            case ALLAH -> ModSounds.ALLAH;
            default -> net.minecraft.sound.SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
        };

        Pear.mc.player.playSound(soundEvent, 1.0F, 1.0F);
    }

    public enum SoundChoice {
        HIT("Hit"),
        ENABLE("Enable"),
        OPEN("Open"),
        PRIMORDIAL("Primordial"),
        SKEET("Skeet"),
        NL("NL"),
        FIRSTOPEN("FirstOpen"),
        BRUTALITY("Brutality"),
        DISABLE("Disable"),
        ALLAH("Allah");

        private final String name;

        SoundChoice(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}