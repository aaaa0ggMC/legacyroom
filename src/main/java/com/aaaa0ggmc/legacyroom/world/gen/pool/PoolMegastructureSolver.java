package com.aaaa0ggmc.legacyroom.world.gen.pool;

import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import net.minecraft.util.EnumFacing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dramatic multi-level terraced 3D Poolrooms megastructure packing solver over 4x4 chunk (64x64) regions.
 * <p>
 * Uses continuous world-space macro-topography with crisp architectural stepping to create bold 60-70 block
 * vertical skyline relief: deep sunken sunlit pool canyons (topStory=1..2, Y=24..34), sweeping mid-level
 * amphitheater terraces (topStory=3..5, Y=44..64), and soaring white-tiled bathhouse citadels (topStory=6..7,
 * Y=74..84 with rooftop arches/pavilions reaching Y=94+). Open-air canyons and stepped valleys between
 * taller towers are spanned by visible multi-level sky-bridges (porcelain colonnade arches, elevated
 * turquoise water aqueducts, and glazed skywalks) — ZERO dangling table legs!
 */
public final class PoolMegastructureSolver {

    public static final int REGION_CHUNKS = 4;  // 4x4 chunks = 64x64 blocks
    public static final int MIN_TOP_STORY = 1;  // Sunken canyon rooftop at gy=1 (Y=24)
    public static final int MAX_TOP_STORY = 7;  // Soaring citadel rooftop at gy=7 (Y=84, crowns up to Y=94)
    public static final int TOTAL_LAYERS = 9;   // gy=0..8 (gy=8 allows stair pavilions rising out of gy=7)
    public static final int BASE_Y = 14;        // gy=5 => Y=64 (spawn dry deck at Y=65, player stands at 66)

    public enum BridgeStyle {
        COLONNADE_ARCH,
        AQUEDUCT_CANAL,
        GLAZED_SKYWALK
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

    /** Visible elevated sky-bridge spanning an open canyon or lower terrace between two taller buildings. */
    public static final class CourtyardBridge {
        public final int gx, gy, gz;
        public final boolean alongX;     // true = connects West to East; false = connects North to South
        public final BridgeStyle style;
        public final int spanPart;       // 0 = single-cell full span, 1 = first half of 2-cell span, 2 = second half

        CourtyardBridge(int gx, int gy, int gz, boolean alongX, BridgeStyle style, int spanPart) {
            this.gx = gx;
            this.gy = gy;
            this.gz = gz;
            this.alongX = alongX;
            this.style = style;
            this.spanPart = spanPart;
        }
    }

    public static final class SolvedRegion {
        public final int rx, rz;
        public final int[][] topStory;        // [4][4] gy index of open-sky rooftop terrace (1..7)
        public final List<PlacedPattern> placements;
        public final List<CourtyardBridge> bridges;
        public final boolean[][][] occupied;  // [4][TOTAL_LAYERS][4]
        public final boolean[][][] isRooftop; // [4][TOTAL_LAYERS][4]
        public final int[][][] ownerIndex;    // [4][TOTAL_LAYERS][4]

