package de.paulh.zoommod.mixin;

import de.paulh.zoommod.ZoomHandler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    /** Mausbewegung dieses Frames passend zum aktuellen Zoom verkleinern, bevor die Kamera gedreht wird. */
    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void zoommod$scaleMouseDelta(CallbackInfo ci) {
        double scale = ZoomHandler.getSensitivityMultiplier();
        if (scale != 1.0) {
            this.accumulatedDX *= scale;
            this.accumulatedDY *= scale;
        }
    }
}
