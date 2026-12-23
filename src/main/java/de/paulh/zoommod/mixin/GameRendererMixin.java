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
 * Schwaecht Lauf-Wackeln und Schadens-Neigung der Welt beim Zoomen ab.
 * Nur Komfort, daher require = 0: passt eine andere Mod dieselben Stellen an, startet das Spiel trotzdem.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    /** Die Hand wird nicht gezoomt und soll deshalb normal wackeln. */
    @Unique private boolean zoommod$renderingHand;

    // Zusaetzlich hier zuruecksetzen, falls eine andere Mod renderItemInHand vorzeitig abbricht.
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

    /** Staerke des Lauf-Wackelns; alle Verschiebungen und Drehungen in bobView haengen linear davon ab. */
    @ModifyVariable(method = "bobView", at = @At("STORE"), index = 6, require = 0)
    private float zoommod$scaleBob(float bob) {
        return zoommod$renderingHand ? bob : bob * ZoomHandler.getShakeMultiplier();
    }

    /** Nur die eigentliche Neigung (3. Drehung); die Drehungen davor und danach geben bloss die Richtung vor. */
    @ModifyArg(method = "bobHurt", at = @At(value = "INVOKE",
            target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal = 2), require = 0)
    private float zoommod$scaleHurtTilt(float degrees) {
        return zoommod$renderingHand ? degrees : degrees * ZoomHandler.getShakeMultiplier();
    }
}
