package com.yflackk.ghoulmod;

import com.yflackk.ghoulmod.config.GhoulConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(GhoulMod.MOD_ID)
public class GhoulMod {
    public static final String MOD_ID = "ghoulmod";
    public static final Logger LOGGER = LogManager.getLogger();
    public GhoulMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GhoulConfig.SPEC, "ghoulmod-common.toml");
        LOGGER.info("Ghoul Mod for Minecraft 1.16.5 loaded.");
    }
}
