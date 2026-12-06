package com.aaaa0ggmc.legacyroom.world.gen.pool;

import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import net.minecraft.util.EnumFacing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Floating Megastructure Island Archipelago solver for Level 37 (Poolrooms).
 * <p>
 * Sculpts large, cohesive, multi-story Poolrooms megastructure islands (~16-28 chunks each,
 * 64x64 to 96x96 blocks) separated by real open-sky misty void channels (1-3 chunks = 16-48 blocks
 * wide, ~32-38% open void for breathing room and monumental silhouettes).
 * <p>
 * Inside EVERY floating island:
 * - A towering Belvedere Citadel Peak (topStory=6..7, Y=74..94+) for sweeping panoramic vistas over
 *   the island, its valley, and neighboring floating islands.
 * - A deep Sunken Sunlit Valley / Plunge Courtyard (topStory=1..2, Y=24..34) carved inside the
 *   island's amphitheater walls.
 * - Sculpted stepped floating-island underbellies (bottomStory=0..2) with ZERO dangling table legs
 *   and ZERO bedrock.
 * - Sweeping 16-block, 32-block, and 48-block arched sky-bridges (porcelain colonnade arches,
 *   elevated glowing turquoise water aqueducts, and glazed skywalks) connecting neighboring floating
 *   islands across open void AND bridging internal sunken valleys.
 */
public final class PoolMegastructureSolver {

    public static final int REGION_CHUNKS = 4;  // 4x4 chunks = 64x64 blocks
    public static final int ISLAND_CELL = 8;    // 8x8 chunks = 128x128 blocks macro-archipelago cell
    public static final int MIN_TOP_STORY = 1;  // Sunken valley rooftop at gy=1 (Y=24)
    public static final int MAX_TOP_STORY = 7;  // Soaring Belvedere citadel peak at gy=7 (Y=84, crowns Y=94+)
    public static final int TOTAL_LAYERS = 9;   // gy=0..8 (allows stair pavilions rising onto gy=7)
    public static final int BASE_Y = 14;        // gy=5 => Y=64 (spawn dry arrival deck at Y=65, stand at 66)

    public enum BridgeStyle {
        COLONNADE_ARCH,
        AQUEDUCT_CANAL,
        GLAZED_SKYWALK
    }

    /** World-continuous vertical profile for any chunk (worldCx, worldCz). topStory < 0 means open sky/void. */
    public static final class ColumnProfile {
        public final int bottomStory; // -1 if open void, else 0..2
        public final int topStory;    // -1 if open void, else 1..7 (open-sky rooftop layer)
        public final boolean isPeak;
        public final boolean isValley;

        ColumnProfile(int bottomStory, int topStory, boolean isPeak, boolean isValley) {
            this.bottomStory = bottomStory;
            this.topStory = topStory;
            this.isPeak = isPeak;
            this.isValley = isValley;
        }

        public boolean isVoid() {
            return topStory < 0;
        }

        public boolean hasStructureAt(int gy) {
            return topStory >= 0 && gy >= bottomStory && gy <= topStory;
        }
    }

    public static final class PlacedPattern {
        public final PoolPattern pattern;
        public final int gx, gy, gz;
        public final int originX, originY, originZ;
        public final long instanceSeed;

        PlacedPattern(PoolPattern pattern, int gx, int gy, int gz, long instanceSeed) {
            this.pattern = pattern;
            this.gx = gx;
            this.gy = gy;
            this.gz = gz;
            this.originX = gx * PoolPattern.CELL_W;
            this.originY = BASE_Y + gy * PoolPattern.CELL_H;
            this.originZ = gz * PoolPattern.CELL_D;
            this.instanceSeed = instanceSeed;
        }
    }

    /** Elevated sky-bridge spanning open void between floating islands OR spanning an island's sunken valley. */
    public static final class CourtyardBridge {
        public final int gx, gy, gz;
        public final boolean alongX;
        public final BridgeStyle style;
        public final int spanLen;   // 1 (16 blocks), 2 (32 blocks), or 3 (48 blocks)
        public final int spanIndex; // 0 .. spanLen - 1

        CourtyardBridge(int gx, int gy, int gz, boolean alongX, BridgeStyle style, int spanLen, int spanIndex) {
            this.gx = gx;
            this.gy = gy;
            this.gz = gz;
            this.alongX = alongX;
            this.style = style;
            this.spanLen = spanLen;
            this.spanIndex = spanIndex;
        }
    }

