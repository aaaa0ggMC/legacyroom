package com.aaaa0ggmc.legacyroom.init;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLadder;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger;
import com.aaaa0ggmc.legacyroom.blocks.LegacyBlockFactory;
import com.aaaa0ggmc.legacyroom.items.ItemPoolLounger;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID)
public final class ModBlocks {

    public static final List<Block> ALL_BLOCKS = new ArrayList<>();

    // Level 0 — The Lobby
    public static Block YELLOW_WALLPAPER;
    public static Block YELLOW_WALLPAPER_BASE;
    public static Block DAMP_CARPET;
    public static Block CEILING_TILE;
    public static Block FLUORESCENT_LIGHT;
    public static Block RED_WALLPAPER;
    public static Block BLACK_PILLAR;
    public static Block VENT_GRATE;

    // Level 1 — Habitable Zone
    public static Block INDUSTRIAL_CONCRETE;
    public static Block CONCRETE_FLOOR;
    public static Block INDUSTRIAL_LAMP;
    public static Block SUPPLY_CRATE;
    public static Block CAUTION_STRIPE;
    public static Block METAL_SHELVING;
    public static Block HANGING_CABLE;
    public static Block SHIPPING_PALLET;

    // Level 2 — Pipe Dreams
    public static Block MAINTENANCE_BRICK;
    public static Block RUSTED_GRATE;
    public static Block STEAM_PIPE;
    public static Block VALVE_PIPE;
    public static Block HOT_GRATE;
    public static Block HAZARD_DOOR;

    // Level 37 — Poolrooms
    public static Block POOL_TILE_WHITE;
    public static Block POOL_TILE_CYAN;
    public static Block POOL_TILE_DEEP;
    public static Block SKYLIGHT_GLASS;
    public static Block POOL_TILE_MOSAIC;
    public static Block POOL_DRAIN;
    public static Block POOL_LADDER;
    public static Block TILE_PILLAR;
    public static Block DARK_POOL_TILE;
    public static Block POOL_LOUNGER;
    public static Block DIVING_BOARD;
    public static Block POOL_BUOY_RING;
    public static Block POOL_LANE_ROPE;
    public static Block POOL_SHOWER;
    public static Block POOL_HANDRAIL;
    public static Block POOL_STEP_BENCH;
    public static Block POOL_UMBRELLA;

    // Level 4 — Abandoned Office
    public static Block OFFICE_WALL;
    public static Block OFFICE_CARPET;
    public static Block RAIN_WINDOW;
    public static Block OFFICE_PARTITION;
    public static Block WATER_COOLER;
    public static Block FILING_CABINET;
    public static Block OFFICE_DESK;
    public static Block CRT_MONITOR;
    public static Block OFFICE_CHAIR;
    public static Block COPY_MACHINE;
    public static Block OFFICE_PLANT;
    public static Block WALL_CLOCK;

    // Level 5 — Terror Hotel
    public static Block HOTEL_WALLPAPER;
    public static Block HOTEL_CARPET;
    public static Block HOTEL_WOOD;
    public static Block HOTEL_SCONCE;
    public static Block VELVET_CURTAIN;
    public static Block BRASS_RAILING;
    public static Block GRAMOPHONE;

    // Level 94 — Motion
    public static Block PLASTIC_GRASS;
    public static Block DREAM_PLASTER;
    public static Block PASTEL_ROOF;
    public static Block DREAM_LAMP;
    public static Block PASTEL_WALL_BLUE;
    public static Block PASTEL_WALL_YELLOW;
    public static Block TOY_FENCE;
    public static Block CASTLE_STONE;

    // Level 11 — Endless Neon City
    public static Block ASPHALT_ROAD;
    public static Block SIDEWALK_TILE;
    public static Block TOWER_GLASS;
    public static Block NEON_PANEL_CYAN;
    public static Block NEON_PANEL_MAGENTA;
    public static Block ROAD_CROSSWALK;
    public static Block NEON_SIGN_AMBER;
    public static Block VENDING_MACHINE;
    public static Block METRO_TILE;

    // Cross-level functional blocks
    public static Block GLITCH_SEAM;
    public static Block THRESHOLD_DOOR;
    public static Block EXIT_SIGN;
    public static Block IRON_LADDER;

    private ModBlocks() {
    }

    public static void ensureInitialized() {
        if (!ALL_BLOCKS.isEmpty()) {
            return;
        }
        LegacyBlockFactory.initAll();
    }

    public static <T extends Block> T track(T block) {
        ALL_BLOCKS.add(block);
        return block;
    }

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        ensureInitialized();
        for (Block b : ALL_BLOCKS) {
            event.getRegistry().register(b);
        }
    }

    @SubscribeEvent
    public static void onRegisterItemBlocks(RegistryEvent.Register<Item> event) {
        ensureInitialized();
        for (Block b : ALL_BLOCKS) {
            ItemBlock ib = (b instanceof BlockPoolLounger) ? new ItemPoolLounger(b) : new ItemBlock(b);
            ib.setRegistryName(b.getRegistryName());
            event.getRegistry().register(ib);
        }
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void onRegisterModels(ModelRegistryEvent event) {
        ensureInitialized();
        for (Block b : ALL_BLOCKS) {
            if (b instanceof BlockPoolLadder) {
                // Ignore LEVEL/WATERLOGGED but KEEP OVER_WATER in the variant string so
                // blockstate JSONs can select the deck-mounted overhang model above real water.
                ModelLoader.setCustomStateMapper(b, new StateMap.Builder()
                        .ignore(BlockPoolLadder.LEVEL, BlockPoolLadder.WATERLOGGED)
                        .build());
            }
            Item item = Item.getItemFromBlock(b);
            if (item != null && b.getRegistryName() != null) {
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(b.getRegistryName(), "inventory"));
            }
        }
    }
}
