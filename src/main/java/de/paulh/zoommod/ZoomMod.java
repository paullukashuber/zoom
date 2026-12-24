package de.paulh.zoommod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(ZoomMod.MOD_ID)
public class ZoomMod {
    public static final String MOD_ID = "zoommod";

    public ZoomMod() {
        // Client config: config/zoommod-client.toml
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ZoomConfig.SPEC);
        // Kept in its own class, so a server never loads client classes.
        if (FMLEnvironment.dist == Dist.CLIENT) ZoomConfigScreen.register();
    }
}
