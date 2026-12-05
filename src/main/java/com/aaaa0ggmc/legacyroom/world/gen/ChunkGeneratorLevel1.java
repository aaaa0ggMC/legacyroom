package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 1 — Habitable Zone. Tall industrial warehouses, 2x2 columns, crate rows and wet concrete.
 */
public class ChunkGeneratorLevel1 extends ChunkGeneratorBackroomsBase {

    private static final int FLOOR_Y = 64;
    private static final int CEILING_Y = 71;

    public ChunkGeneratorLevel1(World world) {
        super(world, 0x1A8E1L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState dry = state(ModBlocks.CONCRETE_FLOOR);
        IBlockState wet = state(ModBlocks.WET_CONCRETE);
        IBlockState lamp = state(ModBlocks.INDUSTRIAL_LAMP);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);

        fillBox(primer, 0, 0, 0, 15, 63, 15, Blocks.STONE.getDefaultState());

        boolean bay = ((chunkX + chunkZ) & 1) == 0;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                boolean puddle = ((hash2d(world.getSeed() ^ 0x571L, chunkX * 16 + lx, chunkZ * 16 + lz) & 7L) == 0L);
                set(primer, lx, FLOOR_Y, lz, puddle ? wet : dry);
            }
        }

        placeColumn(primer, 1, 1, concrete);
        placeColumn(primer, 13, 1, concrete);
        placeColumn(primer, 1, 13, concrete);
        placeColumn(primer, 13, 13, concrete);
        if (!bay) {
            placeColumn(primer, 7, 7, concrete);
        }

        if (bay) {
            fillBox(primer, 0, 65, 7, 15, 70, 8, concrete);
            carveOpening(primer, 6, 7, 9, 8);
            for (int lx = 2; lx <= 12; lx += 2) {
                set(primer, lx, 65, 3, crate);
                set(primer, lx, 65, 12, crate);
                if ((lx & 2) == 0) {
                    set(primer, lx, 66, 3, crate);
                }
            }
        } else {
            fillBox(primer, 7, 65, 0, 8, 68, 15, concrete);
            carveOpening(primer, 7, 6, 8, 9);
            for (int lz = 2; lz <= 5; lz++) {
                set(primer, 4, 65, lz, crate);
                set(primer, 11, 65, lz, crate);
            }
            for (int lz = 10; lz <= 13; lz++) {
                set(primer, 4, 65, lz, crate);
                set(primer, 11, 65, lz, crate);
            }
        }

        fillBox(primer, 0, CEILING_Y, 0, 15, CEILING_Y, 15, concrete);
        for (int lx = 3; lx <= 12; lx += 4) {
            for (int lz = 3; lz <= 12; lz += 4) {
                set(primer, lx, CEILING_Y, lz, lamp);
            }
        }

        if ((chunkX & 3) == 0 && (chunkZ & 3) == 1) {
            int mode = (h & 7L) == 1L ? 1 : 0;
            placeThreshold(primer, 8, 65, 8, mode);
            set(primer, 8, 68, 8, state(ModBlocks.EXIT_SIGN));
            set(primer, 7, 65, 8, Blocks.AIR.getDefaultState());
            set(primer, 9, 65, 8, Blocks.AIR.getDefaultState());
            set(primer, 8, 65, 7, Blocks.AIR.getDefaultState());
            set(primer, 8, 65, 9, Blocks.AIR.getDefaultState());
        }
    }

    private void placeColumn(ChunkPrimer primer, int x, int z, IBlockState concrete) {
        fillBox(primer, x, 65, z, x + 1, 70, z + 1, concrete);
    }

    private void carveOpening(ChunkPrimer primer, int x0, int z0, int x1, int z1) {
        IBlockState air = Blocks.AIR.getDefaultState();
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                set(primer, x, 65, z, air);
                set(primer, x, 66, z, air);
                set(primer, x, 67, z, air);
            }
        }
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
