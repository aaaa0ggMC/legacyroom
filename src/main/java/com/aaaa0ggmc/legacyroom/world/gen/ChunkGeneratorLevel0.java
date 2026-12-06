package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 0 — The Lobby (Full 3D multi-story infinite yellow maze).
 * Stacks 22 independent stories from Y=14 to Y=233 (story 5 floor = Y=64), each with ceiling
 * crawlspaces, organic macro-zones (maze, double-height pillar halls, compressed crawl,
 * liminal absurdity, rare red rooms), cross-story stairs/collapses, and Kane Pixels Pitfalls.
 */
public class ChunkGeneratorLevel0 extends ChunkGeneratorBackroomsBase {

    private static final int BASE_Y = 14;
    private static final int STORY_H = 10;
    private static final int STORIES = 22; // Y=14..233; story 5 => floorY=64 (full-height 3D stack)

    public ChunkGeneratorLevel0(World world) {
        super(world, 0x10BB00L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState yellow = state(ModBlocks.YELLOW_WALLPAPER);
        IBlockState baseTrim = state(ModBlocks.YELLOW_WALLPAPER_BASE);
        IBlockState torn = state(ModBlocks.TORN_WALLPAPER);
        IBlockState red = state(ModBlocks.RED_WALLPAPER);
        IBlockState carpet = state(ModBlocks.DAMP_CARPET);
        IBlockState stain = state(ModBlocks.STAINED_CARPET);
        IBlockState tile = state(ModBlocks.CEILING_TILE);
        IBlockState brokenCeil = state(ModBlocks.BROKEN_CEILING);
        IBlockState vent = state(ModBlocks.VENT_GRATE);
        IBlockState black = state(ModBlocks.BLACK_PILLAR);
        IBlockState lightOn = ModBlocks.FLUORESCENT_LIGHT != null
                ? ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(0) : tile;
        IBlockState lightOff = ModBlocks.FLUORESCENT_LIGHT != null
                ? ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(1) : tile;
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState ladder = state(ModBlocks.POOL_LADDER);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState planks = Blocks.PLANKS.getDefaultState();
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);

        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;

        // Solid under-foundation and top cap so void never leaks
        fillBox(primer, 0, 1, 0, 15, BASE_Y - 1, 15, concrete);
        fillBox(primer, 0, BASE_Y + STORIES * STORY_H, 0, 15, BASE_Y + STORIES * STORY_H + 2, 15, concrete);

        boolean pitfallsChunk = isLandmarkChunk(seed, chunkX, chunkZ, 7, 101);
        boolean doubleAtriumChunk = (hash2d(seed ^ 0xA78100L, chunkX, chunkZ) & 15L) == 3L;

        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            long storySeed = seed ^ (story * 0x9E3779B97F4A7C15L);
            int zone = macroZone(seed ^ ((story / 2) * 0x517CC1B7L), wx0 + 8, wz0 + 8, 80, 5);
            if (story == 5 && chunkX == 0 && chunkZ == 0) {
                zone = 0; // Keep initial spawn clean classic lobby
            }
            boolean redRoom = (zone == 4);
            boolean compressed = (zone == 2);
            boolean pillarHall = (zone == 1);
            boolean absurd = (zone == 3);

            int ceilY = compressed ? floorY + 3 : floorY + 6;
            IBlockState wallMat = redRoom ? red : yellow;
            IBlockState trimMat = redRoom ? red : baseTrim;

            // Floor carpet with organic damp stain patches
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    long fh = hash2d(storySeed ^ 0x57A1L, (wx0 + lx) >> 1, (wz0 + lz) >> 1);
                    set(primer, lx, floorY, lz, ((fh & 7L) == 0L) ? stain : carpet);
                }
            }

            // Ceiling + dark crawlspace above (floorY+7 .. floorY+9) left naturally air
            // Irregular organic 1x2 / 2x1 fluorescent panels per chunk/story instead of a rigid dot grid
            long lightPattern = hash2d(storySeed ^ 0xF109L, chunkX, chunkZ);
            int offX = (int) Math.floorMod(lightPattern, 3L);
            int offZ = (int) Math.floorMod(lightPattern >>> 4, 3L);
            boolean horizPanel = ((lightPattern >>> 8) & 1L) == 0L;
            boolean darkPocket = ((lightPattern >>> 12) & 7L) == 0L;
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    int mx = Math.floorMod(lx + offX, 5);
                    int mz = Math.floorMod(lz + offZ, 5);
                    boolean panel = horizPanel
                            ? ((mx == 1 || mx == 2) && mz == 2)
                            : (mx == 2 && (mz == 1 || mz == 2));
                    if (panel) {
                        int cellX = (wx0 + lx + offX) / 5;
                        int cellZ = (wz0 + lz + offZ) / 5;
                        long lh = hash2d(storySeed ^ 0xF100L, cellX, cellZ);
                        if (compressed || darkPocket) {
                            set(primer, lx, ceilY, lz, ((lh & 7L) == 0L) ? lightOn : lightOff);
                        } else if (redRoom) {
                            set(primer, lx, ceilY, lz, ((lh & 3L) == 0L) ? lightOn : tile);
                        } else {
                            // ~18% dead/missing panels for authentic uneven backrooms lighting
                            long roll = lh & 15L;
                            if (roll == 0L) {
                                set(primer, lx, ceilY, lz, tile);
                            } else if (roll <= 2L) {
                                set(primer, lx, ceilY, lz, lightOff);
                            } else {
                                set(primer, lx, ceilY, lz, lightOn);
                            }
                        }
                    } else {
                        long ch = hash2d(storySeed ^ 0xCE11L, wx0 + lx, wz0 + lz);
                        if ((ch & 63L) == 1L) {
                            set(primer, lx, ceilY, lz, vent);
                        } else if ((ch & 63L) == 2L && !compressed) {
                            set(primer, lx, ceilY, lz, brokenCeil);
                        } else {
                            set(primer, lx, ceilY, lz, tile);
                        }
                    }
                }
            }

            // Crawlspace structural joists at ceilY + 2
            for (int i = 0; i < 16; i += 8) {
                for (int j = 0; j < 16; j++) {
                    if (ceilY + 2 < floorY + STORY_H) {
                        set(primer, i, ceilY + 2, j, concrete);
                    }
                }
            }

            // Zone-specific walls & architectural features
            if (pillarHall) {
                buildPillarHall(primer, storySeed, chunkX, chunkZ, floorY, ceilY, trimMat, wallMat, black);
            } else {
                buildMazeWalls(primer, storySeed, chunkX, chunkZ, floorY, ceilY, trimMat, wallMat, torn, absurd);
            }

            // Cross-story openings: double-height atrium or uncanny stair/shaft
            if (doubleAtriumChunk && story > 0 && story < STORIES - 1 && (story % 3 == 1)) {
                // Carve 6x6 vertical shaft through floorY and previous ceiling into story below
                fillBox(primer, 5, floorY - 4, 5, 10, floorY, 10, AIR);
                // Corner pillars framing the vertical atrium
                fillColumn(primer, 5, floorY - 4, floorY + 5, 5, black);
                fillColumn(primer, 10, floorY - 4, floorY + 5, 5, black);
                fillColumn(primer, 5, floorY - 4, floorY + 5, 10, black);
                fillColumn(primer, 10, floorY - 4, floorY + 5, 10, black);
            } else if ((hash2d(storySeed ^ 0x57A18L, chunkX, chunkZ) & 15L) == 5L && story < STORIES - 1) {
                // Stairwell ascending through crawlspace to story + 1
                buildInterStoryStair(primer, floorY, wallMat, carpet);
            }

            // Rare supplies and threshold doors
            long dh = hash2d(storySeed ^ 0xD008L, chunkX, chunkZ);
            if ((dh & 15L) == 2L) {
                int cx = 3 + (int) ((dh >>> 4) & 7L);
                int cz = 3 + (int) ((dh >>> 8) & 7L);
                set(primer, cx, floorY + 1, cz, crate);
            }
            if ((dh & 31L) == 9L || (redRoom && (dh & 7L) == 1L)) {
                int mode = redRoom ? 1 : (((dh >>> 12) & 7L) == 0L ? 1 : 0);
                placeThreshold(primer, 13, floorY + 1, 13, mode);
            }
        }

        // Kane Pixels "Pitfalls" landmark: cuts across stories 3..5 (20-block drop into fake house!)
        if (pitfallsChunk && !(chunkX == 0 && chunkZ == 0)) {
            carvePitfallsLandmark(primer, BASE_Y + 5 * STORY_H, BASE_Y + 3 * STORY_H,
                    carpet, yellow, baseTrim, tile, planks, brick, crate, ladder);
        }

        // Guarantee safe spawn pocket at Y=64 in chunk (0,0)
        if (chunkX == 0 && chunkZ == 0) {
            int spawnFloor = BASE_Y + 5 * STORY_H; // 64
            fillBox(primer, 5, spawnFloor, 5, 11, spawnFloor, 11, carpet);
            fillBox(primer, 5, spawnFloor + 1, 5, 11, spawnFloor + 5, 11, AIR);
        }
    }

    private void buildMazeWalls(ChunkPrimer primer, long s, int chunkX, int chunkZ,
                                int floorY, int ceilY, IBlockState trim, IBlockState wall,
                                IBlockState torn, boolean absurd) {
        int splitX = 4 + (int) Math.floorMod(hash2d(s ^ 0x11L, chunkX, chunkZ), 8L);
        int splitZ = 4 + (int) Math.floorMod(hash2d(s ^ 0x22L, chunkX, chunkZ), 8L);
        long mask = hash2d(s ^ 0x33L, chunkX, chunkZ);

        // Internal irregular partitions
        if ((mask & 1L) != 0L) {
            int gapZ = 2 + (int) ((mask >>> 4) % 11L);
            for (int lz = 1; lz < 15; lz++) {
                if (Math.abs(lz - gapZ) <= 1) continue;
                placeWallCol(primer, splitX, floorY, ceilY - 1, lz, trim, wall, torn, s);
            }
        }
        if ((mask & 2L) != 0L) {
            int gapX = 2 + (int) ((mask >>> 8) % 11L);
            for (int lx = 1; lx < 15; lx++) {
                if (Math.abs(lx - gapX) <= 1) continue;
                placeWallCol(primer, lx, floorY, ceilY - 1, splitZ, trim, wall, torn, s);
            }
        }

        // Chunk border walls with deterministic cross-chunk doorways so maze stays connected
        if ((hash2d(s ^ 0x44L, chunkX, chunkZ) & 3L) == 0L) {
            int doorZ = 3 + (int) Math.floorMod(hash2d(s ^ 0x45L, chunkX, chunkZ), 10L);
            for (int lz = 0; lz < 16; lz++) {
                if (Math.abs(lz - doorZ) <= 1) continue;
                placeWallCol(primer, 0, floorY, ceilY - 1, lz, trim, wall, torn, s);
            }
        }
        if ((hash2d(s ^ 0x55L, chunkX, chunkZ) & 3L) == 0L) {
            int doorX = 3 + (int) Math.floorMod(hash2d(s ^ 0x56L, chunkX, chunkZ), 10L);
            for (int lx = 0; lx < 16; lx++) {
                if (Math.abs(lx - doorX) <= 1) continue;
                placeWallCol(primer, lx, floorY, ceilY - 1, 0, trim, wall, torn, s);
            }
        }

        // Liminal absurdity: stairs to nowhere & floating half-walls
        if (absurd) {
            for (int step = 0; step < 4; step++) {
                fillBox(primer, 2 + step, floorY + 1, 2, 2 + step, floorY + 1 + step, 3, wall);
            }
            // Isolated suspended wall beam
            fillBox(primer, 10, floorY + 3, 9, 13, floorY + 5, 9, wall);
        }
    }

    private void buildPillarHall(ChunkPrimer primer, long s, int chunkX, int chunkZ,
                                 int floorY, int ceilY, IBlockState trim, IBlockState wall, IBlockState black) {
        int spacing = (hash2d(s ^ 0x77L, chunkX, chunkZ) & 1L) == 0L ? 5 : 7;
        for (int lx = 2; lx < 14; lx += spacing) {
            for (int lz = 2; lz < 14; lz += spacing) {
                set(primer, lx, floorY + 1, lz, trim);
                fillColumn(primer, lx, floorY + 2, ceilY - 1, lz, wall);
            }
        }
        // Iconic Kane Pixels black monolith doorway in center of hall
        if ((hash2d(s ^ 0x88L, chunkX, chunkZ) & 3L) == 0L) {
            fillColumn(primer, 7, floorY + 1, floorY + 4, 8, black);
            fillColumn(primer, 10, floorY + 1, floorY + 4, 8, black);
            fillBox(primer, 7, floorY + 4, 8, 10, floorY + 4, 8, black);
        }
    }

    private void buildInterStoryStair(ChunkPrimer primer, int floorY, IBlockState wall, IBlockState carpet) {
        // Ascending stairs along x=2..11 at z=12..13 punching into story + 1
        for (int step = 0; step < STORY_H; step++) {
            int sx = 2 + step;
            int sy = floorY + 1 + step;
            set(primer, sx, sy, 12, carpet);
            set(primer, sx, sy, 13, carpet);
            fillBox(primer, sx, sy + 1, 12, sx, sy + 3, 13, AIR);
            if (step > 0) {
                set(primer, sx, sy - 1, 12, wall);
                set(primer, sx, sy - 1, 13, wall);
            }
        }
    }

    private void carvePitfallsLandmark(ChunkPrimer primer, int topFloorY, int bottomFloorY,
                                       IBlockState carpet, IBlockState yellow, IBlockState trim,
                                       IBlockState tile, IBlockState planks, IBlockState brick,
                                       IBlockState crate, IBlockState ladder) {
        // Open hall on topFloorY with regular 3x3 square pits dropping 20 blocks to bottomFloorY
        fillBox(primer, 1, topFloorY + 1, 1, 14, topFloorY + 5, 14, AIR);
        fillBox(primer, 1, topFloorY, 1, 14, topFloorY, 14, carpet);
        int[] centers = {4, 11};
        for (int px : centers) {
            for (int pz : centers) {
                fillBox(primer, px - 1, bottomFloorY + 1, pz - 1, px + 1, topFloorY, pz + 1, AIR);
            }
        }
        // Fake house uncanny basement at bottomFloorY
        fillBox(primer, 1, bottomFloorY, 1, 14, bottomFloorY, 14, planks);
        fillBox(primer, 1, bottomFloorY + 1, 1, 14, bottomFloorY + 5, 14, AIR);
        for (int i = 1; i <= 14; i++) {
            fillColumn(primer, i, bottomFloorY + 1, bottomFloorY + 5, 1, brick);
            fillColumn(primer, i, bottomFloorY + 1, bottomFloorY + 5, 14, brick);
            fillColumn(primer, 1, bottomFloorY + 1, bottomFloorY + 5, i, brick);
            fillColumn(primer, 14, bottomFloorY + 1, bottomFloorY + 5, i, brick);
        }
        // Escape ladder on one pit wall + supply crate + Level 1 door
        fillColumn(primer, 3, bottomFloorY + 1, topFloorY, 3, ladder);
        set(primer, 8, bottomFloorY + 1, 8, crate);
        placeThreshold(primer, 12, bottomFloorY + 1, 8, 0);
    }

    private void placeWallCol(ChunkPrimer primer, int x, int floorY, int topY, int z,
                              IBlockState trim, IBlockState wall, IBlockState torn, long s) {
        set(primer, x, floorY + 1, z, trim);
        for (int y = floorY + 2; y <= topY; y++) {
            boolean peeled = ((hash2d(s ^ (y * 31L), x, z) & 15L) == 0L);
            set(primer, x, y, z, peeled ? torn : wall);
        }
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
