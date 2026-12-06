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
        ModBlocks.YELLOW_WALLPAPER = track(new BlockMarchingSurface("yellow_wallpaper", Material.WOOD, SoundType.CLOTH, 2.0f, 0.0f,
                0x70A0L, 0.620, 0.042, 0.19, 0.23, BlockMarchingSurface.FaceMode.ALL_6));
        // Shares exact 3D field salt & threshold with YELLOW_WALLPAPER so vertical tears flow seamlessly into baseboard!
        ModBlocks.YELLOW_WALLPAPER_BASE = track(new BlockMarchingSurface("yellow_wallpaper_base", Material.WOOD, SoundType.WOOD, 2.0f, 0.0f,
                0x70A0L, 0.620, 0.042, 0.19, 0.23, BlockMarchingSurface.FaceMode.WALL_4));
        ModBlocks.DAMP_CARPET = track(new BlockMarchingSurface("damp_carpet", Material.CLOTH, SoundType.CLOTH, 1.5f, 0.0f,
                0x57A1L, 0.590, 0.036, 0.16, 0.20, BlockMarchingSurface.FaceMode.FLOOR_AND_SIDES));
        ModBlocks.CEILING_TILE = track(new BlockMarchingSurface("ceiling_tile", Material.ROCK, SoundType.STONE, 2.0f, 0.0f,
                0xCE17L, 0.605, 0.034, 0.17, 0.20, BlockMarchingSurface.FaceMode.CEILING_ONLY));
        ModBlocks.FLUORESCENT_LIGHT = track(new BlockFluorescentLight("fluorescent_light"));
        ModBlocks.RED_WALLPAPER = track(new BlockMarchingSurface("red_wallpaper", Material.WOOD, SoundType.CLOTH, 2.5f, 0.25f,
                0x8ED0L, 0.620, 0.042, 0.19, 0.23, BlockMarchingSurface.FaceMode.ALL_6));
        ModBlocks.BLACK_PILLAR = track(base("black_pillar", Material.ROCK, SoundType.STONE, 3.5f, 0.0f));
        ModBlocks.VENT_GRATE = track(base("vent_grate", Material.IRON, SoundType.METAL, 2.5f, 0.0f));

        ModBlocks.INDUSTRIAL_CONCRETE = track(new BlockMarchingSurface("industrial_concrete", Material.ROCK, SoundType.STONE, 4.0f, 0.0f,
                0x1C0AL, 0.615, 0.040, 0.18, 0.22, BlockMarchingSurface.FaceMode.ALL_6));
        ModBlocks.CONCRETE_FLOOR = track(new BlockMarchingSurface("concrete_floor", Material.ROCK, SoundType.STONE, 3.5f, 0.0f,
                0x1A77L, 0.585, 0.038, 0.16, 0.20, BlockMarchingSurface.FaceMode.FLOOR_AND_SIDES));
        ModBlocks.INDUSTRIAL_LAMP = track(new BlockShapedDeco("industrial_lamp", Material.IRON, SoundType.GLASS, 2.0f, 0.95f,
                new net.minecraft.util.math.AxisAlignedBB(0.125D, 0.5625D, 0.125D, 0.875D, 1.0D, 0.875D)));
        ModBlocks.SUPPLY_CRATE = track(new BlockSupplyCrate("supply_crate"));
        ModBlocks.CAUTION_STRIPE = track(base("caution_stripe", Material.ROCK, SoundType.STONE, 3.0f, 0.05f));
        ModBlocks.METAL_SHELVING = track(new BlockShapedDeco("metal_shelving", Material.IRON, SoundType.METAL, 2.5f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.0625D, 0.0D, 0.0625D, 0.9375D, 1.0D, 0.9375D)));
        ModBlocks.HANGING_CABLE = track(new BlockCrossDeco("hanging_cable", Material.CLOTH, SoundType.CLOTH, 0.4f, 0.0f, true));
        ModBlocks.SHIPPING_PALLET = track(new BlockShapedDeco("shipping_pallet", Material.WOOD, SoundType.WOOD, 1.5f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.25D, 1.0D)));

        ModBlocks.MAINTENANCE_BRICK = track(base("maintenance_brick", Material.ROCK, SoundType.STONE, 4.5f, 0.0f));
        ModBlocks.RUSTED_GRATE = track(base("rusted_grate", Material.IRON, SoundType.METAL, 3.5f, 0.0f));
        ModBlocks.STEAM_PIPE = track(new BlockSteamPipe("steam_pipe"));
        ModBlocks.VALVE_PIPE = track(new BlockSteamPipe("valve_pipe"));
        ModBlocks.HOT_GRATE = track(new BlockHotGrate("hot_grate"));
        ModBlocks.HAZARD_DOOR = track(base("hazard_door", Material.IRON, SoundType.METAL, 5.0f, 0.1f));

        ModBlocks.POOL_TILE_WHITE = track(new BlockBase("pool_tile_white", Material.ROCK, SoundType.STONE, 2.5f, 0.0f, ModItems.POOL_SHARD, 0.08f));
        ModBlocks.POOL_TILE_CYAN = track(new BlockBase("pool_tile_cyan", Material.ROCK, SoundType.STONE, 2.5f, 0.87f, ModItems.POOL_SHARD, 0.08f));
        ModBlocks.POOL_TILE_DEEP = track(new BlockBase("pool_tile_deep", Material.ROCK, SoundType.STONE, 3.0f, 0.60f, ModItems.POOL_SHARD, 0.06f));
        ModBlocks.SKYLIGHT_GLASS = track(new BlockBackroomsGlass("skylight_glass", 1.5f, 1.0f));
        ModBlocks.POOL_TILE_MOSAIC = track(new BlockBase("pool_tile_mosaic", Material.ROCK, SoundType.STONE, 2.5f, 0.80f, ModItems.POOL_SHARD, 0.06f));
        ModBlocks.POOL_DRAIN = track(new BlockPoolDrain("pool_drain"));
        ModBlocks.POOL_LADDER = track(new BlockPoolLadder("pool_ladder"));
        ModBlocks.TILE_PILLAR = track(base("tile_pillar", Material.ROCK, SoundType.STONE, 3.0f, 0.0f));
        ModBlocks.DARK_POOL_TILE = track(new BlockBase("dark_pool_tile", Material.ROCK, SoundType.STONE, 3.0f, 0.0f, ModItems.POOL_SHARD, 0.04f));
        ModBlocks.POOL_LOUNGER = track(new BlockDirectionalShaped("pool_lounger", Material.WOOD, SoundType.WOOD, 1.5f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.125D, 0.0D, 0.0D, 0.875D, 0.625D, 1.0D)));
        ModBlocks.DIVING_BOARD = track(new BlockDirectionalShaped("diving_board", Material.IRON, SoundType.METAL, 2.5f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.1875D, 0.0D, 0.0D, 0.8125D, 0.5D, 1.0D)));
        ModBlocks.POOL_BUOY_RING = track(new BlockShapedDeco("pool_buoy_ring", Material.CLOTH, SoundType.CLOTH, 0.8f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.125D, 0.0D, 0.125D, 0.875D, 0.25D, 0.875D)));
        ModBlocks.POOL_LANE_ROPE = track(new BlockDirectionalShaped("pool_lane_rope", Material.CLOTH, SoundType.CLOTH, 0.6f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.375D, 0.0D, 0.0D, 0.625D, 0.25D, 1.0D),
                net.minecraft.util.BlockRenderLayer.CUTOUT, true));
        ModBlocks.POOL_SHOWER = track(new BlockDirectionalShaped("pool_shower", Material.IRON, SoundType.METAL, 2.5f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 0.875D)));
        ModBlocks.POOL_HANDRAIL = track(new BlockDirectionalShaped("pool_handrail", Material.IRON, SoundType.METAL, 2.5f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.375D, 0.0D, 0.0625D, 0.625D, 0.9375D, 0.9375D)));
        ModBlocks.POOL_STEP_BENCH = track(new BlockDirectionalShaped("pool_step_bench", Material.ROCK, SoundType.STONE, 2.5f, 0.1f,
                new net.minecraft.util.math.AxisAlignedBB(0.0D, 0.0D, 0.1875D, 1.0D, 0.5D, 0.8125D)));
        ModBlocks.POOL_UMBRELLA = track(new BlockShapedDeco("pool_umbrella", Material.CLOTH, SoundType.WOOD, 1.2f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D)));

        ModBlocks.OFFICE_WALL = track(new BlockMarchingSurface("office_wall", Material.ROCK, SoundType.STONE, 2.5f, 0.0f,
                0x0FF1L, 0.610, 0.042, 0.19, 0.23, BlockMarchingSurface.FaceMode.ALL_6));
        ModBlocks.OFFICE_CARPET = track(base("office_carpet", Material.CLOTH, SoundType.CLOTH, 1.5f, 0.0f));
        ModBlocks.RAIN_WINDOW = track(new BlockBackroomsGlass("rain_window", 2.0f, 0.55f));
        ModBlocks.OFFICE_PARTITION = track(new BlockOfficePartition("office_partition"));
        ModBlocks.WATER_COOLER = track(new BlockWaterCooler("water_cooler"));
        ModBlocks.FILING_CABINET = track(new BlockFilingCabinet("filing_cabinet"));
        ModBlocks.OFFICE_DESK = track(new BlockDirectionalShaped("office_desk", Material.WOOD, SoundType.WOOD, 2.0f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.0D, 0.0D, 0.0625D, 1.0D, 0.9375D, 0.9375D)));
        ModBlocks.CRT_MONITOR = track(new BlockDirectionalShaped("crt_monitor", Material.IRON, SoundType.GLASS, 1.8f, 0.55f,
                new net.minecraft.util.math.AxisAlignedBB(0.0625D, 0.0D, 0.0625D, 0.9375D, 0.875D, 0.9375D)));
        ModBlocks.OFFICE_CHAIR = track(new BlockDirectionalShaped("office_chair", Material.WOOD, SoundType.CLOTH, 1.5f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.1875D, 0.0D, 0.1875D, 0.8125D, 0.9375D, 0.8125D)));
        ModBlocks.COPY_MACHINE = track(new BlockDirectionalShaped("copy_machine", Material.IRON, SoundType.METAL, 2.5f, 0.2f,
                new net.minecraft.util.math.AxisAlignedBB(0.0625D, 0.0D, 0.0625D, 0.9375D, 1.0D, 0.9375D)));
        ModBlocks.OFFICE_PLANT = track(new BlockShapedDeco("office_plant", Material.WOOD, SoundType.PLANT, 1.0f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.1875D, 0.0D, 0.1875D, 0.8125D, 1.0D, 0.8125D)));
        ModBlocks.WALL_CLOCK = track(new BlockDirectionalShaped("wall_clock", Material.IRON, SoundType.GLASS, 1.2f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.1875D, 0.1875D, 0.75D, 0.8125D, 0.8125D, 1.0D)));

        ModBlocks.HOTEL_WALLPAPER = track(new BlockMarchingSurface("hotel_wallpaper", Material.WOOD, SoundType.CLOTH, 2.5f, 0.0f,
                0x0505L, 0.610, 0.042, 0.19, 0.23, BlockMarchingSurface.FaceMode.ALL_6));
        ModBlocks.HOTEL_CARPET = track(base("hotel_carpet", Material.CLOTH, SoundType.CLOTH, 1.8f, 0.0f));
        ModBlocks.HOTEL_WOOD = track(base("hotel_wood", Material.WOOD, SoundType.WOOD, 3.0f, 0.0f));
        ModBlocks.HOTEL_SCONCE = track(new BlockDirectionalShaped("hotel_sconce", Material.IRON, SoundType.GLASS, 1.5f, 0.85f,
                new net.minecraft.util.math.AxisAlignedBB(0.25D, 0.1875D, 0.5D, 0.75D, 0.875D, 1.0D)));
        ModBlocks.VELVET_CURTAIN = track(base("velvet_curtain", Material.CLOTH, SoundType.CLOTH, 1.2f, 0.0f));
        ModBlocks.BRASS_RAILING = track(new BlockDirectionalShaped("brass_railing", Material.IRON, SoundType.METAL, 2.0f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.0625D, 0.0D, 0.375D, 0.9375D, 0.875D, 0.625D)));
        ModBlocks.GRAMOPHONE = track(new BlockGramophone("gramophone"));

        ModBlocks.PLASTIC_GRASS = track(base("plastic_grass", Material.GRASS, SoundType.GROUND, 1.2f, 0.0f));
        ModBlocks.DREAM_PLASTER = track(base("dream_plaster", Material.ROCK, SoundType.STONE, 2.0f, 0.0f));
        ModBlocks.PASTEL_ROOF = track(base("pastel_roof", Material.WOOD, SoundType.WOOD, 2.0f, 0.0f));
        ModBlocks.DREAM_LAMP = track(new BlockShapedDeco("dream_lamp", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D)));
        ModBlocks.PASTEL_WALL_BLUE = track(base("pastel_wall_blue", Material.ROCK, SoundType.STONE, 2.0f, 0.15f));
        ModBlocks.PASTEL_WALL_YELLOW = track(base("pastel_wall_yellow", Material.ROCK, SoundType.STONE, 2.0f, 0.15f));
        ModBlocks.TOY_FENCE = track(new BlockShapedDeco("toy_fence", Material.WOOD, SoundType.WOOD, 1.0f, 0.0f,
                new net.minecraft.util.math.AxisAlignedBB(0.0625D, 0.0D, 0.375D, 0.9375D, 0.875D, 0.625D)));
        ModBlocks.CASTLE_STONE = track(base("castle_stone", Material.ROCK, SoundType.STONE, 4.0f, 0.0f));

        ModBlocks.ASPHALT_ROAD = track(base("asphalt_road", Material.ROCK, SoundType.STONE, 4.0f, 0.0f));
        ModBlocks.SIDEWALK_TILE = track(base("sidewalk_tile", Material.ROCK, SoundType.STONE, 3.0f, 0.0f));
        ModBlocks.TOWER_GLASS = track(new BlockBackroomsGlass("tower_glass", 2.5f, 0.1f));
        ModBlocks.NEON_PANEL_CYAN = track(new BlockBase("neon_panel_cyan", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f, ModItems.NEON_CORE, 0.07f));
        ModBlocks.NEON_PANEL_MAGENTA = track(new BlockBase("neon_panel_magenta", Material.GLASS, SoundType.GLASS, 1.5f, 1.0f, ModItems.NEON_CORE, 0.07f));
        ModBlocks.ROAD_CROSSWALK = track(base("road_crosswalk", Material.ROCK, SoundType.STONE, 3.5f, 0.0f));
        ModBlocks.NEON_SIGN_AMBER = track(new BlockBase("neon_sign_amber", Material.GLASS, SoundType.GLASS, 1.2f, 1.0f, ModItems.NEON_CORE, 0.04f));
        ModBlocks.VENDING_MACHINE = track(new BlockVendingMachine("vending_machine"));
        ModBlocks.METRO_TILE = track(base("metro_tile", Material.ROCK, SoundType.STONE, 3.0f, 0.05f));

        ModBlocks.GLITCH_SEAM = track(new BlockGlitchSeam("glitch_seam"));
        ModBlocks.THRESHOLD_DOOR = track(new BlockThresholdDoor("threshold_door"));
        ModBlocks.EXIT_SIGN = track(new BlockExitSign("exit_sign"));
        ModBlocks.IRON_LADDER = track(new BlockPoolLadder("iron_ladder"));
    }

    private static BlockBase base(String name, Material mat, SoundType sound, float hardness, float light) {
        return new BlockBase(name, mat, sound, hardness, light);
    }

    private static <T extends net.minecraft.block.Block> T track(T block) {
        return ModBlocks.track(block);
    }
}
