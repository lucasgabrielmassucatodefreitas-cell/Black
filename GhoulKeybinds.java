package com.yflackk.ghoulmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "ghoulmod", value = Dist.CLIENT)
public final class GhoulKeybinds {
    public static final KeyBinding OPEN_CLASS = new KeyBinding("key.ghoulmod.class", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.ghoulmod");
    public static final KeyBinding KAGUNE = new KeyBinding("key.ghoulmod.kagune", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.ghoulmod");
    public static final KeyBinding KAKUGAN = new KeyBinding("key.ghoulmod.kakugan", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.ghoulmod");
    public static final KeyBinding STATUS = new KeyBinding("key.ghoulmod.status", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.ghoulmod");
    private static boolean shown = false;
    private GhoulKeybinds() {}

    @SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) { shown = false; return; }
        if (!shown && mc.screen == null) { shown = true; mc.setScreen(new GhoulCharacterScreen()); }
        while (OPEN_CLASS.consumeClick()) mc.setScreen(new GhoulCharacterScreen());
        while (KAGUNE.consumeClick()) mc.player.chat("/ghoul kagune");
        while (KAKUGAN.consumeClick()) mc.player.chat("/ghoul kakugan");
        while (STATUS.consumeClick()) mc.player.chat("/ghoul status");
    }

}
