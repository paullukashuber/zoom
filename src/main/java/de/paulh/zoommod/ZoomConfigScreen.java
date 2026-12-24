package de.paulh.zoommod;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;

/** Settings screen (Mods -> Zoomed -> Config). Changes are only saved when it closes. */
public final class ZoomConfigScreen extends Screen {
    private final Screen parent;
    private final List<Entry<?>> entries = new ArrayList<>();
    private OptionsList list;

    /** Links a config value to its unsaved value on the screen. */
    private record Entry<T>(ForgeConfigSpec.ConfigValue<T> config, OptionInstance<T> option, T initial) {
        boolean save() {
            // Leave unchanged values alone, so in-between values entered by hand are kept.
            if (option.get().equals(initial)) return false;
            config.set(option.get());
            return true;
        }

        void reset() {
            option.set(config.getDefault());
        }
    }

    static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ZoomConfigScreen(parent)));
    }

    private ZoomConfigScreen(Screen parent) {
        super(Component.translatable("zoommod.config.title"));
        this.parent = parent;

        DoubleFunction<Component> times = v -> Component.literal(number(v) + "x");
        DoubleFunction<Component> percent = v -> Component.literal(Math.round(v * 100.0) + "%");
        slider(ZoomConfig.DEFAULT_ZOOM, true, 0.0, times);
        slider(ZoomConfig.MIN_ZOOM, true, 0.0, times);
        slider(ZoomConfig.MAX_ZOOM, true, 0.0, times);
        slider(ZoomConfig.SCROLL_STEP, false, 0.01, v -> Component.literal("+" + Math.round((v - 1.0) * 100.0) + "%"));
        slider(ZoomConfig.FADE_DURATION, false, 0.05,
                v -> Component.translatable("zoommod.config.seconds", String.format(Locale.ROOT, "%.2f", v)));
        slider(ZoomConfig.SCROLL_SMOOTHNESS, true, 1.0, v -> Component.literal(number(v)));
        slider(ZoomConfig.SENSITIVITY_STRENGTH, false, 0.05, percent);
        toggle(ZoomConfig.STABILIZE_VIEW);
        toggle(ZoomConfig.SHOW_ZOOM_LEVEL);
        toggle(ZoomConfig.HIDE_HAND);
        toggle(ZoomConfig.CINEMATIC_CAMERA);
        toggle(ZoomConfig.TOGGLE_MODE);
        toggle(ZoomConfig.RESET_ON_RELEASE);
        toggle(ZoomConfig.PAUSE_WHEN_AIMING);
        toggle(ZoomConfig.SCROLL_ZOOM);
        toggle(ZoomConfig.RANGEFINDER);
    }

    private static String number(double v) {
        return v == Math.rint(v) ? Long.toString((long) v) : String.format(Locale.ROOT, "%.1f", v);
    }

    private static String key(ForgeConfigSpec.ConfigValue<?> config) {
        List<String> path = config.getPath();
        return "zoommod.config." + path.get(path.size() - 1);
    }

    private void toggle(ForgeConfigSpec.BooleanValue config) {
        boolean initial = config.get();
        String key = key(config);
        entries.add(new Entry<>(config, OptionInstance.createBoolean(key,
                OptionInstance.cachedConstantTooltip(Component.translatable(key + ".tooltip")), initial), initial));
    }

    /** @param step rounding of the values; 0 = steps of 0.1 below 10, whole numbers from there on. */
    private void slider(ForgeConfigSpec.DoubleValue config, boolean logarithmic, double step, DoubleFunction<Component> format) {
        ForgeConfigSpec.ValueSpec spec = ZoomConfig.SPEC.getSpec().get(config.getPath());
        ForgeConfigSpec.Range<Double> range = spec.getRange();
        double min = range.getMin();
        double max = range.getMax();
        double initial = config.get();
        String key = key(config);
        OptionInstance<Double> option = new OptionInstance<>(key,
                OptionInstance.cachedConstantTooltip(Component.translatable(key + ".tooltip")),
                (caption, v) -> Component.translatable("options.generic_value", caption, format.apply(v)),
                OptionInstance.UnitDouble.INSTANCE.xmap(
                        pos -> {
                            double raw = logarithmic ? min * Math.pow(max / min, pos) : min + (max - min) * pos;
                            double s = step > 0.0 ? step : raw < 10.0 ? 0.1 : 1.0;
                            // Divide by the reciprocal, so the file contains 0.3 instead of 0.30000000000000004.
                            double perUnit = Math.rint(1.0 / s);
                            return Mth.clamp(Math.rint(raw * perUnit) / perUnit, min, max);
                        },
                        v -> Mth.clamp(logarithmic ? Math.log(v / min) / Math.log(max / min) : (v - min) / (max - min), 0.0, 1.0)),
                initial, v -> {});
        entries.add(new Entry<>(config, option, initial));
    }

    @Override
    protected void init() {
        list = new OptionsList(minecraft, width, height, 32, height - 32, 25);
        list.addSmall(entries.stream().map(Entry::option).toArray(OptionInstance[]::new));
        addWidget(list);
        addRenderableWidget(Button.builder(Component.translatable("zoommod.config.reset"), b -> {
            entries.forEach(Entry::reset);
            rebuildWidgets();
        }).bounds(width / 2 - 155, height - 27, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 + 5, height - 27, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        list.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        boolean changed = false;
        for (Entry<?> entry : entries) changed |= entry.save();
        if (changed) {
            ZoomConfig.SPEC.save();
            ZoomHandler.resetZoomLevel();
        }
        minecraft.setScreen(parent);
    }
}
