package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 1 — Habitable Zone. Four macro districts plus a rare M.E.G. outpost.
 * Neighbouring zones always meet through a Y=65..67 mouth.
 */
public class ChunkGeneratorLevel1 extends ChunkGeneratorBackroomsBase {
    private static final int FLOOR = 64;
    private static final int DECK = 72;

    public ChunkGeneratorLevel1(World world) {
        super(world, 0x1A8E1L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 88, 4);
        boolean landmark = isLandmarkChunk(seed, chunkX, chunkZ, 8, 202);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState dry = state(ModBlocks.CONCRETE_FLOOR);
        IBlockState wet = state(ModBlocks.WET_CONCRETE);
        IBlockState caution = state(ModBlocks.CAUTION_STRIPE);
        IBlockState lamp = state(ModBlocks.INDUSTRIAL_LAMP);
        IBlockState cable = state(ModBlocks.HANGING_CABLE);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState shelf = state(ModBlocks.METAL_SHELVING);
        IBlockState pallet = state(ModBlocks.SHIPPING_PALLET);
        IBlockState grate = state(ModBlocks.RUSTED_GRATE);
        fillBox(primer, 0, 1, 0, 15, 63, 15, Blocks.STONE.getDefaultState());
        fillBox(primer, 0, FLOOR, 0, 15, FLOOR, 15, dry);
        fillBox(primer, 0, 65, 0, 15, 80, 15, AIR);
        if (landmark) {
            outpost(primer, concrete, dry, caution, lamp, crate, shelf, grate, cable);
        } else if (zone == 1) {
            warehouse(primer, wx0, wz0, concrete, dry, wet, lamp, crate, shelf, pallet, cable);
        } else if (zone == 2) {
            basement(primer, wx0, wz0, concrete, dry, wet, lamp, pallet, cable);
        } else if (zone == 3) {
            pillars(primer, wx0, wz0, concrete, wet, lamp, cable, caution);
        } else {
            parking(primer, wx0, wz0, concrete, dry, wet, caution, lamp, cable, crate);
        }
        link(primer, wx0, wz0, zone, landmark, dry, concrete);
        fillBox(primer, 6, FLOOR, 6, 10, FLOOR, 10, dry);
        fillBox(primer, 6, 65, 6, 10, 68, 10, AIR);
    }

