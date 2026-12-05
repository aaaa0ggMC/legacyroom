package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 0 — The Lobby. A damp fluorescent maze of 8x8 rooms, column halls and corridors.
 */
public class ChunkGeneratorLevel0 extends ChunkGeneratorBackroomsBase {

    private static final int FLOOR_Y = 64;
    private static final int CEILING_Y = 69;
    private static final int CAP_Y = 70;

    public ChunkGeneratorLevel0(World world) {
        super(world, 0x10BB00L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        boolean redRoom = (h & 31L) == 7L;
        Block wall = redRoom ? ModBlocks.RED_WALLPAPER : ModBlocks.YELLOW_WALLPAPER;
        IBlockState wallState = state(wall);
        IBlockState base = state(ModBlocks.YELLOW_WALLPAPER_BASE);
        IBlockState floor = state(ModBlocks.DAMP_CARPET);
        IBlockState ceiling = state(ModBlocks.CEILING_TILE);
        IBlockState light = state(ModBlocks.FLUORESCENT_LIGHT);
        IBlockState cap = state(ModBlocks.INDUSTRIAL_CONCRETE);

        int layout = (int) ((h >>> 8) & 7L);
        boolean columnHall = layout == 3 || layout == 4;

        fillBox(primer, 0, 0, 0, 15, 63, 15, Blocks.STONE.getDefaultState());
        fillBox(primer, 0, FLOOR_Y, 0, 15, FLOOR_Y, 15, floor);

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (isWall(chunkX, chunkZ, lx, lz, layout)) {
                    set(primer, lx, 65, lz, base);
                    fillColumn(primer, lx, 66, 68, lz, wallState);
                }
            }
        }

        fillBox(primer, 0, CEILING_Y, 0, 15, CEILING_Y, 15, ceiling);
        fillBox(primer, 0, CAP_Y, 0, 15, CAP_Y, 15, cap);

        for (int lx = 1; lx < 15; lx += 4) {
            for (int lz = 1; lz < 15; lz += 4) {
                if (!isWall(chunkX, chunkZ, lx, lz, layout)) {
                    set(primer, lx, CEILING_Y, lz, light);
                }
            }
        }

        if (columnHall) {
            placeColumn(primer, 4, 4, base, wallState);
            placeColumn(primer, 11, 4, base, wallState);
            placeColumn(primer, 4, 11, base, wallState);
            placeColumn(primer, 11, 11, base, wallState);
        }

        carveDoors(primer, chunkX, chunkZ, layout, floor);

        if ((h & 63L) < 10L) {
            int dx = 2 + (int) ((h >>> 16) & 7L);
            int dz = 2 + (int) ((h >>> 24) & 7L);
            if (!isWall(chunkX, chunkZ, dx, dz, layout)) {
                set(primer, dx, 65, dz, state(ModBlocks.SUPPLY_CRATE));
            }
        }
    }

    private void placeColumn(ChunkPrimer primer, int x, int z, IBlockState base, IBlockState wall) {
        set(primer, x, 65, z, base);
        fillColumn(primer, x, 66, 68, z, wall);
    }

    private void carveDoors(ChunkPrimer primer, int chunkX, int chunkZ, int layout, IBlockState floor) {
        if (!isWall(chunkX, chunkZ, 8, 0, layout) && hash2d(world.getSeed(), chunkX, chunkZ - 1) % 3L != 0L) {
            carveOpening(primer, 7, 0, 8, 0, floor);
        }
        if (!isWall(chunkX, chunkZ, 15, 8, layout) && hash2d(world.getSeed(), chunkX + 1, chunkZ) % 3L != 0L) {
            carveOpening(primer, 15, 7, 15, 8, floor);
        }
        if ((chunkX & 1) == 0 && (chunkZ & 1) == 0) {
            int mode = (hash2d(world.getSeed(), chunkX, chunkZ) & 15L) == 1L ? 1 : 0;
            placeThreshold(primer, 8, 66, 7, mode);
            set(primer, 8, 68, 6, state(ModBlocks.EXIT_SIGN));
        }
    }

    private void carveOpening(ChunkPrimer primer, int x0, int z0, int x1, int z1, IBlockState floor) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                set(primer, x, FLOOR_Y, z, floor);
                set(primer, x, 65, z, Blocks.AIR.getDefaultState());
                set(primer, x, 66, z, Blocks.AIR.getDefaultState());
                set(primer, x, 67, z, Blocks.AIR.getDefaultState());
            }
        }
    }

    /**
     * 8-block cell grid. Even cells are rooms or column halls; odd cells are corridors.
     * Shared walls are cut only when both sides agree, so the maze stays connected.
     */
    static boolean isWall(int chunkX, int chunkZ, int lx, int lz, int layout) {
        int wx = chunkX * 16 + lx;
        int wz = chunkZ * 16 + lz;
        int cellX = Math.floorDiv(wx, 8);
        int cellZ = Math.floorDiv(wz, 8);
        int ox = Math.floorMod(wx, 8);
        int oz = Math.floorMod(wz, 8);
        boolean edgeX = ox == 0;
        boolean edgeZ = oz == 0;
        if (!edgeX && !edgeZ) {
            return false;
        }
        if (edgeX && edgeZ) {
            return true;
        }
        if (edgeX) {
            return !opens(cellX - 1, cellZ, cellX, cellZ, true, layout);
        }
        return !opens(cellX, cellZ - 1, cellX, cellZ, false, layout);
    }

    private static boolean opens(int ax, int az, int bx, int bz, boolean verticalWall, int layout) {
        long h = hash2d(0x0C0FFEEEL, ax, az) ^ hash2d(0x0C0FFEEEL, bx, bz);
        if (layout == 1) {
            return verticalWall ? (az & 1) == 0 : (ax & 1) == 0;
        }
        if (layout == 2) {
            return (h & 3L) != 0L;
        }
        if ((ax + az) % 5 == 0) {
            return true;
        }
        return (h & 1L) == 0L;
    }

    @Override
    public void populate(int x, int z) {
        // Terrain is fully described in the primer.
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
