package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockMarchingSurface;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 1 — Habitable Zone (15-story industrial concrete megastructure).
 * Stacks 15 stories from Y=16 to Y=195 (story 4 floor = Y=64). Lower stories flood into
 * ankle-deep dark basements, middle stories feature parking ramps, shelving warehouses,
 * and abandoned M.E.G. outposts, and upper stories grow eerie and cable-draped.
 */
public class ChunkGeneratorLevel1 extends ChunkGeneratorBackroomsBase {

    private static final int BASE_Y = 16;
    private static final int STORY_H = 12;
    private static final int STORIES = 15; // Y=16..195; story 4 => floorY=64

    public ChunkGeneratorLevel1(World world) {
        super(world, 0x1A8E1L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState floor = state(ModBlocks.CONCRETE_FLOOR);
        IBlockState lamp = state(ModBlocks.INDUSTRIAL_LAMP);
        IBlockState caution = state(ModBlocks.CAUTION_STRIPE);
        IBlockState shelf = state(ModBlocks.METAL_SHELVING);
        IBlockState cable = state(ModBlocks.HANGING_CABLE);
        IBlockState pallet = state(ModBlocks.SHIPPING_PALLET);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState grate = state(ModBlocks.RUSTED_GRATE);
        IBlockState ladder = state(ModBlocks.IRON_LADDER);

        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;

        fillBox(primer, 0, 1, 0, 15, BASE_Y - 1, 15, concrete);
        fillBox(primer, 0, BASE_Y + STORIES * STORY_H, 0, 15, BASE_Y + STORIES * STORY_H + 2, 15, concrete);

        boolean outpostChunk = isLandmarkChunk(seed, chunkX, chunkZ, 8, 202);
        boolean rampChunk = (hash2d(seed ^ 0x8A99L, chunkX, chunkZ) & 3L) == 1L;

        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            int ceilY = floorY + STORY_H - 1;
            long storySeed = seed ^ (story * 0xBF58476D1CE4E5B9L);

            int zone;
            if (story <= 2) {
                zone = 2; // Flooded lower basements
            } else if (story >= 10) {
                zone = 3; // Eerie upper cable-draped halls
            } else {
                zone = macroZone(seed ^ ((story / 2) * 0x94D049BBL), wx0 + 8, wz0 + 8, 88, 4);
            }

            // Floor slab (3D MarchingSurface auto-renders seamless damp puddles; flooded basements add standing water in cores)
            BlockMarchingSurface floorSurface = ModBlocks.CONCRETE_FLOOR instanceof BlockMarchingSurface
                    ? (BlockMarchingSurface) ModBlocks.CONCRETE_FLOOR : null;
            for (int lx = 0; lx < 16; lx++) {
                int wx = wx0 + lx;
                for (int lz = 0; lz < 16; lz++) {
                    int wz = wz0 + lz;
                    set(primer, lx, floorY, lz, floor);
                    if (zone == 2 && floorSurface != null && floorSurface.isTopCore(wx, floorY, wz)) {
                        set(primer, lx, floorY + 1, lz, WATER);
                    }
                }
            }

            // Structural ceiling slab + flush ceiling-mounted industrial lamps (always attached to solid concrete above)
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    set(primer, lx, ceilY, lz, concrete);
                    boolean lampPos = (lx == 4 || lx == 12) && (lz == 4 || lz == 12);
                    if (lampPos) {
                        long lh = hash2d(storySeed ^ 0x1A99L, wx0 + lx, wz0 + lz);
                        boolean working = (zone == 2 || zone == 3) ? ((lh & 3L) == 0L) : ((lh & 7L) != 0L);
                        if (working) {
                            set(primer, lx, ceilY - 1, lz, lamp);
                        }
                    }
                }
            }

            // 2x2 heavy structural pillars with caution stripe bases
            for (int px : new int[]{2, 12}) {
                for (int pz : new int[]{2, 12}) {
                    fillBox(primer, px, floorY + 1, pz, px + 1, floorY + 2, pz + 1, caution);
                    fillBox(primer, px, floorY + 3, pz, px + 1, ceilY - 1, pz + 1, concrete);
                }
            }