        SolvedRegion(int rx, int rz, int[][] topStory, List<PlacedPattern> placements,
                     List<CourtyardBridge> bridges, boolean[][][] occupied,
                     boolean[][][] isRooftop, int[][][] ownerIndex) {
            this.rx = rx;
            this.rz = rz;
            this.topStory = topStory;
            this.placements = placements;
            this.bridges = bridges;
            this.occupied = occupied;
            this.isRooftop = isRooftop;
            this.ownerIndex = ownerIndex;
        }
    }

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
     * World-continuous architectural skyline height (in stories, 1..7) for any world chunk (worldCx, worldCz).
     * Pure deterministic function so tall citadels, mid terraces, and deep sunlit canyons flow seamlessly
     * across 64x64 macro-region boundaries.
     */
    public static int columnTopStory(long seed, int worldCx, int worldCz) {
        if (worldCx == 0 && worldCz == 0) {
            return 5; // Safe sunlit mid-terrace arrival at Y=64..66
        }
        // Bold macro relief: towers vs sunken sunlit valleys (~5-6 chunk wavelength = ~80-96 blocks)
        double macro = BackroomsNoiseField.warpedFbm2d(seed ^ 0x374E16L, worldCx, worldCz, 0.17, 0.42);
        // Secondary canyon-carving ridge wave so deep open canyons slice cleanly between tall citadels
        double canyon = BackroomsNoiseField.value2d(seed ^ 0x37CA90L, worldCx * 0.24, worldCz * 0.24);
        // Quantized 2x2 architectural block-stepping so clusters read as crisp stepped towers & plazas
        int bx = Math.floorDiv(worldCx, 2);
        int bz = Math.floorDiv(worldCz, 2);
        long bh = BackroomsNoiseField.hash2(seed ^ 0x37B10CL, bx, bz);
        double blockStep = ((int) Math.floorMod(bh, 3L) - 1) * 0.14; // -0.14, 0, +0.14

        // High-contrast S-curve pushes values toward dramatic high towers (6..7) and deep valleys (1..2)
        double combined = macro * 0.72 + canyon * 0.28 + blockStep;
        if (combined < 0.0) combined = 0.0;
        if (combined > 1.0) combined = 1.0;
        // Contrast stretch around 0.5
        double contrasted = combined < 0.5
                ? 0.5 * Math.pow(combined * 2.0, 1.45)
                : 1.0 - 0.5 * Math.pow((1.0 - combined) * 2.0, 1.45);

        int story = MIN_TOP_STORY + (int) Math.round(contrasted * (MAX_TOP_STORY - MIN_TOP_STORY));

        // Occasional dramatic single-chunk sunken plunge plaza or corner turret accent (+/-1 story)
        long ch = BackroomsNoiseField.hash2(seed ^ 0x37C044L, worldCx, worldCz);
        int accent = (int) Math.floorMod(ch, 9L);
        if (accent == 0 && story >= 4) {
            story -= 2; // Sharp 2-story courtyard step-down for dramatic multi-level sky-bridges!
        } else if (accent == 1 && story <= 5) {
            story += 1; // Elevated turret terrace
        }

        if (story < MIN_TOP_STORY) story = MIN_TOP_STORY;
        if (story > MAX_TOP_STORY) story = MAX_TOP_STORY;
        return story;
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

        int[][] topStory = new int[4][4];
        int maxTopInRegion = MIN_TOP_STORY;
        for (int x = 0; x < 4; x++) {
            for (int z = 0; z < 4; z++) {
                int ts = columnTopStory(seed, baseCx + x, baseCz + z);
                topStory[x][z] = ts;
                if (ts > maxTopInRegion) {
                    maxTopInRegion = ts;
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

        // 1. Place guaranteed multi-story staircases connecting every occupied story transition
        //    (including rising from top indoor story onto sunlit rooftops!)
        if (!stairPool.isEmpty()) {
            for (int sy = 0; sy < maxTopInRegion; sy++) {
                long sth = BackroomsNoiseField.hash3(rseed ^ 0x57A1FL, sy, rx, rz);
                int placed = 0;
                for (int tries = 0; tries < 24 && placed < 1; tries++) {
                    PoolPattern pat = pickWeighted(stairPool, sth ^ (tries * 97L), 2, 2, 2, sy);
                    if (pat == null) break;
                    int gx = (int) Math.floorMod(sth >>> (tries % 16), (long) (5 - pat.gx));
                    int gz = (int) Math.floorMod(sth >>> ((tries + 5) % 16), (long) (5 - pat.gz));
                    if (spawnRegion && gx == 0 && gz == 0 && sy + pat.gy > topStory[0][0]) {
                        continue;
                    }
                    if (canPlaceStair(occ, topStory, gx, sy, gz, pat)) {
                        place(placements, occ, roof, owner, pat, gx, sy, gz, sth ^ (tries * 31L), false);
                        placed++;
                    }
                }
            }
        }

        // 2. Greedy Big-First 3D Multi-Cell & Double-Height Indoor Packing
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
                        PoolPattern pat = pickWeighted(matching, ph >>> 4, dim[0], dim[1], dim[2], gy);
                        if (pat != null && canPlaceIndoor(occ, topStory, gx, gy, gz, pat)) {
                            place(placements, occ, roof, owner, pat, gx, gy, gz, ph, false);
                        }
                    }
                }
            }
        }

