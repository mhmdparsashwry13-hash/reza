package com.lostfilm;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(LostFilm.MODID)
public class LostFilm {
    public static final String MODID = "lostfilm";

    public LostFilm() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.ENTITIES.register(bus);
        ModRegistry.SOUNDS.register(bus);
        bus.addListener(this::attributes);
        MinecraftForge.EVENT_BUS.register(new Director());
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(ModRegistry.ACTOR.get(),
                Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).build());
    }
}
