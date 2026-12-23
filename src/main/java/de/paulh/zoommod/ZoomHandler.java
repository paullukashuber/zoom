package de.paulh.zoommod;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ZoomMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ZoomHandler {

    /** Zielwert der Zoom-Stufe (wird per Mausrad veraendert). */
    private static double targetZoom = Double.NaN;
    /** Weich nachgezogene Zoom-Stufe (log-Raum fuer gleichmaessiges Gefuehl). */
    private static double smoothLogZoom = Double.NaN;
    /** Fortschritt des Ein-/Ausblendens, 0 = kein Zoom, 1 = voll gezoomt. */
    private static double fadeProgress = 0.0;
    private static long lastFrameNanos = -1L;

    private static boolean cinematicApplied = false;
    private static boolean previousSmoothCamera = false;

    private ZoomHandler() {}

    /** Im Umschalt-Modus: ob der Zoom gerade eingeschaltet ist. */
    private static boolean toggledOn = false;

    /** Ob der Zoom gerade aktiv sein soll (Taste gehalten bzw. eingeschaltet, kein Menue offen, kein anderes Zielfernrohr). */
    private static boolean isZoomActive() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return false;
        boolean wanted = ZoomConfig.TOGGLE_MODE.get() ? toggledOn : ZoomKeys.ZOOM.isDown();
        return wanted && !ScopeCompat.isUsingOtherScope();
    }

    /** Tastendruecke fuer den Umschalt-Modus auswerten. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            toggledOn = false;
            while (ZoomKeys.ZOOM.consumeClick()) { /* verwerfen */ }
            return;
        }
        boolean toggleMode = ZoomConfig.TOGGLE_MODE.get();
        while (ZoomKeys.ZOOM.consumeClick()) {
            if (toggleMode) toggledOn = !toggledOn;
        }
        if (!toggleMode) toggledOn = false;
        // Wer ein anderes Zielfernrohr benutzt, beendet den Umschalt-Zoom.
        if (toggledOn && ScopeCompat.isUsingOtherScope()) toggledOn = false;
    }

    private static void ensureInitialized() {
        if (Double.isNaN(targetZoom)) {
            resetZoomLevel();
        }
    }

    /** Zoom-Stufe auf den Standardwert setzen (auch nach Aenderungen im Einstellungsmenue). */
    static void resetZoomLevel() {
        targetZoom = clampZoom(ZoomConfig.DEFAULT_ZOOM.get());
        smoothLogZoom = Math.log(targetZoom);
    }

    private static double clampZoom(double zoom) {
        double min = Math.min(ZoomConfig.MIN_ZOOM.get(), ZoomConfig.MAX_ZOOM.get());
        double max = Math.max(ZoomConfig.MIN_ZOOM.get(), ZoomConfig.MAX_ZOOM.get());
        return Mth.clamp(zoom, min, max);
    }

    /** Einmal pro Frame: Fade-Fortschritt und Mausrad-Glaettung bildratenunabhaengig fortschreiben. */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        ensureInitialized();

        long now = System.nanoTime();
        double dt = lastFrameNanos < 0 ? 0.0 : (now - lastFrameNanos) / 1_000_000_000.0;
        lastFrameNanos = now;
        dt = Mth.clamp(dt, 0.0, 0.1);

        boolean held = isZoomActive();

        // Beim Zielen mit Fernrohr/Waffe sofort ausschalten, damit sich die Zooms nicht ueberlagern.
        if (!held && fadeProgress > 0.0 && ScopeCompat.isUsingOtherScope()) {
            fadeProgress = 0.0;
        }

        // Fade: linear in der Zeit, Kurve wird spaeter per Easing angewendet.
        double fadeDuration = ZoomConfig.FADE_DURATION.get();
        if (fadeDuration <= 0.0) {
            fadeProgress = held ? 1.0 : 0.0;
        } else {
            double step = dt / fadeDuration;
            fadeProgress = held ? Math.min(1.0, fadeProgress + step) : Math.max(0.0, fadeProgress - step);
        }

        // Mausrad-Zoom: exponentielles Nachziehen im log-Raum (weich und gleichmaessig bei jeder Stufe).
        double targetLog = Math.log(targetZoom);
        double alpha = 1.0 - Math.exp(-ZoomConfig.SCROLL_SMOOTHNESS.get() * dt);
        smoothLogZoom += (targetLog - smoothLogZoom) * alpha;
        if (Math.abs(targetLog - smoothLogZoom) < 1.0e-5) smoothLogZoom = targetLog;

        // Nach komplettem Ausblenden ggf. auf Standard-Zoom zuruecksetzen.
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

    /** Sanfte S-Kurve fuer den Fade-Effekt. */
    private static double ease(double t) {
        return -(Math.cos(Math.PI * t) - 1.0) / 2.0;
    }

    /** Aktueller effektiver Vergroesserungsfaktor (1 = kein Zoom). */
    public static double getCurrentZoomFactor() {
        if (fadeProgress <= 0.0 || Double.isNaN(smoothLogZoom)) return 1.0;
        // Im log-Raum interpolieren, damit der Fade bei hohen Zoomstufen nicht "springt".
        return Math.exp(smoothLogZoom * ease(fadeProgress));
    }

    /** Faktor fuer die Mausbewegung (1 = unveraendert), folgt dem Zoom inklusive Fade und Mausrad-Glaettung. */
    public static double getSensitivityMultiplier() {
        double factor = getCurrentZoomFactor();
        if (factor <= 1.0 || !ZoomConfig.REDUCE_SENSITIVITY.get()) return 1.0;
        return Math.pow(factor, -ZoomConfig.SENSITIVITY_STRENGTH.get());
    }

    /** FOV (Grad), bei dem das Bild genau um {@code factor} vergroessert ist (Tangens statt Winkel teilen). */
    static double magnifyFov(double fov, double factor) {
        return Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(fov) / 2.0) / factor));
    }

    /** Faktor fuer Lauf-Wackeln und Schadens-Neigung der Welt, damit sie gezoomt nicht staerker wirken als ohne Zoom. */
    public static float getShakeMultiplier() {
        double factor = getCurrentZoomFactor();
        if (factor <= 1.0 || !ZoomConfig.STABILIZE_VIEW.get()) return 1.0f;
        return (float) (1.0 / factor);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        // Nur das Welt-FOV veraendern, nicht das der Hand.
        if (!event.usedConfiguredFov()) return;
        double factor = getCurrentZoomFactor();
        if (factor > 1.0) {
            event.setFOV(magnifyFov(event.getFOV(), factor));
        }
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!isZoomActive()) return;
        ensureInitialized();
        double delta = event.getScrollDelta();
        if (delta == 0.0) return;
        targetZoom = clampZoom(targetZoom * Math.pow(ZoomConfig.SCROLL_STEP.get(), delta));
        // Hotbar-Wechsel waehrend des Zooms verhindern.
        event.setCanceled(true);
    }
}