        // 3. Dense fill every remaining indoor cell 0 .. topStory[gx][gz]-1
        List<PoolPattern> indoor1x1 = filterExactSize(indoorPool, 1, 1, 1);
        for (int gx = 0; gx < 4; gx++) {
            for (int gz = 0; gz < 4; gz++) {
                int ts = topStory[gx][gz];
                for (int gy = 0; gy < ts; gy++) {
                    if (occ[gx][gy][gz]) continue;
                    long ph = BackroomsNoiseField.hash3(rseed ^ 0x1D00L, gx, gy, gz);
                    PoolPattern pat = null;
                    if (!courtPool.isEmpty() && gy == ts - 1 && (ph & 7L) == 0L && !(spawnRegion && gx == 0 && gz == 0)) {
                        pat = pickWeighted(courtPool, ph >>> 5, 1, 1, 1, gy);
                    }
                    if (pat == null) {
                        pat = pickWeighted(indoor1x1, ph >>> 4, 1, 1, 1, gy);
                    }
                    if (pat != null) {
                        place(placements, occ, roof, owner, pat, gx, gy, gz, ph, false);
                    }
                }
            }
        }

        // 4. Crown every column's exact topStory[gx][gz] with sunlit open-sky rooftop patterns!
        //    Big multi-cell rooftops (2x1x2, 2x1x1, 1x1x2) sit on flat terrace plateaus of equal topStory.
        if (!roofPool.isEmpty()) {
            int[][] roofDims = {{2, 1, 2}, {2, 1, 1}, {1, 1, 2}, {1, 1, 1}};
            for (int[] dim : roofDims) {
                List<PoolPattern> matching = filterExactSize(roofPool, dim[0], dim[1], dim[2]);
                if (matching.isEmpty()) continue;
                for (int gx = 0; gx <= 4 - dim[0]; gx++) {
                    for (int gz = 0; gz <= 4 - dim[2]; gz++) {
                        int ts = topStory[gx][gz];
                        if (spawnRegion && gx == 0 && gz == 0 && (dim[0] > 1 || dim[2] > 1)) continue;
                        long ph = BackroomsNoiseField.hash3(rseed ^ 0x800FL, gx + dim[0] * 13, ts, gz + dim[2] * 29);
                        PoolPattern pat = pickWeighted(matching, ph >>> 3, dim[0], dim[1], dim[2], ts);
                        if (pat != null && canPlaceRooftop(occ, topStory, gx, ts, gz, pat)) {
                            place(placements, occ, roof, owner, pat, gx, ts, gz, ph, true);
                        }
                    }
                }
            }
        }

        // 5. Span dramatic visible elevated sky-bridges across open canyons & stepped valleys!
        //    Whenever two tall towers at story gy are separated by 1 or 2 lower-terrace cells,
        //    build soaring colonnade arches, elevated turquoise water aqueducts, or glazed skywalks!
        List<CourtyardBridge> bridges = solveSkyBridges(seed, rseed, baseCx, baseCz, topStory, occ);

        return new SolvedRegion(rx, rz, topStory, placements, bridges, occ, roof, owner);
    }

