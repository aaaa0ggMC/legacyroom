package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 94 — Motion. A dreamcore stop-motion diorama:
 *
 * - Continuous multi-octave plastic hills (pure world-coordinate noise, no chunk cliffs).
 * - Pastel ghost towns blended into the hills with smoothstep weight fields, winding
 *   lamp-lit boulevards, and 5 distinct building styles (gable cottage, uncanny tall
 *   townhouse, climbable clock tower, arch arcade court, toy-fence garden).
 * - Every building sits on a real foundation filled down to the terrain, with a
 *   graded 2-wide porch and steps so doors are never buried and floors never float.
 * - Grand uncanny plaza: concentric pastel paving, colonnades, sealed mirror pools,
 *   glass gazebo and abstract sculptures.
 * - Monumental surreal staircases: 4-wide solid stepped masses on plaster arch
 *   colonnades, parapets + lamp posts, crowned by a lone sky arch (sometimes a threshold).
 * - Monumental floating transparent castle: full-chunk white + glass citadel with four
 *   spires, a glass dome hall, treasure vault and threshold door, reached by a wide
 *   2-lane spiral stair of light (every rise exactly 1, glass rails, headroom >= 4).
 * - Exact safe spawn at (8, 72, 8) on a smooth Y=71 platform.
 *
 * All layout is a pure function of (seed, worldX, worldZ) so cross-chunk structures
 * (roads, towns, castle) stitch seamlessly at chunk borders.
 */
public class ChunkGeneratorLevel94 extends ChunkGeneratorBackroomsBase {

    /** Spiral stair tower: 3 laps x 16 cells = 48 rises of exactly 1 each. */
    private static final int CASTLE_SPIRAL_STEPS = 48;

    public ChunkGeneratorLevel94(World world) {
        super(world, 0x94D0EAL);
    }

    // ------------------------------------------------------------------
    // Continuous world-coordinate fields (pure, chunk independent)
    // ------------------------------------------------------------------

    /** Raw rolling plastic-hill height in [62, 84], smooth at every world scale. */
    static double hillHeight(long seed, int wx, int wz) {
        double broad = fbm2d(seed ^ 0x94A0L, wx * 0.013, wz * 0.013);
        double roll = fbm2d(seed ^ 0x94B1L, wx * 0.037 + 7.3, wz * 0.037 - 4.1);
        double soft = valueNoise2d(seed ^ 0x94C2L, wx * 0.07, wz * 0.07);
        double v = broad * 0.60 + roll * 0.30 + soft * 0.10;
        return 62.0 + v * 22.0;
    }

