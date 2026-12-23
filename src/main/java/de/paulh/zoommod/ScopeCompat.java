package de.paulh.zoommod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * Erkennt, ob der Spieler gerade durch ein anderes Zoom-Werkzeug schaut
 * (Vanilla-Fernrohr oder Zielen mit einer TaCZ-Waffe). TaCZ wird nur per Reflection
 * angesprochen, damit die Mod auch ohne TaCZ laeuft.
 */
public final class ScopeCompat {
    private static boolean taczChecked = false;
    private static Class<?> taczOperator;
    private static Method taczIsAim;
    private static Method taczAimingProgress;

    private ScopeCompat() {}

    public static boolean isUsingOtherScope() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return false;
        if (player.isScoping()) return true; // Vanilla-Fernrohr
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
                    taczOperator = null;
                }
            }
        }
        if (taczOperator == null || !taczOperator.isInstance(player)) return false;
        try {
            if ((Boolean) taczIsAim.invoke(player)) return true;
            // Auch waehrend die Waffe noch in den Anschlag geht bzw. zurueckgenommen wird.
            return (Float) taczAimingProgress.invoke(player, 1.0f) > 0.01f;
        } catch (ReflectiveOperationException | RuntimeException e) {
            taczOperator = null; // API hat sich geaendert: Kompatibilitaet abschalten statt abzustuerzen
            return false;
        }
    }
}
