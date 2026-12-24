package de.paulh.zoommod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.paulh.zoommod.ZoomHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reduces the world's view bobbing and damage tilt while zoomed.
 * This is only for comfort, hence require = 0: if another mod changes the same places, the game still starts.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    /** The hand isn't zoomed, so it should bob as usual. */
    @Unique private boolean zoommod$renderingHand;

    // Also reset it here, in case another mod cancels renderItemInHand early.
    @Inject(method = "renderLevel", at = @At("HEAD"), require = 0)
    private void zoommod$beginWorld(float partialTick, long finishTime, PoseStack pose, CallbackInfo ci) {
        zoommod$renderingHand = false;
    }

    @Inject(method = "renderItemInHand", at = @At("HEAD"), require = 0)
    private void zoommod$beginHand(PoseStack pose, Camera camera, float partialTick, CallbackInfo ci) {
        zoommod$renderingHand = true;
    }

    @Inject(method = "renderItemInHand", at = @At("RETURN"), require = 0)
    private void zoommod$endHand(PoseStack pose, Camera camera, float partialTick, CallbackInfo ci) {
        zoommod$renderingHand = false;
    }

    /** Strength of the view bobbing; every shift and rotation in bobView scales linearly with it. */
    @ModifyVariable(method = "bobView", at = @At("STORE"), index = 6, require = 0)
    private float zoommod$scaleBob(float bob) {
        return zoommod$renderingHand ? bob : bob * ZoomHandler.getShakeMultiplier();
    }

    /** Only the damage tilt (3rd rotation in the code); the 1st is the death roll, the 2nd and 4th just set the direction. */
    @ModifyArg(method = "bobHurt", at = @At(value = "INVOKE",
            target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal = 2), require = 0)
    private float zoommod$scaleHurtTilt(float degrees) {
        return zoommod$renderingHand ? degrees : degrees * ZoomHandler.getShakeMultiplier();
    }
}