    static double smooth01(double t) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= 1.0) {
            return 1.0;
        }
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Smooth [0,1] town weight: pastel ghost towns melt into the hills instead of
     * cutting cliffs. A starter town is anchored east of spawn so the spawn vista
     * always faces a colorful dreamcore town.
     */
    static double townPad(long seed, int wx, int wz) {
        double n = fbm2d(seed ^ 0x70A11L, wx * 0.0085, wz * 0.0085);
        double pad = smooth01((n - 0.58) / 0.16);
        double dx = wx - 40.0;
        double dz = wz - 8.0;
        double anchor = smooth01((30.0 - Math.sqrt(dx * dx + dz * dz)) / 14.0);
        return Math.max(pad, anchor);
    }

    /** Winding 3-wide boulevards on a 40-block world grid, bent by continuous noise. */
    static boolean roadMask(long seed, int wx, int wz) {
        int dx = wx - 8;
        int dz = wz - 8;
        if (dx * dx + dz * dz < 144) {
            return false; // keep the spawn platform pristine
        }
        int rx = Math.floorMod(wx, 40);
        int rz = Math.floorMod(wz, 40);
        double bendX = (valueNoise2d(seed ^ 0x52D1L, 3.7, wz * 0.045) - 0.5) * 6.0;
        double bendZ = (valueNoise2d(seed ^ 0x52D2L, wx * 0.045, 9.1) - 0.5) * 6.0;
        boolean vertical = Math.abs(rx - 20 + bendX) <= 1.6;
        boolean horizontal = Math.abs(rz - 20 + bendZ) <= 1.6;
        return vertical || horizontal;
    }

    /** Base surface before castle plateaus: hills + smooth town plateau + spawn platform. */
    static int baseSurfaceY(long seed, int wx, int wz) {
        double h = hillHeight(seed, wx, wz);
        double pad = townPad(seed, wx, wz);
        if (pad > 0.0) {
            h += (70.0 - h) * pad;
        }
        double dx = wx - 8.0;
        double dz = wz - 8.0;
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d < 18.0) {
            h += (71.0 - h) * smooth01((18.0 - d) / 10.0);
        }
        int y = (int) Math.round(h);
        if (y < 60) {
            y = 60;
        }
        if (y > 86) {
            y = 86;
        }
        return y;
    }

    /**
     * Nearest floating-castle landmark center for a world column (pure function).
     * Returns {centerX, centerZ, chebyshevDistance}. The plateau is graded by a
     * distance field (below) so it is provably 1-Lipschitz and never cuts a cliff.
     */
    static double[] castleField(long seed, int wx, int wz) {
        int sgx = Math.floorDiv(wx, 128);
        int sgz = Math.floorDiv(wz, 128);
        double bestD2 = Double.MAX_VALUE;
        int bestX = 0;
        int bestZ = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gx = sgx + dx;
                int gz = sgz + dz;
                long h = hash2d(seed ^ (940L * 0x9E3779B97F4A7C15L), gx, gz);
                int tx = gx * 8 + (int) Math.floorMod(h, 8L);
                int tz = gz * 8 + (int) Math.floorMod(h >>> 16, 8L);
                if (tx == 0 && tz == 0) {
                    continue; // spawn chunk is reserved
                }
                int cx = tx * 16 + 8;
                int cz = tz * 16 + 8;
                double ddx = wx - cx;
                double ddz = wz - cz;
                double d2 = ddx * ddx + ddz * ddz;
                if (d2 < bestD2) {
                    bestD2 = d2;
                    bestX = cx;
                    bestZ = cz;
                }
            }
        }
        int dist = Math.max(Math.abs(wx - bestX), Math.abs(wz - bestZ));
        return new double[]{bestX, bestZ, dist};
    }

    /**
     * Final continuous surface: base hills + castle plateau graded by a Chebyshev
     * distance field. Inside radius R the ground is flat at the court height; outside
     * it ramps toward the natural hill at exactly one block per step (clamped to the
     * hill), which is provably 1-Lipschitz so there are no cliffs, even at chunk seams.
     */
    static int surfaceY(long seed, int wx, int wz) {
        int base = baseSurfaceY(seed, wx, wz);
        double[] cf = castleField(seed, wx, wz);
        int dist = (int) cf[2];
        int R = 13;
        int y;
        if (dist > R + 24) {
            y = base; // far from any castle: pure hills
        } else {
            int courtY = baseSurfaceY(seed, (int) cf[0], (int) cf[1]);
            if (dist <= R) {
                y = courtY;
            } else if (courtY >= base) {
                y = Math.max(base, courtY - (dist - R));
            } else {
                y = Math.min(base, courtY + (dist - R));
            }
        }
        if (y < 60) {
            y = 60;
        }
        if (y > 86) {
            y = 86;
        }
        return y;
    }

    // ------------------------------------------------------------------
    // Terrain + feature orchestration
    // ------------------------------------------------------------------

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int[][] height = new int[16][16];
        double[][] pad = new double[16][16];
        boolean[][] road = new boolean[16][16];
        IBlockState grass = state(ModBlocks.PLASTIC_GRASS);
        IBlockState stone = Blocks.STONE.getDefaultState();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                pad[x][z] = townPad(seed, wx, wz);
                road[x][z] = roadMask(seed, wx, wz);
                int y = surfaceY(seed, wx, wz);
                height[x][z] = y;
                fillColumn(primer, x, 1, Math.max(1, y - 3), z, stone);
                fillColumn(primer, x, Math.max(1, y - 2), y, z, grass);
            }
        }

        boolean castle = isLandmarkChunk(seed, chunkX, chunkZ, 8, 940) && !(chunkX == 0 && chunkZ == 0);

        // Winding boulevards (continuous across chunks).
        IBlockState path = state(ModBlocks.DREAM_PLASTER);
        IBlockState accent = state(ModBlocks.PASTEL_WALL_YELLOW);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (road[x][z]) {
                    int wx = wx0 + x;
                    int wz = wz0 + z;
                    set(primer, x, height[x][z], z, ((wx + wz) % 7 == 0) ? accent : path);
                }
            }
        }
        // Boulevard lamp posts on the shoulder (offset from the walk lanes).
        for (int x = 1; x < 15; x++) {
            for (int z = 1; z < 15; z++) {
                if (road[x][z] || castle || pad[x][z] > 0.5) {
                    continue;
                }
                boolean shoulder = road[x - 1][z] || road[x + 1][z] || road[x][z - 1] || road[x][z + 1];
                if (shoulder && chance(seed ^ 0x1A3L, wx0 + x, wz0 + z, 11, 0.08f)) {
                    int y = height[x][z];
                    fillColumn(primer, x, y + 1, y + 2, z, state(ModBlocks.DREAM_PLASTER));
                    set(primer, x, y + 3, z, state(ModBlocks.DREAM_LAMP));
                }
            }
        }

        // Sparse hills decor (placed before structures so buildings cleanly overwrite).
        if (!castle) {
            hillDecor(primer, height, wx0, wz0, pad, road);
        }

        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 96, 4);
        if (castle) {
            buildCastle(primer, height, wx0, wz0);
        } else {
            if (zone == 2) {
                plazaDecor(primer, height, wx0, wz0, road);
                if (isLandmarkChunk(seed, chunkX, chunkZ, 4, 941)) {
                    mirrorPool(primer, height, wx0, wz0);
                }
            } else if (zone == 3 && isLandmarkChunk(seed, chunkX, chunkZ, 5, 942)) {
                monumentalStair(primer, height, wx0, wz0);
            }
            // Ghost town lots (cross-chunk deterministic, foundations + porches).
            for (int gx = (wx0 - 20) >> 4; gx <= (wx0 + 15) >> 4; gx++) {
                for (int gz = (wz0 - 20) >> 4; gz <= (wz0 + 15) >> 4; gz++) {
                    buildLotIfPresent(primer, height, gx, gz, wx0, wz0);
                }
            }
        }

        // Exact safe spawn platform at (8, 72, 8).
        if (chunkX == 0 && chunkZ == 0) {
            fillBox(primer, 5, 72, 5, 11, 80, 11, AIR);
            for (int i = 5; i <= 11; i++) {
                set(primer, i, 71, 5, state(ModBlocks.PASTEL_WALL_BLUE));
                set(primer, i, 71, 11, state(ModBlocks.PASTEL_WALL_BLUE));
                set(primer, 5, 71, i, state(ModBlocks.PASTEL_WALL_BLUE));
                set(primer, 11, 71, i, state(ModBlocks.PASTEL_WALL_BLUE));
            }
            fillBox(primer, 6, 71, 6, 10, 71, 10, grass);
        }
    }

    private void hillDecor(ChunkPrimer primer, int[][] height, int wx0, int wz0,
                           double[][] pad, boolean[][] road) {
        IBlockState fence = state(ModBlocks.TOY_FENCE);
        IBlockState lamp = state(ModBlocks.DREAM_LAMP);
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        for (int x = 1; x <= 14; x++) {
            for (int z = 1; z <= 14; z++) {
                if (road[x][z] || pad[x][z] > 0.55) {
                    continue;
                }
                int wx = wx0 + x;
                int wz = wz0 + z;
                boolean ridge = height[x][z] >= height[x - 1][z]
                        && height[x][z] >= height[x + 1][z]
                        && height[x][z] >= height[x][z - 1]
                        && height[x][z] >= height[x][z + 1]
                        && height[x][z] > 74
                        && chance(seed, wx, wz, 94, 0.05f);
                if (ridge) {
                    fillColumn(primer, x, height[x][z] + 1, height[x][z] + 3, z, plaster);
                    set(primer, x, height[x][z] + 4, z, lamp);
                    continue;
                }
                double fenceN = fbm2d(seed ^ 0xFE11CEL, wx * 0.06, wz * 0.06);
                if (fenceN > 0.68 && fenceN < 0.78 && ((wx + wz) & 1) == 0
                        && chance(seed, wx, wz, 95, 0.35f)) {
                    set(primer, x, height[x][z] + 1, z, fence);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Foundation / porch helpers (no floating floors, no buried doors)
    // ------------------------------------------------------------------

    /**
     * Graded lot: fills foundations down to terrain where the floor is above ground,
     * cuts hillside where the floor is below ground, and records the new flat height.
     */
    private void groundLot(ChunkPrimer primer, int[][] height, int x0, int z0, int x1, int z1,
                           int floor, IBlockState base) {
        for (int x = Math.max(0, x0); x <= Math.min(15, x1); x++) {
            for (int z = Math.max(0, z0); z <= Math.min(15, z1); z++) {
                int g = height[x][z];
                if (g < floor) {
                    fillColumn(primer, x, g, floor, z, base);
                } else if (g > floor) {
                    fillColumn(primer, x, floor + 1, g, z, AIR);
                    set(primer, x, floor, z, base);
                } else {
                    set(primer, x, floor, z, base);
                }
                height[x][z] = floor;
            }
        }
    }

    /**
     * Floor height sampled over the world-space lot center plus the outward porch
     * strip (deterministic across chunks). Averaging keeps cut/fill depths bounded
     * so no building floats and no door is buried, even on rolling hills.
     */
    private static int worldLotFloor(long seed, int ax, int az, int w, int d, int dir) {
        long sum = 0;
        int count = 0;
        int cx = ax + w / 2;
        int cz = az + d / 2;
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                sum += surfaceY(seed, x, z);
                count++;
            }
        }
        int dx = dir == 0 ? 1 : (dir == 1 ? -1 : 0);
        int dz = dir == 2 ? 1 : (dir == 3 ? -1 : 0);
        int doorX = dir == 0 ? ax + w - 1 : (dir == 1 ? ax : cx);
        int doorZ = dir == 2 ? az + d - 1 : (dir == 3 ? az : cz);
        for (int k = 1; k <= 4; k++) {
            sum += surfaceY(seed, doorX + dx * k, doorZ + dz * k);
            count++;
        }
        return (int) Math.round(sum / (double) count);
    }

    /**
     * 2-wide porch outside a door plus graded steps down to the hillside, always with
     * clean air above. dir: 0=+x, 1=-x, 2=+z, 3=-z (outward from the door wall).
     */
    private void porch(ChunkPrimer primer, int[][] height, int doorX, int doorZ, int dir, int floor) {
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        int dx = dir == 0 ? 1 : (dir == 1 ? -1 : 0);
        int dz = dir == 2 ? 1 : (dir == 3 ? -1 : 0);
        int px = dz != 0 ? 1 : 0;
        int pz = dx != 0 ? 1 : 0;
        for (int depth = 1; depth <= 6; depth++) {
            int target = depth <= 2 ? floor : floor - (depth - 2);
            for (int side = 0; side <= 1; side++) {
                int x = doorX + dx * depth + px * side;
                int z = doorZ + dz * depth + pz * side;
                if (!inChunk(x, z)) {
                    continue;
                }
                int g = height[x][z];
                if (depth <= 2) {
                    if (g < target) {
                        fillColumn(primer, x, g, target, z, plaster);
                    } else if (g > target) {
                        fillColumn(primer, x, target + 1, g, z, AIR);
                        set(primer, x, target, z, plaster);
                    } else {
                        set(primer, x, target, z, plaster);
                    }
                    fillColumn(primer, x, target + 1, target + 4, z, AIR);
                    height[x][z] = target;
                } else {
                    if (target <= g) {
                        continue; // terrain already at/above this step: natural ground
                    }
                    fillColumn(primer, x, g + 1, target, z, plaster);
                    fillColumn(primer, x, target + 1, target + 3, z, AIR);
                    height[x][z] = target;
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Ghost town lots
    // ------------------------------------------------------------------

    private void buildLotIfPresent(ChunkPrimer primer, int[][] height, int gx, int gz, int wx0, int wz0) {
        if (gx == 0 && gz == 0) {
            return; // keep spawn chunk open
        }
        long lh = hash2d(seed ^ 0x1077L, gx, gz);
        int style = (int) Math.floorMod(lh >>> 8, 5L);
        int w;
        int d;
        if (style == 0) {
            w = 5 + (int) ((lh >>> 12) & 1L) * 2;
            d = 5 + (int) ((lh >>> 14) & 1L) * 2;
        } else if (style == 1) {
            w = 5;
            d = 7;
        } else if (style == 2) {
            w = 7;
            d = 7;
        } else if (style == 3) {
            w = 9;
            d = 7;
        } else {
            w = 11;
            d = 9;
        }
        int ax = gx * 16 + 2 + (int) Math.floorMod(lh >>> 16, 4L);
        int az = gz * 16 + 2 + (int) Math.floorMod(lh >>> 20, 4L);
        int bx = ax + w - 1;
        int bz = az + d - 1;
        if (bx < wx0 || ax > wx0 + 15 || bz < wz0 || az > wz0 + 15) {
            return;
        }
        double pc = townPad(seed, ax + w / 2, az + d / 2);
        double keep = style == 2 ? 0.10 : (style == 4 ? 0.45 : 0.62);
        if (pc < keep) {
            return;
        }
        if (style != 2 && ((lh >>> 24) & 7L) == 0L) {
            return; // vacant lot
        }
        // Keep porches and foundations clear of boulevards.
        for (int x = ax - 3; x <= bx + 3; x++) {
            for (int z = az - 3; z <= bz + 3; z++) {
                if (roadMask(seed, x, z)) {
                    return;
                }
            }
        }
        // Keep clear of castle courtyards.
        int ccx = ax + w / 2;
        int ccz = az + d / 2;
        for (int cx = (ccx >> 4) - 1; cx <= (ccx >> 4) + 1; cx++) {
            for (int cz = (ccz >> 4) - 1; cz <= (ccz >> 4) + 1; cz++) {
                if (isLandmarkChunk(seed, cx, cz, 8, 940)) {
                    int ddx = ccx - (cx * 16 + 8);
                    int ddz = ccz - (cz * 16 + 8);
                    if (ddx * ddx + ddz * ddz < 24 * 24) {
                        return;
                    }
                }
            }
        }
        // Keep clear of mirror-pool basins (a building must never overwrite a pool).
        for (int cx = (ccx >> 4) - 1; cx <= (ccx >> 4) + 1; cx++) {
            for (int cz = (ccz >> 4) - 1; cz <= (ccz >> 4) + 1; cz++) {
                if (isLandmarkChunk(seed, cx, cz, 4, 941)
                        && macroZone(seed, cx * 16 + 8, cz * 16 + 8, 96, 4) == 2) {
                    int px0 = cx * 16 + 3;
                    int pz0 = cz * 16 + 3;
                    if (ax - 1 <= px0 + 9 && bx + 1 >= px0 && az - 1 <= pz0 + 9 && bz + 1 >= pz0) {
                        return;
                    }
                }
            }
        }
        int x0 = ax - wx0;
        int z0 = az - wz0;
        int dir = (int) ((lh >>> 28) & 3L);
        int floor = worldLotFloor(seed, ax, az, w, d, dir);
        if (style == 0) {
            buildCottage(primer, height, x0, z0, w, d, floor, dir, lh);
        } else if (style == 1) {
            buildTownhouse(primer, height, x0, z0, w, d, floor, dir, lh);
        } else if (style == 2) {
            buildClockTower(primer, height, x0, z0, w, d, floor, dir, lh);
        } else if (style == 3) {
            buildArcadeCourt(primer, height, x0, z0, w, d, floor, dir, lh);
        } else {
            buildFenceGarden(primer, height, x0, z0, w, d, floor, dir, lh);
        }
    }

    /** Door opening (2 high) + graded porch for a rectangular building. */
    private void doorAndPorch(ChunkPrimer primer, int[][] height, int x0, int z0, int w, int d,
                              int floor, int dir) {
        int doorX;
        int doorZ;
        if (dir == 0) {
            doorX = x0 + w - 1;
            doorZ = z0 + d / 2;
        } else if (dir == 1) {
            doorX = x0;
            doorZ = z0 + d / 2;
        } else if (dir == 2) {
            doorX = x0 + w / 2;
            doorZ = z0 + d - 1;
        } else {
            doorX = x0 + w / 2;
            doorZ = z0;
        }
        set(primer, doorX, floor + 1, doorZ, AIR);
        set(primer, doorX, floor + 2, doorZ, AIR);
        porch(primer, height, doorX, doorZ, dir, floor);
    }

    /** Style 0: gable fairy cottage with overhanging eaves, colored windows, porch posts. */
    private void buildCottage(ChunkPrimer primer, int[][] height, int x0, int z0, int w, int d,
                              int floor, int dir, long lh) {
        IBlockState wall = (lh & 1L) == 0L ? state(ModBlocks.DREAM_PLASTER)
                : ((lh & 2L) == 0L ? state(ModBlocks.PASTEL_WALL_BLUE) : state(ModBlocks.PASTEL_WALL_YELLOW));
        IBlockState roof = state(ModBlocks.PASTEL_ROOF);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        groundLot(primer, height, x0, z0, x0 + w - 1, z0 + d - 1, floor, plaster);
        int x1 = x0 + w - 1;
        int z1 = z0 + d - 1;
        int cx = x0 + w / 2;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean shell = x == x0 || x == x1 || z == z0 || z == z1;
                if (shell) {
                    fillColumn(primer, x, floor + 1, floor + 3, z, wall);
                } else {
                    fillColumn(primer, x, floor + 1, floor + 3, z, AIR);
                }
            }
        }
        // Gable roof along X with overhanging eaves.
        int half = (w - 1) / 2;
        for (int x = x0 - 1; x <= x1 + 1; x++) {
            int dist = Math.abs(x - cx);
            int rise = Math.max(0, half - dist);
            int roofY = floor + 4 + rise;
            for (int z = z0 - 1; z <= z1 + 1; z++) {
                set(primer, x, roofY, z, roof);
            }
            if (x >= x0 && x <= x1) {
                for (int y = floor + 4; y < roofY; y++) {
                    set(primer, x, y, z0, wall);
                    set(primer, x, y, z1, wall);
                }
            }
        }
        // Colored windows at wall midpoints, skipping the door cell.
        int doorX = dir == 0 ? x1 : (dir == 1 ? x0 : cx);
        int doorZ = dir == 2 ? z1 : (dir == 3 ? z0 : z0 + d / 2);
        for (int x = x0 + 1; x < x1; x++) {
            if (!(x == doorX && (dir == 2 || dir == 3))) {
                set(primer, x, floor + 2, z0, glass);
                set(primer, x, floor + 2, z1, glass);
            }
        }
        for (int z = z0 + 1; z < z1; z++) {
            if (!(z == doorZ && (dir == 0 || dir == 1))) {
                set(primer, x0, floor + 2, z, glass);
                set(primer, x1, floor + 2, z, glass);
            }
        }
        doorAndPorch(primer, height, x0, z0, w, d, floor, dir);
        // Porch posts with warm lamps (flanking the 2-wide porch).
        int px = dir == 0 ? 1 : (dir == 1 ? -1 : 0);
        int pz = dir == 2 ? 1 : (dir == 3 ? -1 : 0);
        int sx = pz != 0 ? 1 : 0;
        int sz = px != 0 ? 1 : 0;
        for (int side = -1; side <= 2; side += 3) {
            int postX = doorX + px * 2 + sx * side;
            int postZ = doorZ + pz * 2 + sz * side;
            if (inChunk(postX, postZ)) {
                fillColumn(primer, postX, floor + 1, floor + 3, postZ, plaster);
                set(primer, postX, floor + 4, postZ, state(ModBlocks.DREAM_LAMP));
            }
        }
        // Cozy interior lamp + occasional supply crate (never in the door lane).
        if (inChunk(cx, z0 + d / 2) && !(cx == doorX && z0 + d / 2 == doorZ)) {
            set(primer, cx, floor + 1, z0 + d / 2, state(ModBlocks.DREAM_LAMP));
        }
        if ((lh & 3L) == 0L && inChunk(x0 + 1, z0 + 1)) {
            set(primer, x0 + 1, floor + 1, z0 + 1, state(ModBlocks.SUPPLY_CRATE));
        }
    }

    /** Style 1: uncanny tall narrow townhouse, 2-3 stories, internal 3x3 spiral stair. */
    private void buildTownhouse(ChunkPrimer primer, int[][] height, int x0, int z0, int w, int d,
                                int floor, int dir, long lh) {
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        int stories = 2 + (int) ((lh >>> 30) & 1L);
        int wallH = stories * 4;
        int x1 = x0 + w - 1;
        int z1 = z0 + d - 1;
        groundLot(primer, height, x0, z0, x1, z1, floor, plaster);
        for (int s = 0; s < stories; s++) {
            IBlockState wall = (s & 1) == 0 ? state(ModBlocks.PASTEL_WALL_BLUE) : state(ModBlocks.PASTEL_WALL_YELLOW);
            int base = floor + s * 4;
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    boolean shell = x == x0 || x == x1 || z == z0 || z == z1;
                    if (shell) {
                        fillColumn(primer, x, base + 1, base + 3, z, wall);
                    } else {
                        fillColumn(primer, x, base + 1, base + 3, z, AIR);
                    }
                }
            }
            // Tall 2-high windows.
            set(primer, x0 + w / 2, base + 2, z0, glass);
            set(primer, x0 + w / 2, base + 3, z0, glass);
            set(primer, x0 + w / 2, base + 2, z1, glass);
            set(primer, x0 + w / 2, base + 3, z1, glass);
            set(primer, x0, base + 2, z0 + d / 2, glass);
            set(primer, x0, base + 3, z0 + d / 2, glass);
            set(primer, x1, base + 2, z0 + d / 2, glass);
            set(primer, x1, base + 3, z0 + d / 2, glass);
            if (s < stories - 1) {
                fillBox(primer, x0 + 1, base + 4, z0 + 1, x1 - 1, base + 4, z1 - 1, plaster);
            }
        }
        // Flat roof.
        fillBox(primer, x0, floor + wallH + 1, z0, x1, floor + wallH + 1, z1, state(ModBlocks.PASTEL_ROOF));
        // 3x3 spiral stairwell at the back: solid center mast, 8-cell ring -> headroom 7.
        int sx = x0 + 1;
        int sz = z0 + d - 4;
        int[][] ring = {{0, 0}, {1, 0}, {2, 0}, {2, 1}, {2, 2}, {1, 2}, {0, 2}, {0, 1}};
        fillColumn(primer, sx + 1, floor + 1, floor + wallH, sz + 1, plaster);
        // Carve slab/roof openings where the stair passes (step + 2 headroom).
        for (int i = 0; i < wallH; i++) {
            int y = floor + 1 + i;
            int[] cell = ring[i % 8];
            for (int dy = 0; dy <= 2; dy++) {
                int yy = y + dy;
                boolean slab = yy == floor + wallH + 1;
                for (int s = 1; s < stories && !slab; s++) {
                    if (yy == floor + s * 4) {
                        slab = true;
                    }
                }
                if (slab) {
                    set(primer, sx + cell[0], yy, sz + cell[1], AIR);
                }
            }
        }
        for (int i = 0; i < wallH; i++) {
            int[] cell = ring[i % 8];
            set(primer, sx + cell[0], floor + 1 + i, sz + cell[1], plaster);
        }
        // Roof parapet + beacon.
        for (int x = x0; x <= x1; x++) {
            set(primer, x, floor + wallH + 2, z0, state(ModBlocks.TOY_FENCE));
            set(primer, x, floor + wallH + 2, z1, state(ModBlocks.TOY_FENCE));
        }
        for (int z = z0; z <= z1; z++) {
            set(primer, x0, floor + wallH + 2, z, state(ModBlocks.TOY_FENCE));
            set(primer, x1, floor + wallH + 2, z, state(ModBlocks.TOY_FENCE));
        }
        set(primer, x0 + w / 2, floor + wallH + 2, z0 + d / 2, state(ModBlocks.DREAM_LAMP));
        doorAndPorch(primer, height, x0, z0, w, d, floor, dir);
        if ((lh & 3L) == 1L && inChunk(x0 + 1, z0 + 1)) {
            set(primer, x0 + 1, floor + 1, z0 + 1, state(ModBlocks.SUPPLY_CRATE));
        }
    }

    /** Style 2: pastel clock tower / observation landmark, climbable internal spiral. */
    private void buildClockTower(ChunkPrimer primer, int[][] height, int x0, int z0, int w, int d,
                                 int floor, int dir, long lh) {
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        IBlockState blue = state(ModBlocks.PASTEL_WALL_BLUE);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        int towerH = 16 + (int) ((lh >>> 30) & 3L);
        int x1 = x0 + w - 1;
        int z1 = z0 + d - 1;
        groundLot(primer, height, x0, z0, x1, z1, floor, plaster);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean shell = x == x0 || x == x1 || z == z0 || z == z1;
                if (shell) {
                    boolean quoin = (x == x0 || x == x1) && (z == z0 || z == z1);
                    fillColumn(primer, x, floor + 1, floor + towerH, z, quoin ? blue : plaster);
                } else {
                    fillColumn(primer, x, floor + 1, floor + towerH, z, AIR);
                }
            }
        }
        // Window slits every 4 levels.
        for (int y = floor + 3; y < floor + towerH; y += 4) {
            set(primer, x0 + w / 2, y, z0, glass);
            set(primer, x0 + w / 2, y + 1, z0, glass);
            set(primer, x0 + w / 2, y, z1, glass);
            set(primer, x0 + w / 2, y + 1, z1, glass);
            set(primer, x0, y, z0 + d / 2, glass);
            set(primer, x0, y + 1, z0 + d / 2, glass);
            set(primer, x1, y, z0 + d / 2, glass);
            set(primer, x1, y + 1, z0 + d / 2, glass);
        }
        // Central mast + 3x3 spiral ring stair (headroom 7 between laps).
        int cx = x0 + w / 2;
        int cz = z0 + d / 2;
        fillColumn(primer, cx, floor + 1, floor + towerH, cz, blue);
        int[][] ring = {{-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}};
        for (int i = 0; i < towerH; i++) {
            int[] cell = ring[i % 8];
            set(primer, cx + cell[0], floor + 1 + i, cz + cell[1], plaster);
        }
        // Observation deck with the stair exit carved open. The spiral laps every 8
        // steps, so the last two steps (feet at deck-1 and deck) need their body cells
        // (deck, deck+1) cleared through the slab, plus the next ring cell to step onto
        // the deck. Carve the last two step columns and the exit cell deck..deck+3.
        int deck = floor + towerH + 1;
        fillBox(primer, x0, deck, z0, x1, deck, z1, plaster);
        int[] exit = ring[(towerH - 1) % 8];
        fillColumn(primer, cx + exit[0], deck, deck + 3, cz + exit[1], AIR);
        int[] prev = ring[(towerH - 2) % 8];
        fillColumn(primer, cx + prev[0], deck, deck + 3, cz + prev[1], AIR);
        int[] next = ring[towerH % 8];
        fillColumn(primer, cx + next[0], deck, deck + 3, cz + next[1], AIR);
        // Parapet + corner beacons.
        for (int x = x0; x <= x1; x++) {
            set(primer, x, deck + 1, z0, state(ModBlocks.TOY_FENCE));
            set(primer, x, deck + 1, z1, state(ModBlocks.TOY_FENCE));
        }
        for (int z = z0; z <= z1; z++) {
            set(primer, x0, deck + 1, z, state(ModBlocks.TOY_FENCE));
            set(primer, x1, deck + 1, z, state(ModBlocks.TOY_FENCE));
        }
        int[][] corners = {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}};
        for (int[] c : corners) {
            fillColumn(primer, c[0], deck + 1, deck + 2, c[1], blue);
            set(primer, c[0], deck + 3, c[1], glass);
            set(primer, c[0], deck + 4, c[1], state(ModBlocks.DREAM_LAMP));
        }
        // Clock faces (glowing) near the top on all four sides.
        int clockY = floor + towerH - 2;
        set(primer, cx, clockY, z0, state(ModBlocks.DREAM_LAMP));
        set(primer, cx, clockY, z1, state(ModBlocks.DREAM_LAMP));
        set(primer, x0, clockY, cz, state(ModBlocks.DREAM_LAMP));
        set(primer, x1, clockY, cz, state(ModBlocks.DREAM_LAMP));
        doorAndPorch(primer, height, x0, z0, w, d, floor, dir);
        if (inChunk(x0 + 1, z0 + 1)) {
            set(primer, x0 + 1, floor + 1, z0 + 1, state(ModBlocks.SUPPLY_CRATE));
        }
    }

    /** Style 3: dreamcore arch arcade & toy-fence courtyard with a glass gazebo. */
    private void buildArcadeCourt(ChunkPrimer primer, int[][] height, int x0, int z0, int w, int d,
                                  int floor, int dir, long lh) {
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        IBlockState grass = state(ModBlocks.PLASTIC_GRASS);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        int x1 = x0 + w - 1;
        int z1 = z0 + d - 1;
        groundLot(primer, height, x0, z0, x1, z1, floor, grass);
        // Colonnade: posts every 3, arch beams overhead, open 3-high walkway.
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (!edge) {
                    continue;
                }
                boolean post = (x == x0 || x == x1) && (z == z0 || z == z1)
                        || ((x - x0) % 3 == 0 && (z == z0 || z == z1))
                        || ((z - z0) % 3 == 0 && (x == x0 || x == x1));
                if (post) {
                    fillColumn(primer, x, floor + 1, floor + 4, z, plaster);
                } else {
                    set(primer, x, floor + 4, z, plaster);
                    fillColumn(primer, x, floor + 1, floor + 3, z, AIR);
                }
            }
        }
        // Arched entry portals (2-wide x 3-tall, aligned with porch lanes) keeping the
        // overhead colonnade beam at floor+4 continuous so no stub cantilevers over air.
        int doorX = dir == 0 ? x1 : (dir == 1 ? x0 : x0 + w / 2);
        int doorZ = dir == 2 ? z1 : (dir == 3 ? z0 : z0 + d / 2);
        for (int off = 0; off <= 1; off++) {
            int gx = doorX + (dir >= 2 ? off : 0);
            int gz = doorZ + (dir < 2 ? off : 0);
            fillColumn(primer, gx, floor + 1, floor + 3, gz, AIR);
            set(primer, gx, floor + 4, gz, plaster);
            int ox = doorX + (dir == 0 ? -(w - 1) : (dir == 1 ? (w - 1) : 0)) + (dir >= 2 ? off : 0);
            int oz = doorZ + (dir == 2 ? -(d - 1) : (dir == 3 ? (d - 1) : 0)) + (dir < 2 ? off : 0);
            fillColumn(primer, ox, floor + 1, floor + 3, oz, AIR);
            set(primer, ox, floor + 4, oz, plaster);
        }
        // Plaster cross path + garden quadrants.
        for (int x = x0 + 1; x < x1; x++) {
            set(primer, x, floor, z0 + d / 2, plaster);
        }
        for (int z = z0 + 1; z < z1; z++) {
            set(primer, x0 + w / 2, floor, z, plaster);
        }
        // Glass gazebo in the corner opposite the entry lane.
        int gx0 = dir == 1 ? x1 - 3 : x0 + 1;
        int gz0 = dir == 3 ? z1 - 3 : z0 + 1;
        int[][] posts = {{gx0, gz0}, {gx0 + 2, gz0}, {gx0, gz0 + 2}, {gx0 + 2, gz0 + 2}};
        for (int[] p : posts) {
            fillColumn(primer, p[0], floor + 1, floor + 3, p[1], glass);
        }
        fillBox(primer, gx0, floor + 4, gz0, gx0 + 2, floor + 4, gz0 + 2, glass);
        set(primer, gx0 + 1, floor + 1, gz0 + 1, state(ModBlocks.DREAM_LAMP));
        // Toy fence flower beds + lamp post.
        for (int x = x0 + 1; x < x1; x += 2) {
            if (inChunk(x, z1 - 1) && !(x == doorX && dir == 2)) {
                set(primer, x, floor + 1, z1 - 1, state(ModBlocks.TOY_FENCE));
            }
        }
        if (inChunk(x1 - 1, z1 - 1)) {
            fillColumn(primer, x1 - 1, floor + 1, floor + 2, z1 - 1, plaster);
            set(primer, x1 - 1, floor + 3, z1 - 1, state(ModBlocks.DREAM_LAMP));
        }
        if ((lh & 3L) == 2L && inChunk(x1 - 1, z0 + 1)) {
            set(primer, x1 - 1, floor + 1, z0 + 1, state(ModBlocks.SUPPLY_CRATE));
        }
        porch(primer, height, doorX, doorZ, dir, floor);
    }

    /** Style 4: toy-fence garden with winding path, lamp posts and a tiny shed. */
    private void buildFenceGarden(ChunkPrimer primer, int[][] height, int x0, int z0, int w, int d,
                                  int floor, int dir, long lh) {
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        IBlockState grass = state(ModBlocks.PLASTIC_GRASS);
        int x1 = x0 + w - 1;
        int z1 = z0 + d - 1;
        groundLot(primer, height, x0, z0, x1, z1, floor, grass);
        for (int x = x0; x <= x1; x++) {
            set(primer, x, floor + 1, z0, state(ModBlocks.TOY_FENCE));
            set(primer, x, floor + 1, z1, state(ModBlocks.TOY_FENCE));
        }
        for (int z = z0; z <= z1; z++) {
            set(primer, x0, floor + 1, z, state(ModBlocks.TOY_FENCE));
            set(primer, x1, floor + 1, z, state(ModBlocks.TOY_FENCE));
        }
        // Gates on door side + opposite, aligned with the porch lanes.
        int doorX = dir == 0 ? x1 : (dir == 1 ? x0 : x0 + w / 2);
        int doorZ = dir == 2 ? z1 : (dir == 3 ? z0 : z0 + d / 2);
        for (int off = 0; off <= 1; off++) {
            int gx = doorX + (dir >= 2 ? off : 0);
            int gz = doorZ + (dir < 2 ? off : 0);
            set(primer, gx, floor + 1, gz, AIR);
            int ox = doorX + (dir == 0 ? -(w - 1) : (dir == 1 ? (w - 1) : 0)) + (dir >= 2 ? off : 0);
            int oz = doorZ + (dir == 2 ? -(d - 1) : (dir == 3 ? (d - 1) : 0)) + (dir < 2 ? off : 0);
            set(primer, ox, floor + 1, oz, AIR);
        }
        // Winding plaster path.
        int pz = z0 + d / 2;
        for (int x = x0 + 1; x < x1; x++) {
            int bend = (int) Math.floorMod(hash2d(seed ^ 0x6A2D0EL, x, z0), 3L) - 1;
            int zz = Math.max(z0 + 1, Math.min(z1 - 1, pz + bend));
            set(primer, x, floor, zz, plaster);
            set(primer, x, floor, Math.min(z1 - 1, zz + 1), plaster);
        }
        // Lamp posts.
        int[][] lamps = {{x0 + 2, z0 + 2}, {x1 - 2, z1 - 2}};
        for (int[] p : lamps) {
            if (inChunk(p[0], p[1])) {
                fillColumn(primer, p[0], floor + 1, floor + 2, p[1], plaster);
                set(primer, p[0], floor + 3, p[1], state(ModBlocks.DREAM_LAMP));
            }
        }
        // Tiny shed (3x3) in a corner with its own door.
        int sx = x0 + w - 4;
        int sz = z0 + 1;
        for (int x = sx; x <= sx + 2; x++) {
            for (int z = sz; z <= sz + 2; z++) {
                boolean shell = x == sx || x == sx + 2 || z == sz || z == sz + 2;
                if (shell) {
                    fillColumn(primer, x, floor + 1, floor + 2, z, state(ModBlocks.PASTEL_WALL_YELLOW));
                } else {
                    set(primer, x, floor + 1, z, AIR);
                }
                set(primer, x, floor + 3, z, state(ModBlocks.PASTEL_ROOF));
            }
        }
        set(primer, sx + 1, floor + 1, sz, AIR);
        set(primer, sx + 1, floor + 2, sz, AIR);
        if ((lh & 3L) == 3L && inChunk(sx + 1, sz + 1)) {
            set(primer, sx + 1, floor + 1, sz + 1, state(ModBlocks.SUPPLY_CRATE));
        }
        porch(primer, height, doorX, doorZ, dir, floor);
    }

    // ------------------------------------------------------------------
    // Grand uncanny plaza
    // ------------------------------------------------------------------

    private void plazaDecor(ChunkPrimer primer, int[][] height, int wx0, int wz0, boolean[][] road) {
        IBlockState white = state(ModBlocks.DREAM_PLASTER);
        IBlockState blue = state(ModBlocks.PASTEL_WALL_BLUE);
        IBlockState yellow = state(ModBlocks.PASTEL_WALL_YELLOW);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (road[x][z]) {
                    continue;
                }
                int wx = wx0 + x;
                int wz = wz0 + z;
                int checker = (Math.floorDiv(wx, 2) + Math.floorDiv(wz, 2)) & 1;
                int ring = ((int) Math.floor(Math.sqrt(wx * wx + wz * wz) / 6.0)) & 1;
                int pick = checker ^ ring;
                IBlockState tile = pick == 0 ? white : ((Math.floorMod(wx + wz, 3) == 0) ? yellow : blue);
                set(primer, x, height[x][z], z, tile);
            }
        }
        // Symmetric colonnade grid with glowing caps.
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                boolean node = (Math.floorMod(wx, 16) == 4 && Math.floorMod(wz, 16) == 4)
                        || (Math.floorMod(wx, 16) == 12 && Math.floorMod(wz, 16) == 12);
                if (node && !road[x][z] && townPad(seed, wx, wz) < 0.5) {
                    int y = height[x][z];
                    fillColumn(primer, x, y + 1, y + 4, z, white);
                    set(primer, x, y + 5, z, state(ModBlocks.DREAM_LAMP));
                }
            }
        }
        // Abstract geometric dreamcore sculpture (grounded stepped modernist cubes).
        if (chance(seed, wx0, wz0, 96, 0.4f)) {
            int sx = 11;
            int sz = 3;
            if (!road[sx][sz] && !road[sx + 1][sz] && !road[sx + 1][sz + 1]) {
                int y = Math.max(height[sx][sz], Math.max(height[sx + 1][sz], height[sx + 1][sz + 1]));
                fillColumn(primer, sx, height[sx][sz] + 1, y + 1, sz, blue);
                set(primer, sx, y + 2, sz, yellow);
                fillColumn(primer, sx + 1, height[sx + 1][sz] + 1, y + 1, sz, white);
                fillColumn(primer, sx + 1, height[sx + 1][sz + 1] + 1, y + 2, sz + 1, white);
                set(primer, sx + 1, y + 3, sz + 1, blue);
                set(primer, sx, y + 3, sz, state(ModBlocks.DREAM_LAMP));
            }
        }
    }

    /** Sunken shallow mirror pool, fully curbed on all four sides, zero leaks. */
    private void mirrorPool(ChunkPrimer primer, int[][] height, int wx0, int wz0) {
        IBlockState white = state(ModBlocks.DREAM_PLASTER);
        // Never cut a pool through a boulevard.
        for (int x = 3; x <= 12; x++) {
            for (int z = 3; z <= 12; z++) {
                if (roadMask(seed, wx0 + x, wz0 + z)) {
                    return;
                }
            }
        }
        int poolY = Integer.MAX_VALUE;
        for (int x = 4; x <= 11; x++) {
            for (int z = 4; z <= 11; z++) {
                if (height[x][z] < poolY) {
                    poolY = height[x][z];
                }
            }
        }
        // Basin: water at poolY, solid floor below, rim raised to poolY+1 where needed.
        for (int x = 4; x <= 11; x++) {
            for (int z = 4; z <= 11; z++) {
                boolean rim = x == 4 || x == 11 || z == 4 || z == 11;
                if (rim) {
                    if (height[x][z] < poolY + 1) {
                        fillColumn(primer, x, height[x][z], poolY + 1, z, white);
                    }
                    set(primer, x, poolY, z, white);
                    height[x][z] = Math.max(height[x][z], poolY + 1);
                } else {
                    fillColumn(primer, x, poolY, height[x][z], z, AIR);
                    set(primer, x, poolY - 1, z, white);
                    set(primer, x, poolY, z, WATER);
                    height[x][z] = poolY;
                }
            }
        }
        // Outer skirt: fill any terrain gap just outside the rim so water is never
        // exposed to air at the pool boundary (zero leaks even on sloped ground).
        for (int x = 3; x <= 12; x++) {
            for (int z = 3; z <= 12; z++) {
                boolean skirt = x == 3 || x == 12 || z == 3 || z == 12;
                if (!skirt) {
                    continue;
                }
                if (height[x][z] < poolY + 1) {
                    fillColumn(primer, x, height[x][z], poolY + 1, z, white);
                    height[x][z] = poolY + 1;
                }
            }
        }
        // Floating-feel glass gazebo beside the pool (supported on 4 glass posts).
        int gx = 13;
        int gz = 13;
        int gy = height[gx][gz];
        int[][] posts = {{gx, gz}, {gx + 2, gz}, {gx, gz + 2}, {gx + 2, gz + 2}};
        for (int[] p : posts) {
            if (inChunk(p[0], p[1])) {
                fillColumn(primer, p[0], gy + 1, gy + 3, p[1], state(ModBlocks.SKYLIGHT_GLASS));
            }
        }
        fillBox(primer, gx, gy + 4, gz, gx + 2, gy + 4, gz + 2, state(ModBlocks.SKYLIGHT_GLASS));
        set(primer, gx + 1, gy + 1, gz + 1, state(ModBlocks.DREAM_LAMP));
    }

    // ------------------------------------------------------------------
    // Monumental surreal staircase
    // ------------------------------------------------------------------

    private void monumentalStair(ChunkPrimer primer, int[][] height, int wx0, int wz0) {
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        IBlockState lamp = state(ModBlocks.DREAM_LAMP);
        int dir = hashInt(seed ^ 0x57L, wx0, wz0) & 3;
        int dx = dir == 0 ? 1 : (dir == 1 ? -1 : 0);
        int dz = dir == 2 ? 1 : (dir == 3 ? -1 : 0);
        int px = dz != 0 ? 1 : 0;
        int pz = dx != 0 ? 1 : 0;
        int startX = dir == 0 ? 3 : (dir == 1 ? 12 : 8);
        int startZ = dir == 2 ? 3 : (dir == 3 ? 12 : 8);
        int run = 10;
        int approachK = 3;
        // Base height = max terrain along the flight + deck so no step is buried.
        int baseY = 0;
        for (int i = 0; i <= run + 2; i++) {
            for (int lane = -2; lane <= 3; lane++) {
                int x = startX + dx * i + px * lane;
                int z = startZ + dz * i + pz * lane;
                if (inChunk(x, z) && height[x][z] > baseY) {
                    baseY = height[x][z];
                }
            }
        }
        // Approach: graded 2-wide causeway descending from the flight base to the
        // chunk-edge natural ground (running level, every rise <= 1, seamless seam).
        int prev = baseY;
        for (int k = 1; k <= approachK; k++) {
            int x = startX - dx * k;
            int z = startZ - dz * k;
            for (int lane = 0; lane <= 1; lane++) {
                int lx = x + px * lane;
                int lz = z + pz * lane;
                if (!inChunk(lx, lz)) {
                    continue;
                }
                int g = height[lx][lz];
                int level = Math.max(g, prev - 1);
                if (level > g) {
                    fillColumn(primer, lx, g, level, lz, plaster);
                }
                fillColumn(primer, lx, level + 1, level + 4, lz, AIR);
                height[lx][lz] = level;
            }
            // Track the walk-lane level for the next (lower) approach cell.
            int gx = x + px;
            int gz = z + pz;
            prev = inChunk(gx, gz) ? height[gx][gz] : prev - 1;
        }
        // Solid stepped mass, 4 wide (2 walk lanes + 2 parapets), arch colonnade below.
        for (int i = 0; i < run; i++) {
            int x = startX + dx * i;
            int z = startZ + dz * i;
            int y = baseY + i;
            for (int lane = -1; lane <= 2; lane++) {
                int lx = x + px * lane;
                int lz = z + pz * lane;
                if (!inChunk(lx, lz)) {
                    continue;
                }
                int g = height[lx][lz];
                boolean parapet = lane == -1 || lane == 2;
                if (g < y) {
                    if (!parapet && i % 3 == 1 && y - 2 > g) {
                        fillColumn(primer, lx, y - 1, y, lz, plaster);
                        fillColumn(primer, lx, g + 1, y - 2, lz, AIR);
                    } else {
                        fillColumn(primer, lx, g, y, lz, plaster);
                    }
                } else {
                    fillColumn(primer, lx, y + 1, g, lz, AIR);
                    set(primer, lx, y, lz, plaster);
                }
                fillColumn(primer, lx, y + 1, y + 5, lz, AIR);
                if (parapet) {
                    if (i % 4 == 0) {
                        fillColumn(primer, lx, y + 1, y + 2, lz, plaster);
                        set(primer, lx, y + 3, lz, lamp);
                    } else {
                        set(primer, lx, y + 1, lz, plaster);
                    }
                }
            }
        }
        // Sky deck at the top (3 long x 6 wide), fully inside the chunk.
        int topY = baseY + run;
        int deckX = startX + dx * run;
        int deckZ = startZ + dz * run;
        for (int along = 0; along <= 2; along++) {
            for (int side = -2; side <= 3; side++) {
                int x = deckX + dx * along + px * side;
                int z = deckZ + dz * along + pz * side;
                if (!inChunk(x, z)) {
                    continue;
                }
                set(primer, x, topY, z, plaster);
                fillColumn(primer, x, topY + 1, topY + 4, z, AIR);
                int g = height[x][z];
                if (g < topY - 1 && (along == 0 || along == 2) && (side == -2 || side == 3)) {
                    fillColumn(primer, x, g, topY - 1, z, plaster);
                }
            }
        }
        // Parapet around the deck, open on the entry walk lanes.
        for (int along = 0; along <= 2; along++) {
            for (int side = -2; side <= 3; side++) {
                boolean edge = along == 0 || along == 2 || side == -2 || side == 3;
                if (!edge) {
                    continue;
                }
                boolean entryOpen = along == 0 && (side == 0 || side == 1);
                if (entryOpen) {
                    continue;
                }
                int x = deckX + dx * along + px * side;
                int z = deckZ + dz * along + pz * side;
                if (inChunk(x, z)) {
                    set(primer, x, topY + 1, z, plaster);
                }
            }
        }
        // Grand lone arch straddling the walk lanes near the far deck edge.
        int archAlong = 1;
        for (int side = -1; side <= 2; side += 3) {
            int ax = deckX + dx * archAlong + px * side;
            int az = deckZ + dz * archAlong + pz * side;
            if (inChunk(ax, az)) {
                fillColumn(primer, ax, topY + 1, topY + 4, az, plaster);
            }
        }
        for (int side = 0; side <= 1; side++) {
            int ax = deckX + dx * archAlong + px * side;
            int az = deckZ + dz * archAlong + pz * side;
            if (inChunk(ax, az)) {
                fillColumn(primer, ax, topY + 1, topY + 4, az, AIR);
            }
        }
        for (int side = -1; side <= 2; side++) {
            int ax = deckX + dx * archAlong + px * side;
            int az = deckZ + dz * archAlong + pz * side;
            if (inChunk(ax, az)) {
                set(primer, ax, topY + 5, az, plaster);
            }
        }
        if (chance(seed, wx0, wz0, 97, 0.35f)) {
            int ax = deckX + dx * archAlong + px;
            int az = deckZ + dz * archAlong + pz;
            placeThreshold(primer, ax, topY + 1, az, hashInt(seed, wx0, wz0) % 3);
        }
        set(primer, deckX + dx * 2, topY + 1, deckZ - pz * 2, lamp);
    }

    // ------------------------------------------------------------------
    // Monumental floating transparent castle + spiral stair of light
    // ------------------------------------------------------------------

    private void buildCastle(ChunkPrimer primer, int[][] height, int wx0, int wz0) {
        IBlockState stone = state(ModBlocks.CASTLE_STONE);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        IBlockState plaster = state(ModBlocks.DREAM_PLASTER);
        IBlockState grass = state(ModBlocks.PLASTIC_GRASS);
        int courtY = height[8][8];
        // The castle plateau is already blended into the continuous surfaceY field
        // (castleField), so neighbor chunks share the exact same smooth falloff.
        // Re-grade the courtyard core flat for the stair supports and entry bridge.
        groundLot(primer, height, 2, 2, 13, 13, courtY, grass);
        int deckY = courtY + CASTLE_SPIRAL_STEPS;

        // ---- Floating deck (inverted ziggurat underside for the floating look) ----
        fillBox(primer, 2, deckY, 2, 13, deckY, 13, stone);
        fillBox(primer, 3, deckY - 1, 3, 12, deckY - 1, 12, stone);
        fillBox(primer, 4, deckY - 2, 4, 11, deckY - 2, 11, stone);
        fillBox(primer, 5, deckY - 3, 5, 10, deckY - 3, 10, stone);
        // Spiral shaft carved clean through the deck (headroom for the final steps).
        fillBox(primer, 4, deckY - 3, 4, 10, deckY + 4, 10, AIR);
        // ---- Curtain wall with glass windows + crenellations ----
        for (int x = 2; x <= 13; x++) {
            for (int z = 2; z <= 13; z++) {
                boolean edge = x == 2 || x == 13 || z == 2 || z == 13;
                if (!edge) {
                    continue;
                }
                fillColumn(primer, x, deckY + 1, deckY + 4, z, stone);
                if ((x + z) % 2 == 0) {
                    set(primer, x, deckY + 5, z, stone);
                }
                if ((x + z) % 3 == 0) {
                    set(primer, x, deckY + 2, z, glass);
                    set(primer, x, deckY + 3, z, glass);
                }
            }
        }
        // Four corner spires.
        int[][] corners = {{2, 2}, {13, 2}, {2, 13}, {13, 13}};
        for (int[] c : corners) {
            int cx = c[0];
            int cz = c[1];
            int ix = cx == 2 ? 1 : -1;
            int iz = cz == 2 ? 1 : -1;
            for (int ox = 0; ox <= 1; ox++) {
                for (int oz = 0; oz <= 1; oz++) {
                    fillColumn(primer, cx + ix * ox, deckY + 1, deckY + 14, cz + iz * oz, stone);
                }
            }
            fillColumn(primer, cx, deckY + 15, deckY + 16, cz, glass);
            set(primer, cx, deckY + 17, cz, stone);
            set(primer, cx, deckY + 18, cz, glass);
            set(primer, cx, deckY + 19, cz, state(ModBlocks.DREAM_LAMP));
            set(primer, cx + ix, deckY + 6, cz, glass);
            set(primer, cx + ix, deckY + 10, cz, glass);
            set(primer, cx, deckY + 6, cz + iz, glass);
            set(primer, cx, deckY + 10, cz + iz, glass);
        }
        // ---- Glass dome hall (north strip) on 4 plaster columns ----
        int[][] domePosts = {{4, 2}, {11, 2}, {4, 4}, {11, 4}};
        for (int[] p : domePosts) {
            fillColumn(primer, p[0], deckY + 1, deckY + 7, p[1], plaster);
        }
        fillBox(primer, 4, deckY + 8, 2, 11, deckY + 8, 4, glass);
        fillBox(primer, 5, deckY + 9, 2, 10, deckY + 9, 4, glass);
        fillBox(primer, 6, deckY + 10, 3, 9, deckY + 10, 3, glass);
        set(primer, 7, deckY + 11, 3, state(ModBlocks.DREAM_LAMP));
        // Treasure vault hall (south strip) + threshold door + lamps.
        set(primer, 4, deckY + 1, 11, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 11, deckY + 1, 11, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 4, deckY + 1, 12, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 11, deckY + 1, 12, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 7, deckY + 1, 11, state(ModBlocks.DREAM_LAMP));
        set(primer, 8, deckY + 1, 11, state(ModBlocks.DREAM_LAMP));
        placeThreshold(primer, 7, deckY + 1, 12, 2);
        set(primer, 8, deckY + 1, 12, AIR);
        set(primer, 8, deckY + 2, 12, AIR);
        set(primer, 7, deckY + 3, 12, AIR);

        // ---- Wide spiral stair of light, built LAST so it carves through the deck ----
        // 16-cell outer ring (x 5..9, z 5..9) around glass mast (7,7) is the guaranteed
        // walk lane: every rise exactly 1, 16 rises per lap -> 15 blocks headroom.
        // Each step also fills the inward neighbor so the walk band reads 2 wide on
        // the straights. Inner cells are strictly interior (x6..8,z6..8) and never
        // share a column with the outer ring, so they can never block its headroom.
        // Cell order starts at (7,5) so the entry bridge (x6..8,z2..4) meets it face-on.
        int[][] ringO = {{7, 5}, {8, 5}, {9, 5}, {9, 6}, {9, 7}, {9, 8}, {9, 9}, {8, 9},
                {7, 9}, {6, 9}, {5, 9}, {5, 8}, {5, 7}, {5, 6}, {5, 5}, {6, 5}};
        int[][] ringI = {{7, 6}, {8, 6}, {8, 6}, {8, 6}, {8, 7}, {8, 8}, {8, 8}, {8, 8},
                {7, 8}, {6, 8}, {6, 8}, {6, 8}, {6, 7}, {6, 6}, {6, 6}, {6, 6}};
        int[][] outward = {{0, -1}, {0, -1}, {1, 0}, {1, 0}, {1, 0}, {1, 0}, {0, 1}, {0, 1},
                {0, 1}, {0, 1}, {-1, 0}, {-1, 0}, {-1, 0}, {-1, 0}, {0, -1}, {0, -1}};
        fillColumn(primer, 7, courtY, deckY, 7, glass);
        for (int i = 0; i < CASTLE_SPIRAL_STEPS; i++) {
            int y = courtY + 1 + i;
            int k = i % 16;
            int ox = ringO[k][0];
            int oz = ringO[k][1];
            int ix = ringI[k][0];
            int iz = ringI[k][1];
            set(primer, ox, y, oz, plaster);
            fillColumn(primer, ox, y + 1, y + 4, oz, AIR);
            set(primer, ix, y, iz, plaster);
            fillColumn(primer, ix, y + 1, y + 4, iz, AIR);
            // Glass railing on the outer face; dream lamp posts every 8 steps.
            // Skip the entry/exit mouth cells (k 0 and 15) so the bridge stays open.
            if (k != 0 && k != 15) {
                int rx = ox + outward[k][0];
                int rz = oz + outward[k][1];
                if (i % 8 == 4) {
                    fillColumn(primer, rx, y + 1, y + 2, rz, plaster);
                    set(primer, rx, y + 3, rz, state(ModBlocks.DREAM_LAMP));
                } else {
                    set(primer, rx, y + 1, rz, glass);
                }
            }
            // Slim support columns only on the first lap (upper laps cantilever off
            // the ring, never piercing lower flights).
            if (i < 16 && i % 4 == 0) {
                fillColumn(primer, ox, courtY, y - 1, oz, plaster);
            }
        }
        // Entry bridge from the courtyard into the spiral base (z 2..4, x 6..8).
        for (int x = 6; x <= 8; x++) {
            for (int z = 2; z <= 4; z++) {
                set(primer, x, courtY, z, plaster);
                fillColumn(primer, x, courtY + 1, courtY + 4, z, AIR);
            }
        }
        // Top exit: the last step (i = 47) sits at deckY on ring cell (6,5).
        // Bridge north to (6,4), then step onto the solid deck corridor at z=3
        // (between the shaft and the north wall). From there the perimeter corridor
        // (x=3 / x=12, solid deck around the shaft) leads to the dome hall and the
        // treasure vault in the south strip.
        set(primer, 6, deckY, 4, stone);
        fillColumn(primer, 6, deckY + 1, deckY + 4, 4, AIR);
        fillColumn(primer, 6, deckY + 1, deckY + 4, 3, AIR);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
