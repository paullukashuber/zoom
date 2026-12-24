package de.paulh.zoommod;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = ZoomMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ZoomHandler {

    /** Target zoom level (changed with the mouse wheel or the zoom in/out keys). */
    private static double targetZoom = Double.NaN;
    /** Smoothed zoom level that follows the target (in log space, so it feels even). */
    private static double smoothLogZoom = Double.NaN;
    /** Progress of the fade in or out, 0 = no zoom, 1 = fully zoomed. */
    private static double fadeProgress = 0.0;
    private static long lastFrameNanos = -1L;

    private static boolean cinematicApplied = false;
    private static boolean previousSmoothCamera = false;

    private ZoomHandler() {}

    /** In toggle mode: whether zoom is currently switched on. */
    private static boolean toggledOn = false;

    /** Whether zoom should be active right now (key held or toggled on, no screen open, no other scope in use). */
    static boolean isZoomActive() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return false;
        boolean wanted = ZoomConfig.TOGGLE_MODE.get() ? toggledOn : ZoomKeys.ZOOM.isDown();
        return wanted && !ScopeCompat.isUsingOtherScope();
    }

    /** Handles key presses for toggle mode and the zoom in/out keys. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Rangefinder.tick();
        // Holding a key repeats its clicks. Outside of zoom they are discarded.
        int steps = 0;
        while (ZoomKeys.ZOOM_IN.consumeClick()) steps++;
        while (ZoomKeys.ZOOM_OUT.consumeClick()) steps--;
        if (steps != 0 && isZoomActive()) changeZoom(steps);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            toggledOn = false;
            while (ZoomKeys.ZOOM.consumeClick()) { /* discard */ }
            return;
        }
        boolean toggleMode = ZoomConfig.TOGGLE_MODE.get();
        while (ZoomKeys.ZOOM.consumeClick()) {
            if (toggleMode) toggledOn = !toggledOn;
        }
        if (!toggleMode) toggledOn = false;
        // Using another scope ends the toggled zoom.
        if (toggledOn && ScopeCompat.isUsingOtherScope()) toggledOn = false;
    }

    private static void ensureInitialized() {
        if (Double.isNaN(targetZoom)) {
            resetZoomLevel();
        }
    }

    /** Sets the zoom level to the default (also after changes on the settings screen). */
    static void resetZoomLevel() {
        targetZoom = ZoomConfig.DEFAULT_ZOOM.get(); // minZoom and maxZoom only limit the wheel and keys
        smoothLogZoom = Math.log(targetZoom);
    }

    private static double clampZoom(double zoom) {
        double min = Math.min(ZoomConfig.MIN_ZOOM.get(), ZoomConfig.MAX_ZOOM.get());
        double max = Math.max(ZoomConfig.MIN_ZOOM.get(), ZoomConfig.MAX_ZOOM.get());
        return Mth.clamp(zoom, min, max);
    }

    /** Once per frame: advances the fade and the mouse wheel smoothing, independent of the frame rate. */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        ensureInitialized();

        long now = System.nanoTime();
        double dt = lastFrameNanos < 0 ? 0.0 : (now - lastFrameNanos) / 1_000_000_000.0;
        lastFrameNanos = now;
        dt = Mth.clamp(dt, 0.0, 0.1);

        boolean held = isZoomActive();

        // Switch off at once when aiming with a spyglass or gun, so the zooms don't stack.
        if (!held && fadeProgress > 0.0 && ScopeCompat.isUsingOtherScope()) {
            fadeProgress = 0.0;
        }

        // Fade: linear in time, the easing curve is applied later.
        double fadeDuration = ZoomConfig.FADE_DURATION.get();
        if (fadeDuration <= 0.0) {
            fadeProgress = held ? 1.0 : 0.0;
        } else {
            double step = dt / fadeDuration;
            fadeProgress = held ? Math.min(1.0, fadeProgress + step) : Math.max(0.0, fadeProgress - step);
        }

        // Mouse wheel zoom: follows exponentially in log space (soft and even at every level).
        double targetLog = Math.log(targetZoom);
        double alpha = 1.0 - Math.exp(-ZoomConfig.SCROLL_SMOOTHNESS.get() * dt);
        smoothLogZoom += (targetLog - smoothLogZoom) * alpha;
        if (Math.abs(targetLog - smoothLogZoom) < 1.0e-5) smoothLogZoom = targetLog;

        // Once fully faded out, go back to the default zoom if enabled.
        if (!held && fadeProgress <= 0.0 && ZoomConfig.RESET_ON_RELEASE.get()) {
            resetZoomLevel();
        }

        updateCinematicCamera(held);
    }

    private static void updateCinematicCamera(boolean held) {
        Minecraft mc = Minecraft.getInstance();
        boolean want = held && ZoomConfig.CINEMATIC_CAMERA.get();
        if (want && !cinematicApplied) {
            previousSmoothCamera = mc.options.smoothCamera;
            mc.options.smoothCamera = true;
            cinematicApplied = true;
        } else if (!want && cinematicApplied) {
            mc.options.smoothCamera = previousSmoothCamera;
            cinematicApplied = false;
        }
    }

    /** Gentle S-curve for the fade effect. */
    private static double ease(double t) {
        return -(Math.cos(Math.PI * t) - 1.0) / 2.0;
    }

    /** Current effective magnification factor (1 = no zoom). */
    public static double getCurrentZoomFactor() {
        if (fadeProgress <= 0.0 || Double.isNaN(smoothLogZoom)) return 1.0;
        // Interpolate in log space, so the fade doesn't "jump" at high zoom levels.
        return Math.exp(smoothLogZoom * ease(fadeProgress));
    }

    /** Factor for mouse movement (1 = unchanged); follows the zoom including fade and mouse wheel smoothing. */
    public static double getSensitivityMultiplier() {
        double factor = getCurrentZoomFactor();
        if (factor <= 1.0) return 1.0;
        return Math.pow(factor, -ZoomConfig.SENSITIVITY_STRENGTH.get());
    }

    /** FOV (degrees) that magnifies the image by exactly {@code factor} (divides the tangent, not the angle). */
    static double magnifyFov(double fov, double factor) {
        return Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(fov) / 2.0) / factor));
    }

    /** Factor for the world's view bobbing and damage tilt, so they don't look stronger zoomed than unzoomed. */
    public static float getShakeMultiplier() {
        double factor = getCurrentZoomFactor();
        if (factor <= 1.0 || !ZoomConfig.STABILIZE_VIEW.get()) return 1.0f;
        return (float) (1.0 / factor);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        // Only change the world FOV, not the hand's.
        if (!event.usedConfiguredFov()) return;
        double factor = getCurrentZoomFactor();
        if (factor > 1.0) {
            event.setFOV(magnifyFov(event.getFOV(), factor));
        }
    }

    /** Runs first, so mods that draw their own held item in this event skip it too. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderHand(RenderHandEvent event) {
        if (ZoomConfig.HIDE_HAND.get() && getCurrentZoomFactor() > 1.0) event.setCanceled(true);
    }

    /** Changes the zoom level by a number of steps (negative = zoom out). */
    private static void changeZoom(double steps) {
        ensureInitialized();
        targetZoom = clampZoom(targetZoom * Math.pow(ZoomConfig.SCROLL_STEP.get(), steps));
        if (ZoomConfig.SHOW_ZOOM_LEVEL.get()) {
            // shortcut: replaces a server's action bar text, draw an own overlay if that gets in the way.
            Minecraft.getInstance().gui.setOverlayMessage(
                    Component.literal(String.format(Locale.ROOT, "%.1fx", targetZoom)), false);
        }
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!ZoomConfig.SCROLL_ZOOM.get() || !isZoomActive()) return;
        double delta = event.getScrollDelta();
        if (delta == 0.0) return;
        changeZoom(delta);
        // Keep the hotbar from switching while zoomed.
        event.setCanceled(true);
    }
}
