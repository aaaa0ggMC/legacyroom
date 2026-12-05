package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/**
 * Factory for all LegacyRoom blocks. Populated by WP1 with custom behavior blocks.
 */
public final class LegacyBlockFactory {

    private LegacyBlockFactory() {
    }

    public static void initAll() {
        ModBlocks.YELLOW_WALLPAPER = simple("yellow_wallpaper", Material.WOOD, SoundType.CLOTH, 2.0f, 0.0f);
        ModBlocks.YELLOW_WALLPAPER_BASE = simple("yellow_wallpaper_base", Material.WOOD, SoundType.WOOD, 2.0f, 0.0f);
        ModBlocks.DAMP_CARPET = simple("damp_carpet", Material.CLOTH, SoundType.CLOTH, 1.5f, 0.0f);
        ModBlocks.CEILING_TILE = simple("ceiling_tile", Material.ROCK, SoundType.STONE, 2.0f, 0.0f);
        ModBlocks.FLUORESCENT_LIGHT = simple("fluorescent_light", Material.GLASS, SoundType.GLASS, 1.0f, 1.0f);
        ModBlocks.RED_WALLPAPER = simple("red_wallpaper", Material.WOOD, SoundType.CLOTH, 2.5f, 0.25f);

        ModBlocks.INDUSTRIAL_CONCRETE = simple("industrial_concrete", Material.ROCK, SoundType.STONE, 4.0f, 0.0f);
        ModBlocks.CONCRETE_FLOOR = simple("concrete_floor", Material.ROCK, SoundType.STONE, 3.5f, 0.0f);
        ModBlocks.WET_CONCRETE = simple("wet_concrete", Material.ROCK, SoundType.SLIME, 3.0f, 0.0f);
        ModBlocks.INDUSTRIAL_LAMP = simple("industrial_lamp", Material.IRON, SoundType.GLASS, 2.0f, 0.9f);
        ModBlocks.SUPPLY_CRATE = simple("supply_crate", Material.WOOD, SoundType.WOOD, 1.8f, 0.0f);

        ModBlocks.MAINTENANCE_BRICK = simple("maintenance_brick", Material.ROCK, SoundType.STONE, 4.5f, 0.0f);
        ModBlocks.RUSTED_GRATE = simple("rusted_grate", Material.IRON, SoundType.METAL, 3.5f, 0.0f);
        ModBlocks.STEAM_PIPE = simple("steam_pipe", Material.IRON, SoundType.METAL, 4.0f, 0.15f);

        ModBlocks.POOL_TILE_WHITE = simple("pool_tile_white", Material.ROCK, SoundType.STONE, 2.5f, 0.2f);
        ModBlocks.POOL_TILE_CYAN = simple("pool_tile_cyan", Material.ROCK, SoundType.STONE, 2.5f, 0.25f);
        ModBlocks.POOL_TILE_DEEP = simple("pool_tile_deep", Material.ROCK, SoundType.STONE, 3.0f, 0.0f);
        ModBlocks.SKYLIGHT_GLASS = simple("skylight_glass", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f);

        ModBlocks.OFFICE_WALL = simple("office_wall", Material.ROCK, SoundType.STONE, 2.5f, 0.0f);
        ModBlocks.OFFICE_CARPET = simple("office_carpet", Material.CLOTH, SoundType.CLOTH, 1.5f, 0.0f);
        ModBlocks.RAIN_WINDOW = simple("rain_window", Material.GLASS, SoundType.GLASS, 2.0f, 0.6f);
        ModBlocks.OFFICE_PARTITION = simple("office_partition", Material.WOOD, SoundType.WOOD, 1.8f, 0.0f);
        ModBlocks.WATER_COOLER = simple("water_cooler", Material.IRON, SoundType.METAL, 2.0f, 0.2f);

        ModBlocks.HOTEL_WALLPAPER = simple("hotel_wallpaper", Material.WOOD, SoundType.CLOTH, 2.5f, 0.0f);
        ModBlocks.HOTEL_CARPET = simple("hotel_carpet", Material.CLOTH, SoundType.CLOTH, 1.8f, 0.0f);
        ModBlocks.HOTEL_WOOD = simple("hotel_wood", Material.WOOD, SoundType.WOOD, 3.0f, 0.0f);
        ModBlocks.HOTEL_SCONCE = simple("hotel_sconce", Material.IRON, SoundType.GLASS, 1.5f, 0.85f);

        ModBlocks.PLASTIC_GRASS = simple("plastic_grass", Material.GRASS, SoundType.GROUND, 1.2f, 0.0f);
        ModBlocks.DREAM_PLASTER = simple("dream_plaster", Material.ROCK, SoundType.STONE, 2.0f, 0.0f);
        ModBlocks.PASTEL_ROOF = simple("pastel_roof", Material.WOOD, SoundType.WOOD, 2.0f, 0.0f);
        ModBlocks.DREAM_LAMP = simple("dream_lamp", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f);

        ModBlocks.ASPHALT_ROAD = simple("asphalt_road", Material.ROCK, SoundType.STONE, 4.0f, 0.0f);
        ModBlocks.SIDEWALK_TILE = simple("sidewalk_tile", Material.ROCK, SoundType.STONE, 3.0f, 0.0f);
        ModBlocks.TOWER_GLASS = simple("tower_glass", Material.GLASS, SoundType.GLASS, 2.5f, 0.1f);
        ModBlocks.NEON_PANEL_CYAN = simple("neon_panel_cyan", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f);
        ModBlocks.NEON_PANEL_MAGENTA = simple("neon_panel_magenta", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f);

        ModBlocks.GLITCH_SEAM = simple("glitch_seam", Material.PORTAL, SoundType.GLASS, 50.0f, 0.7f);
        ModBlocks.THRESHOLD_DOOR = simple("threshold_door", Material.IRON, SoundType.METAL, 50.0f, 0.5f);
        ModBlocks.EXIT_SIGN = simple("exit_sign", Material.GLASS, SoundType.GLASS, 2.0f, 0.8f);
    }

    private static Block simple(String name, Material mat, SoundType sound, float hardness, float light) {
        Block b = new Block(mat) {};
        b.setRegistryName(LegacyRoomMod.MODID, name);
        b.setTranslationKey(LegacyRoomMod.MODID + "." + name);
        b.setCreativeTab(LegacyRoomTab.INSTANCE);
        b.setHardness(hardness);
        b.setResistance(hardness * 3.0f);
        b.setLightLevel(light);
        b.setSoundType(sound);
        return ModBlocks.track(b);
    }
}
