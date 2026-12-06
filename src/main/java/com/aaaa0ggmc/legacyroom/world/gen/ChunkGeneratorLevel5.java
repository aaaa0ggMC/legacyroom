package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 5 — Terror Hotel: a 15-storey 1930s Victorian horror hotel.
 *
 * Every block is a pure function of (seed, worldX, y, worldZ), so chunk borders are seamless and
 * decorations are placed against verified neighbour roles, never blind fixed coordinates.
 *
 *  - Stories 0..2  : brick boiler basement, steam pipes, valve posts, coal stores, hot grates.
 *  - Stories 3..10 : Victorian main house. A world-coordinate corridor network (strides 26/22,
 *                    coprime with 16) bounds irregular suite cells, while noise-driven double-height
 *                    grand ballrooms / atria (paired stories 3-4, 5-6, 7-8, 9-10) open a ~22-block
 *                    void with a railed brass mezzanine promenade and pillar-anchored chandeliers.
 *                    The Beverly Room is a guaranteed 32x32 double-height landmark ballroom with a
 *                    grand staircase, stage, brass rails and a hidden threshold door.
 *  - Stories 11..14: abandoned attics, stepped wood trusses, collapsed partitions, dusty crate piles.
 *
 * Vertical circulation: stair chunks on a 4-chunk lattice host an enclosed straight brass flight
 * per storey (12 rises, >= 4 blocks headroom, solid stringer, supported brass rail). Alternating
 * flight orientation keeps successive flights from sharing columns. The corridor backbone, the
 * chunk-ring promenade and guaranteed cell doorways connect every room, hall and stair landing.
 *
 * Spawn: chunk (0,0) story 4 (floor Y=64) is a bright pillared welcome foyer.
 */
public class ChunkGeneratorLevel5 extends ChunkGeneratorBackroomsBase {

    private static final int STORY_H = 12;
    private static final int STORIES = 15;
    private static final int BASE = 16;
    private static final int MAIN = 4;
    private static final double BALLROOM_THR = 0.72;

    // Column roles.
    private static final int R_OPEN = 0;
    private static final int R_WALL = 1;
    private static final int R_DOOR = 2;
    private static final int R_CORRIDOR = 3;
    private static final int R_VOID = 4;
    private static final int R_MEZZ = 5;
    private static final int R_PILLAR = 6;
    private static final int R_STAGE = 7;

    private final IBlockState brick, pipe, valve, hot, wood, paper, carpet, sconce, curtain, rail, gram, crate;

    public ChunkGeneratorLevel5(World world) {
        super(world, 0x507E10L);
        brick = state(ModBlocks.MAINTENANCE_BRICK);
        pipe = state(ModBlocks.STEAM_PIPE);
        valve = state(ModBlocks.VALVE_PIPE);
        hot = state(ModBlocks.HOT_GRATE);
        wood = state(ModBlocks.HOTEL_WOOD);
        paper = state(ModBlocks.HOTEL_WALLPAPER);
        carpet = state(ModBlocks.HOTEL_CARPET);
        sconce = state(ModBlocks.HOTEL_SCONCE);
        curtain = state(ModBlocks.VELVET_CURTAIN);
        rail = state(ModBlocks.BRASS_RAILING);
        gram = state(ModBlocks.GRAMOPHONE);
        crate = state(ModBlocks.SUPPLY_CRATE);
    }

    // ------------------------------------------------------------------
    // World-coordinate helpers (pure functions)
    // ------------------------------------------------------------------

    private long storySeed(int story) {
        return seed ^ (0x1930L * (story + 1));
    }

    private long pairSeed(int story) {
        int pair = (story - 3) / 2;
        return seed ^ (0x515151L * (pair + 1));
    }

    private static boolean isUpperOfPair(int story) {
        return ((story - 3) & 1) == 1;
    }

    private boolean isStairChunk(int cx, int cz) {
        return Math.floorMod(cx, 4) == 1 && Math.floorMod(cz, 4) == 1;
    }

    /** Corridor centre lines. X-running corridors repeat every 22 in Z; Z-running every 26 in X. */
    private int xLineCenter(int bandZ, long ss) {
        int stag = (int) Math.floorMod(BackroomsNoiseField.hash2(ss ^ 0xC01L, 0, bandZ), 5L) - 2;
        return bandZ * 22 + 8 + stag;
    }