    private static List<CourtyardBridge> solveSkyBridges(long seed, long rseed, int baseCx, int baseCz,
                                                         int[][] topStory, boolean[][][] occ) {
        List<CourtyardBridge> bridges = new ArrayList<>();
        boolean[][][] hasBridge = new boolean[4][TOTAL_LAYERS][4];
        int[][] bridgesInColumn = new int[4][4];

        // Scan from upper stories downward so dramatic high-altitude sky-bridges get priority!
        for (int gy = MAX_TOP_STORY; gy >= 2; gy--) {
            // 5a. 1-cell (16-block) high-visibility sky-bridges across canyons & stepped valleys
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz < 4; gz++) {
                    // Must be open sky above this column's rooftop (at least 1 full story above rooftop deck!)
                    if (gy <= topStory[gx][gz] || occ[gx][gy][gz]) continue;
                    // Keep vertical clearance between stacked bridges in the same column (>= 2 stories apart)
                    if (bridgesInColumn[gx][gz] >= 2) continue;
                    if (hasBridge[gx][gy - 1][gz] || (gy + 1 < TOTAL_LAYERS && hasBridge[gx][gy + 1][gz])) continue;

                    boolean westSolid = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx - 1, gy, gz);
                    boolean eastSolid = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx + 1, gy, gz);
                    boolean northSolid = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx, gy, gz - 1);
                    boolean southSolid = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx, gy, gz + 1);

                    boolean canX = westSolid && eastSolid;
                    boolean canZ = northSolid && southSolid;
                    if (!canX && !canZ) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB81D9EL, gx, gy, gz);
                    // High ~65% activation so sky-bridges are an unmistakable visual signature across canyons!
                    if (Math.floorMod(bh, 10L) >= 7L) continue;

                    boolean alongX = canX && (!canZ || ((bh >>> 4) & 1L) == 0L);
                    BridgeStyle style = pickBridgeStyle(bh >>> 6);
                    bridges.add(new CourtyardBridge(gx, gy, gz, alongX, style, 0));
                    hasBridge[gx][gy][gz] = true;
                    bridgesInColumn[gx][gz]++;
                }
            }

            // 5b. 2-cell (32-block!) sweeping monumental canyon bridges along X
            for (int gz = 0; gz < 4; gz++) {
                for (int gx = 0; gx <= 2; gx++) {
                    if (gy <= topStory[gx][gz] || gy <= topStory[gx + 1][gz]) continue;
                    if (occ[gx][gy][gz] || occ[gx + 1][gy][gz]) continue;
                    if (hasBridge[gx][gy][gz] || hasBridge[gx + 1][gy][gz]) continue;
                    if (bridgesInColumn[gx][gz] >= 2 || bridgesInColumn[gx + 1][gz] >= 2) continue;
                    if (hasBridge[gx][gy - 1][gz] || hasBridge[gx + 1][gy - 1][gz]) continue;
                    if (gy + 1 < TOTAL_LAYERS && (hasBridge[gx][gy + 1][gz] || hasBridge[gx + 1][gy + 1][gz])) continue;

                    boolean westAnchor = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx - 1, gy, gz);
                    boolean eastAnchor = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx + 2, gy, gz);
                    if (!westAnchor || !eastAnchor) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB82A1EL, gx, gy, gz);
                    if ((bh & 1L) != 0L) continue;
                    BridgeStyle style = pickBridgeStyle(bh >>> 3);
                    bridges.add(new CourtyardBridge(gx, gy, gz, true, style, 1));
                    bridges.add(new CourtyardBridge(gx + 1, gy, gz, true, style, 2));
                    hasBridge[gx][gy][gz] = true;
                    hasBridge[gx + 1][gy][gz] = true;
                    bridgesInColumn[gx][gz]++;
                    bridgesInColumn[gx + 1][gz]++;
                }
            }

            // 5c. 2-cell (32-block!) sweeping monumental canyon bridges along Z
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz <= 2; gz++) {
                    if (gy <= topStory[gx][gz] || gy <= topStory[gx][gz + 1]) continue;
                    if (occ[gx][gy][gz] || occ[gx][gy][gz + 1]) continue;
                    if (hasBridge[gx][gy][gz] || hasBridge[gx][gy][gz + 1]) continue;
                    if (bridgesInColumn[gx][gz] >= 2 || bridgesInColumn[gx][gz + 1] >= 2) continue;
                    if (hasBridge[gx][gy - 1][gz] || hasBridge[gx][gy - 1][gz + 1]) continue;
                    if (gy + 1 < TOTAL_LAYERS && (hasBridge[gx][gy + 1][gz] || hasBridge[gx][gy + 1][gz + 1])) continue;

                    boolean northAnchor = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx, gy, gz - 1);
                    boolean southAnchor = isStorySolid(seed, baseCx, baseCz, topStory, occ, gx, gy, gz + 2);
                    if (!northAnchor || !southAnchor) continue;

                    long bh = BackroomsNoiseField.hash3(rseed ^ 0xB82B2EL, gx, gy, gz);
                    if ((bh & 1L) != 0L) continue;
                    BridgeStyle style = pickBridgeStyle(bh >>> 3);
                    bridges.add(new CourtyardBridge(gx, gy, gz, false, style, 1));
                    bridges.add(new CourtyardBridge(gx, gy, gz + 1, false, style, 2));
                    hasBridge[gx][gy][gz] = true;
                    hasBridge[gx][gy][gz + 1] = true;
                    bridgesInColumn[gx][gz]++;
                    bridgesInColumn[gx][gz + 1]++;
                }
            }
        }
        return bridges;
    }

    /** True if the neighbor cell (intra- or cross-region) has a solid indoor room or rooftop deck at story gy. */
    public static boolean isStorySolid(long seed, int baseCx, int baseCz, int[][] topStory,
                                       boolean[][][] occ, int gx, int gy, int gz) {
        if (gy < 0 || gy >= TOTAL_LAYERS) return false;
        if (gx >= 0 && gx < 4 && gz >= 0 && gz < 4) {
            return occ[gx][gy][gz];
        }
        int nTop = columnTopStory(seed, baseCx + gx, baseCz + gz);
        return gy <= nTop;
    }

    private static BridgeStyle pickBridgeStyle(long h) {
        int r = (int) Math.floorMod(h, 5L);
        if (r <= 1) return BridgeStyle.COLONNADE_ARCH;  // 40% classic white arched colonnade bridge
        if (r <= 3) return BridgeStyle.AQUEDUCT_CANAL;  // 40% elevated glowing turquoise water aqueduct!
        return BridgeStyle.GLAZED_SKYWALK;              // 20% translucent skylight-glass skywalk
    }

    private static boolean canPlaceStair(boolean[][][] occ, int[][] topStory, int gx, int gy, int gz, PoolPattern pat) {
        if (gx < 0 || gy < 0 || gz < 0 || gx + pat.gx > 4 || gy + pat.gy > TOTAL_LAYERS || gz + pat.gz > 4) {
            return false;
        }
        // Allow stairs to reach up to topStory + 1 (so a stair pavilion opens directly onto the sunlit rooftop!)
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int z = gz; z < gz + pat.gz; z++) {
                if (gy + pat.gy > topStory[x][z] + 1) {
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

    private static boolean canPlaceIndoor(boolean[][][] occ, int[][] topStory, int gx, int gy, int gz, PoolPattern pat) {
        if (gx < 0 || gy < 0 || gz < 0 || gx + pat.gx > 4 || gy + pat.gy > TOTAL_LAYERS || gz + pat.gz > 4) {
            return false;
        }
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int z = gz; z < gz + pat.gz; z++) {
                if (gy + pat.gy > topStory[x][z]) {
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
                // Multi-cell rooftops require a flat terrace plateau of identical topStory AND solid support below!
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
        int total = 0;
        for (PoolPattern p : pool) {
            if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz && story >= p.minStory && story <= p.maxStory) {
                total += p.weight;
            }
        }
        if (total <= 0) {
            for (PoolPattern p : pool) {
                if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz) total += p.weight;
            }
            if (total <= 0) return null;
            int pick = (int) Math.floorMod(h, (long) total);
            for (PoolPattern p : pool) {
                if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz) {
                    pick -= p.weight;
                    if (pick < 0) return p;
                }
            }
            return null;
        }
        int pick = (int) Math.floorMod(h, (long) total);
        for (PoolPattern p : pool) {
            if (p.gx <= maxGx && p.gy <= maxGy && p.gz <= maxGz && story >= p.minStory && story <= p.maxStory) {
                pick -= p.weight;
                if (pick < 0) return p;
            }
        }
        return null;
    }
}
