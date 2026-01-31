package me.isacoff.pearclient.util.movement;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.IntFunction;

public final class PredictMovementUtils {

    private PredictMovementUtils() {}

    public static class PredictedEntity {
        public Vec3d pos;
        public Vec3d velocity;
        public float yaw, pitch;
        public boolean onGround;
        public float standingEyeHeight;

        public boolean isGliding;
        public boolean isClimbing;
        public boolean horizontalCollision;
        public boolean wasInPowderSnow;

        public boolean hasLevitation;
        public int levitationAmplifier;
        public boolean hasSlowFalling;

        public boolean isSprinting;
        public boolean touchingWater;
        public boolean inLava;

        public double movementSpeed;
        public double waterMovementEfficiency;
        public double finalGravity;
        public double swimHeight;

        public World world;
        public Box boundingBox;

        public PredictedEntity(Vec3d pos, Vec3d velocity, float yaw, float pitch, boolean onGround, float eyeHeight, World world, Box box) {
            this.pos = pos;
            this.velocity = velocity;
            this.yaw = yaw;
            this.pitch = pitch;
            this.onGround = onGround;
            this.standingEyeHeight = eyeHeight;
            this.world = world;
            this.boundingBox = box;
        }

        public Vec3d getEyePos() {
            return pos.add(0, standingEyeHeight, 0);
        }

        public void setPos(Vec3d newPos) {
            this.pos = newPos;
            this.boundingBox = boundingBox.offset(newPos.subtract(boundingBox.getCenter()));
        }
    }

    public static PredictedEntity toPredicted(LivingEntity entity) {
        return new PredictedEntity(
                new Vec3d(entity.getX(), entity.getY(), entity.getZ()),
                entity.getVelocity(),
                entity.getYaw(),
                entity.getPitch(),
                entity.isOnGround(),
                entity.getEyeHeight(EntityPose.STANDING),
                entity.getEntityWorld(),
                entity.getBoundingBox()
        );
    }

    public static PredictedEntity predict(PredictedEntity entity, int ticks, IntFunction<Vec3d> inputProvider) {
        PredictedEntity fake = copy(entity);

        for (int t = 0; t < ticks; t++) {
            Vec3d input = inputProvider != null ? inputProvider.apply(t) : Vec3d.ZERO;
            travel(fake, input);
        }

        return fake;
    }

    private static void travel(PredictedEntity e, Vec3d input) {
        if (e.touchingWater || e.inLava) {
            travelInFluid(e, input);
        } else if (e.onGround) {
            travelOnGround(e, input);
        } else {
            travelMidAir(e, input);
        }

        handleCollisions(e);
    }

    private static void travelOnGround(PredictedEntity e, Vec3d input) {
        float friction = 0.91F;
        double targetSpeed = e.movementSpeed * (e.isSprinting ? 1.3 : 1.0);

        Vec3d moveInput = input;
        if (moveInput.lengthSquared() > 1.0) {
            moveInput = moveInput.normalize();
        }

        Vec3d targetVel = new Vec3d(moveInput.x * targetSpeed, 0.0, moveInput.z * targetSpeed);

        double acceleration = 0.1;
        Vec3d delta = targetVel.subtract(e.velocity.getX(), 0, e.velocity.getZ()).multiply(acceleration);
        Vec3d newVel = e.velocity.add(delta).multiply(friction, 1.0, friction);

        double yVel = e.onGround ? 0.0 : e.velocity.y - getEffectiveGravity(e);

        e.velocity = new Vec3d(newVel.x, yVel, newVel.z);
        e.setPos(e.pos.add(e.velocity));
    }

    private static void travelMidAir(PredictedEntity e, Vec3d input) {
        Vec3d airControl = input.multiply(0.02 * e.movementSpeed, 0.0, 0.02 * e.movementSpeed);
        Vec3d newVel = e.velocity.add(airControl);

        double yVel = newVel.y;
        if (e.hasLevitation) {
            yVel += 0.05 * (e.levitationAmplifier + 1);
        } else {
            yVel -= getEffectiveGravity(e);
        }

        e.velocity = new Vec3d(newVel.x, yVel, newVel.z);
        e.setPos(e.pos.add(e.velocity));
    }

    private static void travelInFluid(PredictedEntity e, Vec3d input) {
        boolean inWater = e.touchingWater;
        double fluidDrag = inWater ? 0.8 : 0.5;
        double verticalDrag = inWater ? 0.8 : 0.5;

        Vec3d moveInput = input;
        if (moveInput.lengthSquared() > 1.0) moveInput = moveInput.normalize();

        double speed = e.movementSpeed * (inWater ? e.waterMovementEfficiency : 0.5);
        Vec3d targetVel = moveInput.multiply(speed);
        Vec3d newVel = e.velocity.add(targetVel.subtract(e.velocity).multiply(0.02));

        newVel = newVel.multiply(fluidDrag, verticalDrag, fluidDrag);
        double yVel = newVel.y - (getEffectiveGravity(e) / 4.0);

        e.velocity = new Vec3d(newVel.x, yVel, newVel.z);
        e.setPos(e.pos.add(e.velocity));
    }

    private static void handleCollisions(PredictedEntity e) {
        Box box = e.boundingBox;
        Vec3d pos = e.pos;
        World world = e.world;

        if (!world.isSpaceEmpty(null, box)) {
            e.velocity = Vec3d.ZERO;
        }

        BlockPos feetPos = BlockPos.ofFloored(pos.x, pos.y - 0.01, pos.z);
        BlockState state = world.getBlockState(feetPos);
        e.onGround = !state.isAir() && state.isSolidBlock(world, feetPos);
    }

    private static double getEffectiveGravity(PredictedEntity e) {
        double gravity = e.finalGravity;
        if (e.hasSlowFalling) {
            gravity = Math.min(gravity, 0.01);
        }
        return gravity;
    }

    private static PredictedEntity copy(PredictedEntity e) {
        PredictedEntity c = new PredictedEntity(e.pos, e.velocity, e.yaw, e.pitch, e.onGround, e.standingEyeHeight, e.world, e.boundingBox);
        c.isGliding = e.isGliding;
        c.isClimbing = e.isClimbing;
        c.horizontalCollision = e.horizontalCollision;
        c.wasInPowderSnow = e.wasInPowderSnow;
        c.hasLevitation = e.hasLevitation;
        c.levitationAmplifier = e.levitationAmplifier;
        c.hasSlowFalling = e.hasSlowFalling;
        c.isSprinting = e.isSprinting;
        c.touchingWater = e.touchingWater;
        c.inLava = e.inLava;
        c.movementSpeed = e.movementSpeed;
        c.waterMovementEfficiency = e.waterMovementEfficiency;
        c.finalGravity = e.finalGravity;
        c.swimHeight = e.swimHeight;
        return c;
    }
}