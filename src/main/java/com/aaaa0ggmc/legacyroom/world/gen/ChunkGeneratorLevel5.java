package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 5 — Terror Hotel. Wainscoted guest rooms and a double-height banquet hall.
 */
public class ChunkGeneratorLevel5 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel5(World world) {
        super(world, 0x507E10L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        boolean banquet = (chunkX & 1) == 0 && (chunkZ & 1) == 0;
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState sconce = state(ModBlocks.HOTEL_SCONCE);
        IBlockState air = Blocks.AIR.getDefaultState();

        fillBox(primer, 0, 0, 0, 15, 63, 15, Blocks.STONE.getDefaultState());
        fillBox(primer, 0, 64, 0, 15, 64, 15, carpet);

        if (banquet) {
            buildBanquet(primer, h, wood, paper, sconce, air);
        } else {
            buildGuestWing(primer, h, wood, paper, sconce, air);
        }
    }

    private void buildGuestWing(ChunkPrimer primer, long h, IBlockState wood, IBlockState paper,
                                 IBlockState sconce, IBlockState air) {
        fillBox(primer, 0, 65, 0, 15, 70, 15, paper);
        fillBox(primer, 1, 65, 1, 14, 65, 14, wood);
        fillBox(primer, 1, 66, 1, 14, 69, 14, air);
        fillBox(primer, 0, 70, 0, 15, 70, 15, wood);

        fillBox(primer, 0, 65, 7, 15, 69, 8, paper);
        fillBox(primer, 7, 65, 0, 8, 69, 15, paper);
        carveDoor(primer, 3, 7);
        carveDoor(primer, 12, 7);
        carveDoor(primer, 7, 3);
        carveDoor(primer, 7, 12);

        set(primer, 2, 66, 2, sconce);
        set(primer, 13, 66, 2, sconce);
        set(primer, 2, 66, 13, sconce);
        set(primer, 13, 66, 13, sconce);

        int mode = (h & 7L) == 1L ? 1 : 0;
        placeThreshold(primer, 4, 66, 4, mode);
        set(primer, 4, 68, 4, state(ModBlocks.EXIT_SIGN));
        if ((h & 3L) != 0L) {
            set(primer, 11, 65, 11, state(ModBlocks.SUPPLY_CRATE));
        }
    }

    private void buildBanquet(ChunkPrimer primer, long h, IBlockState wood, IBlockState paper,
                               IBlockState sconce, IBlockState air) {
        fillBox(primer, 0, 65, 0, 15, 74, 15, paper);
        fillBox(primer, 1, 65, 1, 14, 65, 14, wood);
        fillBox(primer, 2, 66, 2, 13, 72, 13, air);
        fillBox(primer, 0, 73, 0, 15, 74, 15, wood);

        for (int i = 2; i <= 13; i += 3) {
            fillColumn(primer, i, 65, 72, 1, wood);
            fillColumn(primer, i, 65, 72, 14, wood);
            fillColumn(primer, 1, 65, 72, i, wood);
            fillColumn(primer, 14, 65, 72, i, wood);
            set(primer, i, 67, 2, sconce);
            set(primer, i, 67, 13, sconce);
        }

        carveDoor(primer, 7, 0);
        carveDoor(primer, 7, 15);
        carveDoor(primer, 0, 7);
        carveDoor(primer, 15, 7);

        int mode = (h & 15L) == 2L ? 1 : 0;
        placeThreshold(primer, 8, 66, 8, mode);
        set(primer, 8, 69, 8, state(ModBlocks.EXIT_SIGN));
        set(primer, 6, 65, 10, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 9, 65, 10, state(ModBlocks.SUPPLY_CRATE));
    }

    private void carveDoor(ChunkPrimer primer, int x, int z) {
        IBlockState air = Blocks.AIR.getDefaultState();
        set(primer, x, 65, z, state(ModBlocks.HOTEL_CARPET));
        set(primer, x, 66, z, air);
        set(primer, x, 67, z, air);
        set(primer, x, 68, z, air);
        if (x > 0 && x < 15) {
            set(primer, x + (x < 8 ? 1 : -1), 66, z, air);
            set(primer, x + (x < 8 ? 1 : -1), 67, z, air);
        }
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