    public static final class SolvedRegion {
        public final int rx, rz;
        public final int[][] bottomStory;     // [4][4] -1 if open void, else 0..2
        public final int[][] topStory;        // [4][4] -1 if open void, else 1..7
        public final List<PlacedPattern> placements;
        public final List<CourtyardBridge> bridges;
        public final boolean[][][] occupied;  // [4][TOTAL_LAYERS][4]
        public final boolean[][][] isRooftop; // [4][TOTAL_LAYERS][4]
        public final int[][][] ownerIndex;    // [4][TOTAL_LAYERS][4]

        SolvedRegion(int rx, int rz, int[][] bottomStory, int[][] topStory,
                     List<PlacedPattern> placements, List<CourtyardBridge> bridges,
                     boolean[][][] occupied, boolean[][][] isRooftop, int[][][] ownerIndex) {
            this.rx = rx;
            this.rz = rz;
            this.bottomStory = bottomStory;
            this.topStory = topStory;
            this.placements = placements;
            this.bridges = bridges;
            this.occupied = occupied;
            this.isRooftop = isRooftop;
            this.ownerIndex = ownerIndex;
        }
    }

    private static final ColumnProfile VOID_PROFILE = new ColumnProfile(-1, -1, false, false);

    private static final Map<Long, SolvedRegion> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<Long, SolvedRegion>(96, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Long, SolvedRegion> eldest) {
                    return size() > 64;
                }
            });

    private PoolMegastructureSolver() {
    }

    /**
     * Pure deterministic floating-island archipelago profile for any world chunk (worldCx, worldCz).
     * Seamless across all 64x64 region borders.
     */
    public static ColumnProfile columnProfile(long seed, int worldCx, int worldCz) {
        int baseIx = Math.floorDiv(worldCx, ISLAND_CELL);
        int baseIz = Math.floorDiv(worldCz, ISLAND_CELL);

        double bestNorm = 999.0;
        int bestIx = 0, bestIz = 0;
        double bestCx = 0.0, bestCz = 0.0, bestRadius = 3.0;

        // Subtle organic shape distortion so islands have architectural bays & peninsulas
        double warp = (BackroomsNoiseField.warpedFbm2d(seed ^ 0x37151AL, worldCx, worldCz, 0.22, 0.35) - 0.5) * 0.65;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int ix = baseIx + dx;
                int iz = baseIz + dz;
                long ih = BackroomsNoiseField.hash2(seed ^ 0x37A8C1L, ix, iz);

                double cx, cz, radius;
                if (ix == 0 && iz == 0) {
                    // Anchor spawn island squarely around (0, 0) so spawn is a grand terraced island
                    cx = 0.6;
                    cz = 0.4;
                    radius = 3.65;
                } else {
                    double jx = 1.6 + (Math.floorMod(ih, 1000L) / 1000.0) * 4.8;
                    double jz = 1.6 + (Math.floorMod(ih >>> 12, 1000L) / 1000.0) * 4.8;
                    cx = ix * (double) ISLAND_CELL + jx;
                    cz = iz * (double) ISLAND_CELL + jz;
                    // Radius 3.2 .. 4.1 chunks => ~30..48 chunks (~95x95 to 130x130 blocks) per floating island,
                    // tuned so a representative 16x16-chunk survey reads ~30-42% open-sky void channels.
                    radius = 3.2 + (Math.floorMod(ih >>> 24, 1000L) / 1000.0) * 0.90;
                }

                double dist = Math.hypot(worldCx - cx, worldCz - cz);
                // Mix Euclidean + Chebyshev lightly so island edges look architectural rather than circular blobs
                double cheb = Math.max(Math.abs(worldCx - cx), Math.abs(worldCz - cz));
                double archDist = dist * 0.72 + cheb * 0.28;
                double norm = archDist / Math.max(1.8, radius + warp);
                if (norm < bestNorm) {
                    bestNorm = norm;
                    bestIx = ix;
                    bestIz = iz;
                    bestCx = cx;
                    bestCz = cz;
                    bestRadius = radius;
                }
            }
        }

        // Real open-sky void channel separating floating megastructure islands!
        if (bestNorm > 1.0 && !(worldCx == 0 && worldCz == 0)) {
            return VOID_PROFILE;
        }

        if (worldCx == 0 && worldCz == 0) {
            return new ColumnProfile(0, 5, false, false); // Safe sunlit mid-terrace arrival at Y=64..66
        }

        // Inside a floating megastructure island: compute its Belvedere Citadel Peak & Sunken Courtyard Valley!
        long ih = BackroomsNoiseField.hash2(seed ^ 0x37F0CA1L, bestIx, bestIz);
        double angle = (Math.floorMod(ih, 360L)) * (Math.PI / 180.0);
        double peakDist = bestRadius * 0.46;
        double valDist = bestRadius * 0.42;

        double peakX = bestCx + Math.cos(angle) * peakDist;
        double peakZ = bestCz + Math.sin(angle) * peakDist;
        double valX = bestCx - Math.cos(angle) * valDist;
        double valZ = bestCz - Math.sin(angle) * valDist;

        double dPeak = Math.hypot(worldCx - peakX, worldCz - peakZ);
        double dVal = Math.hypot(worldCx - valX, worldCz - valZ);

        // Base terraced island profile: higher toward core (4..5), stepping down at outer rim (2..4)
        double rimDrop = bestNorm > 0.72 ? (bestNorm - 0.72) / 0.28 : 0.0;
        double h = 4.6 - rimDrop * 1.9;

        // Subtle local architectural block stepping (+/- 0.7 story)
        long sh = BackroomsNoiseField.hash2(seed ^ 0x3757EBL, Math.floorDiv(worldCx, 2), Math.floorDiv(worldCz, 2));
        h += ((int) Math.floorMod(sh, 3L) - 1) * 0.55;

        // Lift boldly at the island's Belvedere Citadel Peak ("站得高看得远的地方") -> story 6..7 (Y=74..94+)
        boolean isPeak = false;
        if (dPeak < 1.65) {
            double k = 1.0 - (dPeak / 1.65);
            h += k * k * 3.1;
            if (dPeak < 1.15) isPeak = true;
        }

        // Carve dramatically down at the island's Sunken Sunlit Valley ("谷点") -> story 1..2 (Y=24..34)
        boolean isValley = false;
        if (dVal < 1.55) {
            double k = 1.0 - (dVal / 1.55);
            h -= k * k * 3.3;
            if (dVal < 1.10) isValley = true;
        }

        int top = (int) Math.round(h);
        if (isPeak && top < 6) top = 6;
        if (isValley && top > 2) top = 2;
        if (top < MIN_TOP_STORY) top = MIN_TOP_STORY;
        if (top > MAX_TOP_STORY) top = MAX_TOP_STORY;

        // Sculpted floating-island underbelly: tapers cleanly upward along the island's outer cliffs!
        int bottom = 0;
        if (bestNorm > 0.84) {
            bottom = 2;
        } else if (bestNorm > 0.64) {
            bottom = 1;
        }
        // Always guarantee at least 1 full indoor story beneath every rooftop terrace
        if (bottom > top - 1) {
            bottom = Math.max(0, top - 1);
        }

        return new ColumnProfile(bottom, top, isPeak, isValley);
    }

    public static SolvedRegion getRegion(long seed, int rx, int rz) {
        long key = BackroomsNoiseField.hash3(seed ^ 0x37A50L, rx, 0, rz);
        SolvedRegion hit = CACHE.get(key);
        if (hit != null && hit.rx == rx && hit.rz == rz) {
            return hit;
        }
        SolvedRegion built = solveRegion(seed, rx, rz);
        CACHE.put(key, built);
        return built;
    }

    /** Symmetric shared-edge portal decision across both intra-region AND inter-region chunk boundaries. */
    public static boolean isPortalOpen(long seed, int worldCx, int worldCz, int gy, EnumFacing dir) {
        if (dir == EnumFacing.NORTH) {
            return isPortalOpen(seed, worldCx, worldCz - 1, gy, EnumFacing.SOUTH);
        }
        if (dir == EnumFacing.WEST) {
            return isPortalOpen(seed, worldCx - 1, worldCz, gy, EnumFacing.EAST);
        }
        if (dir == EnumFacing.SOUTH && (worldCx & 1) == 0) {
            return true;
        }
        if (dir == EnumFacing.EAST && ((worldCz & 1) == 0 || (worldCx & 1) != 0)) {
            return true;
        }
        long salt = (dir == EnumFacing.SOUTH ? 0x3750L : 0x37EAL) ^ (gy * 0x9E3779B9L);
        return (BackroomsNoiseField.hash2(seed ^ salt, worldCx, worldCz) & 3L) != 0L;
    }

    private static SolvedRegion solveRegion(long seed, int rx, int rz) {
        PoolPatternRegistry.ensureLoaded();
        long rseed = BackroomsNoiseField.hash2(seed ^ 0x371234L, rx, rz);
        boolean spawnRegion = (rx == 0 && rz == 0);
        int baseCx = rx * REGION_CHUNKS;
        int baseCz = rz * REGION_CHUNKS;

        int[][] bottomStory = new int[4][4];
        int[][] topStory = new int[4][4];
        int maxTopInRegion = -1;
        for (int x = 0; x < 4; x++) {
            for (int z = 0; z < 4; z++) {
                ColumnProfile cp = columnProfile(seed, baseCx + x, baseCz + z);
                bottomStory[x][z] = cp.bottomStory;
                topStory[x][z] = cp.topStory;
                if (cp.topStory > maxTopInRegion) {
                    maxTopInRegion = cp.topStory;
                }
            }
        }

        boolean[][][] occ = new boolean[4][TOTAL_LAYERS][4];
        boolean[][][] roof = new boolean[4][TOTAL_LAYERS][4];
        int[][][] owner = new int[4][TOTAL_LAYERS][4];
        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < TOTAL_LAYERS; y++) {
                for (int z = 0; z < 4; z++) {
                    owner[x][y][z] = -1;
                }
            }
        }

        List<PlacedPattern> placements = new ArrayList<>();
        List<PoolPattern> indoorPool = PoolPatternRegistry.getIndoor();
        List<PoolPattern> stairPool = PoolPatternRegistry.getStairs();
        List<PoolPattern> roofPool = PoolPatternRegistry.getRooftops();
        List<PoolPattern> courtPool = PoolPatternRegistry.getCourtyards();

        if (maxTopInRegion >= MIN_TOP_STORY) {
            // 1. Place guaranteed multi-story staircases connecting every occupied story pair (including rooftops!)
            if (!stairPool.isEmpty()) {
                for (int sy = 0; sy < maxTopInRegion; sy++) {
                    long sth = BackroomsNoiseField.hash3(rseed ^ 0x57A1FL, sy, rx, rz);
                    for (int tries = 0; tries < 24; tries++) {
                        // Position first, then diversity-aware pick so demotion sees the real candidate footprint.
                        int gx = (int) Math.floorMod(sth >>> (tries % 16), 4L);
                        int gz = (int) Math.floorMod(sth >>> ((tries + 5) % 16), 4L);
                        PoolPattern pat = pickDiverse(stairPool, sth ^ (tries * 97L), 2, 2, 2, sy,
                                owner, placements, gx, sy, gz);
                        if (pat == null) break;
                        if (spawnRegion && gx == 0 && gz == 0 && sy + pat.gy > topStory[0][0]) {
                            continue;
                        }
                        if (canPlaceStair(occ, bottomStory, topStory, gx, sy, gz, pat)) {
                            place(placements, occ, roof, owner, pat, gx, sy, gz, sth ^ (tries * 31L), false);
                            break;
                        }
                    }
                }
            }

            // 2. Greedy Big-First 3D Multi-Cell & Double-Height Indoor Packing inside each island.
            //    Anti-monotony: a blueprint already touching this footprint is strongly demoted so
            //    adjacent rooms read as varied architecture instead of repeated clones.
            int[][] multiSizes = {
                    {2, 2, 2}, {2, 2, 1}, {1, 2, 2}, {2, 1, 2}, {1, 2, 1}, {2, 1, 1}, {1, 1, 2}
            };
            for (int[] dim : multiSizes) {
                List<PoolPattern> matching = filterExactSize(indoorPool, dim[0], dim[1], dim[2]);
                if (matching.isEmpty()) continue;
                for (int gy = 0; gy < maxTopInRegion; gy++) {
                    if (gy + dim[1] > maxTopInRegion) continue;
                    for (int gx = 0; gx <= 4 - dim[0]; gx++) {
                        for (int gz = 0; gz <= 4 - dim[2]; gz++) {
                            long ph = BackroomsNoiseField.hash3(rseed ^ (dim[0] * 131L + dim[1] * 17L + dim[2] * 7L), gx, gy, gz);
                            if ((ph & 3L) != 0L && (dim[0] * dim[1] * dim[2] >= 4)) continue;
                            if ((ph & 1L) != 0L && (dim[0] * dim[1] * dim[2] == 2)) continue;
                            PoolPattern pat = null;
                            for (int tries = 0; tries < 4; tries++) {
                                pat = pickDiverse(matching, (ph >>> 4) ^ (tries * 0x9E3779B9L), dim[0], dim[1], dim[2], gy,
                                        owner, placements, gx, gy, gz, true);
                                if (pat == null || canPlaceIndoor(occ, bottomStory, topStory, gx, gy, gz, pat)) break;
                            }
                            if (pat != null && canPlaceIndoor(occ, bottomStory, topStory, gx, gy, gz, pat)) {
                                place(placements, occ, roof, owner, pat, gx, gy, gz, ph, false);
                            }
                        }
                    }
                }
            }

            // 3. Dense fill every remaining indoor cell bottomStory .. topStory-1 inside islands
            List<PoolPattern> indoor1x1 = filterExactSize(indoorPool, 1, 1, 1);
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz < 4; gz++) {
                    int bs = bottomStory[gx][gz];
                    int ts = topStory[gx][gz];
                    if (ts < 0) continue;
                    for (int gy = bs; gy < ts; gy++) {
                        if (occ[gx][gy][gz]) continue;
                        long ph = BackroomsNoiseField.hash3(rseed ^ 0x1D00L, gx, gy, gz);
                        PoolPattern pat = null;
                        if (!courtPool.isEmpty() && gy == ts - 1 && (ph & 7L) == 0L && !(spawnRegion && gx == 0 && gz == 0)) {
                            pat = pickWeighted(courtPool, ph >>> 5, 1, 1, 1, gy);
                        }
                        if (pat == null) {
                            pat = pickDiverse(indoor1x1, ph >>> 4, 1, 1, 1, gy, owner, placements, gx, gy, gz);
                        }
                        if (pat != null) {
                            place(placements, occ, roof, owner, pat, gx, gy, gz, ph, false);
                        }
                    }
                }
            }

            // 4. Crown every island column's exact topStory with sunlit open-sky rooftop terraces.
            //    Anti-monotony demotes a terrace blueprint already abutting this footprint.
            if (!roofPool.isEmpty()) {
                int[][] roofDims = {{2, 1, 2}, {2, 1, 1}, {1, 1, 2}, {1, 1, 1}};
                for (int[] dim : roofDims) {
                    List<PoolPattern> matching = filterExactSize(roofPool, dim[0], dim[1], dim[2]);
                    if (matching.isEmpty()) continue;
                    for (int gx = 0; gx <= 4 - dim[0]; gx++) {
                        for (int gz = 0; gz <= 4 - dim[2]; gz++) {
                            int ts = topStory[gx][gz];
                            if (ts < 0) continue;
                            if (spawnRegion && gx == 0 && gz == 0 && (dim[0] > 1 || dim[2] > 1)) continue;
                            long ph = BackroomsNoiseField.hash3(rseed ^ 0x800FL, gx + dim[0] * 13, ts, gz + dim[2] * 29);
                            PoolPattern pat = null;
                            for (int tries = 0; tries < 4; tries++) {
                                pat = pickDiverse(matching, (ph >>> 3) ^ (tries * 0x9E3779B9L), dim[0], dim[1], dim[2], ts,
                                        owner, placements, gx, ts, gz);
                                if (pat == null || canPlaceRooftop(occ, topStory, gx, ts, gz, pat)) break;
                            }
                            if (pat != null && canPlaceRooftop(occ, topStory, gx, ts, gz, pat)) {
                                place(placements, occ, roof, owner, pat, gx, ts, gz, ph, true);
                            }
                        }
                    }
                }
            }
        }

        // 5. Span dramatic inter-island sky-bridges across open void channels AND intra-island valley bridges!
        List<CourtyardBridge> bridges = solveSkyBridges(seed, rseed, baseCx, baseCz, bottomStory, topStory, occ);

        return new SolvedRegion(rx, rz, bottomStory, topStory, placements, bridges, occ, roof, owner);
    }

    private static List<CourtyardBridge> solveSkyBridges(long seed, long rseed, int baseCx, int baseCz,
                                                         int[][] bottomStory, int[][] topStory, boolean[][][] occ) {
        List<CourtyardBridge> bridges = new ArrayList<>();
        boolean[][][] hasBridge = new boolean[4][TOTAL_LAYERS][4];
        int[][] bridgesInColumn = new int[4][4];

        // Scan mid-to-upper levels first so soaring inter-island bridges & valley overpasses look iconic!
        for (int gy = MAX_TOP_STORY; gy >= 2; gy--) {
            // 5a. 1-cell (16-block) sky-bridges across open void gaps or sunken valleys
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz < 4; gz++) {
                    if (!isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz)) continue;

                    boolean westSolid = isStorySolid(seed, baseCx, baseCz, occ, gx - 1, gy, gz);
                    boolean eastSolid = isStorySolid(seed, baseCx, baseCz, occ, gx + 1, gy, gz);
                    boolean northSolid = isStorySolid(seed, baseCx, baseCz, occ, gx, gy, gz - 1);
                    boolean southSolid = isStorySolid(seed, baseCx, baseCz, occ, gx, gy, gz + 1);

                    boolean canX = westSolid && eastSolid;
                    boolean canZ = northSolid && southSolid;
                    if (!canX && !canZ) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB81D9EL, gx, gy, gz);
                    // Higher activation over true open void channels (~75%) so floating islands link clearly!
                    boolean overVoid = topStory[gx][gz] < 0;
                    if (Math.floorMod(bh, 10L) >= (overVoid ? 8L : 6L)) continue;

                    boolean alongX = canX && (!canZ || ((bh >>> 4) & 1L) == 0L);
                    BridgeStyle style = pickBridgeStyle(bh >>> 6);
                    bridges.add(new CourtyardBridge(gx, gy, gz, alongX, style, 1, 0));
                    hasBridge[gx][gy][gz] = true;
                    bridgesInColumn[gx][gz]++;
                }
            }

            // 5b. 2-cell (32-block) sweeping inter-island & canyon bridges along X and Z
            for (int gz = 0; gz < 4; gz++) {
                for (int gx = 0; gx <= 2; gx++) {
                    if (!isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz)
                            || !isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx + 1, gy, gz)) continue;
                    if (!isStorySolid(seed, baseCx, baseCz, occ, gx - 1, gy, gz)
                            || !isStorySolid(seed, baseCx, baseCz, occ, gx + 2, gy, gz)) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB82A1EL, gx, gy, gz);
                    if (Math.floorMod(bh, 10L) >= 7L) continue;
                    BridgeStyle style = pickBridgeStyle(bh >>> 3);
                    bridges.add(new CourtyardBridge(gx, gy, gz, true, style, 2, 0));
                    bridges.add(new CourtyardBridge(gx + 1, gy, gz, true, style, 2, 1));
                    hasBridge[gx][gy][gz] = true;
                    hasBridge[gx + 1][gy][gz] = true;
                    bridgesInColumn[gx][gz]++;
                    bridgesInColumn[gx + 1][gz]++;
                }
            }
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz <= 2; gz++) {
                    if (!isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz)
                            || !isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz + 1)) continue;
                    if (!isStorySolid(seed, baseCx, baseCz, occ, gx, gy, gz - 1)
                            || !isStorySolid(seed, baseCx, baseCz, occ, gx, gy, gz + 2)) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB82B2EL, gx, gy, gz);
                    if (Math.floorMod(bh, 10L) >= 7L) continue;
                    BridgeStyle style = pickBridgeStyle(bh >>> 3);
                    bridges.add(new CourtyardBridge(gx, gy, gz, false, style, 2, 0));
                    bridges.add(new CourtyardBridge(gx, gy, gz + 1, false, style, 2, 1));
                    hasBridge[gx][gy][gz] = true;
                    hasBridge[gx][gy][gz + 1] = true;
                    bridgesInColumn[gx][gz]++;
                    bridgesInColumn[gx][gz + 1]++;
                }
            }

            // 5c. 3-cell (48-block!) monumental inter-island bridges spanning wide open-void chasms
            for (int gz = 0; gz < 4; gz++) {
                for (int gx = 0; gx <= 1; gx++) {
                    if (!isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz)
                            || !isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx + 1, gy, gz)
                            || !isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx + 2, gy, gz)) continue;
                    if (!isStorySolid(seed, baseCx, baseCz, occ, gx - 1, gy, gz)
                            || !isStorySolid(seed, baseCx, baseCz, occ, gx + 3, gy, gz)) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB83C1EL, gx, gy, gz);
                    if (Math.floorMod(bh, 10L) >= 6L) continue;
                    BridgeStyle style = pickBridgeStyle(bh >>> 3);
                    for (int k = 0; k < 3; k++) {
                        bridges.add(new CourtyardBridge(gx + k, gy, gz, true, style, 3, k));
                        hasBridge[gx + k][gy][gz] = true;
                        bridgesInColumn[gx + k][gz]++;
                    }
                }
            }
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz <= 1; gz++) {
                    if (!isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz)
                            || !isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz + 1)
                            || !isBridgeAirCell(topStory, occ, hasBridge, bridgesInColumn, gx, gy, gz + 2)) continue;
                    if (!isStorySolid(seed, baseCx, baseCz, occ, gx, gy, gz - 1)
                            || !isStorySolid(seed, baseCx, baseCz, occ, gx, gy, gz + 3)) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB83D2EL, gx, gy, gz);
                    if (Math.floorMod(bh, 10L) >= 6L) continue;
                    BridgeStyle style = pickBridgeStyle(bh >>> 3);
                    for (int k = 0; k < 3; k++) {
                        bridges.add(new CourtyardBridge(gx, gy, gz + k, false, style, 3, k));
                        hasBridge[gx][gy][gz + k] = true;
                        bridgesInColumn[gx][gz + k]++;
                    }
                }
            }
        }
        return bridges;
    }

    private static boolean isBridgeAirCell(int[][] topStory, boolean[][][] occ, boolean[][][] hasBridge,
                                           int[][] bridgesInColumn, int gx, int gy, int gz) {
        // Must be open sky above this column's rooftop (or open void where topStory == -1)
        if (topStory[gx][gz] >= 0 && gy <= topStory[gx][gz]) return false;
        if (occ[gx][gy][gz] || hasBridge[gx][gy][gz]) return false;
        if (bridgesInColumn[gx][gz] >= 2) return false;
        if (gy > 0 && hasBridge[gx][gy - 1][gz]) return false;
        if (gy + 1 < TOTAL_LAYERS && hasBridge[gx][gy + 1][gz]) return false;
        return true;
    }

    /** True if the neighbor cell (intra- or cross-region) has real solid structure at story gy. */
    public static boolean isStorySolid(long seed, int baseCx, int baseCz,
                                       boolean[][][] occ, int gx, int gy, int gz) {
        if (gy < 0 || gy >= TOTAL_LAYERS) return false;
        if (gx >= 0 && gx < 4 && gz >= 0 && gz < 4) {
            return occ[gx][gy][gz];
        }
        ColumnProfile cp = columnProfile(seed, baseCx + gx, baseCz + gz);
        return cp.hasStructureAt(gy);
    }

    private static BridgeStyle pickBridgeStyle(long h) {
        int r = (int) Math.floorMod(h, 5L);
        if (r <= 1) return BridgeStyle.COLONNADE_ARCH;
        if (r <= 3) return BridgeStyle.AQUEDUCT_CANAL;
        return BridgeStyle.GLAZED_SKYWALK;
    }

    private static boolean canPlaceStair(boolean[][][] occ, int[][] bottomStory, int[][] topStory,
                                         int gx, int gy, int gz, PoolPattern pat) {
        if (gx < 0 || gy < 0 || gz < 0 || gx + pat.gx > 4 || gy + pat.gy > TOTAL_LAYERS || gz + pat.gz > 4) {
            return false;
        }
        // Keep indoor enclosed staircases strictly below topStory so 100% of every island's
        // top layer is crowned by rich sunlit open-sky rooftop patterns (ZERO bald flat roofs!).
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int z = gz; z < gz + pat.gz; z++) {
                if (topStory[x][z] < 0 || gy < bottomStory[x][z] || gy + pat.gy > topStory[x][z]) {
                    return false;
                }
                for (int y = gy; y < gy + pat.gy; y++) {
                    if (occ[x][y][z]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean canPlaceIndoor(boolean[][][] occ, int[][] bottomStory, int[][] topStory,
                                          int gx, int gy, int gz, PoolPattern pat) {
        if (gx < 0 || gy < 0 || gz < 0 || gx + pat.gx > 4 || gy + pat.gy > TOTAL_LAYERS || gz + pat.gz > 4) {
            return false;
        }
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int z = gz; z < gz + pat.gz; z++) {
                if (topStory[x][z] < 0 || gy < bottomStory[x][z] || gy + pat.gy > topStory[x][z]) {
                    return false;
                }
                for (int y = gy; y < gy + pat.gy; y++) {
                    if (occ[x][y][z]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean canPlaceRooftop(boolean[][][] occ, int[][] topStory, int gx, int gy, int gz, PoolPattern pat) {
        if (gx < 0 || gz < 0 || gx + pat.gx > 4 || gz + pat.gz > 4 || gy <= 0 || gy >= TOTAL_LAYERS) {
            return false;
        }
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int z = gz; z < gz + pat.gz; z++) {
                if (topStory[x][z] != gy || occ[x][gy][z] || !occ[x][gy - 1][z]) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void place(List<PlacedPattern> placements, boolean[][][] occ, boolean[][][] roof,
                              int[][][] owner, PoolPattern pat, int gx, int gy, int gz, long instSeed, boolean isRoof) {
        int idx = placements.size();
        placements.add(new PlacedPattern(pat, gx, gy, gz, instSeed));
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int y = gy; y < gy + pat.gy; y++) {
                for (int z = gz; z < gz + pat.gz; z++) {
                    occ[x][y][z] = true;
                    roof[x][y][z] = isRoof;
                    owner[x][y][z] = idx;
                }
            }
        }
    }

    private static List<PoolPattern> filterExactSize(List<PoolPattern> src, int gx, int gy, int gz) {
        List<PoolPattern> out = new ArrayList<>();
        for (PoolPattern p : src) {
            if (p.gx == gx && p.gy == gy && p.gz == gz) {
                out.add(p);
            }
        }
        return out;
    }

    private static PoolPattern pickWeighted(List<PoolPattern> pool, long h, int maxGx, int maxGy, int maxGz, int story) {
        return pickWeighted(pool, h, maxGx, maxGy, maxGz, story, null);
    }

    private static PoolPattern pickWeighted(List<PoolPattern> pool, long h, int maxGx, int maxGy, int maxGz, int story,
                                            Map<String, Integer> demote) {
        int total = 0;
        for (PoolPattern p : pool) {
            if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz && story >= p.minStory && story <= p.maxStory) {
                total += effectiveWeight(p, demote);
            }
        }
        if (total <= 0) {
            for (PoolPattern p : pool) {
                if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz) total += effectiveWeight(p, demote);
            }
            if (total <= 0) return null;
            int pick = (int) Math.floorMod(h, (long) total);
            for (PoolPattern p : pool) {
                if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz) {
                    pick -= effectiveWeight(p, demote);
                    if (pick < 0) return p;
                }
            }
            return null;
        }
        int pick = (int) Math.floorMod(h, (long) total);
        for (PoolPattern p : pool) {
            if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz && story >= p.minStory && story <= p.maxStory) {
                pick -= effectiveWeight(p, demote);
                if (pick < 0) return p;
            }
        }
        return null;
    }

    /** Weight after anti-monotony demotion: repeated neighbors drop to 1/16 per touch (floor of 1). */
    private static int effectiveWeight(PoolPattern p, Map<String, Integer> demote) {
        int w = Math.max(1, p.weight);
        if (demote != null) {
            Integer d = demote.get(p.id);
            if (d != null && d > 0) {
                w = Math.max(1, w >> (4 * Math.min(d, 3)));
            }
        }
        return w;
    }

    /**
     * Diversity-aware weighted pick: any blueprint already occupying a cell face-adjacent to this
     * footprint is strongly demoted, so neighboring rooms/terraces read as varied architecture
     * instead of repeated clones. Purely deterministic — the demotion map is derived only from
     * placements already committed in this region.
     */
    private static PoolPattern pickDiverse(List<PoolPattern> pool, long h, int gx, int gy, int gz, int story,
                                           int[][][] owner, List<PlacedPattern> placements, int px, int py, int pz) {
        return pickDiverse(pool, h, gx, gy, gz, story, owner, placements, px, py, pz, false);
    }

    /**
     * @param allowSkip when true and every candidate blueprint is already face-adjacent horizontally,
     *                  return null instead of cloning — the dense 1x1 fill pass will cover the cells.
     */
    private static PoolPattern pickDiverse(List<PoolPattern> pool, long h, int gx, int gy, int gz, int story,
                                           int[][][] owner, List<PlacedPattern> placements, int px, int py, int pz,
                                           boolean allowSkip) {
        Map<String, Integer> demote = new HashMap<>();
        Map<String, Integer> horiz = new HashMap<>();
        for (int x = px; x < px + gx; x++) {
            for (int y = py; y < py + gy; y++) {
                for (int z = pz; z < pz + gz; z++) {
                    tallyNeighborId(demote, owner, placements, x - 1, y, z);
                    tallyNeighborId(demote, owner, placements, x + 1, y, z);
                    if (y > 0) tallyNeighborId(demote, owner, placements, x, y - 1, z);
                    if (y + 1 < TOTAL_LAYERS) tallyNeighborId(demote, owner, placements, x, y + 1, z);
                    tallyNeighborId(demote, owner, placements, x, y, z - 1);
                    tallyNeighborId(demote, owner, placements, x, y, z + 1);
                    tallyNeighborId(horiz, owner, placements, x - 1, y, z);
                    tallyNeighborId(horiz, owner, placements, x + 1, y, z);
                    tallyNeighborId(horiz, owner, placements, x, y, z - 1);
                    tallyNeighborId(horiz, owner, placements, x, y, z + 1);
                }
            }
        }
        // Hard anti-clone rule: a blueprint already face-adjacent in the same horizontal plane is
        // ineligible; only relaxed (back to heavy demotion) when that would leave zero candidates.
        List<PoolPattern> fresh = new ArrayList<>();
        for (PoolPattern p : pool) {
            Integer d = horiz.get(p.id);
            if (d == null || d == 0) fresh.add(p);
        }
        if (fresh.isEmpty() && allowSkip) return null;
        return pickWeighted(fresh.isEmpty() ? pool : fresh, h, gx, gy, gz, story, demote);
    }

    private static void tallyNeighborId(Map<String, Integer> demote, int[][][] owner,
                                        List<PlacedPattern> placements, int x, int y, int z) {
        if (x < 0 || x >= 4 || y < 0 || y >= TOTAL_LAYERS || z < 0 || z >= 4) return;
        int oi = owner[x][y][z];
        if (oi < 0 || oi >= placements.size()) return;
        String id = placements.get(oi).pattern.id;
        Integer cur = demote.get(id);
        demote.put(id, cur == null ? 1 : cur + 1);
    }
}
