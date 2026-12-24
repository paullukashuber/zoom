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
    public static final ForgeConfigSpec.BooleanValue TOGGLE_MODE;
    public static final ForgeConfigSpec.BooleanValue PAUSE_WHEN_AIMING;
    public static final ForgeConfigSpec.DoubleValue SENSITIVITY_STRENGTH;
    public static final ForgeConfigSpec.BooleanValue STABILIZE_VIEW;
    public static final ForgeConfigSpec.BooleanValue SHOW_ZOOM_LEVEL;
    public static final ForgeConfigSpec.BooleanValue HIDE_HAND;
    public static final ForgeConfigSpec.BooleanValue SCROLL_ZOOM;
    public static final ForgeConfigSpec.BooleanValue RANGEFINDER;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("zoom");

        DEFAULT_ZOOM = b.comment("Zoom level when the zoom key is pressed (magnification factor).")
                .defineInRange("defaultZoom", 4.0, 1.0, 100.0);
        MIN_ZOOM = b.comment("Lowest zoom level reachable with the mouse wheel or the zoom in/out keys.")
                .defineInRange("minZoom", 1.5, 1.0, 100.0);
        MAX_ZOOM = b.comment("Highest zoom level reachable with the mouse wheel or the zoom in/out keys.")
                .defineInRange("maxZoom", 50.0, 1.0, 200.0);
        SCROLL_STEP = b.comment("Factor per mouse wheel notch or key press (1.25 = 25% more or less zoom per step).")
                .defineInRange("scrollStep", 1.25, 1.01, 3.0);
        FADE_DURATION = b.comment("Duration of the fade in and out in seconds (0 = instant).")
                .defineInRange("fadeDuration", 0.25, 0.0, 3.0);
        SCROLL_SMOOTHNESS = b.comment("How quickly the zoom follows the mouse wheel or the zoom in/out keys. Lower = softer, higher = more direct.")
                .defineInRange("scrollSmoothness", 12.0, 1.0, 100.0);
        RESET_ON_RELEASE = b.comment("Reset the zoom level to defaultZoom after releasing the key.")
                .define("resetOnRelease", true);
        CINEMATIC_CAMERA = b.comment("Smooth the camera while zoomed (cinematic camera) for steadier aiming.")
                .define("cinematicCamera", false);
        SENSITIVITY_STRENGTH = b.comment("How strongly the mouse slows down while zoomed. 1.0 = proportional to the zoom (1/4 sensitivity at 4x), 0.5 = weaker, 0 = off.")
                .defineInRange("sensitivityStrength", 1.0, 0.0, 2.0);

        TOGGLE_MODE = b.comment("true = press the zoom key once to turn zoom on or off, false = hold the key.")
                .define("toggleMode", false);
        PAUSE_WHEN_AIMING = b.comment("Pause the zoom while aiming a TaCZ gun (the spyglass always pauses it).")
                .define("pauseWhenAiming", true);
        STABILIZE_VIEW = b.comment("Reduce view bobbing and damage tilt to match the zoom level.")
                .define("stabilizeView", true);
        SHOW_ZOOM_LEVEL = b.comment("Show the zoom level above the hotbar when you change it.")
                .define("showZoomLevel", true);
        HIDE_HAND = b.comment("Hide the hand and the held item while zoomed.")
                .define("hideHand", true);
        SCROLL_ZOOM = b.comment("Change the zoom level with the mouse wheel. false = the wheel switches hotbar slots while zoomed.")
                .define("scrollZoom", true);
        RANGEFINDER = b.comment("Show the name and distance of the block or mob under the crosshair while zoomed. Some servers may not allow this.")
                .define("rangefinder", false);

        b.pop();
        SPEC = b.build();
    }

    private ZoomConfig() {}
}
