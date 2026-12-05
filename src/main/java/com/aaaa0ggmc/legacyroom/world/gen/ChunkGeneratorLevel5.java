package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 5 — Terror Hotel. 1930s wainscot, a hall of false doors,
 * a boiler wing, and the rare Beverly Room.
 */
public class ChunkGeneratorLevel5 extends ChunkGeneratorBackroomsBase {

    private static final int FLOOR = 64;

    public ChunkGeneratorLevel5(World world) {
        super(world, 0x507E10L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 84, 4);
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState stone = Blocks.STONE.getDefaultState();

        fillBox(primer, 0, 1, 0, 15, FLOOR - 1, 15, stone);
        fillBox(primer, 0, FLOOR, 0, 15, FLOOR, 15, carpet);
        fillBox(primer, 0, 65, 0, 15, 71, 15, paper);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (x == 0 || z == 0 || x == 15 || z == 15) {
                    set(primer, x, 65, z, wood);
                }
            }
        }
        fillBox(primer, 1, 66, 1, 14, 70, 14, AIR);
        fillBox(primer, 0, 71, 0, 15, 71, 15, wood);
        if (isLandmarkChunk(seed, chunkX, chunkZ, 7, 505)) {
            beverlyRoom(primer);
        } else if (zone == 0) {
            guestWing(primer, chunkX, chunkZ);
        } else if (zone == 1) {
            hallOfDoors(primer, wx0, wz0);
        } else if (zone == 2) {
            boilerWing(primer, wx0, wz0);
        } else {
            galleryHall(primer, wx0, wz0);
        }
        if (chunkX == 0 && chunkZ == 0) {
            fillBox(primer, 6, 65, 6, 9, 68, 9, AIR);
            fillBox(primer, 6, FLOOR, 6, 9, FLOOR, 9, carpet);
        }
    }

    private void guestWing(ChunkPrimer primer, int chunkX, int chunkZ) {
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState sconce = state(ModBlocks.HOTEL_SCONCE);
        IBlockState curtain = state(ModBlocks.VELVET_CURTAIN);
        boolean alongX = (hash2d(seed ^ 0x1930L, chunkX >> 1, chunkZ >> 1) & 1L) == 0L;
        if (alongX) {
            fillBox(primer, 0, 65, 6, 15, 70, 9, paper);
            fillBox(primer, 0, 66, 7, 15, 69, 8, AIR);
            fillBox(primer, 0, FLOOR, 7, 15, FLOOR, 8, state(ModBlocks.HOTEL_CARPET));
            carveArchZ(primer, 7, 0, 66, 68, 1, wood);
            carveArchZ(primer, 7, 15, 66, 68, 1, wood);
            for (int z = 1; z <= 5; z++) {
                set(primer, 2, 67, z, curtain);
                set(primer, 13, 67, 15 - z, curtain);
            }
            suite(primer, 1, 1, 5, 5, hash2d(seed, chunkX, chunkZ));
            suite(primer, 10, 1, 14, 5, hash2d(seed, chunkX + 3, chunkZ));
            suite(primer, 1, 10, 5, 14, hash2d(seed, chunkX, chunkZ + 5));
            suite(primer, 10, 10, 14, 14, hash2d(seed, chunkX + 9, chunkZ + 2));
            set(primer, 4, 67, 7, sconce);
            set(primer, 11, 67, 8, sconce);
        } else {
            fillBox(primer, 6, 65, 0, 9, 70, 15, paper);
            fillBox(primer, 7, 66, 0, 8, 69, 15, AIR);
            carveArchX(primer, 0, 7, 66, 68, 1, wood);
            carveArchX(primer, 15, 7, 66, 68, 1, wood);
            suite(primer, 1, 1, 5, 6, hash2d(seed, chunkX, chunkZ + 1));
            suite(primer, 1, 9, 5, 14, hash2d(seed, chunkX + 1, chunkZ));
            suite(primer, 10, 1, 14, 6, hash2d(seed, chunkX, chunkZ + 8));
            suite(primer, 10, 9, 14, 14, hash2d(seed, chunkX + 4, chunkZ + 4));
            set(primer, 7, 67, 3, sconce);
            set(primer, 8, 67, 12, sconce);
        }
    }

    private void suite(ChunkPrimer primer, int x0, int z0, int x1, int z1, long h) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        fillBox(primer, x0, 65, z0, x1, 70, z1, paper);
        fillBox(primer, x0, 65, z0, x1, 65, z1, wood);
        int ix0 = Math.min(14, x0 + 1);
        int iz0 = Math.min(14, z0 + 1);
        int ix1 = Math.max(ix0, x1 - 1);
        int iz1 = Math.max(iz0, z1 - 1);
        fillBox(primer, ix0, 66, iz0, ix1, 69, iz1, AIR);
        int kind = (int) Math.floorMod(h, 4L);
        if (kind == 0) {
            set(primer, ix0, 66, iz0, state(ModBlocks.GRAMOPHONE));
            set(primer, ix1, 67, iz1, state(ModBlocks.VELVET_CURTAIN));
        } else if (kind == 1) {
            set(primer, ix0, 66, iz1, state(ModBlocks.SUPPLY_CRATE));
            set(primer, ix1, 67, iz0, state(ModBlocks.HOTEL_SCONCE));
        } else if (kind == 2) {
            set(primer, ix0, FLOOR, iz0, AIR);
            set(primer, ix0, 63, iz0, state(ModBlocks.HOTEL_WOOD));
            set(primer, Math.min(14, ix0 + 1), FLOOR, iz0, AIR);
        } else {
            set(primer, ix1, 67, iz0, state(ModBlocks.VELVET_CURTAIN));
            set(primer, ix1, 68, iz0, state(ModBlocks.VELVET_CURTAIN));
        }
        int doorX = x1 <= 8 ? x1 : x0;
        int doorZ = z1 <= 8 ? z1 : z0;
        if (z1 <= 6) {
            carveArchZ(primer, Math.min(14, x0 + 2), doorZ, 66, 68, 0, wood);
        } else if (z0 >= 9) {
            carveArchZ(primer, Math.min(14, x0 + 2), doorZ, 66, 68, 0, wood);
        } else {
            carveArchX(primer, doorX, Math.min(14, z0 + 2), 66, 68, 0, wood);
        }
        set(primer, doorX, 67, Math.max(0, doorZ - 1), state(ModBlocks.HOTEL_SCONCE));
    }

    private void hallOfDoors(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        boolean alongX = (hash2d(seed, wx0 >> 4, wz0 >> 4) & 1L) == 0L;
        if (alongX) {
            fillBox(primer, 0, 65, 6, 15, 70, 9, paper);
            fillBox(primer, 0, 66, 7, 15, 69, 8, AIR);
            for (int x = 1; x <= 14; x += 2) {
                long h = hash2d(seed ^ 0xD00L, wx0 + x, wz0);
                boolean north = (h & 1L) == 0L;
                int zWall = north ? 6 : 9;
                int zRoom = north ? 4 : 11;
                set(primer, x, 66, zWall, AIR);
                set(primer, x, 67, zWall, AIR);
                int kind = (int) ((h >>> 4) & 7L);
                if (kind == 0) {
                    set(primer, x, 66, zRoom, state(ModBlocks.SUPPLY_CRATE));
                    set(primer, x, 66, zWall + (north ? -1 : 1), AIR);
                } else if (kind <= 2) {
                    set(primer, x, 66, zWall + (north ? -1 : 1), paper);
                } else {
                    fillColumn(primer, x, 66, 68, zRoom, wood);
                }
                set(primer, x, 68, zWall, wood);
            }
        } else {
            fillBox(primer, 6, 65, 0, 9, 70, 15, paper);
            fillBox(primer, 7, 66, 0, 8, 69, 15, AIR);
            for (int z = 1; z <= 14; z += 2) {
                long h = hash2d(seed ^ 0xD01L, wx0, wz0 + z);
                int xWall = (h & 1L) == 0L ? 6 : 9;
                set(primer, xWall, 66, z, AIR);
                set(primer, xWall, 67, z, AIR);
                if (((h >>> 3) & 7L) == 1L) {
                    int secret = xWall == 6 ? 3 : 12;
                    set(primer, secret, 66, z, state(ModBlocks.SUPPLY_CRATE));
                    set(primer, xWall == 6 ? 5 : 10, 66, z, AIR);
                } else {
                    set(primer, xWall == 6 ? 5 : 10, 66, z, paper);
                }
            }
        }
        set(primer, 8, 67, 8, state(ModBlocks.HOTEL_SCONCE));
    }

    private void boilerWing(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState pipe = state(ModBlocks.STEAM_PIPE);
        IBlockState valve = state(ModBlocks.VALVE_PIPE);
        IBlockState hot = state(ModBlocks.HOT_GRATE);
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                double peel = fbm2d(seed ^ 0xB01L, (wx0 + x) * 0.18, (wz0 + z) * 0.18);
                if (peel > 0.42) {
                    fillColumn(primer, x, 65, 70, z, brick);
                } else {
                    set(primer, x, 65, z, paper);
                    set(primer, x, 66, z, state(ModBlocks.HOTEL_WOOD));
                }
                if (peel > 0.7 && ((x + z) & 1) == 0) {
                    set(primer, x, FLOOR, z, hot);
                }
            }
        }
        boolean alongX = (hash2d(seed, wx0, wz0) & 1L) == 0L;
        if (alongX) {
            fillBox(primer, 0, 66, 6, 15, 69, 9, AIR);
            for (int x = 0; x < 16; x++) {
                set(primer, x, 68, 6, (x & 3) == 0 ? valve : pipe);
                set(primer, x, 67, 9, pipe);
                if ((x & 5) == 0) {
                    set(primer, x, 69, 7, pipe);
                }
            }
        } else {
            fillBox(primer, 6, 66, 0, 9, 69, 15, AIR);
            for (int z = 0; z < 16; z++) {
                set(primer, 6, 68, z, (z & 3) == 0 ? valve : pipe);
                set(primer, 9, 67, z, pipe);
            }
        }
        if (chance(seed, wx0, wz0, 37, 0.4f)) {
            fillBox(primer, 2, 66, 2, 4, 68, 4, AIR);
            set(primer, 3, 66, 3, state(ModBlocks.SUPPLY_CRATE));
            set(primer, 2, 67, 2, hot);
        }
        set(primer, 8, FLOOR, 8, state(ModBlocks.HOTEL_CARPET));
    }

    private void galleryHall(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState rail = state(ModBlocks.BRASS_RAILING);
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        fillBox(primer, 0, 65, 0, 15, 76, 15, paper);
        fillBox(primer, 2, 66, 2, 13, 74, 13, AIR);
        fillBox(primer, 0, 75, 0, 15, 76, 15, wood);
        for (int i = 2; i <= 13; i++) {
            set(primer, i, 70, 2, carpet);
            set(primer, i, 70, 13, carpet);
            set(primer, 2, 70, i, carpet);
            set(primer, 13, 70, i, carpet);
            set(primer, i, 71, 2, rail);
            set(primer, i, 71, 13, rail);
            set(primer, 2, 71, i, rail);
            set(primer, 13, 71, i, rail);
            if ((i & 3) == 2) {
                fillColumn(primer, i, 65, 74, 1, wood);
                set(primer, i, 67, 2, state(ModBlocks.HOTEL_SCONCE));
                set(primer, i, 67, 13, state(ModBlocks.VELVET_CURTAIN));
            }
        }
        carveArchZ(primer, 7, 0, 66, 68, 1, wood);
        carveArchZ(primer, 7, 15, 66, 68, 1, wood);
        carveArchX(primer, 0, 7, 66, 68, 1, wood);
        if ((hash2d(seed, wx0, wz0) & 3L) == 1L) {
            set(primer, 8, 66, 8, state(ModBlocks.GRAMOPHONE));
        }
        set(primer, 8, FLOOR, 8, carpet);
    }

    /** The Beverly Room — a 12-high 1930s banquet hall with a hidden exit. */
    private void beverlyRoom(ChunkPrimer primer) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState rail = state(ModBlocks.BRASS_RAILING);
        IBlockState curtain = state(ModBlocks.VELVET_CURTAIN);
        IBlockState sconce = state(ModBlocks.HOTEL_SCONCE);
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        fillBox(primer, 0, 65, 0, 15, 76, 15, paper);
        fillBox(primer, 1, 65, 1, 14, 65, 14, wood);
        fillBox(primer, 2, 66, 2, 13, 75, 13, AIR);
        fillBox(primer, 0, 76, 0, 15, 76, 15, wood);
        for (int i = 1; i <= 14; i++) {
            set(primer, i, 66, 1, curtain);
            set(primer, i, 67, 1, curtain);
            set(primer, i, 68, 1, curtain);
            set(primer, i, 66, 14, curtain);
            set(primer, 1, 66, i, curtain);
            set(primer, 14, 66, i, curtain);
            if (i >= 2 && i <= 13) {
                set(primer, i, 70, 2, carpet);
                set(primer, i, 70, 13, carpet);
                set(primer, 2, 70, i, carpet);
                set(primer, 13, 70, i, carpet);
                set(primer, i, 71, 2, rail);
                set(primer, i, 71, 13, rail);
                set(primer, 2, 71, i, rail);
                set(primer, 13, 71, i, rail);
            }
            if ((i % 4) == 1) {
                fillColumn(primer, i, 65, 75, 1, wood);
                fillColumn(primer, i, 65, 75, 14, wood);
                set(primer, i, 67, 2, sconce);
            }
        }
        for (int x = 6; x <= 9; x++) {
            for (int z = 6; z <= 9; z++) {
                boolean ring = x == 6 || x == 9 || z == 6 || z == 9;
                if (ring) {
                    set(primer, x, 74, z, rail);
                    set(primer, x, 73, z, sconce);
                }
            }
        }
        set(primer, 7, 74, 7, sconce);
        set(primer, 8, 74, 8, sconce);
        set(primer, 8, 66, 8, state(ModBlocks.GRAMOPHONE));
        fillBox(primer, 7, 65, 9, 8, 65, 10, wood);
        placeThreshold(primer, 14, 66, 8, 1);
        placeThreshold(primer, 1, 66, 8, 0);
        carveArchZ(primer, 8, 0, 66, 69, 1, wood);
        carveArchZ(primer, 8, 15, 66, 69, 1, wood);
        set(primer, 4, 66, 4, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 11, 66, 4, state(ModBlocks.SUPPLY_CRATE));
        fillBox(primer, 6, FLOOR, 6, 9, FLOOR, 9, carpet);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
