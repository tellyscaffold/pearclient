package me.isacoff.pearclient.features.modules.render;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.Render3DEvent;
import me.isacoff.pearclient.features.Feature;
import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.BlockUtils;
import me.isacoff.pearclient.util.render.RenderUtil;
import net.minecraft.block.entity.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.awt.*;
import java.util.stream.Stream;

public class ESP extends Module {

    public Setting<Boolean> players = register(new Setting<>("Players", false));
    public Setting<Boolean> items = register(new Setting<>("Items", false));
    public Setting<Boolean> chests = register(new Setting<>("Chests", false));
    public Setting<Boolean> echests = register(new Setting<>("EnderChests", false));
    public Setting<Boolean> shulkers = register(new Setting<>("Shulkers", false));
    public Setting<Float> range = register(new Setting<>("Range", 100f, 10f, 500f, f -> items.getValue()));
    public Setting<Double> lineThickness = register(new Setting<>("Line Thickness", 2.0, 0.0, 5.0));

    public ESP() {
        super("ESP", "Renders outlines around entities and blocks to see them through walls", Category.RENDER);
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (Feature.nullCheck()) return;

        if (players.getValue()) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && player.isAlive()) {
                    RenderUtil.drawBox(event.getMatrix(), player.getBoundingBox(), Color.GREEN, lineThickness.getValue().floatValue());
                }
            }
        }

        if (items.getValue()) {
            double rangeSq = Math.pow(range.getValue(), 2);
            Vec3d playerPos = mc.player.getEntityPos();
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof ItemEntity && entity.isAlive()) {
                    if (playerPos.squaredDistanceTo(entity.getEntityPos()) <= rangeSq) {
                        RenderUtil.drawBox(event.getMatrix(), entity.getBoundingBox(), Color.WHITE, lineThickness.getValue().floatValue());
                    }
                }
            }
        }

        if (chests.getValue()) {
            Stream<BlockEntity> tileEntities = BlockUtils.getTileEntities();
            tileEntities.forEach(blockEntity -> {
                if (blockEntity instanceof ChestBlockEntity ||
                        blockEntity instanceof TrappedChestBlockEntity ||
                        blockEntity instanceof BarrelBlockEntity) {
                    Box box = new Box(blockEntity.getPos());
                    RenderUtil.drawBox(event.getMatrix(), box, Color.ORANGE, lineThickness.getValue().floatValue());
                }
            });
        }

        if (echests.getValue()) {
            Stream<BlockEntity> tileEntities = BlockUtils.getTileEntities();
            tileEntities.forEach(blockEntity -> {
                if (blockEntity instanceof EnderChestBlockEntity) {
                    Box box = new Box(blockEntity.getPos());
                    RenderUtil.drawBox(event.getMatrix(), box, Color.MAGENTA, lineThickness.getValue().floatValue());
                }
            });
        }

        if (shulkers.getValue()) {
            Stream<BlockEntity> tileEntities = BlockUtils.getTileEntities();
            tileEntities.forEach(blockEntity -> {
                if (blockEntity instanceof ShulkerBoxBlockEntity) {
                    Box box = new Box(blockEntity.getPos());
                    RenderUtil.drawBox(event.getMatrix(), box, Color.RED, lineThickness.getValue().floatValue());
                }
            });
        }
    }
}