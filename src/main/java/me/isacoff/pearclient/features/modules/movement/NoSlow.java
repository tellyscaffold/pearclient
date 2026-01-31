package me.isacoff.pearclient.features.modules.movement;

import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.mixin.MixinClientPlayerEntity;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

/**
 * @see MixinClientPlayerEntity
 * mixin by uidinfinity
 */
public class NoSlow extends Module {
    public Setting<Boolean> food = bool("Food", false);
    public Setting<Boolean> portals = bool("Portals", false);
    public Setting<Boolean> guimove = bool("GuiMove", true);

    public NoSlow() {
        super("NoSlow", "Prevents slowdown from eating, portals, and allows movement in GUIs", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc == null || mc.player == null) return;

        if (guimove.getValue() && mc.currentScreen != null && !(mc.currentScreen instanceof ChatScreen)) {
            KeyBinding[] bindings = {
                    mc.options.forwardKey,
                    mc.options.jumpKey,
                    mc.options.backKey,
                    mc.options.sprintKey,
                    mc.options.leftKey,
                    mc.options.rightKey
            };

            for (KeyBinding binding : bindings) {
                int keyCode = InputUtil.fromTranslationKey(binding.getBoundKeyTranslationKey()).getCode();
                boolean pressed = InputUtil.isKeyPressed(mc.getWindow(), keyCode);
                binding.setPressed(pressed);
            }
        }
    }
}