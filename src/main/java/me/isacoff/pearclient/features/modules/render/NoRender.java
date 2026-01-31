package me.isacoff.pearclient.features.modules.render;

import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;

public class NoRender extends Module {
    public static NoRender INSTANCE;

    public Setting<Boolean> fire = bool("Fire", true);
    public Setting<Boolean> portal = bool("Portal", true);
    public Setting<Boolean> pumpkin = bool("Pumpkin", true);
    public Setting<Boolean> totem = bool("Totem", true);
    public Setting<Boolean> hurtCam = bool("HurtCam", true);
    public Setting<Boolean> weather = bool("Weather", true);
    public Setting<Boolean> glint = bool("Glint", true);
    public Setting<Boolean> bossBar = bool("BossBar", true);
    public Setting<Boolean> potions = bool("Potions", true);
    public Setting<Boolean> explosions = bool("Explosion", true);
    public Setting<Boolean> particles = bool("Particles", true);
    public Setting<Boolean> fog = bool("Fog", false);

    public NoRender() {
        super("NoRender", "Prevents rendering of certain things", Category.RENDER);
        INSTANCE = this;
    }
}