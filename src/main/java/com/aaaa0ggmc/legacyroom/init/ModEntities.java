package com.aaaa0ggmc.legacyroom.init;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.entity.EntityAnimation;
import com.aaaa0ggmc.legacyroom.entity.EntityBacteria;
import com.aaaa0ggmc.legacyroom.entity.EntityDeathmoth;
import com.aaaa0ggmc.legacyroom.entity.EntityFaceling;
import com.aaaa0ggmc.legacyroom.entity.EntityHound;
import com.aaaa0ggmc.legacyroom.entity.EntityHydroWraith;
import com.aaaa0ggmc.legacyroom.entity.EntityPartygoer;
import com.aaaa0ggmc.legacyroom.entity.EntityPoolSeat;
import com.aaaa0ggmc.legacyroom.entity.EntitySmiler;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public final class ModEntities {

    private ModEntities() {
    }

    public static void registerEntities() {
        registerEntity(EntityBacteria.class, "bacteria", 1, 0xC7B44A, 0x6A1830);
        registerEntity(EntityHound.class, "hound", 2, 0x3A2A22, 0x8A1A12);
        registerEntity(EntitySmiler.class, "smiler", 3, 0x1A1210, 0xF2F2F2);
        registerEntity(EntityHydroWraith.class, "hydro_wraith", 4, 0xD8F4F6, 0x3AA8B4);
        registerEntity(EntityFaceling.class, "faceling", 5, 0x6A7078, 0xC8B48A);
        registerEntity(EntityDeathmoth.class, "deathmoth", 6, 0x4A3018, 0xE0A040);
        registerEntity(EntityAnimation.class, "animation", 7, 0xE8C8A8, 0x6A4038);
        registerEntity(EntityPartygoer.class, "partygoer", 8, 0xF2D020, 0xD02020);
        EntityRegistry.registerModEntity(new ResourceLocation(LegacyRoomMod.MODID, "pool_seat"),
                EntityPoolSeat.class, LegacyRoomMod.MODID + ".pool_seat", 9,
                LegacyRoomMod.instance, 48, 20, false);
    }

    /**
     * Must be called during FMLInitializationEvent (after RegistryEvent.Register<Biome>).
     */
    public static void registerSpawns() {
        int attached = 0;
        attached += addSpawn(EntityBacteria.class, LevelId.LEVEL_0, 8, 1, 2);
        attached += addSpawn(EntityHound.class, LevelId.LEVEL_1, 7, 1, 2);
        attached += addSpawn(EntitySmiler.class, LevelId.LEVEL_2, 6, 1, 2);
        attached += addSpawn(EntityHydroWraith.class, LevelId.LEVEL_37, 5, 1, 2);
        attached += addSpawn(EntityFaceling.class, LevelId.LEVEL_4, 7, 1, 3);
        attached += addSpawn(EntityDeathmoth.class, LevelId.LEVEL_5, 7, 1, 2);
        attached += addSpawn(EntityAnimation.class, LevelId.LEVEL_94, 6, 1, 2);
        attached += addSpawn(EntityPartygoer.class, LevelId.LEVEL_11, 7, 1, 2);
        LegacyRoomMod.LOGGER.info("LegacyRoom registered spawns for {}/8 backrooms biomes.", attached);
    }

    private static void registerEntity(Class<? extends EntityLiving> clazz, String name, int id,
                                       int eggPrimary, int eggSecondary) {
        EntityRegistry.registerModEntity(new ResourceLocation(LegacyRoomMod.MODID, name), clazz,
                LegacyRoomMod.MODID + "." + name, id,
                LegacyRoomMod.instance, 64, 3, true, eggPrimary, eggSecondary);
    }

    private static int addSpawn(Class<? extends EntityLiving> clazz, LevelId level, int weight, int min, int max) {
        Biome biome = ModDimensions.getBiomeFor(level);
        if (biome == null) {
            LegacyRoomMod.LOGGER.warn("Biome not initialized for level {}; skipping spawn registration for {}", level, clazz.getSimpleName());
            return 0;
        }
        EntityRegistry.addSpawn(clazz, weight, min, max, EnumCreatureType.MONSTER, biome);
        return 1;
    }
}
