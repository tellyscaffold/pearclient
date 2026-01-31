package me.isacoff.pearclient.features.sounds;

import me.isacoff.pearclient.features.modules.render.Hit;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModSounds {

    /**
     * @see Hit
     */
    public static final SoundEvent HIT = SoundEvent.of(Identifier.of("pear", "hit"));
    public static final SoundEvent ENABLE = SoundEvent.of(Identifier.of("pear", "enable"));
    public static final SoundEvent OPEN = SoundEvent.of(Identifier.of("pear", "open"));
    public static final SoundEvent PRIMORDIAL = SoundEvent.of(Identifier.of("pear", "primordial"));
    public static final SoundEvent SKEET = SoundEvent.of(Identifier.of("pear", "skeet"));
    public static final SoundEvent NL = SoundEvent.of(Identifier.of("pear", "nl"));
    public static final SoundEvent FIRSTOPEN = SoundEvent.of(Identifier.of("pear", "firstopen"));
    public static final SoundEvent BRUTALITY = SoundEvent.of(Identifier.of("pear", "brutality"));
    public static final SoundEvent DISABLE = SoundEvent.of(Identifier.of("pear", "disable"));
    public static final SoundEvent ALLAH = SoundEvent.of(Identifier.of("pear", "allah"));

    public static void register() {
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "hit"), HIT);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "enable"), ENABLE);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "open"), OPEN);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "primordial"), PRIMORDIAL);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "skeet"), SKEET);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "nl"), NL);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "firstopen"), FIRSTOPEN);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "brutality"), BRUTALITY);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "disable"), DISABLE);
        Registry.register(Registries.SOUND_EVENT, Identifier.of("pear", "allah"), ALLAH);
    }
}