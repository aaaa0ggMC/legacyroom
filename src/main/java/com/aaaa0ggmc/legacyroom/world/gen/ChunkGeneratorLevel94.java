package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 94 — Motion. Open pastel hills, candy cottages and a rare floating castle silhouette.
 */
public class ChunkGeneratorLevel94 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel94(World world) {
        super(world, 0x94D0EAL);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long h = hash2d(world.getSeed(), chunkX, chunkZ);
        IBlockState grass = state(ModBlocks.PLASTIC_GRASS);
        IBlockState stone = Blocks.STONE.getDefaultState();
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        IBlockState roof = state(ModBlocks.PASTEL_ROOF);
        IBlockState lamp = state(ModBlocks.DREAM_LAMP);
        IBlockState air = Blocks.AIR.getDefaultState();

        int[][] height = new int[16][16];
        int minH = 80;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int y = surfaceY(chunkX, chunkZ, lx, lz);
                height[lx][lz] = y;
                if (y < minH) {
                    minH = y;
                }
                fillColumn(primer, lx, 0, y - 4, lz, stone);
                fillColumn(primer, lx, y - 3, y, lz, grass);
            }
        }

        boolean house = (h & 7L) == 1L || (h & 7L) == 2L;
        if (house) {
            int hx = 4 + (int) ((h >>> 8) & 3L);
            int hz = 4 + (int) ((h >>> 12) & 3L);
            int floor = height[hx + 2][hz + 2];
            buildCottage(primer, hx, hz, floor, plaster, roof, air, (h & 3L) == 0L);
            int lampX = Math.min(14, hx + 5);
            int lampZ = hz;
            int lampBase = height[lampX][lampZ];
            fillColumn(primer, lampX, lampBase + 1, lampBase + 3, lampZ, plaster);
            set(primer, lampX, lampBase + 4, lampZ, lamp);
        }

        if ((h & 63L) == 9L) {
            buildFloatingKeep(primer, plaster, roof);
        }

        if (minH > 4) {
            // Keep the void below the hills sealed so players cannot fall through unloaded seams.
        }
    }

    static int surfaceY(int chunkX, int chunkZ, int lx, int lz) {
        int wx = chunkX * 16 + lx;
        int wz = chunkZ * 16 + lz;
        double n = smooth(wx * 0.07, wz * 0.07);
        double n2 = smooth(wx * 0.19 + 40.0, wz * 0.19 - 17.0);
        double blended = n * 0.75 + n2 * 0.25;
        int y = 66 + (int) Math.round(blended * 8.0);
        if (y < 62) {
            y = 62;
        }
        if (y > 76) {
            y = 76;
        }
        return y;
    }

    private static double smooth(double x, double z) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double fx = x - x0;
        double fz = z - z0;
        double sx = fx * fx * (3.0 - 2.0 * fx);
        double sz = fz * fz * (3.0 - 2.0 * fz);
        double a = valueNoise(x0, z0);
        double b = valueNoise(x0 + 1, z0);
        double c = valueNoise(x0, z0 + 1);
        double d = valueNoise(x0 + 1, z0 + 1);
        return lerp(lerp(a, b, sx), lerp(c, d, sx), sz);
    }

    private static double valueNoise(int x, int z) {
        long h = hash2d(0x94L, x, z);
        return ((h & 1023L) / 1023.0) * 2.0 - 1.0;
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private void buildCottage(ChunkPrimer primer, int x0, int z0, int floor, IBlockState plaster,
                              IBlockState roof, IBlockState air, boolean exitDoor) {
        int x1 = Math.min(15, x0 + 4);
        int z1 = Math.min(15, z0 + 4);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = floor; y <= floor + 4 && y < 255; y++) {
                    boolean shell = x == x0 || x == x1 || z == z0 || z == z1 || y == floor || y == floor + 4;
                    set(primer, x, y, z, shell ? plaster : air);
                }
                if (floor + 5 < 256) {
                    set(primer, x, floor + 5, z, roof);
                }
            }
        }
        int doorX = Math.min(x1 - 1, x0 + 2);
        int doorZ = z0;
        set(primer, doorX, floor + 1, doorZ, air);
        set(primer, doorX, floor + 2, doorZ, air);
        if (exitDoor) {
            placeThreshold(primer, doorX, floor + 1, doorZ, (hash2d(world.getSeed(), x0, z0) & 1L) == 0L ? 0 : 2);
        } else if (inChunk(doorX + 1, doorZ + 1)) {
            set(primer, doorX + 1, floor + 1, doorZ + 1, state(ModBlocks.SUPPLY_CRATE));
        }
    }

    private void buildFloatingKeep(ChunkPrimer primer, IBlockState plaster, IBlockState roof) {
        fillBox(primer, 5, 132, 5, 10, 132, 10, plaster);
        fillBox(primer, 6, 133, 6, 9, 136, 9, Blocks.AIR.getDefaultState());
        fillBox(primer, 5, 137, 5, 10, 137, 10, roof);
        fillColumn(primer, 5, 133, 140, 5, plaster);
        fillColumn(primer, 10, 133, 140, 5, plaster);
        fillColumn(primer, 5, 133, 140, 10, plaster);
        fillColumn(primer, 10, 133, 140, 10, plaster);
        set(primer, 5, 141, 5, roof);
        set(primer, 10, 141, 5, roof);
        set(primer, 5, 141, 10, roof);
        set(primer, 10, 141, 10, roof);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
