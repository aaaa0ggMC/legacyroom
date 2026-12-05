package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/**
 * Factory for all LegacyRoom blocks. Populated by WP1 with custom behavior blocks.
 */
public final class LegacyBlockFactory {

    private LegacyBlockFactory() {
    }

    public static void initAll() {
        ModBlocks.YELLOW_WALLPAPER = track(base("yellow_wallpaper", Material.WOOD, SoundType.CLOTH, 2.0f, 0.0f));
        ModBlocks.YELLOW_WALLPAPER_BASE = track(base("yellow_wallpaper_base", Material.WOOD, SoundType.WOOD, 2.0f, 0.0f));
        ModBlocks.DAMP_CARPET = track(base("damp_carpet", Material.CLOTH, SoundType.CLOTH, 1.5f, 0.0f));
        ModBlocks.CEILING_TILE = track(base("ceiling_tile", Material.ROCK, SoundType.STONE, 2.0f, 0.0f));
        ModBlocks.FLUORESCENT_LIGHT = track(new BlockFluorescentLight("fluorescent_light"));
        ModBlocks.RED_WALLPAPER = track(base("red_wallpaper", Material.WOOD, SoundType.CLOTH, 2.5f, 0.25f));

        ModBlocks.INDUSTRIAL_CONCRETE = track(base("industrial_concrete", Material.ROCK, SoundType.STONE, 4.0f, 0.0f));
        ModBlocks.CONCRETE_FLOOR = track(base("concrete_floor", Material.ROCK, SoundType.STONE, 3.5f, 0.0f));
        ModBlocks.WET_CONCRETE = track(base("wet_concrete", Material.ROCK, SoundType.SLIME, 3.0f, 0.0f));
        ModBlocks.INDUSTRIAL_LAMP = track(base("industrial_lamp", Material.IRON, SoundType.GLASS, 2.0f, 0.9f));
        ModBlocks.SUPPLY_CRATE = track(new BlockSupplyCrate("supply_crate"));

        ModBlocks.MAINTENANCE_BRICK = track(base("maintenance_brick", Material.ROCK, SoundType.STONE, 4.5f, 0.0f));
        ModBlocks.RUSTED_GRATE = track(base("rusted_grate", Material.IRON, SoundType.METAL, 3.5f, 0.0f));
        ModBlocks.STEAM_PIPE = track(new BlockSteamPipe("steam_pipe"));

        ModBlocks.POOL_TILE_WHITE = track(new BlockBase("pool_tile_white", Material.ROCK, SoundType.STONE, 2.5f, 0.2f, ModItems.POOL_SHARD, 0.08f));
        ModBlocks.POOL_TILE_CYAN = track(new BlockBase("pool_tile_cyan", Material.ROCK, SoundType.STONE, 2.5f, 0.25f, ModItems.POOL_SHARD, 0.08f));
        ModBlocks.POOL_TILE_DEEP = track(new BlockBase("pool_tile_deep", Material.ROCK, SoundType.STONE, 3.0f, 0.0f, ModItems.POOL_SHARD, 0.06f));
        ModBlocks.SKYLIGHT_GLASS = track(base("skylight_glass", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f));

        ModBlocks.OFFICE_WALL = track(base("office_wall", Material.ROCK, SoundType.STONE, 2.5f, 0.0f));
        ModBlocks.OFFICE_CARPET = track(base("office_carpet", Material.CLOTH, SoundType.CLOTH, 1.5f, 0.0f));
        ModBlocks.RAIN_WINDOW = track(base("rain_window", Material.GLASS, SoundType.GLASS, 2.0f, 0.6f));
        ModBlocks.OFFICE_PARTITION = track(base("office_partition", Material.WOOD, SoundType.WOOD, 1.8f, 0.0f));
        ModBlocks.WATER_COOLER = track(new BlockWaterCooler("water_cooler"));

        ModBlocks.HOTEL_WALLPAPER = track(base("hotel_wallpaper", Material.WOOD, SoundType.CLOTH, 2.5f, 0.0f));
        ModBlocks.HOTEL_CARPET = track(base("hotel_carpet", Material.CLOTH, SoundType.CLOTH, 1.8f, 0.0f));
        ModBlocks.HOTEL_WOOD = track(base("hotel_wood", Material.WOOD, SoundType.WOOD, 3.0f, 0.0f));
        ModBlocks.HOTEL_SCONCE = track(base("hotel_sconce", Material.IRON, SoundType.GLASS, 1.5f, 0.85f));

        ModBlocks.PLASTIC_GRASS = track(base("plastic_grass", Material.GRASS, SoundType.GROUND, 1.2f, 0.0f));
        ModBlocks.DREAM_PLASTER = track(base("dream_plaster", Material.ROCK, SoundType.STONE, 2.0f, 0.0f));
        ModBlocks.PASTEL_ROOF = track(base("pastel_roof", Material.WOOD, SoundType.WOOD, 2.0f, 0.0f));
        ModBlocks.DREAM_LAMP = track(base("dream_lamp", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f));

        ModBlocks.ASPHALT_ROAD = track(base("asphalt_road", Material.ROCK, SoundType.STONE, 4.0f, 0.0f));
        ModBlocks.SIDEWALK_TILE = track(base("sidewalk_tile", Material.ROCK, SoundType.STONE, 3.0f, 0.0f));
        ModBlocks.TOWER_GLASS = track(base("tower_glass", Material.GLASS, SoundType.GLASS, 2.5f, 0.1f));
        ModBlocks.NEON_PANEL_CYAN = track(new BlockBase("neon_panel_cyan", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f, ModItems.NEON_CORE, 0.07f));
        ModBlocks.NEON_PANEL_MAGENTA = track(new BlockBase("neon_panel_magenta", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f, ModItems.NEON_CORE, 0.07f));

        ModBlocks.GLITCH_SEAM = track(new BlockGlitchSeam("glitch_seam"));
        ModBlocks.THRESHOLD_DOOR = track(new BlockThresholdDoor("threshold_door"));
        ModBlocks.EXIT_SIGN = track(new BlockExitSign("exit_sign"));
    }

    private static BlockBase base(String name, Material mat, SoundType sound, float hardness, float light) {
        return new BlockBase(name, mat, sound, hardness, light);
    }

    private static <T extends net.minecraft.block.Block> T track(T block) {
        return ModBlocks.track(block);
    }
}
