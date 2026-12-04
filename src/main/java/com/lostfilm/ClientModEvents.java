package com.lostfilm;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = LostFilm.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    public static final KeyMapping MENU_KEY = new KeyMapping("key.lostfilm.menu",
            InputConstants.KEY_K, "key.categories.lostfilm");

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        ClientRegistry.registerKeyBinding(MENU_KEY);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModRegistry.ACTOR.get(), ActorRenderer::new);
    }

    private ClientModEvents() {}
}
