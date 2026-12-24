package de.paulh.zoommod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ZoomMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ZoomKeys {
    /** Default: G (unused in TerraFirmaGreg). Can be changed in Options -> Controls -> Key Binds -> "Zoomed". */
    public static final KeyMapping ZOOM = new KeyMapping(
            "key.zoommod.zoom",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.zoommod");
    public static final KeyMapping ZOOM_IN = unbound("key.zoommod.zoomIn");
    public static final KeyMapping ZOOM_OUT = unbound("key.zoommod.zoomOut");

    private static KeyMapping unbound(String name) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, InputConstants.UNKNOWN, "key.categories.zoommod");
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(ZOOM);
        event.register(ZOOM_IN);
        event.register(ZOOM_OUT);
    }

    private ZoomKeys() {}
}
