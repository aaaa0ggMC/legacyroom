package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 94 — Motion. Smooth plastic hills, pastel ghost houses,
 * an uncanny plaza, stairs to nowhere, and a rare transparent castle.
 */
public class ChunkGeneratorLevel94 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel94(World world) {
        super(world, 0x94D0EAL);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 96, 4);
        int[][] height = new int[16][16];
        IBlockState grass = state(ModBlocks.PLASTIC_GRASS);
        IBlockState stone = Blocks.STONE.getDefaultState();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int y = surfaceY(seed, wx0 + x, wz0 + z);
                if (zone == 2) {
                    y = 68;
                }
                height[x][z] = y;
                fillColumn(primer, x, 1, Math.max(1, y - 3), z, stone);
                fillColumn(primer, x, Math.max(1, y - 2), y, z, grass);
            }
        }
        if (isLandmarkChunk(seed, chunkX, chunkZ, 8, 940)) {
            transparentCastle(primer, height);
        } else if (zone == 0) {
            plasticHills(primer, height, wx0, wz0);
        } else if (zone == 1) {
            ghostTown(primer, height, wx0, wz0);
        } else if (zone == 2) {
            uncannyPlaza(primer, height);
        } else {
            stairsToNowhere(primer, height, wx0, wz0);
        }
        if (chunkX == 0 && chunkZ == 0) {
            int pad = height[8][8];
            fillBox(primer, 6, pad, 6, 9, pad, 9, grass);
            fillBox(primer, 6, pad + 1, 6, 9, pad + 3, 9, AIR);
        }
    }

    static int surfaceY(long seed, int wx, int wz) {
        double broad = fbm2d(seed ^ 0x94A0L, wx * 0.018, wz * 0.018);
        double roll = fbm2d(seed ^ 0x94B1L, wx * 0.045 + 9.0, wz * 0.045 - 4.0);
        double soft = valueNoise2d(seed ^ 0x94C2L, wx * 0.11, wz * 0.11);
        double blended = broad * 0.62 + roll * 0.28 + soft * 0.10;
        int y = 66 + (int) Math.round(blended * 16.0);
        if (y < 62) {
            y = 62;
        }
        if (y > 82) {
            y = 82;
        }
        return y;
    }

    private void plasticHills(ChunkPrimer primer, int[][] height, int wx0, int wz0) {
        IBlockState fence = state(ModBlocks.TOY_FENCE);
        IBlockState lamp = state(ModBlocks.DREAM_LAMP);
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        for (int x = 1; x <= 14; x++) {
            for (int z = 1; z <= 14; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                boolean ridge = height[x][z] >= height[x - 1][z]
                        && height[x][z] >= height[x + 1][z]
                        && height[x][z] >= height[x][Math.max(0, z - 1)]
                        && height[x][z] > 72
                        && chance(seed, wx, wz, 94, 0.08f);
                if (ridge) {
                    fillColumn(primer, x, height[x][z] + 1, height[x][z] + 4, z, plaster);
                    set(primer, x, height[x][z] + 5, z, lamp);
                }
                double fenceN = fbm2d(seed ^ 0xFE11CEL, wx * 0.08, wz * 0.02);
                if (fenceN > 0.72 && fenceN < 0.86 && (z & 1) == 0) {
                    set(primer, x, height[x][z] + 1, z, fence);
                }
            }
        }
    }

    private void ghostTown(ChunkPrimer primer, int[][] height, int wx0, int wz0) {
        IBlockState path = state(ModBlocks.DREAM_PLASTER);
        boolean streetX = (hash2d(seed ^ 0x70L, wx0 >> 5, wz0 >> 5) & 1L) == 0L;
        if (streetX) {
            for (int x = 0; x < 16; x++) {
                int y = height[x][7];
                fillBox(primer, x, y, 6, x, y, 9, path);
                set(primer, x, y, 6, state(ModBlocks.PASTEL_WALL_BLUE));
                set(primer, x, y, 9, state(ModBlocks.PASTEL_WALL_BLUE));
                height[x][7] = y;
                height[x][8] = y;
            }
            if ((hashInt(seed, wx0, wz0) & 1) == 0) {
                buildCottage(primer, height, 1, 1, hash2d(seed, wx0, wz0), 0);
            }
            if ((hashInt(seed, wx0 + 1, wz0) & 1) == 0) {
                buildCottage(primer, height, 9, 1, hash2d(seed, wx0 + 8, wz0), 1);
            }
            if (chance(seed, wx0, wz0, 3, 0.65f)) {
                buildCottage(primer, height, 2, 11, hash2d(seed, wx0, wz0 + 9), 2);
            }
        } else {
            for (int z = 0; z < 16; z++) {
                int y = height[7][z];
                fillBox(primer, 6, y, z, 9, y, z, path);
                height[7][z] = y;
                height[8][z] = y;
            }
            buildCottage(primer, height, 1, 1, hash2d(seed, wx0, wz0 + 1), 0);
            buildCottage(primer, height, 11, 8, hash2d(seed, wx0 + 4, wz0), 2);
        }
        int lx = streetX ? 4 : 5;
        int lz = streetX ? 5 : 4;
        int base = height[lx][lz];
        fillColumn(primer, lx, base + 1, base + 3, lz, state(ModBlocks.DREAM_PLASTER));
        set(primer, lx, base + 4, lz, state(ModBlocks.DREAM_LAMP));
    }

    private void buildCottage(ChunkPrimer primer, int[][] height, int x0, int z0, long h, int style) {
        int x1 = Math.min(15, x0 + 4);
        int z1 = Math.min(15, z0 + 4);
        int floor = height[Math.min(15, x0 + 2)][Math.min(15, z0 + 2)];
        IBlockState wall = cottageWall(style);
        IBlockState roof = state(ModBlocks.PASTEL_ROOF);
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean shell = x == x0 || x == x1 || z == z0 || z == z1;
                set(primer, x, floor, z, plaster);
                for (int y = floor + 1; y <= floor + 3 && y < 250; y++) {
                    set(primer, x, y, z, shell ? wall : AIR);
                }
                int rise = 4 - Math.abs((x - x0) - 2);
                if (rise < 2) {
                    rise = 2;
                }
                set(primer, x, floor + rise, z, roof);
                if (x > x0 && x < x1) {
                    set(primer, x, floor + rise + 1, z, roof);
                }
            }
        }
        int doorX = Math.min(x1 - 1, x0 + 2);
        set(primer, doorX, floor + 1, z0, AIR);
        set(primer, doorX, floor + 2, z0, AIR);
        int kind = (int) Math.floorMod(h, 5L);
        if ((h & 127L) == 0L) {
            placeThreshold(primer, doorX, floor + 1, z0, 0);
        } else if ((h & 127L) == 1L) {
            placeThreshold(primer, doorX, floor + 1, z0, 2);
        } else if (kind == 2 && inChunk(doorX, z0 + 2)) {
            set(primer, doorX, floor + 1, z0 + 2, state(ModBlocks.SUPPLY_CRATE));
        }
        int fx0 = Math.max(0, x0 - 1);
        int fz = Math.min(15, z0 + 4);
        set(primer, fx0, height[fx0][Math.min(15, z0)] + 1, z0, state(ModBlocks.TOY_FENCE));
        set(primer, Math.min(15, x1 + 1), height[Math.min(15, x1)][z0] + 1, z0, state(ModBlocks.TOY_FENCE));
        set(primer, doorX, height[doorX][fz] + 1, fz, state(ModBlocks.TOY_FENCE));
    }

    private IBlockState cottageWall(int style) {
        if (style == 1) {
            return state(ModBlocks.PASTEL_WALL_BLUE);
        }
        if (style == 2) {
            return state(ModBlocks.PASTEL_WALL_YELLOW);
        }
        return state(ModBlocks.DREAM_PLASTER);
    }

    private void uncannyPlaza(ChunkPrimer primer, int[][] height) {
        IBlockState white = state(ModBlocks.DREAM_PLASTER);
        IBlockState blue = state(ModBlocks.PASTEL_WALL_BLUE);
        IBlockState yellow = state(ModBlocks.PASTEL_WALL_YELLOW);
        int shaved = 68;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                boolean dark = ((x >> 1) + (z >> 1) & 1) == 0;
                set(primer, x, shaved, z, dark ? white : blue);
                height[x][z] = shaved;
            }
        }
        fillBox(primer, 6, shaved + 1, 6, 9, shaved + 4, 9, yellow);
        fillBox(primer, 7, shaved + 1, 7, 8, shaved + 3, 8, AIR);
        set(primer, 6, shaved + 5, 6, blue);
        set(primer, 9, shaved + 5, 9, white);
        set(primer, 6, shaved + 6, 9, yellow);
        for (int i = 1; i <= 14; i += 4) {
            fillColumn(primer, i, shaved + 1, shaved + 4, 1, white);
            set(primer, i, shaved + 5, 1, state(ModBlocks.DREAM_LAMP));
            fillColumn(primer, i, shaved + 1, shaved + 4, 14, white);
            set(primer, i, shaved + 5, 14, state(ModBlocks.DREAM_LAMP));
        }
        set(primer, 3, shaved + 1, 3, blue);
        set(primer, 3, shaved + 2, 3, yellow);
        set(primer, 12, shaved + 1, 12, yellow);
        set(primer, 12, shaved + 3, 12, blue);
        set(primer, 4, shaved + 1, 12, state(ModBlocks.SUPPLY_CRATE));
    }

    private void stairsToNowhere(ChunkPrimer primer, int[][] height, int wx0, int wz0) {
        int peakX = 8;
        int peakZ = 8;
        int peak = height[0][0];
        for (int x = 1; x <= 14; x++) {
            for (int z = 1; z <= 14; z++) {
                if (height[x][z] > peak) {
                    peak = height[x][z];
                    peakX = x;
                    peakZ = z;
                }
            }
        }
        IBlockState step = state(ModBlocks.DREAM_PLASTER);
        int run = 6 + (hashInt(seed, wx0, wz0) % 5);
        int dir = hashInt(seed ^ 0x57L, wx0, wz0) & 3;
        int x = peakX;
        int z = peakZ;
        int y = peak;
        for (int i = 0; i < run; i++) {
            if (!inChunk(x, z) || y > 96) {
                break;
            }
            set(primer, x, y, z, step);
            set(primer, x, y + 1, z, AIR);
            set(primer, x, y + 2, z, AIR);
            if (dir == 0) {
                x++;
            } else if (dir == 1) {
                x--;
            } else if (dir == 2) {
                z++;
            } else {
                z--;
            }
            y++;
        }
        if (inChunk(peakX, peakZ)) {
            set(primer, peakX, peak + 1, peakZ, state(ModBlocks.DREAM_LAMP));
        }
        int fx = Math.max(1, peakX - 3);
        int fz = Math.min(14, peakZ + 2);
        for (int i = 0; i < 4; i++) {
            int zz = Math.min(15, fz + i);
            if (i == 3 && chance(seed, wx0, wz0, 8, 0.5f)) {
                break;
            }
            set(primer, fx, height[fx][zz] + 1, zz, state(ModBlocks.TOY_FENCE));
        }
    }

    /** Floating white castle at Y=118..146 with a thin stair of light down to the hill. */
    private void transparentCastle(ChunkPrimer primer, int[][] height) {
        IBlockState stone = state(ModBlocks.CASTLE_STONE);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        int ground = height[8][8];
        for (int y = ground + 1; y <= 118; y++) {
            set(primer, 8, y, 8, plaster);
            set(primer, 7, y, 8, (y & 1) == 0 ? plaster : AIR);
            set(primer, 7, y + 1 <= 254 ? y + 1 : y, 8, AIR);
            if ((y & 4) == 0) {
                set(primer, 7, y, 7, glass);
            }
        }
        fillBox(primer, 3, 118, 3, 12, 118, 12, stone);
        fillBox(primer, 3, 119, 3, 12, 128, 12, stone);
        fillBox(primer, 4, 119, 4, 11, 127, 11, AIR);
        fillBox(primer, 4, 128, 4, 11, 128, 11, glass);
        for (int i = 3; i <= 12; i++) {
            set(primer, i, 129, 3, stone);
            set(primer, i, 129, 12, stone);
            set(primer, 3, 129, i, stone);
            set(primer, 12, 129, i, stone);
            if ((i & 1) == 0) {
                set(primer, i, 120, 3, glass);
                set(primer, i, 124, 12, glass);
                set(primer, 3, 122, i, glass);
            }
        }
        spire(primer, 3, 3, stone, glass);
        spire(primer, 12, 3, stone, glass);
        spire(primer, 3, 12, stone, glass);
        spire(primer, 12, 12, stone, glass);
        set(primer, 8, 119, 3, AIR);
        set(primer, 8, 120, 3, AIR);
        set(primer, 7, 119, 6, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 9, 119, 6, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 7, 119, 9, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 9, 119, 9, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 8, 120, 8, state(ModBlocks.SUPPLY_CRATE));
        placeThreshold(primer, 8, 119, 10, 2);
        set(primer, 5, 119, 5, state(ModBlocks.DREAM_LAMP));
        set(primer, 10, 119, 10, state(ModBlocks.DREAM_LAMP));
        fillBox(primer, 6, ground, 6, 9, ground, 9, state(ModBlocks.PLASTIC_GRASS));
    }

    private void spire(ChunkPrimer primer, int x, int z, IBlockState stone, IBlockState glass) {
        fillColumn(primer, x, 119, 140, z, stone);
        set(primer, x, 141, z, stone);
        set(primer, x, 142, z, glass);
        set(primer, x, 143, z, stone);
        set(primer, x, 144, z, glass);
        set(primer, x, 145, z, stone);
        set(primer, x, 146, z, glass);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
