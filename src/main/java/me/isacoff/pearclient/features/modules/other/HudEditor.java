package me.isacoff.pearclient.features.modules.other;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.impl.UpdateEvent;
import me.isacoff.pearclient.features.gui.HudEditorScreen;
import me.isacoff.pearclient.features.modules.Module;

public class HudEditor extends Module {
    public HudEditor() {
        super("HudEditor", "Edit HUD element positions", Category.OTHER);
    }

    @Override
    public void onEnable() {
        if (nullCheck()) {
            disable();
            return;
        }
        mc.setScreen(Pear.hudEditorScreen);
    }

    @Override
    public void onDisable() {
        if (nullCheck()) return;
        mc.setScreen(null);
    }

    @Subscribe
    public void onUpdate(UpdateEvent event) {
        if (nullCheck()) return;
        if (!(mc.currentScreen instanceof HudEditorScreen)) {
            disable();
        }
    }
}