    /** Zone 0 — two concrete decks joined by a ramp, caution-wrapped columns, hanging cable. */
    private void parking(ChunkPrimer primer, int wx0, int wz0, IBlockState concrete, IBlockState dry,
                         IBlockState wet, IBlockState caution, IBlockState lamp, IBlockState cable, IBlockState crate) {
        fillBox(primer, 0, DECK, 0, 15, DECK, 15, dry);
        fillBox(primer, 0, 79, 0, 15, 80, 15, concrete);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                if (fbm2d(seed ^ 0x571L, wx * 0.11, wz * 0.11) > 0.62) {
                    set(primer, lx, FLOOR, lz, wet);
                    if (fbm2d(seed ^ 0x572L, wx * 0.09, wz * 0.09) > 0.72) {
                        set(primer, lx, DECK, lz, wet);
                    }
                }
                if ((lx + lz) % 6 == 0 && chance(seed, wx, wz, 11, 0.45f)) {
                    set(primer, lx, 78, lz, cable);
                }
            }
        }
        for (int lx = 1; lx < 15; lx += 5) {
            for (int lz = 1; lz < 15; lz += 5) {
                int px = clamp(lx + (hashInt(seed, wx0 + lx, wz0 + lz) % 3) - 1);
                int pz = clamp(lz + (hashInt(seed, wz0 + lz, wx0 + lx) % 3) - 1);
                if (near(px, pz, 3)) {
                    continue;
                }
                fillColumn(primer, px, 65, DECK - 1, pz, concrete);
                set(primer, px, 65, pz, caution);
                set(primer, px, 66, pz, caution);
                if (inChunk(px, pz) && chance(seed, wx0 + px, wz0 + pz, 12, 0.4f)) {
                    fillColumn(primer, px, DECK + 1, 78, pz, concrete);
                    set(primer, px, DECK + 1, pz, caution);
                }
            }
        }
        // Wide ramp: deck drops one block every two steps toward the south lip.
        for (int step = 0; step < 8; step++) {
            int z = 8 + step;
            int y = DECK - step;
            if (y < 65) {
                break;
            }
            fillBox(primer, 5, y, z, 10, y, z, concrete);
            if (y > 65) {
                fillBox(primer, 5, y - 1, z, 10, DECK - 1, z, AIR);
            }
        }
        fillBox(primer, 5, FLOOR, 14, 10, FLOOR, 15, dry);
        fillBox(primer, 5, 65, 14, 10, 67, 15, AIR);
        if (chance(seed, wx0, wz0, 13, 0.35f)) {
            set(primer, 3, 65, 4, crate);
            set(primer, 12, DECK + 1, 3, crate);
        }
        scatterLamps(primer, wx0, wz0, 78, lamp, 5);
        carveArchX(primer, 0, 4, 65, 67, 1, concrete);
        carveArchX(primer, 15, 4, 65, 67, 1, concrete);
    }

    /** Zone 1 — ten-block warehouse, shelving rows, pallets and crate stacks. */
    private void warehouse(ChunkPrimer primer, int wx0, int wz0, IBlockState concrete, IBlockState dry,
                           IBlockState wet, IBlockState lamp, IBlockState crate, IBlockState shelf,
                           IBlockState pallet, IBlockState cable) {
        fillBox(primer, 0, 74, 0, 15, 75, 15, concrete);
        for (int lz = 2; lz <= 13; lz += 4) {
            int shift = hashInt(seed, wx0, wz0 + lz) & 1;
            for (int lx = 1 + shift; lx <= 14; lx++) {
                if (lx == 7 || lx == 8) {
                    continue;
                }
                set(primer, lx, 65, lz, shelf);
                if ((lx & 1) == 0) {
                    set(primer, lx, 66, lz, shelf);
                    set(primer, lx, 67, lz, shelf);
                }
                if (chance(seed, wx0 + lx, wz0 + lz, 21, 0.28f)) {
                    set(primer, lx, 65, clamp(lz + 1), pallet);
                }
                if (chance(seed, wx0 + lx, wz0 + lz, 22, 0.18f)) {
                    set(primer, lx, 66, clamp(lz + 1), crate);
                }
            }
        }
        for (int lx = 2; lx < 15; lx += 6) {
            fillColumn(primer, lx, 65, 73, 1, concrete);
            fillColumn(primer, lx, 65, 73, 14, concrete);
        }
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (fbm2d(seed ^ 0x21L, (wx0 + lx) * 0.08, (wz0 + lz) * 0.08) > 0.7) {
                    set(primer, lx, FLOOR, lz, wet);
                }
                if ((lx + lz) % 5 == 0 && chance(seed, wx0 + lx, wz0 + lz, 23, 0.4f)) {
                    set(primer, lx, 73, lz, cable);
                    set(primer, lx, 72, lz, cable);
                }
            }
        }
        if (chance(seed, wx0, wz0, 24, 0.5f)) {
            set(primer, 4, 65, 8, crate);
            set(primer, 5, 65, 8, crate);
            set(primer, 4, 66, 8, crate);
        }
        scatterLamps(primer, wx0, wz0, 74, lamp, 5);
        carveArchX(primer, 0, 8, 65, 68, 2, concrete);
        carveArchX(primer, 15, 8, 65, 68, 2, concrete);
    }

    /** Zone 2 — floor dropped to Y=62 under one block of water, ruined partitions, half-dead lamps. */
    private void basement(ChunkPrimer primer, int wx0, int wz0, IBlockState concrete, IBlockState dry,
                          IBlockState wet, IBlockState lamp, IBlockState pallet, IBlockState cable) {
        fillBox(primer, 0, 62, 0, 15, 63, 15, wet);
        fillBox(primer, 0, FLOOR, 0, 15, FLOOR, 15, WATER);
        fillBox(primer, 0, 69, 0, 15, 70, 15, concrete);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                double n = fbm2d(seed ^ 0xB45L, wx * 0.13, wz * 0.13);
                if (n > 0.58 && (lx + lz) % 3 != 0 && !near(lx, lz, 2)) {
                    int h = 65 + (int) ((n - 0.58) * 8.0);
                    fillColumn(primer, lx, 65, h > 68 ? 68 : h, lz, concrete);
                }
                if (chance(seed, wx, wz, 31, 0.08f)) {
                    set(primer, lx, 65, lz, pallet);
                }
                if (chance(seed, wx, wz, 32, 0.12f) && (lx & 3) == 1) {
                    set(primer, lx, 68, lz, lamp);
                }
            }
        }
        fillBox(primer, 6, 62, 6, 9, 63, 9, dry);
        fillBox(primer, 7, FLOOR, 7, 8, FLOOR, 8, dry);
        set(primer, 7, 65, 2, cable);
        set(primer, 7, 66, 2, cable);
        set(primer, 12, 67, 11, cable);
        set(primer, 3, 68, 9, cable);
        // A half-collapsed partition that stops in the water, and a dry crate that is not the spawn pad.
        int wx = 12 + hashInt(seed, wx0, wz0) % 3;
        for (int z = 3; z <= 6; z++) {
            if (!near(wx, z, 2)) {
                fillColumn(primer, wx, 65, 66, z, concrete);
            }
        }
        if (!near(13, 13, 2)) {
            set(primer, 13, 65, 13, pallet);
            set(primer, 13, 66, 13, lamp);
        }
        carveArchZ(primer, 8, 0, 65, 67, 1, concrete);
        carveArchZ(primer, 8, 15, 65, 67, 1, concrete);
        carveArchX(primer, 0, 8, 65, 67, 1, concrete);
        carveArchX(primer, 15, 8, 65, 67, 1, concrete);
    }

    /** Zone 3 — dense, offset columns and low cable. Easy to lose a heading. */
    private void pillars(ChunkPrimer primer, int wx0, int wz0, IBlockState concrete, IBlockState wet,
                         IBlockState lamp, IBlockState cable, IBlockState caution) {
        fillBox(primer, 0, 70, 0, 15, 71, 15, concrete);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                if (fbm2d(seed ^ 0xC01L, wx * 0.17, wz * 0.17) > 0.62 && ((wx + wz * 3) % 4) != 0 && !near(lx, lz, 2)) {
                    fillColumn(primer, lx, 65, 66 + hashInt(seed, wx, wz) % 4, lz,
                            (hashInt(seed, wx, wz) & 5) == 0 ? caution : concrete);
                }
                if (fbm2d(seed ^ 0xC02L, wx * 0.1, wz * 0.1) > 0.74) {
                    set(primer, lx, FLOOR, lz, wet);
                }
                if ((lx + lz) % 4 == 0 && chance(seed, wx, wz, 41, 0.45f)) {
                    set(primer, lx, 69, lz, cable);
                }
            }
        }
        scatterLamps(primer, wx0, wz0, 70, lamp, 6);
        carveArchX(primer, 0, 8, 65, 67, 1, concrete);
        carveArchX(primer, 15, 8, 65, 67, 1, concrete);
        carveArchZ(primer, 8, 0, 65, 67, 1, concrete);
        carveArchZ(primer, 8, 15, 65, 67, 1, concrete);
    }

    /** Landmark — caution/grate compound, six crates, doors onward to Level 2 and Level 4. */
    private void outpost(ChunkPrimer primer, IBlockState concrete, IBlockState dry, IBlockState caution,
                         IBlockState lamp, IBlockState crate, IBlockState shelf, IBlockState grate, IBlockState cable) {
        fillBox(primer, 0, FLOOR, 0, 15, FLOOR, 15, dry);
        fillBox(primer, 0, 71, 0, 15, 72, 15, concrete);
        fillBox(primer, 2, 65, 2, 13, 68, 2, caution);
        fillBox(primer, 2, 65, 13, 13, 68, 13, caution);
        fillBox(primer, 2, 65, 2, 2, 68, 13, caution);
        fillBox(primer, 13, 65, 2, 13, 68, 13, caution);
        carveArchZ(primer, 8, 2, 65, 67, 1, grate);
        carveArchZ(primer, 8, 13, 65, 67, 1, grate);
        carveArchX(primer, 2, 8, 65, 67, 1, grate);
        carveArchX(primer, 13, 8, 65, 67, 1, grate);
        for (int lx = 4; lx <= 11; lx += 2) {
            set(primer, lx, 65, 4, shelf);
            set(primer, lx, 66, 4, shelf);
            set(primer, lx, 65, 11, shelf);
        }
        set(primer, 5, 65, 7, crate);
        set(primer, 6, 65, 7, crate);
        set(primer, 5, 66, 7, crate);
        set(primer, 9, 65, 8, crate);
        set(primer, 10, 65, 8, crate);
        set(primer, 10, 65, 9, crate);
        placeThreshold(primer, 8, 65, 5, 0);
        placeThreshold(primer, 8, 65, 10, 1);
        for (int lx = 4; lx <= 11; lx += 3) {
            set(primer, lx, 71, 4, lamp);
            set(primer, lx, 71, 11, lamp);
        }
        set(primer, 3, 70, 3, cable);
        set(primer, 12, 70, 12, cable);
        fillBox(primer, 0, 65, 0, 15, 65, 0, grate);
        fillBox(primer, 0, 65, 15, 15, 65, 15, grate);
    }

    private void link(ChunkPrimer primer, int wx0, int wz0, int zone, boolean landmark,
                      IBlockState dry, IBlockState concrete) {
        int here = landmark ? 9 : zone;
        mouth(primer, 0, macroZone(seed, wx0 + 8, wz0 - 1, 88, 4) != here, false, dry, concrete);
        mouth(primer, 15, macroZone(seed, wx0 + 8, wz0 + 16, 88, 4) != here, false, dry, concrete);
        mouth(primer, 0, macroZone(seed, wx0 - 1, wz0 + 8, 88, 4) != here, true, dry, concrete);
        mouth(primer, 15, macroZone(seed, wx0 + 16, wz0 + 8, 88, 4) != here, true, dry, concrete);
    }

    private void mouth(ChunkPrimer primer, int edge, boolean open, boolean alongX, IBlockState dry, IBlockState trim) {
        if (!open) {
            return;
        }
        if (alongX) {
            carveArchX(primer, edge, 8, 65, 67, 2, trim);
            fillBox(primer, edge == 0 ? 0 : 13, FLOOR, 6, edge == 0 ? 2 : 15, FLOOR, 10, dry);
        } else {
            carveArchZ(primer, 8, edge, 65, 67, 2, trim);
            fillBox(primer, 6, FLOOR, edge == 0 ? 0 : 13, 10, FLOOR, edge == 0 ? 2 : 15, dry);
        }
    }

    private void scatterLamps(ChunkPrimer primer, int wx0, int wz0, int y, IBlockState lamp, int salt) {
        for (int lx = 2; lx < 15; lx += 5) {
            for (int lz = 2; lz < 15; lz += 5) {
                if (chance(seed, wx0 + lx, wz0 + lz, salt, 0.7f)) {
                    set(primer, lx, y, lz, lamp);
                }
            }
        }
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : (v > 15 ? 15 : v);
    }

    private static boolean near(int x, int z, int radius) {
        return Math.abs(x - 8) <= radius && Math.abs(z - 8) <= radius;
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