    private int zLineCenter(int bandX, long ss) {
        int stag = (int) Math.floorMod(BackroomsNoiseField.hash2(ss ^ 0xC02L, bandX, 0), 5L) - 2;
        return bandX * 26 + 9 + stag;
    }

    private int xCorridorDist(int wz, long ss) {
        int band = Math.floorDiv(wz, 22);
        int best = 99;
        for (int b = band - 1; b <= band + 1; b++) {
            int d = Math.abs(wz - xLineCenter(b, ss));
            if (d < best) best = d;
        }
        return best;
    }

    private int zCorridorDist(int wx, long ss) {
        int band = Math.floorDiv(wx, 26);
        int best = 99;
        for (int b = band - 1; b <= band + 1; b++) {
            int d = Math.abs(wx - zLineCenter(b, ss));
            if (d < best) best = d;
        }
        return best;
    }

    private boolean onCorridor(int wx, int wz, long ss) {
        return xCorridorDist(wz, ss) <= 1 || zCorridorDist(wx, ss) <= 1;
    }

    /**
     * A room-cell perimeter wall column (distance 2 from a corridor) is a doorway when a
     * world-coordinate hash opens a 3-wide gap. Keyed on the wall line (perpendicular coordinate)
     * so all chunks along the same wall agree; spacing guarantees every cell edge has doors.
     */
    private boolean isDoorway(int wx, int wz, long ss) {
        int dx = xCorridorDist(wz, ss);
        int dz = zCorridorDist(wx, ss);
        if (dx == 2 && dx <= dz) {
            int seg = Math.floorDiv(wx, 7);
            long h = BackroomsNoiseField.hash2(ss ^ 0xD00AL, seg, wz);
            int doorCentre = seg * 7 + 1 + (int) Math.floorMod(h >>> 8, 5L);
            return Math.abs(wx - doorCentre) <= 1;
        }
        if (dz == 2) {
            int seg = Math.floorDiv(wz, 7);
            long h = BackroomsNoiseField.hash2(ss ^ 0xD00BL, wx, seg);
            int doorCentre = seg * 7 + 1 + (int) Math.floorMod(h >>> 8, 5L);
            return Math.abs(wz - doorCentre) <= 1;
        }
        return false;
    }

    private double openness(long ps, int wx, int wz) {
        return BackroomsNoiseField.warpedFbm2d(ps, wx, wz, 0.011, 0.5);
    }

    private boolean ballroom(long ps, int wx, int wz) {
        return openness(ps, wx, wz) > BALLROOM_THR;
    }

    /** Beverly landmark 32x32 rect for the macro cell containing (wx,wz); null when outside. */
    private int[] beverlyRect(int wx, int wz) {
        int cx = Math.floorDiv(wx, 16);
        int cz = Math.floorDiv(wz, 16);
        int gx = Math.floorDiv(cx, 7);
        int gz = Math.floorDiv(cz, 7);
        long h = hash2d(seed ^ (505L * 0x9E3779B97F4A7C15L), gx, gz);
        int ax = gx * 7 + (int) Math.floorMod(h, 7L);
        int az = gz * 7 + (int) Math.floorMod(h >>> 16, 7L);
        int x0 = ax * 16, z0 = az * 16, x1 = x0 + 31, z1 = z0 + 31;
        if (wx >= x0 && wx <= x1 && wz >= z0 && wz <= z1) {
            return new int[]{x0, z0, x1, z1};
        }
        return null;
    }

