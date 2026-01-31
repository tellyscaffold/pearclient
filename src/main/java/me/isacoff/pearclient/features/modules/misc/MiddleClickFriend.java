package me.isacoff.pearclient.features.modules.misc;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.features.commands.Command;
import me.isacoff.pearclient.features.modules.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

public class MiddleClickFriend extends Module {
    private boolean pressed;

    public MiddleClickFriend() {
        super("MiddleClickFriend", "Middle click to friend", Category.MISC);
    }

    @Override
    public void onTick() {
        if (GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 2) == 1) {
            if (!pressed) click();
            pressed = true;
        } else {
            pressed = false;
        }
    }

    private void click() {
        Entity targetedEntity = mc.targetedEntity;
        if (!(targetedEntity instanceof PlayerEntity)) return;
        String name = ((PlayerEntity) targetedEntity).getGameProfile().name();

        if (Pear.friendManager.isFriend(name)) {
            Pear.friendManager.removeFriend(name);

            Command.sendMessage("{red} %s has been unfriended.", name);
        } else {
            Pear.friendManager.addFriend(name);
            Command.sendMessage("{aqua} %s has been friended.", name);
        }
    }
}
