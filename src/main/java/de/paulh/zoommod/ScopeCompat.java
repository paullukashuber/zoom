package de.paulh.zoommod;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import java.lang.reflect.Method;

/**
 * Detects whether the player is currently looking through another zoom tool
 * (the vanilla spyglass or aiming a TaCZ gun). TaCZ is only accessed through reflection,
 * so the mod also runs without it.
 */
public final class ScopeCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean taczChecked = false;
    private static Class<?> taczOperator;
    private static Method taczIsAim;
    private static Method taczAimingProgress;

    private ScopeCompat() {}

    public static boolean isUsingOtherScope() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return false;
        if (player.isScoping()) return true; // Vanilla spyglass
        return ZoomConfig.PAUSE_WHEN_AIMING.get() && isTaczAiming(player);
    }

    private static boolean isTaczAiming(LocalPlayer player) {
        if (!taczChecked) {
            taczChecked = true;
            if (ModList.get().isLoaded("tacz")) {
                try {
                    taczOperator = Class.forName("com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator");
                    taczIsAim = taczOperator.getMethod("isAim");
                    taczAimingProgress = taczOperator.getMethod("getClientAimingProgress", float.class);
                } catch (ReflectiveOperationException | LinkageError e) {
                    LOGGER.warn("TaCZ API not found, zoom will not pause while aiming", e);
                    taczOperator = null;
                }
            }
        }
        if (taczOperator == null || !taczOperator.isInstance(player)) return false;
        try {
            if ((Boolean) taczIsAim.invoke(player)) return true;
            // Also while the gun is still being raised or lowered.
            return (Float) taczAimingProgress.invoke(player, 1.0f) > 0.01f;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("TaCZ API call failed, zoom will not pause while aiming", e);
            taczOperator = null; // The API has changed: turn compatibility off instead of crashing
            return false;
        }
    }
}
