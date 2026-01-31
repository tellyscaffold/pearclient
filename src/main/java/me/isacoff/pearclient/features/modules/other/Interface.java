package me.isacoff.pearclient.features.modules.other;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.ClientEvent;
import me.isacoff.pearclient.features.commands.Command;
import me.isacoff.pearclient.features.gui.Gui;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class Interface
        extends Module {
    private static Interface INSTANCE = new Interface();
    public Setting<String> prefix = str("Prefix", "-");
    public Setting<String> openSymbol = register (new Setting<>("OpenGear", "+"));
    public Setting<String> closeSymbol = register (new Setting<>("CloseGear", "-"));
    public Setting<Boolean> gradient = bool("Gradient", true);
    public Setting<Mode> gradientDirection = mode("Direction", Mode.VERTICAL);
    public enum Mode {VERTICAL, HORIZONTAL}
    public Setting <Color> bgColor = color("BgColor", 100, 100, 100, 180);
    public Setting<Color> color = color("MainColor", 142, 251, 159, 180);
    public Setting<Color> topColor = color("CategoryColor", 104, 191, 118, 240);

    public Interface() {
        super("Interface", "Super sexy interface", Module.Category.OTHER);
        setBind(GLFW.GLFW_KEY_P);
        this.setInstance();
    }
    public static Interface getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Interface();
        }
        return INSTANCE;}
    private void setInstance() {
        INSTANCE = this;
    }
    @Subscribe
    public void onSettingChange(ClientEvent event) {
        if (event.getStage() == 2 && event.getSetting().getFeature().equals(this)) {
            if (event.getSetting().equals(this.prefix)) {
                Pear.commandManager.setPrefix(this.prefix.getPlannedValue());
                Command.sendMessage("Prefix set to {global} %s", Pear.commandManager.getPrefix());
            }
            if (event.getSetting().equals(this.color)) {
                Pear.colorManager.setColor(this.color.getPlannedValue());
            }
        }
    }

    @Override
    public void onEnable() {
        if (nullCheck()) {
            return;
        }
        mc.setScreen(Gui.getClickGui());
    }

    @Override
    public void onLoad() {
        Pear.colorManager.setColor(this.color.getValue());
        Pear.commandManager.setPrefix(this.prefix.getValue());
    }

    @Override
    public void onTick() {
        if (!(Interface.mc.currentScreen instanceof Gui)) {
            this.disable();
        }
    }
}