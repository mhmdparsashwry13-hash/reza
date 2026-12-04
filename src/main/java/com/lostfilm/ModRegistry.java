package com.lostfilm;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, LostFilm.MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, LostFilm.MODID);

    public static final RegistryObject<EntityType<ActorEntity>> ACTOR = ENTITIES.register("actor",
            () -> EntityType.Builder.of(ActorEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).clientTrackingRange(10).build("actor"));

    public static final Map<String, RegistryObject<SoundEvent>> VOICE = new LinkedHashMap<>();

    static {
        for (String n : new String[]{"ali_1", "mamad_1", "mamad_2", "ali_2", "mamad_3", "ali_3", "music_bg"}) {
            VOICE.put(n, SOUNDS.register(n, () -> new SoundEvent(new ResourceLocation(LostFilm.MODID, n))));
        }
    }

    private ModRegistry() {}
}
