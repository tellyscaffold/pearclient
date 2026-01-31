package me.isacoff.pearclient.manager;

import me.isacoff.pearclient.util.MathUtil;
import me.isacoff.pearclient.util.traits.Util;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RotationManager implements Util {
    private float yaw;
    private float pitch;
    private float spoofedYaw;
    private float spoofedPitch;
    private boolean spoofing;

    private float serverYaw;
    private float serverPitch;

    private float targetYaw;
    private float targetPitch;

    public void updateRotations() {
        this.yaw = mc.player.getYaw();
        this.pitch = mc.player.getPitch();
    }

    public void setSpoofedRotations(float yaw, float pitch) {
        this.targetYaw = yaw;
        this.targetPitch = pitch;
        this.spoofedYaw = yaw;
        this.spoofedPitch = pitch;
        this.spoofing = true;
    }

    public void setSpoofedRotations(float targetYaw, float targetPitch, float step) {
        this.targetYaw = targetYaw;
        this.targetPitch = targetPitch;

        if (!spoofing) {
            serverYaw = mc.player.getYaw();
            serverPitch = mc.player.getPitch();
        }

        float deltaYaw = MathHelper.wrapDegrees(targetYaw - serverYaw);
        if (Math.abs(deltaYaw) > step) {
            serverYaw += (deltaYaw > 0 ? step : -step);
        } else {
            serverYaw = targetYaw;
        }

        serverPitch = targetPitch;

        this.spoofedYaw = serverYaw;
        this.spoofedPitch = serverPitch;
        this.spoofing = true;
    }

    public boolean isAligned(float tolerance) {
        if (!spoofing)
            return true;

        float deltaYaw = Math.abs(MathHelper.wrapDegrees(targetYaw - spoofedYaw));
        float deltaPitch = Math.abs(targetPitch - spoofedPitch);

        return deltaYaw <= tolerance && deltaPitch <= tolerance;
    }

    public void resetSpoofedRotations() {
        this.spoofing = false;
    }

    public boolean isSpoofing() {
        return spoofing;
    }

    public float getSpoofedYaw() {
        return spoofedYaw;
    }

    public float getSpoofedPitch() {
        return spoofedPitch;
    }

    public void restoreRotations() {
        mc.player.setYaw(yaw);
        mc.player.headYaw = yaw;
        mc.player.setPitch(pitch);
    }

    public void setPlayerRotations(float yaw, float pitch) {
        mc.player.setYaw(yaw);
        mc.player.headYaw = yaw;
        mc.player.setPitch(pitch);
    }

    public void setPlayerYaw(float yaw) {
        mc.player.setYaw(yaw);
        mc.player.headYaw = yaw;
    }

    public void lookAtPos(BlockPos pos) {
        float[] angle = MathUtil.calcAngle(mc.player.getEyePos(),
                new Vec3d((float) pos.getX() + 0.5f, (float) pos.getY() + 0.5f, (float) pos.getZ() + 0.5f));
        this.setPlayerRotations(angle[0], angle[1]);
    }

    public void lookAtVec3d(Vec3d vec3d) {
        float[] angle = MathUtil.calcAngle(mc.player.getEyePos(), new Vec3d(vec3d.x, vec3d.y, vec3d.z));
        this.setPlayerRotations(angle[0], angle[1]);
    }

    public void lookAtVec3d(double x, double y, double z) {
        Vec3d vec3d = new Vec3d(x, y, z);
        this.lookAtVec3d(vec3d);
    }

    public void lookAtEntity(Entity entity) {
        float[] angle = MathUtil.calcAngle(mc.player.getEyePos(), entity.getEyePos());
        this.setPlayerRotations(angle[0], angle[1]);
    }

    public void setPlayerPitch(float pitch) {
        mc.player.setPitch(pitch);
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

}