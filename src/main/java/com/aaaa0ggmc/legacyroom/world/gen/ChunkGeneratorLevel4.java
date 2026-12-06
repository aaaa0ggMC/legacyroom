package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 4 — Abandoned Office, rebuilt as an endless 3D high-rise cluster.
 * Stories stack every 7 blocks from Y=15 up to a staggered roofY
 * (114 / 121 / 128 / 135 / 142 / 149). Stair cores and broken elevator shafts
 * climb all the way to a rainy roof garden of unequal heights.
 * Spawn (0,0) local (6..10, 64) is dry carpet with three blocks of air.
 */
public class ChunkGeneratorLevel4 extends ChunkGeneratorBackroomsBase {

    private static final int STORY_H = 7;
    private static final int BASE_FLOOR = 15;
    private static final int ROOF_MIN = 114;
    private static final int[] ROOFS = {114, 121, 128, 135, 142, 149};
    private static final int CORE = 4;

    public ChunkGeneratorLevel4(World world) {
        super(world, 0x0FF1CE4L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long s = seed;
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        IBlockState carpet = state(ModBlocks.OFFICE_CARPET);
        IBlockState wall = state(ModBlocks.OFFICE_WALL);
        IBlockState tile = state(ModBlocks.CEILING_TILE);
        IBlockState light = state(ModBlocks.FLUORESCENT_LIGHT);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState floor = state(ModBlocks.CONCRETE_FLOOR);
        IBlockState rain = state(ModBlocks.RAIN_WINDOW);
        IBlockState part = state(ModBlocks.OFFICE_PARTITION);
        IBlockState desk = state(ModBlocks.OFFICE_DESK);
        IBlockState crt = state(ModBlocks.CRT_MONITOR);
        IBlockState cab = state(ModBlocks.FILING_CABINET);
        IBlockState cooler = state(ModBlocks.WATER_COOLER);
        IBlockState vent = state(ModBlocks.VENT_GRATE);
        IBlockState pipe = state(ModBlocks.STEAM_PIPE);
        IBlockState ladder = state(ModBlocks.IRON_LADDER);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);

        fillBox(primer, 0, 1, 0, 15, 14, 15, STONE);

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                int roofY = roofOf(s, wx, wz);
                int bx = wx >> 5;
                int bz = wz >> 5;
                boolean core = isCore(wx, wz);
                boolean atrium = isAtrium(s, wx, wz, roofY);
                int localX = Math.floorMod(wx, 32);
                int localZ = Math.floorMod(wz, 32);
                boolean facade = localX == 0 || localX == 31 || localZ == 0 || localZ == 31;

                for (int story = 0; story < 22; story++) {
                    int floorY = BASE_FLOOR + story * STORY_H;
                    if (floorY >= roofY) {
                        break;
                    }
                    int ceil = floorY + STORY_H - 1;
                    long hs = hash2d(s ^ 0x4F11L, bx * 17 + story, bz * 13 + story);
                    int theme = (int) Math.floorMod(hs, 5L);
                    boolean empty = theme == 4 && !atrium;
                    boolean doubleHeight = atrium && story < 20 && (story & 1) == 0
                            && floorY + STORY_H * 2 <= roofY;

                    set(primer, lx, floorY, lz, empty ? floor : carpet);
                    if (facade && !core) {
                        fillColumn(primer, lx, floorY + 1, ceil, lz, wall);
                        if (ceil - 2 >= floorY + 1 && (lx + lz + story) % 3 != 0) {
                            set(primer, lx, floorY + 2, lz, rain);
                            set(primer, lx, floorY + 3, lz, rain);
                        }
                    } else if (!core) {
                        set(primer, lx, ceil, lz, tile);
                        if (!empty && (lx & 3) == 1 && (lz & 3) == 1) {
                            set(primer, lx, ceil, lz, light);
                        }
                        if (doubleHeight) {
                            set(primer, lx, ceil, lz, AIR);
                        }
                    }
                    if (!core && !facade && !empty && !atrium) {
                        furnish(primer, lx, lz, wx, wz, floorY, story, theme, part, desk, crt, cab, cooler, wall, rain, s);
                    }
                }

                set(primer, lx, roofY, lz, floor);
                if (!core && (localX <= 1 || localX >= 30 || localZ <= 1 || localZ >= 30)) {
                    set(primer, lx, roofY + 1, lz, (localX + localZ) % 2 == 0 ? concrete : wall);
                }
            }
        }

        stairCore(primer, chunkX, chunkZ, wall, carpet, concrete, s);
        elevatorShaft(primer, chunkX, chunkZ, wall, ladder, light, s);
        roofFurniture(primer, chunkX, chunkZ, concrete, wall, vent, pipe, crate, floor, s);
        skyBridge(primer, chunkX, chunkZ, wall, rain, concrete, floor, s);
        spawnPad(primer, carpet);
    }

    /** 32x32 tower roof, staggered across six heights, nudged by a local hash. */
    private int roofOf(long s, int wx, int wz) {
        int bx = wx >> 5;
        int bz = wz >> 5;
        long h = hash2d(s ^ 0x4F001L, bx, bz);
        int idx = (int) Math.floorMod(h, (long) ROOFS.length);
        int local = (int) Math.floorMod(hash2d(s ^ 0x4F002L, wx >> 4, wz >> 4), 3L) - 1;
        idx = Math.max(0, Math.min(ROOFS.length - 1, idx + (local == 0 ? 0 : (h & 1L) == 0L ? local : 0)));
        int roof = ROOFS[idx];
        if (roof < ROOF_MIN) {
            roof = ROOF_MIN;
        }
        return roof;
    }

    private static boolean isCore(int wx, int wz) {
        int mx = Math.floorMod(wx, CORE * 16);
        int mz = Math.floorMod(wz, CORE * 16);
        return mx >= 4 && mx <= 11 && mz >= 5 && mz <= 10;
    }

    private static boolean isAtrium(long s, int wx, int wz, int roofY) {
        int ax = Math.floorDiv(wx, 48);
        int az = Math.floorDiv(wz, 48);
        if (!chance(s, ax, az, 41, 0.22f)) {
            return false;
        }
        int lx = Math.floorMod(wx, 48);
        int lz = Math.floorMod(wz, 48);
        return lx >= 18 && lx <= 29 && lz >= 18 && lz <= 29 && roofY >= 128;
    }

    private void furnish(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, int theme,
                         IBlockState part, IBlockState desk, IBlockState crt, IBlockState cab,
                         IBlockState cooler, IBlockState wall, IBlockState rain, long s) {
        // 6x6 architectural cubicle bay: bx=0 / bz=0 are clean 1-wide aisles;
        // bx=1..5, bz=1..5 forms a proper U-shaped cubicle with properly oriented 3D furniture.
        int bx = Math.floorMod(wx, 6);
        int bz = Math.floorMod(wz, 6);
        int cellX = Math.floorDiv(wx, 6);
        int cellZ = Math.floorDiv(wz, 6);
        long h = hash2d(s ^ (story * 0x9E37L), cellX, cellZ);

        if (theme == 0 || theme == 1) {
            boolean flipSouth = (cellZ & 1) == 0;
            int backZ = flipSouth ? 1 : 5;
            int deskZ = flipSouth ? 2 : 4;
            int chairZ = flipSouth ? 3 : 3;
            EnumFacing toChair = flipSouth ? EnumFacing.SOUTH : EnumFacing.NORTH;
            EnumFacing toDesk = toChair.getOpposite();

            boolean isPartition = (bz == backZ && bx >= 1 && bx <= 5)
                    || ((bx == 1 || bx == 5) && (flipSouth ? (bz >= 1 && bz <= 4) : (bz >= 2 && bz <= 5)));
            if (isPartition && (h & 7L) != 0L) {
                set(primer, lx, floorY + 1, lz, part);
                set(primer, lx, floorY + 2, lz, part);
            } else if (bx == 3 && bz == deskZ) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, toChair));
                if ((h & 3L) != 0L) {
                    set(primer, lx, floorY + 2, lz, BlockDirectionalShaped.withFacing(ModBlocks.CRT_MONITOR, toChair));
                }
            } else if (bx == 2 && bz == deskZ) {
                if ((h & 1L) == 0L) {
                    set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, toChair));
                } else {
                    set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.FILING_CABINET, toChair));
                }
            } else if (bx == 4 && bz == deskZ && (h & 3L) == 1L) {
                set(primer, lx, floorY + 1, lz, state(ModBlocks.OFFICE_PLANT));
            } else if (bx == 3 && bz == chairZ && (h & 7L) != 7L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_CHAIR, toDesk));
            } else if (bx == 4 && bz == chairZ && (h & 15L) == 4L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.FILING_CABINET, toChair));
            }
        } else if (theme == 2) {
            // Translucent glass conference bays + copier/printer nook & plants
            if (bz == 1 && bx >= 1 && bx <= 5) {
                set(primer, lx, floorY + 1, lz, wall);
                set(primer, lx, floorY + 2, lz, rain);
                set(primer, lx, floorY + 3, lz, rain);
            } else if (bx == 2 && bz == 2 && (h & 3L) == 0L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.COPY_MACHINE, EnumFacing.SOUTH));
            } else if (bx == 4 && bz == 2 && (h & 3L) == 1L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.WATER_COOLER, EnumFacing.SOUTH));
            } else if (bx == 5 && bz == 2 && (h & 3L) == 2L) {
                set(primer, lx, floorY + 1, lz, state(ModBlocks.OFFICE_PLANT));
            } else if (bx == 3 && bz == 3 && (h & 1L) == 0L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, EnumFacing.SOUTH));
                set(primer, lx, floorY + 2, lz, BlockDirectionalShaped.withFacing(ModBlocks.CRT_MONITOR, EnumFacing.SOUTH));
            } else if (bx == 3 && bz == 4 && (h & 1L) == 0L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_CHAIR, EnumFacing.NORTH));
            }
        } else if (theme == 3) {
            // Break lounge & supply corridor
            if (bx == 2 && bz == 2 && (h & 7L) == 1L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.WATER_COOLER, EnumFacing.SOUTH));
            } else if (bx == 4 && bz == 2 && (h & 7L) == 2L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.COPY_MACHINE, EnumFacing.SOUTH));
            } else if (bx == 1 && bz == 1 && (h & 3L) == 0L) {
                set(primer, lx, floorY + 1, lz, state(ModBlocks.OFFICE_PLANT));
            } else if (bx == 3 && bz == 1 && (h & 15L) == 3L) {
                set(primer, lx, floorY + 1, lz, wall);
                set(primer, lx, floorY + 2, lz, wall);
                set(primer, lx, floorY + 3, lz, wall);
                if (lz + 1 <= 15) {
                    set(primer, lx, floorY + 3, lz + 1, BlockDirectionalShaped.withFacing(ModBlocks.WALL_CLOCK, EnumFacing.SOUTH));
                }
            }
        }
    }

    /**
     * Spacious 8x6 switchback stairwell every 4 chunks (x=4..11, z=5..10; interior x=5..10, z=6..9).
     * Every step rises exactly 1 block with 6 full blocks of clear vertical headroom above it,
     * and terminates cleanly at a rooftop penthouse door without protruding above roofY.
     */
    private void stairCore(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState wall, IBlockState carpet,
                           IBlockState concrete, long s) {
        if (Math.floorMod(chunkX, CORE) != 0 || Math.floorMod(chunkZ, CORE) != 0) {
            return;
        }
        int wx = chunkX * 16 + 8;
        int wz = chunkZ * 16 + 8;
        int roofY = roofOf(s, wx, wz);
        IBlockState light = state(ModBlocks.FLUORESCENT_LIGHT);

        // Clear full stairwell shaft & build outer walls
        fillBox(primer, 4, BASE_FLOOR, 5, 11, roofY + 4, 10, AIR);
        fillBox(primer, 4, BASE_FLOOR, 5, 11, BASE_FLOOR, 10, concrete);
        fillBox(primer, 4, BASE_FLOOR, 5, 4, roofY + 3, 10, wall);
        fillBox(primer, 11, BASE_FLOOR, 5, 11, roofY + 3, 10, wall);
        fillBox(primer, 5, BASE_FLOOR, 5, 10, roofY + 3, 5, wall);
        fillBox(primer, 5, BASE_FLOOR, 10, 10, roofY + 3, 10, wall);

        // Build clean 7-block switchback flight per story (4 east + mid-landing + 3 west)
        for (int story = 0; story < 22; story++) {
            int floorY = BASE_FLOOR + story * STORY_H;
            if (floorY >= roofY) {
                break;
            }
            // Entry landing on West side (x=5, z=6..9)
            fillBox(primer, 5, floorY, 6, 6, floorY, 9, concrete);
            // West & East access doorways into the office floor
            fillBox(primer, 4, floorY + 1, 7, 4, floorY + 3, 8, AIR);
            fillBox(primer, 3, floorY, 7, 3, floorY, 8, carpet);
            fillBox(primer, 3, floorY + 1, 7, 3, floorY + 3, 8, AIR);

            // Flight 1: North lane (z=6..7), rising East from x=6 (floorY+1) to x=9 (floorY+4)
            for (int step = 0; step < 4; step++) {
                int sy = floorY + 1 + step;
                if (sy > roofY) {
                    break;
                }
                fillBox(primer, 6 + step, sy, 6, 6 + step, sy, 7, concrete);
            }
            // Mid-landing on East side (x=10, z=6..9) at floorY + 4
            if (floorY + 4 <= roofY) {
                fillBox(primer, 10, floorY + 4, 6, 10, floorY + 4, 9, concrete);
            }
            // Flight 2: South lane (z=8..9), rising West from x=9 (floorY+5) to x=7 (floorY+7 = nextFloorY)
            for (int step = 0; step < 3; step++) {
                int sy = floorY + 5 + step;
                if (sy > roofY) {
                    break;
                }
                fillBox(primer, 9 - step, sy, 8, 9 - step, sy, 9, concrete);
            }
            // Wall-mounted stair lighting on North wall
            set(primer, 8, floorY + 4, 5, light);
        }

        // Clean rooftop penthouse landing & exit door onto the rainy roof
        fillBox(primer, 5, roofY, 6, 6, roofY, 9, concrete);
        fillBox(primer, 4, roofY + 4, 5, 11, roofY + 4, 10, concrete);
        set(primer, 7, roofY + 4, 7, light);
        set(primer, 8, roofY + 4, 8, light);
        // Open exit doorway onto rooftop on West wall (x=4, z=7..8)
        fillBox(primer, 4, roofY + 1, 7, 4, roofY + 3, 8, AIR);
        if (Math.floorMod(Math.floorDiv(chunkX, CORE), 3) == 0 && Math.floorMod(Math.floorDiv(chunkZ, CORE), 3) == 0) {
            placeThreshold(primer, 5, roofY + 1, 6, 0);
        }
    }

    /** Broken elevator shaft with a service ladder, one shaft per 4-chunk lattice. */
    private void elevatorShaft(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState wall, IBlockState ladder,
                               IBlockState light, long s) {
        if (Math.floorMod(chunkX, CORE) != 1 || Math.floorMod(chunkZ, CORE) != 2) {
            return;
        }
        int wx = chunkX * 16 + 12;
        int wz = chunkZ * 16 + 3;
        int roofY = roofOf(s, wx, wz);
        fillBox(primer, 11, 16, 2, 14, roofY + 2, 5, AIR);
        fillBox(primer, 11, 16, 2, 11, roofY + 1, 5, wall);
        fillBox(primer, 14, 16, 2, 14, roofY + 1, 5, wall);
        fillBox(primer, 12, 16, 2, 13, roofY + 1, 2, wall);
        fillBox(primer, 12, 16, 5, 13, roofY + 1, 5, wall);
        fillColumn(primer, 12, 17, roofY, 3, ladder);
        for (int story = 0; story < 22; story++) {
            int floorY = BASE_FLOOR + story * STORY_H;
            if (floorY >= roofY) {
                break;
            }
            carveArchZ(primer, 12, 5, floorY + 1, floorY + 3, 0, wall);
            if ((story & 3) == 0) {
                set(primer, 13, floorY + 3, 4, light);
            }
        }
        fillBox(primer, 11, roofY, 2, 14, roofY, 5, state(ModBlocks.CONCRETE_FLOOR));
        set(primer, 12, roofY + 1, 3, ladder);
    }

    private void roofFurniture(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState concrete, IBlockState wall,
                               IBlockState vent, IBlockState pipe, IBlockState crate, IBlockState floor, long s) {
        int wx = chunkX * 16 + 8;
        int wz = chunkZ * 16 + 8;
        int roofY = roofOf(s, wx, wz);
        if (chance(s, chunkX, chunkZ, 47, 0.55f) && !isCore(wx, wz)) {
            int x0 = 2 + (hashInt(s, chunkX, chunkZ) % 4);
            int z0 = 2 + (hashInt(s ^ 3L, chunkZ, chunkX) % 4);
            fillBox(primer, x0, roofY + 1, z0, x0 + 3, roofY + 3, z0 + 2, concrete);
            set(primer, x0 + 1, roofY + 4, z0 + 1, vent);
            set(primer, x0 + 2, roofY + 2, z0, pipe);
            set(primer, x0 + 2, roofY + 3, z0, pipe);
            set(primer, x0 + 1, roofY, z0 + 1, floor);
        }
        if (chance(s, chunkX, chunkZ, 48, 0.28f)) {
            int cx = 12;
            int cz = 12;
            if (!isCore(chunkX * 16 + cx, chunkZ * 16 + cz)) {
                set(primer, cx, roofY + 1, cz, crate);
                if ((hash2d(s, chunkX, chunkZ) & 1L) == 0L) {
                    set(primer, cx + 1, roofY + 1, cz, crate);
                }
            }
        }
        if (isLandmarkChunk(s, chunkX, chunkZ, 11, 49)) {
            int dx = 4;
            int dz = 13;
            if (!isCore(chunkX * 16 + dx, chunkZ * 16 + dz)) {
                set(primer, dx, roofY, dz, floor);
                set(primer, dx, roofY + 1, dz, AIR);
                set(primer, dx, roofY + 2, dz, AIR);
                placeThreshold(primer, dx, roofY + 1, dz, (hash2d(s, chunkX, chunkZ) & 1L) == 0L ? 2 : 1);
            }
        }
        if ((chunkX & 7) == 3 && (chunkZ & 7) == 5) {
            fillBox(primer, 1, roofY + 1, 1, 3, roofY + 2, 3, wall);
            set(primer, 2, roofY + 3, 2, vent);
        }
    }

    /** Occasional glass/iron skybridge between two towers whose roofs differ. */
    private void skyBridge(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState wall, IBlockState rain,
                           IBlockState concrete, IBlockState floor, long s) {
        int wx = chunkX * 16;
        int wz = chunkZ * 16;
        int here = roofOf(s, wx + 8, wz + 8);
        int east = roofOf(s, wx + 24, wz + 8);
        int south = roofOf(s, wx + 8, wz + 24);
        if (here != east && chance(s, chunkX, chunkZ, 50, 0.35f) && Math.floorMod(wz + 8, 32) > 8) {
            int y = Math.min(here, east) + 1;
            for (int x = 12; x <= 15; x++) {
                set(primer, x, y, 7, floor);
                set(primer, x, y, 8, floor);
                set(primer, x, y + 1, 6, (x & 1) == 0 ? rain : concrete);
                set(primer, x, y + 1, 9, (x & 1) == 0 ? rain : wall);
                set(primer, x, y + 2, 7, AIR);
                set(primer, x, y + 2, 8, AIR);
            }
        }
        if (here != south && chance(s, chunkX, chunkZ, 51, 0.35f) && Math.floorMod(wx + 8, 32) > 8) {
            int y = Math.min(here, south) + 1;
            for (int z = 12; z <= 15; z++) {
                set(primer, 7, y, z, floor);
                set(primer, 8, y, z, floor);
                set(primer, 6, y + 1, z, (z & 1) == 0 ? rain : concrete);
                set(primer, 9, y + 1, z, (z & 1) == 0 ? rain : wall);
                set(primer, 7, y + 2, z, AIR);
                set(primer, 8, y + 2, z, AIR);
            }
        }
    }

    /** Dry carpet and three blocks of headroom at the teleporter pad. */
    private void spawnPad(ChunkPrimer primer, IBlockState carpet) {
        fillBox(primer, 6, 64, 6, 10, 64, 10, carpet);
        fillBox(primer, 6, 65, 6, 10, 67, 10, AIR);
        set(primer, 8, 65, 8, AIR);
        set(primer, 8, 66, 8, AIR);
        set(primer, 8, 67, 8, AIR);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
