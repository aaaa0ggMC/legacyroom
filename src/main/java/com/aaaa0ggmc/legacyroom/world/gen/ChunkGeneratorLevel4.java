package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 4 — Abandoned Office.
 * Four organic macro-zones: cubicle sea, rain gallery, empty atrium, stripped shell.
 * A rare misplaced elevator lobby keeps a pantry of almond water.
 */
public class ChunkGeneratorLevel4 extends ChunkGeneratorBackroomsBase {

    private static final int FLOOR = 64;
    private static final int CEIL = 69;

    public ChunkGeneratorLevel4(World world) {
        super(world, 0x0FF1CE4L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 80, 4);
        IBlockState carpet = state(ModBlocks.OFFICE_CARPET);
        IBlockState wall = state(ModBlocks.OFFICE_WALL);
        IBlockState tile = state(ModBlocks.CEILING_TILE);
        IBlockState light = state(ModBlocks.FLUORESCENT_LIGHT);
        IBlockState stone = Blocks.STONE.getDefaultState();

        fillBox(primer, 0, 1, 0, 15, FLOOR - 1, 15, stone);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                boolean stripped = zone == 3 && fbm2d(seed ^ 0x51A7L, wx * 0.31, wz * 0.31) > 0.62;
                set(primer, x, FLOOR, z, stripped ? state(ModBlocks.CONCRETE_FLOOR) : carpet);
                boolean broken = zone == 3 && fbm2d(seed ^ 0xB10BL, wx * 0.22, wz * 0.22) > 0.58;
                set(primer, x, CEIL, z, broken ? state(ModBlocks.BROKEN_CEILING) : tile);
                if (broken && ((x + z) & 3) == 0) {
                    set(primer, x, CEIL, z, state(ModBlocks.VENT_GRATE));
                } else if (!broken && (x & 3) == 1 && (z & 3) == 1) {
                    set(primer, x, CEIL, z, light);
                }
            }
        }
        fillBox(primer, 0, CEIL + 1, 0, 15, CEIL + 1, 15, wall);
        if (zone == 2) {
            fillBox(primer, 1, CEIL, 1, 14, 74, 14, AIR);
            fillBox(primer, 0, 74, 0, 15, 74, 15, tile);
            fillBox(primer, 0, 75, 0, 15, 75, 15, wall);
        }
        if (isLandmarkChunk(seed, chunkX, chunkZ, 7, 404)) {
            buildElevatorLobby(primer);
        } else if (zone == 0) {
            cubicleSea(primer, wx0, wz0);
        } else if (zone == 1) {
            rainGallery(primer, chunkX, chunkZ);
        } else if (zone == 2) {
            emptyAtrium(primer, wx0, wz0);
        } else {
            strippedShell(primer, wx0, wz0);
        }
        if (chunkX == 0 && chunkZ == 0) {
            fillBox(primer, 6, 65, 6, 9, 67, 9, AIR);
            set(primer, 7, FLOOR, 7, carpet);
            set(primer, 8, FLOOR, 8, carpet);
        }
    }

    private void cubicleSea(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState part = state(ModBlocks.OFFICE_PARTITION);
        IBlockState desk = state(ModBlocks.OFFICE_DESK);
        IBlockState crt = state(ModBlocks.CRT_MONITOR);
        IBlockState cab = state(ModBlocks.FILING_CABINET);
        int driftX = (int) (fbm2d(seed ^ 0xC0BEL, wx0 * 0.04, wz0 * 0.04) * 3.0);
        int driftZ = (int) (fbm2d(seed ^ 0xC0BEL, wz0 * 0.04, wx0 * 0.04) * 3.0);
        for (int x = 1; x <= 14; x++) {
            for (int z = 1; z <= 14; z++) {
                int cellX = Math.floorDiv(wx0 + x + driftX, 5);
                int cellZ = Math.floorDiv(wz0 + z + driftZ, 5);
                int ox = Math.floorMod(wx0 + x + driftX, 5);
                int oz = Math.floorMod(wz0 + z + driftZ, 5);
                long h = hash2d(seed ^ 0xC0BEL, cellX, cellZ);
                boolean skip = (h & 7L) == 0L;
                boolean doorN = (h & 3L) != 0L;
                boolean doorW = ((h >>> 3) & 3L) != 0L;
                if (!skip && oz == 0 && !(doorN && ox >= 1 && ox <= 2)) {
                    fillColumn(primer, x, 65, 67, z, part);
                }
                if (!skip && ox == 0 && !(doorW && oz >= 1 && oz <= 2)) {
                    fillColumn(primer, x, 65, 67, z, part);
                }
                if (!skip && ox == 2 && oz == 2) {
                    set(primer, x, 65, z, desk);
                    if ((h & 1L) == 0L) {
                        set(primer, x, 66, z, crt);
                    }
                }
                if (!skip && ox == 3 && oz == 1 && (h & 3L) != 1L) {
                    set(primer, x, 65, z, cab);
                    if ((h & 15L) == 4L) {
                        set(primer, x, 66, z, cab);
                    }
                }
            }
        }
        if (chance(seed, wx0, wz0, 44, 0.35f)) {
            int px = 2 + (hashInt(seed, wx0, wz0) % 4);
            set(primer, px, 65, 14, state(ModBlocks.WATER_COOLER));
        }
    }

    private void rainGallery(ChunkPrimer primer, int chunkX, int chunkZ) {
        boolean alongX = (hash2d(seed ^ 0x8A11L, chunkX >> 2, chunkZ >> 2) & 1L) == 0L;
        IBlockState wall = state(ModBlocks.OFFICE_WALL);
        IBlockState rain = state(ModBlocks.RAIN_WINDOW);
        IBlockState cab = state(ModBlocks.FILING_CABINET);
        if (alongX) {
            fillBox(primer, 0, 65, 0, 15, 68, 4, wall);
            fillBox(primer, 0, 65, 11, 15, 68, 15, wall);
            fillBox(primer, 0, 65, 5, 15, 68, 10, AIR);
            for (int x = 0; x < 16; x++) {
                for (int y = 65; y <= 68; y++) {
                    set(primer, x, y, 5, rain);
                    set(primer, x, y, 10, rain);
                }
            }
            if ((chunkX & 1) == 0) {
                carveArchX(primer, 0, 7, 65, 67, 1, wall);
                carveArchX(primer, 15, 7, 65, 67, 1, wall);
            }
            set(primer, 3, 65, 4, cab);
            set(primer, 12, 65, 11, cab);
            if ((chunkZ & 3) == 1) {
                fillBox(primer, 7, 65, 5, 8, 67, 5, wall);
                carveArchZ(primer, 7, 5, 65, 67, 1, rain);
            }
        } else {
            fillBox(primer, 0, 65, 0, 4, 68, 15, wall);
            fillBox(primer, 11, 65, 0, 15, 68, 15, wall);
            fillBox(primer, 5, 65, 0, 10, 68, 15, AIR);
            for (int z = 0; z < 16; z++) {
                for (int y = 65; y <= 68; y++) {
                    set(primer, 5, y, z, rain);
                    set(primer, 10, y, z, rain);
                }
            }
            carveArchZ(primer, 7, 0, 65, 67, 1, wall);
            carveArchZ(primer, 7, 15, 65, 67, 1, wall);
            set(primer, 4, 65, 4, cab);
            set(primer, 11, 65, 11, state(ModBlocks.WATER_COOLER));
        }
    }

    private void emptyAtrium(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState wall = state(ModBlocks.OFFICE_WALL);
        IBlockState part = state(ModBlocks.OFFICE_PARTITION);
        IBlockState carpet = state(ModBlocks.OFFICE_CARPET);
        fillBox(primer, 0, 65, 0, 15, 73, 0, wall);
        fillBox(primer, 0, 65, 15, 15, 73, 15, wall);
        fillBox(primer, 0, 65, 0, 0, 73, 15, wall);
        fillBox(primer, 15, 65, 0, 15, 73, 15, wall);
        carveArchZ(primer, 7, 0, 65, 68, 1, wall);
        carveArchZ(primer, 7, 15, 65, 68, 1, wall);
        carveArchX(primer, 0, 7, 65, 68, 1, wall);
        carveArchX(primer, 15, 7, 65, 68, 1, wall);
        for (int i = 2; i <= 13; i++) {
            boolean gap = i >= 6 && i <= 9;
            if (!gap) {
                set(primer, i, 70, 2, carpet);
                set(primer, i, 70, 13, carpet);
                set(primer, 2, 70, i, carpet);
                set(primer, 13, 70, i, carpet);
                set(primer, i, 71, 2, part);
                set(primer, i, 71, 13, part);
                set(primer, 2, 71, i, part);
                set(primer, 13, 71, i, part);
            }
            if (i == 3 || i == 12) {
                fillColumn(primer, i, 65, 70, 2, wall);
                fillColumn(primer, i, 65, 70, 13, wall);
                fillColumn(primer, 2, 65, 70, i, wall);
                fillColumn(primer, 13, 65, 70, i, wall);
            }
        }
        int cols = 2 + (hashInt(seed, wx0, wz0) % 3);
        for (int i = 0; i < cols; i++) {
            int cx = 4 + (hashInt(seed ^ 0xA7L, wx0, i) % 3);
            int cz = 10 + (hashInt(seed ^ 0xA8L, wz0, i) % 3);
            if (cx >= 6 && cx <= 9 && cz >= 6 && cz <= 9) {
                cx = 4;
            }
            fillColumn(primer, cx, 65, 73, cz, wall);
        }
        set(primer, 5, 65, 5, state(ModBlocks.WATER_COOLER));
        set(primer, 10, 65, 5, state(ModBlocks.WATER_COOLER));
        set(primer, 5, 65, 10, state(ModBlocks.WATER_COOLER));
        if ((hash2d(seed, wx0, wz0) & 3L) == 0L) {
            set(primer, 10, 65, 10, state(ModBlocks.WATER_COOLER));
        }
    }

    private void strippedShell(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState wall = state(ModBlocks.OFFICE_WALL);
        IBlockState cab = state(ModBlocks.FILING_CABINET);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        for (int x = 2; x <= 13; x += 5) {
            if (chance(seed, wx0 + x, wz0, 9, 0.7f)) {
                fillColumn(primer, x, 65, 68, 2, wall);
                fillColumn(primer, x, 65, 68, 13, wall);
            }
        }
        for (int z = 3; z <= 12; z += 4) {
            if (chance(seed, wx0, wz0 + z, 11, 0.55f)) {
                fillBox(primer, 4, 65, z, 5, 66, z, cab);
            }
            if (chance(seed, wx0 + 3, wz0 + z, 13, 0.4f)) {
                set(primer, 10, 65, z, crate);
                if ((z & 1) == 0) {
                    set(primer, 11, 65, z, crate);
                }
            }
        }
        if (chance(seed, wx0, wz0, 17, 0.5f)) {
            fillBox(primer, 7, 65, 6, 8, 67, 9, wall);
            carveArchZ(primer, 7, 6, 65, 67, 1, wall);
            set(primer, 7, 65, 8, state(ModBlocks.OFFICE_DESK));
        }
        carveArchZ(primer, 8, 0, 65, 67, 1, wall);
        carveArchX(primer, 15, 8, 65, 67, 1, wall);
    }

    /** Misplaced elevator lobby plus a pantry of four almond-water coolers. */
    private void buildElevatorLobby(ChunkPrimer primer) {
        IBlockState wall = state(ModBlocks.OFFICE_WALL);
        IBlockState rain = state(ModBlocks.RAIN_WINDOW);
        IBlockState carpet = state(ModBlocks.OFFICE_CARPET);
        fillBox(primer, 0, 65, 0, 15, 72, 15, AIR);
        fillBox(primer, 0, 73, 0, 15, 73, 15, state(ModBlocks.CEILING_TILE));
        fillBox(primer, 1, 65, 2, 14, 71, 4, wall);
        for (int slot = 0; slot < 4; slot++) {
            int x = 2 + slot * 3;
            fillBox(primer, x, 65, 2, x + 1, 69, 3, AIR);
            set(primer, x, 70, 2, state(ModBlocks.FLUORESCENT_LIGHT));
            set(primer, x + 1, 65, 2, rain);
            set(primer, x + 1, 66, 2, rain);
            if (slot == 1) {
                placeThreshold(primer, x, 65, 2, 0);
            } else if (slot == 2) {
                placeThreshold(primer, x, 65, 2, 1);
            } else if (slot == 3 && (hash2d(seed, x, slot) & 1L) == 0L) {
                placeThreshold(primer, x, 65, 2, 2);
            }
        }
        fillBox(primer, 1, 65, 11, 6, 68, 14, wall);
        fillBox(primer, 2, 65, 12, 5, 67, 13, AIR);
        set(primer, 2, 65, 12, state(ModBlocks.WATER_COOLER));
        set(primer, 3, 65, 12, state(ModBlocks.WATER_COOLER));
        set(primer, 4, 65, 12, state(ModBlocks.WATER_COOLER));
        set(primer, 5, 65, 12, state(ModBlocks.WATER_COOLER));
        set(primer, 3, 65, 13, state(ModBlocks.SUPPLY_CRATE));
        carveArchZ(primer, 3, 11, 65, 67, 1, wall);
        fillBox(primer, 6, FLOOR, 6, 9, FLOOR, 9, carpet);
        fillBox(primer, 6, 65, 6, 9, 67, 9, AIR);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
