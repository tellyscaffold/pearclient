package me.isacoff.pearclient.features.modules.combat;

import me.isacoff.pearclient.features.modules.Module;
import me.isacoff.pearclient.features.settings.Setting;
import me.isacoff.pearclient.util.InteractionUtil;
import me.isacoff.pearclient.util.InventoryUtil;
import me.isacoff.pearclient.mixin.accessor.AccessorPlayerInventory;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Surround extends Module {

    private final Setting<Boolean> center = register(new Setting<>("Center", true));
    private final Setting<Boolean> rotate = register(new Setting<>("Rotate", false));
    private final Setting<Boolean> attack = register(new Setting<>("Attack", true));
    private final Setting<Boolean> extend = register(new Setting<>("Extend", true));
    private final Setting<Boolean> head = register(new Setting<>("CoverHead", false));
    private final Setting<Boolean> support = register(new Setting<>("Support", false));
    private final Setting<Integer> shiftTicks = register(new Setting<>("ShiftTicks", 1, 1, 10));
    private final Setting<Integer> shiftDelay = register(new Setting<>("ShiftDelay", 0, 0, 5));
    private final Setting<Boolean> jumpDisable = register(new Setting<>("AutoDisable", true));
    private final Setting<Boolean> render = register(new Setting<>("Render", false));
    private final Setting<Integer> delay = register(new Setting<>("Delay", 50, 0, 500));
    private final Setting<Boolean> strict = register(new Setting<>("Strict", true));
    private final Setting<Boolean> airPlace = register(new Setting<>("AirPlace", false));
    private final Setting<Boolean> disableOnPlace = register(new Setting<>("DisableOnPlace", false));

    public enum SwitchMode {
        NORMAL,
        SILENT,
        NONE
    }

    private final Setting<SwitchMode> switchMode = register(new Setting<>("Switch", SwitchMode.SILENT));

    private int blocksPlaced;
    private List<BlockPos> surround = new ArrayList<>();
    private List<BlockPos> placements = new ArrayList<>();
    private final Map<BlockPos, Long> packets = new HashMap<>();
    private long lastPlaceTime = 0;
    private double prevY;

    public Surround() {
        super("Surround", "Surrounds feet with obsidian", Module.Category.COMBAT);
    }

    @Override
    public void onEnable() {
        if (mc.player == null)
            return;
        prevY = mc.player.getY();

        if (center.getValue()) {
            Vec3d centerPos = Vec3d.ofBottomCenter(mc.player.getBlockPos());
            mc.player.setPosition(centerPos.getX(), mc.player.getY(), centerPos.getZ());
        }
    }

    @Override
    public void onDisable() {
        surround.clear();
        placements.clear();
        packets.clear();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        blocksPlaced = 0;

        if (jumpDisable.getValue() && (mc.player.getY() - prevY > 0.5 || mc.player.fallDistance > 1.5f)) {
            toggle();
            return;
        }

        // Always place if missing blocks and jumpDisable is off
        boolean forcePlace = !jumpDisable.getValue();

        if (!forcePlace && System.currentTimeMillis() - lastPlaceTime < delay.getValue()) {
            return;
        }

        final int slot = InventoryUtil.getItemSlot(Blocks.OBSIDIAN.asItem());
        if (slot == -1) {
            if (jumpDisable.getValue())
                toggle();
            return;
        }

        surround = getSurround(mc.player);
        if (surround.isEmpty()) {
            return;
        }

        if (attack.getValue()) {
            attackBlockingCrystals(surround);
        }

        placements = getPlacementsFromSurround(surround);
        if (placements.isEmpty()) {
            if (disableOnPlace.getValue()) {
                toggle();
            }
            return;
        }

        if (support.getValue()) {
            for (BlockPos block : new ArrayList<>(placements)) {
                if (block.getY() > mc.player.getBlockY() + 1.0) {
                    continue;
                }
                if (!InteractionUtil.isPlaceable(block, false)) {
                    if (InteractionUtil.isPlaceable(block.down(), false)) {
                        placements.add(block.down());
                    }
                }
            }
        }

        placements.sort(Comparator.comparingInt(vec -> vec.getY()));

        int oldSlot = ((AccessorPlayerInventory) mc.player.getInventory()).getSelectedSlot();
        boolean switched = false;

        while (blocksPlaced < shiftTicks.getValue()) {
            if (blocksPlaced >= placements.size()) {
                break;
            }
            BlockPos targetPos = placements.get(blocksPlaced);

            if (!switched) {
                if (!doSwitch(slot))
                    return;
                switched = true;
            }

            placeBlock(targetPos);
            blocksPlaced++;
        }

        if (switched) {
            switchBack(oldSlot);
        }
    }

    private boolean doSwitch(int slot) {
        if (slot < 0 || slot > 35)
            return false;

        if (slot > 8) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0,
                    net.minecraft.screen.slot.SlotActionType.SWAP, mc.player);
            slot = 0;
        }

        switch (switchMode.getValue()) {
            case NORMAL:
                ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(slot);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
                return true;
            case SILENT:
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
                ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(slot);
                return true;
            case NONE:
                return ((AccessorPlayerInventory) mc.player.getInventory()).getSelectedSlot() == slot;
        }
        return false;
    }

    private void switchBack(int oldSlot) {
        if (switchMode.getValue() == SwitchMode.SILENT) {
            ((AccessorPlayerInventory) mc.player.getInventory()).setSelectedSlot(oldSlot);
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
        }
    }

    private boolean placeBlock(BlockPos pos) {
        boolean success;
        if (strict.getValue()) {
            success = InteractionUtil.placeNCP(pos, airPlace.getValue(), rotate.getValue());
        } else {
            success = InteractionUtil.place(pos, airPlace.getValue());
        }
        if (success) {
            packets.put(pos, System.currentTimeMillis());
            lastPlaceTime = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    public void attackBlockingCrystals(List<BlockPos> posList) {
        for (BlockPos pos : posList) {
            Entity crystalEntity = mc.world.getOtherEntities(null, new Box(pos)).stream()
                    .filter(e -> e instanceof EndCrystalEntity).findFirst().orElse(null);
            if (crystalEntity == null) {
                continue;
            }
            mc.player.networkHandler
                    .sendPacket(PlayerInteractEntityC2SPacket.attack(crystalEntity, mc.player.isSneaking()));
            mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
            return;
        }
    }

    public List<BlockPos> getPlacementsFromSurround(List<BlockPos> surround) {
        List<BlockPos> placements = new ArrayList<>();
        for (BlockPos surroundPos : surround) {
            Long placed = packets.get(surroundPos);
            if (shiftDelay.getValue() > 0 && placed != null
                    && System.currentTimeMillis() - placed < shiftDelay.getValue() * 50.0f) {
                continue;
            }
            if (!mc.world.getBlockState(surroundPos).isReplaceable()) {
                continue;
            }

            if (mc.player.squaredDistanceTo(surroundPos.toCenterPos()) > 36.0) {
                continue;
            }

            if (InteractionUtil.isPlaceable(surroundPos, true)) {
                placements.add(surroundPos);
            }
        }
        return placements;
    }

    public List<BlockPos> getSurround(PlayerEntity player) {
        List<BlockPos> surroundBlocks = getSurroundNoDown(player);
        List<BlockPos> playerBlocks = getPlayerBlocks(player);
        for (BlockPos playerPos : playerBlocks) {
            if (playerPos.equals(player.getBlockPos())) {
                continue;
            }
            surroundBlocks.add(playerPos.down());
        }

        if (head.getValue()) {
            surroundBlocks.add(mc.player.getBlockPos().up(2));
        }
        return surroundBlocks;
    }

    public List<BlockPos> getSurroundNoDown(PlayerEntity player) {
        return getSurroundNoDown(player, 0.0f);
    }

    public List<BlockPos> getSurroundNoDown(PlayerEntity player, float range) {
        List<BlockPos> surroundBlocks = new ArrayList<>();
        List<BlockPos> playerBlocks = getPlayerBlocks(player);
        for (BlockPos pos : playerBlocks) {
            if (range > 0.0f && mc.player.getEyePos().squaredDistanceTo(pos.toCenterPos()) > range * range) {
                continue;
            }
            for (Direction dir : Direction.values()) {
                if (!dir.getAxis().isHorizontal()) {
                    continue;
                }
                BlockPos pos1 = pos.offset(dir);
                if (surroundBlocks.contains(pos1) || playerBlocks.contains(pos1)) {
                    continue;
                }
                surroundBlocks.add(pos1);
            }
        }
        return surroundBlocks;
    }

    public List<BlockPos> getPlayerBlocks(PlayerEntity entity) {
        BlockPos playerPos = entity.getBlockPos();
        final List<BlockPos> playerBlocks = new ArrayList<>();
        if (extend.getValue()) {
            if (entity.getX() - Math.floor(entity.getX()) > 0.7)
                playerBlocks.add(playerPos.east());
            if (entity.getX() - Math.floor(entity.getX()) < 0.3)
                playerBlocks.add(playerPos.west());
            if (entity.getZ() - Math.floor(entity.getZ()) > 0.7)
                playerBlocks.add(playerPos.south());
            if (entity.getZ() - Math.floor(entity.getZ()) < 0.3)
                playerBlocks.add(playerPos.north());
        }
        playerBlocks.add(playerPos);
        return playerBlocks;
    }
}
