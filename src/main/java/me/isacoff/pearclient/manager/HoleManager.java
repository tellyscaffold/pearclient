package me.isacoff.pearclient.manager;

import com.google.common.eventbus.Subscribe;
import me.isacoff.pearclient.event.impl.UpdateEvent;
import me.isacoff.pearclient.features.Feature;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class HoleManager extends Feature {

    private final int range = 8;
    private final List<Hole> holes = new ArrayList<>();
    private final BlockPos.Mutable pos = new BlockPos.Mutable();

    public HoleManager() {
        EVENT_BUS.register(this);
    }

    @Subscribe
    private void onTick(UpdateEvent event) {
        holes.clear();

        for (int x = -range; x < range; x++) {
            for (int y = -range; y < range; y++) {
                for (int z = -range; z < range; z++) {

                    pos.set(
                            mc.player.getX() + x,
                            mc.player.getY() + y,
                            mc.player.getZ() + z
                    );

                    Hole hole = getHole(pos);
                    if (hole != null) {
                        holes.add(hole);
                    }
                }
            }
        }
    }
    @Nullable
    public Hole getHole(BlockPos pos) {
        if (!mc.world.getBlockState(pos).isAir())
            return null;
        Block floor = mc.world.getBlockState(pos.down()).getBlock();
        if (!isSafeWall(floor))
            return null;
        if (!mc.world.getOtherEntities(null, new Box(pos)).isEmpty())
            return null;
        Hole twoByOne = check2x1(pos);
        if (twoByOne != null)
            return twoByOne;
        return check1x1(pos);
    }

    private Hole check1x1(BlockPos pos) {

        int bedrock = 0;
        int obsidian = 0;

        for (Direction dir : Direction.Type.HORIZONTAL) {
            Block block = mc.world.getBlockState(pos.offset(dir)).getBlock();

            if (!isSafeWall(block))
                return null;

            if (block == Blocks.BEDROCK) bedrock++;
            else if (block == Blocks.OBSIDIAN) obsidian++;
        }

        HoleType type;

        if (obsidian == 0) {
            type = HoleType.BEDROCK;
        } else if (bedrock == 0) {
            type = HoleType.UNSAFE;
        } else {
            type = HoleType.MIXED;
        }

        return new Hole(pos.toImmutable(), type);
    }

    private Hole check2x1(BlockPos pos) {

        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos second = pos.offset(dir);

            if (!mc.world.getBlockState(second).isAir())
                continue;

            if (!isSafeWall(mc.world.getBlockState(pos.down()).getBlock()))
                continue;
            if (!isSafeWall(mc.world.getBlockState(second.down()).getBlock()))
                continue;

            List<BlockPos> walls = new ArrayList<>();

            for (Direction d : Direction.Type.HORIZONTAL) {
                walls.add(pos.offset(d));
                walls.add(second.offset(d));
            }

            int bedrock = 0;
            int obsidian = 0;

            for (BlockPos w : walls) {
                Block block = mc.world.getBlockState(w).getBlock();

                if (!isSafeWall(block))
                    return null;

                if (block == Blocks.BEDROCK) bedrock++;
                else if (block == Blocks.OBSIDIAN) obsidian++;
            }
            HoleType type;

            if (obsidian == 0) {
                type = HoleType.BEDROCK;
            } else if (bedrock == 0) {
                type = HoleType.UNSAFE;
            } else {
                type = HoleType.MIXED;
            }

            return new Hole(pos.toImmutable(), type);
        }

        return null;
    }

    private boolean isSafeWall(Block block) {
        return block == Blocks.BEDROCK || block == Blocks.OBSIDIAN;
    }
    public List<Hole> getHoles() {
        return holes;
    }
    public boolean isHole(BlockPos pos) {
        return holes.stream().anyMatch(hole -> hole.pos().equals(pos));
    }

    public record Hole(BlockPos pos, HoleType holeType) {}

    public enum HoleType {
        BEDROCK,
        UNSAFE,
        MIXED
    }
}
