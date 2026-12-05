package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 37 — Poolrooms. Shallow cyan pools, white walkways, deep wells and a skylight roof.
 */
public class ChunkGeneratorLevel37 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel37(World world) {
        super(world, 0x370001L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        boolean deepWell = Math.floorMod(chunkX, 6) == 2 && Math.floorMod(chunkZ, 6) == 2;
        IBlockState cyan = state(ModBlocks.POOL_TILE_CYAN);
        IBlockState white = state(ModBlocks.POOL_TILE_WHITE);
        IBlockState deep = state(ModBlocks.POOL_TILE_DEEP);
        IBlockState water = Blocks.WATER.getDefaultState();
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        IBlockState air = Blocks.AIR.getDefaultState();

        fillBox(primer, 0, 0, 0, 15, 62, 15, Blocks.STONE.getDefaultState());

        if (deepWell) {
            fillBox(primer, 0, 55, 0, 15, 62, 15, deep);
            fillBox(primer, 4, 56, 4, 11, 63, 11, water);
            fillBox(primer, 0, 63, 0, 15, 63, 3, white);
            fillBox(primer, 0, 63, 12, 15, 63, 15, white);
            fillBox(primer, 0, 63, 4, 3, 63, 11, white);
            fillBox(primer, 12, 63, 4, 15, 63, 11, white);
            fillBox(primer, 4, 64, 4, 11, 66, 11, air);
        } else {
            fillBox(primer, 0, 63, 0, 15, 63, 15, cyan);
            fillBox(primer, 2, 64, 2, 13, 64, 13, water);
            fillBox(primer, 0, 64, 0, 15, 64, 1, white);
            fillBox(primer, 0, 64, 14, 15, 64, 15, white);
            fillBox(primer, 0, 64, 2, 1, 64, 13, white);
            fillBox(primer, 14, 64, 2, 15, 64, 13, white);
        }

        placeArch(primer, 1, 1, white);
        placeArch(primer, 14, 1, white);
        placeArch(primer, 1, 14, white);
        placeArch(primer, 14, 14, white);
        if ((h & 3L) == 0L) {
            placeArch(primer, 7, 1, white);
            placeArch(primer, 7, 14, white);
        }

        fillBox(primer, 0, 73, 0, 15, 73, 15, glass);
        fillBox(primer, 0, 74, 0, 15, 74, 15, state(ModBlocks.POOL_TILE_WHITE));

        if ((chunkX & 3) == 0 && (chunkZ & 3) == 0) {
            int mode = (h & 31L) == 1L ? 2 : ((h & 7L) == 2L ? 1 : 0);
            placeThreshold(primer, 8, 65, 1, mode);
            set(primer, 8, 67, 1, state(ModBlocks.EXIT_SIGN));
            set(primer, 7, 64, 1, white);
            set(primer, 8, 64, 1, white);
            set(primer, 9, 64, 1, white);
        }
    }

    private void placeArch(ChunkPrimer primer, int x, int z, IBlockState tile) {
        fillColumn(primer, x, 65, 71, z, tile);
        if (inChunk(x - 1, z)) {
            set(primer, x - 1, 71, z, tile);
        }
        if (inChunk(x + 1, z)) {
            set(primer, x + 1, 71, z, tile);
        }
        if (inChunk(x, z - 1)) {
            set(primer, x, 71, z - 1, tile);
        }
        if (inChunk(x, z + 1)) {
            set(primer, x, 71, z + 1, tile);
        }
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
