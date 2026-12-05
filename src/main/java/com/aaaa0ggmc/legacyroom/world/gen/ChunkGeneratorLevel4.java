package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 4 — Abandoned Office. Carpeted cubicles, rain windows, a pantry and an elevator core.
 */
public class ChunkGeneratorLevel4 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel4(World world) {
        super(world, 0x0FF1CE4L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        IBlockState carpet = state(ModBlocks.OFFICE_CARPET);
        IBlockState wall = state(ModBlocks.OFFICE_WALL);
        IBlockState part = state(ModBlocks.OFFICE_PARTITION);
        IBlockState window = state(ModBlocks.RAIN_WINDOW);
        IBlockState tile = state(ModBlocks.CEILING_TILE);
        IBlockState light = state(ModBlocks.FLUORESCENT_LIGHT);
        IBlockState air = Blocks.AIR.getDefaultState();

        fillBox(primer, 0, 0, 0, 15, 63, 15, Blocks.STONE.getDefaultState());
        fillBox(primer, 0, 64, 0, 15, 64, 15, carpet);
        fillBox(primer, 0, 65, 0, 15, 68, 15, air);
        fillBox(primer, 0, 69, 0, 15, 69, 15, tile);
        fillBox(primer, 0, 70, 0, 15, 70, 15, wall);

        fillBox(primer, 0, 65, 0, 15, 68, 0, wall);
        fillBox(primer, 0, 65, 15, 15, 68, 15, wall);
        for (int x = 1; x <= 14; x++) {
            set(primer, x, 66, 0, window);
            set(primer, x, 67, 0, window);
            set(primer, x, 66, 15, window);
            set(primer, x, 67, 15, window);
        }
        carveOpening(primer, 7, 0, 8, 0);
        carveOpening(primer, 7, 15, 8, 15);

        for (int cell = 0; cell < 3; cell++) {
            int x0 = 1 + cell * 5;
            fillBox(primer, x0, 65, 2, x0, 67, 6, part);
            fillBox(primer, x0, 65, 9, x0, 67, 13, part);
            if (cell < 2) {
                fillBox(primer, x0 + 4, 65, 2, x0 + 4, 67, 5, part);
                fillBox(primer, x0 + 4, 65, 10, x0 + 4, 67, 13, part);
                set(primer, x0 + 4, 65, 6, air);
                set(primer, x0 + 4, 66, 6, air);
                set(primer, x0 + 4, 65, 9, air);
                set(primer, x0 + 4, 66, 9, air);
            }
        }
        fillBox(primer, 0, 65, 7, 15, 67, 8, wall);
        carveOpening(primer, 3, 7, 4, 8);
        carveOpening(primer, 11, 7, 12, 8);

        if ((h & 3L) == 0L) {
            set(primer, 2, 65, 3, state(ModBlocks.SUPPLY_CRATE));
            set(primer, 13, 65, 12, state(ModBlocks.WATER_COOLER));
        } else {
            set(primer, 2, 65, 12, state(ModBlocks.WATER_COOLER));
            set(primer, 13, 65, 3, state(ModBlocks.SUPPLY_CRATE));
        }

        for (int x = 2; x <= 13; x += 4) {
            set(primer, x, 69, 4, light);
            set(primer, x, 69, 11, light);
        }

        if ((chunkX & 3) == 2 && (chunkZ & 3) == 2) {
            fillBox(primer, 6, 65, 6, 9, 68, 9, wall);
            fillBox(primer, 7, 65, 7, 8, 67, 8, air);
            int mode = (h & 63L) == 5L ? 2 : ((h & 7L) == 1L ? 1 : 0);
            placeThreshold(primer, 7, 65, 6, mode);
            set(primer, 8, 67, 6, state(ModBlocks.EXIT_SIGN));
            set(primer, 7, 65, 6, air);
            set(primer, 8, 65, 6, air);
            set(primer, 7, 66, 6, air);
            set(primer, 8, 66, 6, air);
        }
    }

    private void carveOpening(ChunkPrimer primer, int x0, int z0, int x1, int z1) {
        IBlockState air = Blocks.AIR.getDefaultState();
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                set(primer, x, 65, z, air);
                set(primer, x, 66, z, air);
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
