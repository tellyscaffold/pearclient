package me.isacoff.pearclient;

import me.isacoff.pearclient.features.gui.HudEditorScreen;
import me.isacoff.pearclient.features.sounds.ModSounds;
import me.isacoff.pearclient.manager.*;
import me.isacoff.pearclient.util.TextUtil;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Pear implements ClientModInitializer {

    public static final MinecraftClient mc = MinecraftClient.getInstance();
    public static final String NAME = "Gaysense";
    public static float TIMER = 1f;
    public static final Logger LOGGER = LogManager.getLogger("Pear");

    public static ServerManager serverManager;
    public static ColorManager colorManager;
    public static RotationManager rotationManager;
    public static PositionManager positionManager;
    public static HoleManager holeManager;
    public static EventManager eventManager;
    public static SpeedManager speedManager;
    public static CommandManager commandManager;
    public static FriendManager friendManager;
    public static ModuleManager moduleManager;
    public static ConfigManager configManager;
    public static HudEditorScreen hudEditorScreen;

    @Override
    public void onInitializeClient() {

        ModSounds.register();

        eventManager = new EventManager();
        serverManager = new ServerManager();
        rotationManager = new RotationManager();
        positionManager = new PositionManager();
        friendManager = new FriendManager();
        colorManager = new ColorManager();
        commandManager = new CommandManager();
        moduleManager = new ModuleManager();
        speedManager = new SpeedManager();
        holeManager = new HoleManager();
        TextUtil.init();
        eventManager.init();
        moduleManager.init();
        hudEditorScreen = new HudEditorScreen();
        configManager = new ConfigManager();
        configManager.load();
        colorManager.init();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> configManager.save()));
    }
}