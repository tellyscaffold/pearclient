package me.isacoff.pearclient.features.commands.impl;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.features.commands.Command;
import me.isacoff.pearclient.features.modules.Module;

public class ToggleCommand extends Command {
    public ToggleCommand() {
        super("toggle", new String[]{"<module>"});
    }

    @Override
    public void execute(String[] var1) {
        if (var1.length < 1 || var1[0] == null) {
            notFound();
            return;
        }
        Module mod = Pear.moduleManager.getModuleByName(var1[0]);
        if (mod == null) {
            notFound();
            return;
        }
        mod.toggle();
    }

    private void notFound() {
        sendMessage("Unknown module.");
    }
}
