package de.paulh.zoommod;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ZoomConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue DEFAULT_ZOOM;
    public static final ForgeConfigSpec.DoubleValue MIN_ZOOM;
    public static final ForgeConfigSpec.DoubleValue MAX_ZOOM;
    public static final ForgeConfigSpec.DoubleValue SCROLL_STEP;
    public static final ForgeConfigSpec.DoubleValue FADE_DURATION;
    public static final ForgeConfigSpec.DoubleValue SCROLL_SMOOTHNESS;
    public static final ForgeConfigSpec.BooleanValue RESET_ON_RELEASE;
    public static final ForgeConfigSpec.BooleanValue CINEMATIC_CAMERA;
    public static final ForgeConfigSpec.BooleanValue REDUCE_SENSITIVITY;
    public static final ForgeConfigSpec.BooleanValue TOGGLE_MODE;
    public static final ForgeConfigSpec.BooleanValue PAUSE_WHEN_AIMING;
    public static final ForgeConfigSpec.DoubleValue SENSITIVITY_STRENGTH;
    public static final ForgeConfigSpec.BooleanValue STABILIZE_VIEW;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("zoom");

        DEFAULT_ZOOM = b.comment("Zoom-Stufe beim Druecken der Zoom-Taste (Vergroesserungsfaktor).")
                .defineInRange("defaultZoom", 4.0, 1.0, 100.0);
        MIN_ZOOM = b.comment("Kleinste per Mausrad einstellbare Zoom-Stufe.")
                .defineInRange("minZoom", 1.5, 1.0, 100.0);
        MAX_ZOOM = b.comment("Groesste per Mausrad einstellbare Zoom-Stufe.")
                .defineInRange("maxZoom", 50.0, 1.0, 200.0);
        SCROLL_STEP = b.comment("Faktor pro Mausrad-Raste (1.25 = 25% mehr/weniger Zoom pro Raste).")
                .defineInRange("scrollStep", 1.25, 1.01, 3.0);
        FADE_DURATION = b.comment("Dauer des Ein-/Ausblend-Effekts in Sekunden (0 = sofort).")
                .defineInRange("fadeDuration", 0.25, 0.0, 3.0);
        SCROLL_SMOOTHNESS = b.comment("Wie schnell der Mausrad-Zoom nachzieht. Kleiner = weicher, groesser = direkter.")
                .defineInRange("scrollSmoothness", 12.0, 1.0, 100.0);
        RESET_ON_RELEASE = b.comment("Zoom-Stufe nach dem Loslassen wieder auf defaultZoom zuruecksetzen.")
                .define("resetOnRelease", true);
        CINEMATIC_CAMERA = b.comment("Waehrend des Zooms die Kamera glaetten (Cinematic Camera), fuer ruhigeres Zielen.")
                .define("cinematicCamera", false);
        REDUCE_SENSITIVITY = b.comment("Mausempfindlichkeit beim Zoomen passend zur Zoom-Stufe absenken.")
                .define("reduceSensitivity", true);
        SENSITIVITY_STRENGTH = b.comment("Staerke der Absenkung. 1.0 = proportional zum Zoom (bei 4x Zoom 1/4 Empfindlichkeit), 0.5 = schwaecher, 0 = aus.")
                .defineInRange("sensitivityStrength", 1.0, 0.0, 2.0);

        TOGGLE_MODE = b.comment("true = Zoom-Taste einmal druecken zum Ein-/Ausschalten, false = Taste gedrueckt halten.")
                .define("toggleMode", false);
        PAUSE_WHEN_AIMING = b.comment("Zoom pausieren, solange mit einer TaCZ-Waffe gezielt wird (Fernrohr pausiert immer).")
                .define("pauseWhenAiming", true);
        STABILIZE_VIEW = b.comment("Lauf-Wackeln und Schadens-Neigung beim Zoomen passend zur Zoom-Stufe abschwaechen.")
                .define("stabilizeView", true);

        b.pop();
        SPEC = b.build();
    }

    private ZoomConfig() {}
}
