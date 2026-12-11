package com.yflackk.ghoulmod.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;

@Mod.EventBusSubscriber(modid = "ghoulmod", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GhoulClientSetup {
    private GhoulClientSetup() {}
    @SubscribeEvent public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(GhoulKeybinds.OPEN_CLASS);
            ClientRegistry.registerKeyBinding(GhoulKeybinds.KAGUNE);
            ClientRegistry.registerKeyBinding(GhoulKeybinds.KAKUGAN);
            ClientRegistry.registerKeyBinding(GhoulKeybinds.STATUS);
        });
    }
}
