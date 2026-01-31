package me.isacoff.pearclient.mixin;

import me.isacoff.pearclient.Pear;
import me.isacoff.pearclient.event.Stage;
import me.isacoff.pearclient.event.impl.UpdateEvent;
import me.isacoff.pearclient.event.impl.UpdateWalkingPlayerEvent;
import me.isacoff.pearclient.features.modules.movement.NoSlow;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screen.Screen;

import static me.isacoff.pearclient.util.traits.Util.EVENT_BUS;
import static me.isacoff.pearclient.util.traits.Util.mc;

@Mixin(ClientPlayerEntity.class)
public abstract class MixinClientPlayerEntity {
    private float originalYaw, originalPitch;

    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void sendMovementPacketsHead(CallbackInfo ci) {
        if (Pear.rotationManager.isSpoofing()) {
            ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
            originalYaw = player.getYaw();
            originalPitch = player.getPitch();
            player.setYaw(Pear.rotationManager.getSpoofedYaw());
            player.setPitch(Pear.rotationManager.getSpoofedPitch());
        }
    }

    @Inject(method = "sendMovementPackets", at = @At("RETURN"))
    private void sendMovementPacketsTail(CallbackInfo ci) {
        if (Pear.rotationManager.isSpoofing()) {
            ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
            player.setYaw(originalYaw);
            player.setPitch(originalPitch);
            Pear.rotationManager.resetSpoofedRotations();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void tickHook(CallbackInfo ci) {
        EVENT_BUS.post(new UpdateEvent());
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V", shift = At.Shift.AFTER))
    private void tickHook2(CallbackInfo ci) {
        EVENT_BUS.post(new UpdateWalkingPlayerEvent(Stage.PRE));
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;sendMovementPackets()V", shift = At.Shift.AFTER))
    private void tickHook3(CallbackInfo ci) {
        EVENT_BUS.post(new UpdateWalkingPlayerEvent(Stage.POST));
    }

    @Redirect(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean isUsingItemNoSlow(ClientPlayerEntity player) {
        if (Pear.moduleManager.getModuleByClass(NoSlow.class).isEnabled()) {
            return false;
        }
        return player.isUsingItem();
    }

    /**
     * @see NoSlow
     */
    @ModifyExpressionValue(method = "tickNausea", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;currentScreen:Lnet/minecraft/client/gui/screen/Screen;"))
    private Screen tickNausea(Screen original) {
        NoSlow noSlow = Pear.moduleManager.getModuleByClass(NoSlow.class);
        if (noSlow.isEnabled() && noSlow.portals.getValue()) return null;
        return original;
    }
    @ModifyExpressionValue(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean tickMovement$isUsingItem(boolean original) {
        NoSlow noSlow = Pear.moduleManager.getModuleByClass(NoSlow.class);
        if (noSlow.isEnabled() && noSlow.food.getValue()) {
            mc.player.setSprinting(true);
            return false;
        }

        return original;
    }
    @ModifyExpressionValue(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean canStartSprinting(boolean original) {
        NoSlow noSlow = Pear.moduleManager.getModuleByClass(NoSlow.class);
        if (noSlow.isEnabled() && noSlow.food.getValue()) {
            mc.player.setSprinting(true);
            return false;
        }
        return original;

    }
}