            // Zone content
            if (zone == 1) {
                // High-bay metal shelving warehouse
                for (int lz = 5; lz <= 10; lz++) {
                    fillColumn(primer, 6, floorY + 1, floorY + 6, lz, shelf);
                    fillColumn(primer, 9, floorY + 1, floorY + 6, lz, shelf);
                }
                if ((hash2d(storySeed ^ 0xC8A7L, chunkX, chunkZ) & 3L) == 0L) {
                    set(primer, 7, floorY + 1, 7, pallet);
                    set(primer, 7, floorY + 2, 7, crate);
                    set(primer, 8, floorY + 1, 9, crate);
                }
            } else if (zone == 2) {
                // Floating pallets and broken concrete dividers in flooded basement
                if ((hash2d(storySeed ^ 0xF100DL, chunkX, chunkZ) & 1L) == 0L) {
                    fillBox(primer, 6, floorY + 1, 6, 8, floorY + 1, 8, pallet);
                    set(primer, 7, floorY + 2, 7, crate);
                }
            } else if (zone == 3) {
                // Hanging cables and dense pillar clutter
                for (int i = 0; i < 6; i++) {
                    long ch = hash2d(storySeed ^ (i * 97L), chunkX, chunkZ);
                    int cx = 2 + (int) Math.floorMod(ch, 12L);
                    int cz = 2 + (int) Math.floorMod(ch >>> 8, 12L);
                    int len = 3 + (int) Math.floorMod(ch >>> 16, 5L);
                    fillColumn(primer, cx, ceilY - len, ceilY - 1, cz, cable);
                }
            } else {
                // Parking deck dividers + occasional hanging cables
                if ((hash2d(storySeed ^ 0x9A8CL, chunkX, chunkZ) & 1L) == 0L) {
                    fillBox(primer, 5, floorY + 1, 7, 10, floorY + 1, 7, caution);
                    fillBox(primer, 5, floorY + 2, 7, 10, floorY + 4, 7, concrete);
                }
                fillColumn(primer, 7, ceilY - 3, ceilY - 1, 5, cable);
            }

            // Inter-story vehicle ramp or maintenance ladder shaft
            if (rampChunk && story < STORIES - 1 && ((story + chunkX + chunkZ) & 1) == 0) {
                for (int step = 0; step < STORY_H; step++) {
                    int rx = 2 + step;
                    int ry = floorY + 1 + step;
                    if (rx < 15) {
                        fillBox(primer, rx, ry, 6, rx, ry, 9, floor);
                        fillBox(primer, rx, ry + 1, 6, rx, ry + 4, 9, AIR);
                    }
                }
            } else if ((hash2d(storySeed ^ 0x1ADDL, chunkX, chunkZ) & 15L) == 4L && story < STORIES - 1) {
                // Collapsed ceiling hatch + ladder up
                fillBox(primer, 7, ceilY, 7, 8, ceilY + 1, 8, AIR);
                fillColumn(primer, 7, floorY + 1, ceilY + 1, 7, ladder);
            }

            // M.E.G. abandoned outpost on main story 4 or story 7
            if (outpostChunk && (story == 4 || story == 7)) {
                buildMegOutpost(primer, floorY, ceilY, caution, grate, lamp, crate, shelf);
            }

            // Rare threshold doors (~1 per 121 chunks on select stories)
            if ((story % 4 == 0) && isLandmarkChunk(seed, chunkX, chunkZ, 11, 209 + story)) {
                long dh = hash2d(storySeed ^ 0xD001L, chunkX, chunkZ);
                int mode = ((dh >>> 8) & 3L) == 0L ? 1 : 0; // 0 -> L2, 1 -> L4
                placeThreshold(primer, 13, floorY + 1, 7, mode);
            }
        }

        // Safe spawn pocket on story 4 (Y=64) in chunk (0,0)
        if (chunkX == 0 && chunkZ == 0) {
            int spawnY = BASE_Y + 4 * STORY_H; // 64
            fillBox(primer, 5, spawnY, 5, 11, spawnY, 11, floor);
            fillBox(primer, 5, spawnY + 1, 5, 11, spawnY + 5, 11, AIR);
        }
    }

    private void buildMegOutpost(ChunkPrimer primer, int floorY, int ceilY, IBlockState caution,
                                 IBlockState grate, IBlockState lamp, IBlockState crate, IBlockState shelf) {
        fillBox(primer, 4, floorY + 1, 4, 11, floorY + 5, 11, AIR);
        for (int i = 4; i <= 11; i++) {
            set(primer, i, floorY + 1, 4, caution);
            set(primer, i, floorY + 1, 11, caution);
            set(primer, 4, floorY + 1, i, caution);
            set(primer, 11, floorY + 1, i, caution);
            if (i != 7 && i != 8) {
                fillColumn(primer, i, floorY + 2, floorY + 4, 4, grate);
                fillColumn(primer, i, floorY + 2, floorY + 4, 11, grate);
                fillColumn(primer, 4, floorY + 2, floorY + 4, i, grate);
                fillColumn(primer, 11, floorY + 2, floorY + 4, i, grate);
            }
        }
        set(primer, 6, floorY + 1, 6, crate);
        set(primer, 6, floorY + 1, 9, crate);
        set(primer, 9, floorY + 1, 6, crate);
        set(primer, 9, floorY + 1, 9, shelf);
        set(primer, 7, ceilY - 1, 7, lamp);
        set(primer, 8, ceilY - 1, 8, lamp);
        placeThreshold(primer, 10, floorY + 1, 7, 1); // Branch to Level 4
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
