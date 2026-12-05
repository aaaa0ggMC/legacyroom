package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 11 — Endless Neon City. Grid roads, sidewalks and hollow glass towers under a permanent night.
 */
public class ChunkGeneratorLevel11 extends ChunkGeneratorBackroomsBase {

    private static final int STREET_Y = 64;

    public ChunkGeneratorLevel11(World world) {
        super(world, 0x11AE00L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        IBlockState road = state(ModBlocks.ASPHALT_ROAD);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState cyan = state(ModBlocks.NEON_PANEL_CYAN);
        IBlockState magenta = state(ModBlocks.NEON_PANEL_MAGENTA);
        IBlockState air = Blocks.AIR.getDefaultState();
        IBlockState stone = Blocks.STONE.getDefaultState();

        fillBox(primer, 0, 0, 0, 15, STREET_Y - 1, 15, stone);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                boolean roadCell = isRoad(chunkX, chunkZ, x, z);
                set(primer, x, STREET_Y, z, roadCell ? road : walk);
            }
        }

        boolean plot = !isRoadChunk(chunkX, chunkZ);
        if (plot) {
            int height = 18 + (int) (h % 31L);
            if (height > 48) {
                height = 48;
            }
            buildTower(primer, height, concrete, glass, cyan, magenta, air, h);
        }

        if ((chunkX & 3) == 1 && (chunkZ & 3) == 0) {
            buildStorefront(primer, h, concrete, air);
        }
    }

    static boolean isRoad(int chunkX, int chunkZ, int lx, int lz) {
        int wx = Math.floorMod(chunkX * 16 + lx, 32);
        int wz = Math.floorMod(chunkZ * 16 + lz, 32);
        return wx < 6 || wz < 6;
    }

    private static boolean isRoadChunk(int chunkX, int chunkZ) {
        int mx = Math.floorMod(chunkX, 2);
        int mz = Math.floorMod(chunkZ, 2);
        return mx == 0 || mz == 0;
    }

    private void buildTower(ChunkPrimer primer, int height, IBlockState concrete, IBlockState glass,
                            IBlockState cyan, IBlockState magenta, IBlockState air, long h) {
        int top = STREET_Y + height;
        if (top > 250) {
            top = 250;
        }
        for (int y = STREET_Y + 1; y <= top; y++) {
            for (int x = 2; x <= 13; x++) {
                for (int z = 2; z <= 13; z++) {
                    boolean shell = x == 2 || x == 13 || z == 2 || z == 13;
                    if (shell) {
                        boolean neonBand = (y - STREET_Y) % 6 == 0;
                        if (neonBand) {
                            set(primer, x, y, z, ((x + z + y) & 1) == 0 ? cyan : magenta);
                        } else if ((y & 3) == 0) {
                            set(primer, x, y, z, concrete);
                        } else {
                            set(primer, x, y, z, glass);
                        }
                    } else if (y == top) {
                        set(primer, x, y, z, concrete);
                    } else {
                        set(primer, x, y, z, air);
                    }
                }
            }
        }
        set(primer, 7, STREET_Y + 1, 2, air);
        set(primer, 8, STREET_Y + 1, 2, air);
        set(primer, 7, STREET_Y + 2, 2, air);
        set(primer, 8, STREET_Y + 2, 2, air);
        if ((h & 3L) == 0L) {
            set(primer, 6, STREET_Y + 1, 4, state(ModBlocks.SUPPLY_CRATE));
        }
    }

    private void buildStorefront(ChunkPrimer primer, long h, IBlockState concrete, IBlockState air) {
        fillBox(primer, 8, STREET_Y + 1, 8, 14, STREET_Y + 4, 14, concrete);
        fillBox(primer, 9, STREET_Y + 1, 9, 13, STREET_Y + 3, 13, air);
        set(primer, 11, STREET_Y + 1, 8, air);
        set(primer, 11, STREET_Y + 2, 8, air);
        set(primer, 10, STREET_Y + 1, 8, state(ModBlocks.NEON_PANEL_CYAN));
        set(primer, 12, STREET_Y + 1, 8, state(ModBlocks.NEON_PANEL_MAGENTA));
        int mode = (h & 31L) == 4L ? 2 : ((h & 3L) == 1L ? 1 : 0);
        placeThreshold(primer, 11, STREET_Y + 1, 10, mode);
        set(primer, 11, STREET_Y + 3, 9, state(ModBlocks.EXIT_SIGN));
        set(primer, 12, STREET_Y + 1, 11, state(ModBlocks.SUPPLY_CRATE));
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
