package com.aaaa0ggmc.legacyroom.init;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.world.biome.BiomeBackrooms;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel0;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel1;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel11;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel2;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel37;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel4;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel5;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderLevel94;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.EnumMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID)
public final class ModDimensions {

    public static BiomeBackrooms BIOME_LEVEL_0;
    public static BiomeBackrooms BIOME_LEVEL_1;
    public static BiomeBackrooms BIOME_LEVEL_2;
    public static BiomeBackrooms BIOME_LEVEL_37;
    public static BiomeBackrooms BIOME_LEVEL_4;
    public static BiomeBackrooms BIOME_LEVEL_5;
    public static BiomeBackrooms BIOME_LEVEL_94;
    public static BiomeBackrooms BIOME_LEVEL_11;

    private static final Map<LevelId, DimensionType> DIMENSION_TYPES = new EnumMap<LevelId, DimensionType>(LevelId.class);

    private ModDimensions() {
    }

    @SubscribeEvent
    public static void onRegisterBiomes(RegistryEvent.Register<Biome> event) {
        BIOME_LEVEL_0 = register(event, "biome_level_0", 0.7f, 0.0f, 0.1f, 0.0f, 0x6A6840, 0xC7B863, 0xA8A060);
        BIOME_LEVEL_1 = register(event, "biome_level_1", 0.5f, 0.0f, 0.1f, 0.0f, 0x4A5560, 0x6B727A, 0x6E7560);
        BIOME_LEVEL_2 = register(event, "biome_level_2", 1.4f, 0.0f, 0.1f, 0.0f, 0x3A2218, 0x3A1C16, 0x6A4030);
        BIOME_LEVEL_37 = register(event, "biome_level_37", 0.85f, 0.0f, 0.0f, 0.0f, 0x3EC8D4, 0xA6DEE2, 0xC8E8EA);
        BIOME_LEVEL_4 = register(event, "biome_level_4", 0.55f, 0.0f, 0.1f, 0.0f, 0x5A6870, 0x99A3AA, 0x6A7860);
        BIOME_LEVEL_5 = register(event, "biome_level_5", 0.65f, 0.0f, 0.1f, 0.0f, 0x3A241C, 0x4A261C, 0x6A4030);
        BIOME_LEVEL_94 = register(event, "biome_level_94", 0.9f, 0.0f, 0.35f, 0.15f, 0x7EC8FF, 0x9ED8FF, 0x7DFF9A);
        BIOME_LEVEL_11 = register(event, "biome_level_11", 0.4f, 0.0f, 0.2f, 0.05f, 0x1A1030, 0x140C28, 0x2A2040);
    }

    public static Biome getBiomeFor(LevelId level) {
        if (level == null) {
            return BIOME_LEVEL_0;
        }
        switch (level) {
            case LEVEL_0: return BIOME_LEVEL_0;
            case LEVEL_1: return BIOME_LEVEL_1;
            case LEVEL_2: return BIOME_LEVEL_2;
            case LEVEL_37: return BIOME_LEVEL_37;
            case LEVEL_4: return BIOME_LEVEL_4;
            case LEVEL_5: return BIOME_LEVEL_5;
            case LEVEL_94: return BIOME_LEVEL_94;
            case LEVEL_11: return BIOME_LEVEL_11;
            default: return BIOME_LEVEL_0;
        }
    }

    public static void registerDimensions() {
        registerOne(LevelId.LEVEL_0, WorldProviderLevel0.class);
        registerOne(LevelId.LEVEL_1, WorldProviderLevel1.class);
        registerOne(LevelId.LEVEL_2, WorldProviderLevel2.class);
        registerOne(LevelId.LEVEL_37, WorldProviderLevel37.class);
        registerOne(LevelId.LEVEL_4, WorldProviderLevel4.class);
        registerOne(LevelId.LEVEL_5, WorldProviderLevel5.class);
        registerOne(LevelId.LEVEL_94, WorldProviderLevel94.class);
        registerOne(LevelId.LEVEL_11, WorldProviderLevel11.class);
    }

    public static DimensionType getDimensionType(LevelId level) {
        return level == null ? null : DIMENSION_TYPES.get(level);
    }

    private static BiomeBackrooms register(RegistryEvent.Register<Biome> event, String name,
                                           float temperature, float rainfall,
                                           float baseHeight, float heightVariation,
                                           int waterColor, int skyColor, int grassColor) {
        BiomeBackrooms biome = new BiomeBackrooms(name, temperature, rainfall, baseHeight, heightVariation,
                waterColor, skyColor, grassColor);
        event.getRegistry().register(biome);
        return biome;
    }

    private static void registerOne(LevelId lvl, Class<? extends WorldProvider> providerClass) {
        int id = lvl.getDimensionId();
        DimensionType type = DimensionType.register(lvl.getDimName(), "_" + lvl.getKey(), id, providerClass, false);
        DIMENSION_TYPES.put(lvl, type);
        if (!DimensionManager.isDimensionRegistered(id)) {
            DimensionManager.registerDimension(id, type);
        }
    }
}