    /** 4-wide, 3-high passage on every chunk border so all chunks connect to all 4 neighbours. */
    private static boolean borderPassage(int wx, int wz) {
        int lx = Math.floorMod(wx, 16);
        int lz = Math.floorMod(wz, 16);
        if (lx == 0 || lx == 15) {
            return lz >= 6 && lz <= 9;
        }
        if (lz == 0 || lz == 15) {
            return lx >= 6 && lx <= 9;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Column role resolution (pure world-coordinate function)
    // ------------------------------------------------------------------

    private int role(int story, int wx, int wz) {
        int lx = Math.floorMod(wx, 16);
        int lz = Math.floorMod(wz, 16);
        boolean ring = lx == 1 || lx == 14 || lz == 1 || lz == 14;
        if (borderPassage(wx, wz)) return R_DOOR;

        long ss = storySeed(story);

        // Spawn foyer: chunk (0,0), main storey — always open and bright.
        if (story == MAIN && Math.floorDiv(wx, 16) == 0 && Math.floorDiv(wz, 16) == 0) {
            return R_OPEN;
        }

        if (story >= 3 && story <= 10) {
            long ps = pairSeed(story);
            boolean upper = isUpperOfPair(story);
            int[] bev = (story == 3 || story == 4) ? beverlyRect(wx, wz) : null;
            if (bev != null) {
                int inset = Math.min(Math.min(wx - bev[0], bev[2] - wx), Math.min(wz - bev[1], bev[3] - wz));
                if (inset == 0) {
                    if (Math.abs(wx - (bev[0] + 15)) <= 2 || Math.abs(wz - (bev[1] + 15)) <= 2) return R_DOOR;
                    return R_WALL;
                }
                if (!upper) {
                    if (wz >= bev[3] - 6 && wz <= bev[3] - 2 && wx >= bev[0] + 10 && wx <= bev[2] - 10) return R_STAGE;
                    if (wz >= bev[1] + 4 && wz <= bev[1] + 5 && wx >= bev[0] + 2 && wx <= bev[0] + 13) return R_PILLAR;
                    return R_OPEN;
                }
                boolean nearEdge = inset <= 2 || lx <= 2 || lx >= 13 || lz <= 2 || lz >= 13;
                if (nearEdge) return R_MEZZ;
                if (wz >= bev[1] + 4 && wz <= bev[1] + 5 && wx >= bev[0] + 2 && wx <= bev[0] + 13) return R_OPEN;
                return R_VOID;
            }
            if (ballroom(ps, wx, wz)) {
                if (BackroomsNoiseField.isIrregularPillar(ps, wx, wz, 0.8)) return R_PILLAR;
                if (!upper) return R_OPEN;
                boolean nearEdge = lx <= 2 || lx >= 13 || lz <= 2 || lz >= 13;
                if (nearEdge) return R_MEZZ;
                if (!ballroom(ps, wx + 2, wz) || !ballroom(ps, wx - 2, wz)
                        || !ballroom(ps, wx, wz + 2) || !ballroom(ps, wx, wz - 2)) return R_MEZZ;
                return R_VOID;
            }
        }

        if (ring) return R_OPEN;
        if (onCorridor(wx, wz, ss)) return R_CORRIDOR;
        int d = Math.min(xCorridorDist(wz, ss), zCorridorDist(wx, ss));
        if (d == 2) {
            return isDoorway(wx, wz, ss) ? R_DOOR : R_WALL;
        }
        return R_OPEN;
    }

    private static boolean solidRole(int r) {
        return r == R_WALL || r == R_PILLAR;
    }

    private static boolean openRole(int r) {
        return r == R_OPEN || r == R_CORRIDOR || r == R_MEZZ || r == R_STAGE || r == R_DOOR;
    }

    private static int roleAt(int[][] roles, int x, int z) {
        if (x < 0 || x > 15 || z < 0 || z > 15) return R_OPEN;
        return roles[x][z];
    }

    private static boolean wallNeighbour(int[][] roles, int x, int z) {
        return solidRole(roleAt(roles, x - 1, z)) || solidRole(roleAt(roles, x + 1, z))
                || solidRole(roleAt(roles, x, z - 1)) || solidRole(roleAt(roles, x, z + 1));
    }

    /**
     * Reserved stair shafts: two fixed straight-flight shafts (z 2..5 and z 9..12, x 1..14).
     * Even storeys use the lower-z shaft, odd storeys the upper-z shaft, so successive flights
     * never share columns and never bury each other's headroom or treads.
     */
    private static boolean stairFootprint(int x, int z) {
        return x >= 1 && x <= 14 && ((z >= 2 && z <= 5) || (z >= 9 && z <= 12));
    }

    private static int shaftTreadZ(int story) {
        return (story & 1) == 0 ? 3 : 10;
    }

    // ------------------------------------------------------------------
    // Terrain construction
    // ------------------------------------------------------------------

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;
        boolean stairs = isStairChunk(chunkX, chunkZ);
        int[][] roles = new int[16][16];
        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE + story * STORY_H;
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    roles[x][z] = role(story, wx0 + x, wz0 + z);
                }
            }
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    buildColumn(primer, story, floorY, x, z, wx0 + x, wz0 + z, roles[x][z]);
                }
            }
            decorateStory(primer, story, floorY, chunkX, chunkZ, roles, stairs);
        }
        // Vertical connectors after all storeys exist (never buried by later floors).
        if (stairs) {
            for (int story = 0; story < STORIES; story++) {
                brassFlight(primer, story);
            }
            stairCap(primer);
        }
        int[] bev = beverlyRect(wx0 + 8, wz0 + 8);
        if (bev != null && !stairs && wx0 == bev[0] && wz0 == bev[1]) {
            beverlyStair(primer, bev);
        }
        if (chunkX == 0 && chunkZ == 0) {
            spawnFoyer(primer);
        }
        // Defensive repair: any prop/deco undercut by later carving is removed, never left floating.
        repairFloating(primer);
    }

    /** Remove any dry prop / wall deco left without support after all passes (mirrors Level 1 repair). */
    private void repairFloating(ChunkPrimer primer) {
        for (int y = 1; y <= 254; y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    IBlockState st = primer.getBlockState(x, y, z);
                    net.minecraft.block.Block b = st.getBlock();
                    if (b == ModBlocks.SUPPLY_CRATE || b == ModBlocks.GRAMOPHONE || b == ModBlocks.BRASS_RAILING) {
                        IBlockState below = primer.getBlockState(x, y - 1, z);
                        if (below.getBlock() == net.minecraft.init.Blocks.AIR) {
                            set(primer, x, y, z, AIR);
                        }
                    } else if (b == ModBlocks.HOTEL_SCONCE || b == ModBlocks.EXIT_SIGN) {
                        boolean attached = primer.getBlockState(x, y + 1, z).getBlock() != net.minecraft.init.Blocks.AIR
                                || primer.getBlockState(x, y - 1, z).getBlock() != net.minecraft.init.Blocks.AIR;
                        if (!attached) {
                            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                                int nx = x + d[0], nz = z + d[1];
                                if (nx >= 0 && nx <= 15 && nz >= 0 && nz <= 15
                                        && primer.getBlockState(nx, y, nz).getBlock() != net.minecraft.init.Blocks.AIR) {
                                    attached = true;
                                    break;
                                }
                            }
                        }
                        if (!attached) {
                            set(primer, x, y, z, AIR);
                        }
                    }
                }
            }
        }
    }

    private void buildColumn(ChunkPrimer primer, int story, int floorY, int x, int z, int wx, int wz, int r) {
        int ceil = floorY + STORY_H - 1;
        boolean basement = story <= 2;
        boolean attic = story >= 11;
        IBlockState wallMat = basement ? brick : paper;
        IBlockState floorMat = basement ? brick : carpet;
        IBlockState ceilMat = basement ? brick : wood;

        if (r == R_VOID) {
            fillBox(primer, x, floorY, z, x, ceil, z, AIR);
            return;
        }
        set(primer, x, floorY, z, r == R_STAGE ? wood : floorMat);
        if (r == R_WALL) {
            fillColumn(primer, x, floorY + 1, ceil, z, wallMat);
            return;
        }
        if (r == R_PILLAR) {
            fillColumn(primer, x, floorY + 1, ceil, z, wood);
            return;
        }
        fillColumn(primer, x, floorY + 1, ceil - 1, z, AIR);
        boolean openAbove = false;
        if (story >= 3 && story <= 9 && !isUpperOfPair(story)) {
            openAbove = role(story + 1, wx, wz) == R_VOID;
        }
        if (!openAbove) {
            set(primer, x, ceil, z, ceilMat);
        }
        if (r == R_STAGE) {
            set(primer, x, floorY + 1, z, wood);
        }
        if (basement && r == R_CORRIDOR) {
            boolean edgeCol = x == 0 || x == 15 || z == 0 || z == 15;
            long ss = storySeed(story);
            if (!edgeCol && xCorridorDist(wz, ss) <= 1 && zCorridorDist(wx, ss) > 1) {
                if (Math.floorMod(wx, 4) == 0) set(primer, x, floorY + 5, z, pipe);
                if (Math.floorMod(wx, 7) == 3) set(primer, x, floorY + 6, z, valve);
            } else if (!edgeCol && zCorridorDist(wx, ss) <= 1) {
                if (Math.floorMod(wz, 4) == 0) set(primer, x, floorY + 5, z, pipe);
                if (Math.floorMod(wz, 7) == 3) set(primer, x, floorY + 6, z, valve);
            }
        }
        if (attic && (r == R_OPEN || r == R_CORRIDOR)) {
            int truss = Math.floorMod(wx + wz, 9);
            if (truss == 0) set(primer, x, ceil - 1, z, wood);
            else if (truss == 1 || truss == 8) set(primer, x, ceil - 2, z, wood);
        }
    }

    // ------------------------------------------------------------------
    // Decoration pass — every placement verified against neighbour roles
    // ------------------------------------------------------------------

    private void decorateStory(ChunkPrimer primer, int story, int floorY, int cx, int cz, int[][] roles, boolean stairs) {
        long ss = storySeed(story);
        boolean basement = story <= 2;
        boolean attic = story >= 11;
        boolean main = story >= 3 && story <= 10;
        boolean upper = main && isUpperOfPair(story);
        // Reserve the Beverly grand-stair strip in the anchor chunk (built after all storeys).
        int[] bevA = beverlyRect((cx << 4) + 8, (cz << 4) + 8);
        boolean bevStair = !stairs && (story == 3 || story == 4)
                && bevA != null && (cx << 4) == bevA[0] && (cz << 4) == bevA[1];
        for (int x = 1; x <= 14; x++) {
            for (int z = 1; z <= 14; z++) {
                int wx = (cx << 4) + x, wz = (cz << 4) + z;
                int r = roles[x][z];
                if (stairs && stairFootprint(x, z)) continue;
                if (bevStair && x >= 1 && x <= 14 && z >= 3 && z <= 6) continue;
                boolean nearShaft = stairs && (stairFootprint(x - 1, z) || stairFootprint(x + 1, z)
                        || stairFootprint(x, z - 1) || stairFootprint(x, z + 1));
                long h = BackroomsNoiseField.hash3(ss, wx, story, wz);
                if (r == R_MEZZ) {
                    boolean voidEdge = roleAt(roles, x - 1, z) == R_VOID || roleAt(roles, x + 1, z) == R_VOID
                            || roleAt(roles, x, z - 1) == R_VOID || roleAt(roles, x, z + 1) == R_VOID;
                    if (voidEdge) {
                        set(primer, x, floorY + 1, z, rail);
                    } else if ((h & 31L) == 0L && wallNeighbour(roles, x, z)) {
                        set(primer, x, floorY + 3, z, sconce);
                    }
                    continue;
                }
                if (r == R_STAGE) {
                    if ((h & 7L) == 0L) set(primer, x, floorY + 2, z, gram);
                    continue;
                }
                if (r != R_OPEN && r != R_CORRIDOR) continue;
                boolean ring = x == 1 || x == 14 || z == 1 || z == 14;
                if (basement) {
                    if ((h & 15L) == 0L && wallNeighbour(roles, x, z)) {
                        set(primer, x, floorY + 1, z, crate);
                    } else if ((h & 63L) == 7L && r == R_CORRIDOR) {
                        set(primer, x, floorY, z, hot);
                    } else if ((h & 31L) == 3L && wallNeighbour(roles, x, z)) {
                        set(primer, x, floorY + 3, z, sconce);
                    }
                    continue;
                }
                if (attic) {
                    if ((h & 15L) == 0L && wallNeighbour(roles, x, z)) {
                        set(primer, x, floorY + 1, z, crate);
                        if ((h & 64L) != 0L) set(primer, x, floorY + 2, z, crate);
                    } else if ((h & 31L) == 5L && wallNeighbour(roles, x, z)) {
                        set(primer, x, floorY + 3, z, sconce);
                    } else if ((h & 31L) == 9L && !ring && !nearShaft && wallNeighbour(roles, x, z)) {
                        for (int y = floorY + 1; y <= floorY + STORY_H - 2; y++) set(primer, x, y, z, curtain);
                    }
                    continue;
                }
                if (upper) continue;
                if (r == R_CORRIDOR) {
                    if ((h & 7L) == 0L && wallNeighbour(roles, x, z)) {
                        set(primer, x, floorY + 3, z, sconce);
                    } else if ((h & 15L) == 5L && !ring && !nearShaft && wallNeighbour(roles, x, z)) {
                        for (int y = floorY + 1; y <= floorY + STORY_H - 2; y++) set(primer, x, y, z, curtain);
                    }
                    continue;
                }
                if ((h & 31L) == 0L && wallNeighbour(roles, x, z)) {
                    set(primer, x, floorY + 1, z, gram);
                } else if ((h & 31L) == 2L && wallNeighbour(roles, x, z)) {
                    set(primer, x, floorY + 1, z, crate);
                } else if ((h & 15L) == 4L && !nearShaft && wallNeighbour(roles, x, z)) {
                    for (int y = floorY + 1; y <= floorY + STORY_H - 2; y++) set(primer, x, y, z, curtain);
                } else if ((h & 15L) == 6L && wallNeighbour(roles, x, z)) {
                    set(primer, x, floorY + 3, z, sconce);
                }
            }
        }
        // Threshold doors in verified doorway columns with open cells on both sides.
        if (main || attic) {
            for (int x = 2; x <= 13; x++) {
                for (int z = 2; z <= 13; z++) {
                    if (roles[x][z] != R_DOOR) continue;
                    if (stairs && stairFootprint(x, z)) continue;
                    int wx = (cx << 4) + x, wz = (cz << 4) + z;
                    long h = BackroomsNoiseField.hash3(ss ^ 0x7E5L, wx, story, wz);
                    if ((h & 63L) != 0L) continue;
                    boolean throughX = openRole(roleAt(roles, x - 1, z)) && openRole(roleAt(roles, x + 1, z));
                    boolean throughZ = openRole(roleAt(roles, x, z - 1)) && openRole(roleAt(roles, x, z + 1));
                    if (!throughX && !throughZ) continue;
                    placeThreshold(primer, x, floorY + 1, z, (int) ((h >>> 6) & 1L));
                }
            }
        }
        // Chandeliers in noise ballrooms: wood post from ceiling down, sconce at its base (anchored).
        if (main && !upper) {
            long ps = pairSeed(story);
            int[] bev = beverlyRect((cx << 4) + 8, (cz << 4) + 8);
            if (bev == null && ballroom(ps, (cx << 4) + 8, (cz << 4) + 8)) {
                for (int x = 3; x <= 12; x += 3) {
                    for (int z = 3; z <= 12; z += 3) {
                        if (roles[x][z] != R_OPEN) continue;
                        if (stairs && stairFootprint(x, z)) continue;
                        if (BackroomsNoiseField.hash3(ps ^ 0xC4AL, (cx << 4) + x, story, (cz << 4) + z) % 5L != 0L) continue;
                        int top = floorY + STORY_H - 2;
                        fillColumn(primer, x, top - 3, top, z, wood);
                        set(primer, x, top - 4, z, sconce);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Enclosed straight brass flight (12 rises, >=4 headroom, no floating parts)
    // ------------------------------------------------------------------

    /**
     * Enclosed straight brass flight, 12 rises, along +X. Treads at z = tz..tz+1, x = 2..13,
     * y = floorY+1+i (i = 0..11); the top tread sits ON the next storey floor. Every tread rests
     * on a solid wood riser; wood enclosure walls at tz-1 / tz+2 carry a supported brass rail one
     * block above each tread. Per-tread headroom clearing (y+1..y+4) punches the next storey slab
     * above the upper treads, so the flight is never sealed. Even/odd storeys use different z
     * shafts, so flights never collide. The player exits at x=14 onto the chunk-ring promenade.
     */
    private void brassFlight(ChunkPrimer primer, int story) {
        int floorY = BASE + story * STORY_H;
        int ceil = floorY + STORY_H - 1;
        int tz = shaftTreadZ(story);
        // Clear the shaft volume within this storey band.
        for (int x = 1; x <= 14; x++) {
            for (int z = tz - 1; z <= tz + 2; z++) {
                fillColumn(primer, x, floorY + 1, ceil, z, AIR);
            }
        }
        for (int i = 0; i < STORY_H; i++) {
            int x = 2 + i;
            int treadY = floorY + 1 + i;
            for (int z = tz; z <= tz + 1; z++) {
                fillColumn(primer, x, floorY, treadY - 1, z, wood);
                set(primer, x, treadY, z, carpet);
                // Headroom: may punch into the next storey slab for the upper treads.
                fillColumn(primer, x, treadY + 1, treadY + 4, z, AIR);
            }
            for (int z = tz - 1; z <= tz + 2; z++) {
                if (z == tz || z == tz + 1) continue;
                fillColumn(primer, x, floorY, treadY, z, wood);
                set(primer, x, treadY + 1, z, rail);
                fillColumn(primer, x, treadY + 2, treadY + 4, z, AIR);
            }
        }
        // Bottom mouth (x 1..2) opens to the ring at x=1; landing at x=14 is the ring promenade.
        for (int z = tz - 1; z <= tz + 2; z++) {
            set(primer, 1, floorY, z, carpet);
            fillColumn(primer, 1, floorY + 1, floorY + 3, z, AIR);
            set(primer, 14, floorY + STORY_H, z, carpet);
            fillColumn(primer, 14, floorY + STORY_H + 1, floorY + STORY_H + 3, z, AIR);
        }
        // Sconces anchored to the enclosure wall exterior, beside the flight.
        for (int x = 3; x <= 12; x += 3) {
            set(primer, x, floorY + 3, tz - 2, sconce);
        }
    }

    /** Roof pavilion above the top flight: railed landing, corner post, anchored sconce.
     *  Only x 13..14 so the top flight's treads (x 11/12) keep their punched headroom. */
    private void stairCap(ChunkPrimer primer) {
        int y = BASE + STORIES * STORY_H; // 196
        if (y > 250) return;
        int tz = shaftTreadZ(STORIES - 1);
        for (int x = 13; x <= 14; x++) {
            for (int z = tz - 1; z <= tz + 2; z++) {
                set(primer, x, y, z, carpet);
                fillColumn(primer, x, y + 1, y + 3, z, AIR);
            }
        }
        for (int x = 13; x <= 14; x++) {
            for (int z = tz - 1; z <= tz + 2; z++) {
                boolean edge = x == 14 || z == tz - 1 || z == tz + 2;
                if (!edge) continue;
                set(primer, x, y + 1, z, wood);
                set(primer, x, y + 2, z, rail);
            }
        }
        fillColumn(primer, 14, y + 1, y + 3, tz - 1, wood);
        set(primer, 13, y + 2, tz - 1, sconce);
    }

    /**
     * Beverly grand staircase: 12 rises along +X inside the lower hall, arriving at the mezzanine
     * opening. Local frame of the anchor chunk (bev[0], bev[1]): treads x 2..13, z 4..5; wood
     * newels at z 3 and 6 carry a supported brass rail. Per-tread headroom punches the mezzanine
     * slab above the upper treads; the top tread lands on the mezzanine opening strip.
     */
    private void beverlyStair(ChunkPrimer primer, int[] bev) {
        int floorY = BASE + 3 * STORY_H;
        for (int i = 0; i < STORY_H; i++) {
            int lx = 2 + i;
            int treadY = floorY + 1 + i;
            for (int lz = 4; lz <= 5; lz++) {
                fillColumn(primer, lx, floorY, treadY - 1, lz, wood);
                set(primer, lx, treadY, lz, carpet);
                fillColumn(primer, lx, treadY + 1, treadY + 4, lz, AIR);
            }
            for (int lz = 3; lz <= 6; lz += 3) {
                fillColumn(primer, lx, floorY, treadY, lz, wood);
                set(primer, lx, treadY + 1, lz, rail);
                fillColumn(primer, lx, treadY + 2, treadY + 4, lz, AIR);
            }
        }
        for (int lz = 3; lz <= 6; lz++) {
            set(primer, 1, floorY, lz, carpet);
            fillColumn(primer, 1, floorY + 1, floorY + 3, lz, AIR);
            set(primer, 14, floorY + STORY_H, lz, carpet);
            fillColumn(primer, 14, floorY + STORY_H + 1, floorY + STORY_H + 3, lz, AIR);
        }
    }

    /** Spawn: bright pillared welcome foyer at chunk (0,0) story 4, floor Y=64. */
    private void spawnFoyer(ChunkPrimer primer) {
        int floorY = BASE + MAIN * STORY_H;
        fillBox(primer, 1, floorY, 1, 14, floorY, 14, carpet);
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 5, 14, AIR);
        // Four wood pillars with anchored sconces; central reception clear for the spawn point.
        int[][] posts = {{3, 3}, {12, 3}, {3, 12}, {12, 12}};
        for (int[] p : posts) {
            fillColumn(primer, p[0], floorY + 1, floorY + 6, p[1], wood);
            set(primer, p[0] + (p[0] < 8 ? 1 : -1), floorY + 3, p[1], sconce);
        }
        set(primer, 8, floorY, 8, carpet);
        set(primer, 8, floorY + 1, 8, AIR);
        set(primer, 8, floorY + 2, 8, AIR);
        set(primer, 8, floorY + 3, 8, AIR);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
