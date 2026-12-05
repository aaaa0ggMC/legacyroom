package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 2 — Pipe Dreams. A 4-wide scalding maintenance corridor with steam-pipe walls.
 */
public class ChunkGeneratorLevel2 extends ChunkGeneratorBackroomsBase {

    private static final int FLOOR_Y = 64;

    public ChunkGeneratorLevel2(World world) {
        super(world, 0x271E2L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        boolean eastWest = ((chunkX + chunkZ) & 1) == 0;
        boolean junction = (chunkX & 1) == (chunkZ & 1) && (h & 3L) != 3L;
        boolean service = (h & 15L) == 2L;

        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState grate = state(ModBlocks.RUSTED_GRATE);
        IBlockState pipe = state(ModBlocks.STEAM_PIPE);
        IBlockState air = Blocks.AIR.getDefaultState();

        fillBox(primer, 0, 0, 0, 15, 63, 15, Blocks.STONE.getDefaultState());
        fillBox(primer, 0, FLOOR_Y, 0, 15, 72, 15, brick);

        if (eastWest || junction) {
            carveCorridorX(primer, grate, air);
        }
        if (!eastWest || junction) {
            carveCorridorZ(primer, grate, air);
        }
        if (service) {
            carveServiceRoom(primer, h, grate, air, pipe);
        }
        placePipes(primer, eastWest, junction, pipe);

        if ((chunkX & 3) == 1 && (chunkZ & 3) == 1) {
            int mode = (h & 7L) == 3L ? 1 : 0;
            int doorX = eastWest ? 8 : 6;
            int doorZ = eastWest ? 6 : 8;
            placeThreshold(primer, doorX, 65, doorZ, mode);
            set(primer, doorX, 67, doorZ, state(ModBlocks.EXIT_SIGN));
        }
    }

    private void carveCorridorX(ChunkPrimer primer, IBlockState grate, IBlockState air) {
        for (int x = 0; x < 16; x++) {
            for (int z = 6; z <= 9; z++) {
                set(primer, x, 64, z, grate);
                set(primer, x, 65, z, air);
                set(primer, x, 66, z, air);
                set(primer, x, 67, z, air);
                set(primer, x, 68, z, air);
            }
        }
    }

    private void carveCorridorZ(ChunkPrimer primer, IBlockState grate, IBlockState air) {
        for (int z = 0; z < 16; z++) {
            for (int x = 6; x <= 9; x++) {
                set(primer, x, 64, z, grate);
                set(primer, x, 65, z, air);
                set(primer, x, 66, z, air);
                set(primer, x, 67, z, air);
                set(primer, x, 68, z, air);
            }
        }
    }

    private void carveServiceRoom(ChunkPrimer primer, long h, IBlockState grate, IBlockState air, IBlockState pipe) {
        int x0 = (h & 1L) == 0L ? 1 : 11;
        int z0 = 1;
        for (int x = x0; x <= x0 + 3; x++) {
            for (int z = z0; z <= z0 + 3; z++) {
                set(primer, x, 64, z, grate);
                set(primer, x, 65, z, air);
                set(primer, x, 66, z, air);
                set(primer, x, 67, z, air);
            }
        }
        set(primer, x0 + 1, 65, z0 + 1, state(ModBlocks.SUPPLY_CRATE));
        set(primer, x0 + 2, 66, z0, pipe);
        int gateX = x0 < 8 ? x0 + 3 : x0;
        for (int z = 6; z <= 9; z++) {
            set(primer, gateX, 65, z, air);
            set(primer, gateX, 66, z, air);
        }
    }

    private void placePipes(ChunkPrimer primer, boolean eastWest, boolean junction, IBlockState pipe) {
        if (eastWest || junction) {
            for (int x = 0; x < 16; x++) {
                if ((x & 1) == 0) {
                    set(primer, x, 66, 5, pipe);
                    set(primer, x, 67, 5, pipe);
                    set(primer, x, 66, 10, pipe);
                    set(primer, x, 67, 10, pipe);
                }
            }
        }
        if (!eastWest || junction) {
            for (int z = 0; z < 16; z++) {
                if ((z & 1) == 0) {
                    set(primer, 5, 66, z, pipe);
                    set(primer, 5, 67, z, pipe);
                    set(primer, 10, 66, z, pipe);
                    set(primer, 10, 67, z, pipe);
                }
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
