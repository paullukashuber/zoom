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
        // Client-Config: config/zoommod-client.toml
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ZoomConfig.SPEC);
        // Eigene Klasse, damit ein Server nie Client-Klassen laedt.
        if (FMLEnvironment.dist == Dist.CLIENT) ZoomConfigScreen.register();
    }
}
