package me.isacoff.pearclient.event.impl;

import me.isacoff.pearclient.event.Event;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;

public class AttackEvent extends Event {
    private final PlayerEntity player;
    private final Entity entity;

    public AttackEvent(PlayerEntity player, Entity entity) {
        this.player = player;
        this.entity = entity;
    }

    public PlayerEntity getPlayer() {
        return this.player;
    }

    public Entity getEntity() {
        return this.entity;
    }
}