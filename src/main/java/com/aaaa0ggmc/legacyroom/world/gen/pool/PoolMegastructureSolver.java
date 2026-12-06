package com.aaaa0ggmc.legacyroom.world.gen.pool;

import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import net.minecraft.util.EnumFacing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dense 3D multi-story Poolrooms megastructure packing solver over 4x4 chunk (64x64) macro-regions.
 * <p>
 * Stacks 5 dense indoor stories (gy=0..4 => Y=14, 24, 34, 44, 54) plus a staggered open-sky sunlit
 * rooftop layer (gy=5 => Y=64, plus Y=54 rooftop setbacks where gy=4 is left open for skyline relief).
 * Packs large multi-cell & double-height patterns first (2x2x2 cathedrals, 2x2x1/1x2x2 grand stairs,
 * 1x2x1 double rotundas/diving wells, 2x1x2 cisterns/L-galleries, 2x1x1/1x1x2 aqueducts/lap halls),
 * fills remaining indoor slots densely (~85-90% solid architectural fill), carves 1..2 small vertical
 * sky-well courtyards (~10-15% open air) spanned by crisp arched bridges — ZERO dangling table legs!
 */
public final class PoolMegastructureSolver {

    public static final int REGION_CHUNKS = 4; // 4x4 chunks = 64x64 blocks
    public static final int INDOOR_STORIES = 5; // gy = 0..4 (Y = 14, 24, 34, 44, 54)
    public static final int TOTAL_LAYERS = 6;   // gy = 5 is main open-sky rooftop (Y = 64)
    public static final int BASE_Y = 14;        // gy=5 floor at 14 + 50 = 64 => dry spawn deck at 65, player stands at 66!

    public static final class PlacedPattern {
        public final PoolPattern pattern;
        public final int gx, gy, gz;     // cell origin inside 4x6x4 region
        public final int originX, originY, originZ; // region-local block coords (0..63, Y, 0..63)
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

    /** Clean porcelain sky-bridge spanning a 1-cell vertical light-well / open courtyard between two filled rooms. */
    public static final class CourtyardBridge {
        public final int gx, gy, gz; // the void cell being bridged across
        public final boolean alongX; // true = connects West(gx-1) to East(gx+1); false = North(gz-1) to South(gz+1)

        CourtyardBridge(int gx, int gy, int gz, boolean alongX) {
            this.gx = gx;
            this.gy = gy;
            this.gz = gz;
            this.alongX = alongX;
        }
    }

    public static final class SolvedRegion {
        public final int rx, rz;
        public final List<PlacedPattern> placements;
        public final List<CourtyardBridge> bridges;
        public final boolean[][][] occupied;  // [4][6][4] true if cell belongs to a placed pattern
        public final boolean[][][] isRooftop; // [4][6][4] true if cell is open-sky rooftop
        public final int[][][] ownerIndex;    // [4][6][4] index into placements, or -1 if open air/courtyard

        SolvedRegion(int rx, int rz, List<PlacedPattern> placements, List<CourtyardBridge> bridges,
                     boolean[][][] occupied, boolean[][][] isRooftop, int[][][] ownerIndex) {
            this.rx = rx;
            this.rz = rz;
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

    /** Symmetric shared-edge portal decision across both intra-region AND inter-region chunk boundaries! */
    public static boolean isPortalOpen(long seed, int worldCx, int worldCz, int gy, EnumFacing dir) {
        if (dir == EnumFacing.NORTH) {
            return isPortalOpen(seed, worldCx, worldCz - 1, gy, EnumFacing.SOUTH);
        }
        if (dir == EnumFacing.WEST) {
            return isPortalOpen(seed, worldCx - 1, worldCz, gy, EnumFacing.EAST);
        }
        // Spanning backbone guarantees global reachability across infinite multi-story halls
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

        boolean[][][] occ = new boolean[4][TOTAL_LAYERS][4];
        boolean[][][] roof = new boolean[4][TOTAL_LAYERS][4];
        boolean[][][] voidWell = new boolean[4][TOTAL_LAYERS][4];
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

        // 1. Reserve 1..2 small vertical open-sky light-wells (~10% of columns, NOT on spawn (0,0))
        //    so real shafts of sunlight pierce down into the dense multi-story indoor megastructure!
        int wellCount = 1 + (int) (rseed & 1L);
        for (int w = 0; w < wellCount; w++) {
            long wh = BackroomsNoiseField.hash3(rseed ^ 0x8E11L, w, rx, rz);
            int wx = 1 + (int) Math.floorMod(wh, 2L);       // interior cells 1..2 so surrounded by buildings!
            int wz = 1 + (int) Math.floorMod(wh >>> 4, 2L);
            int wellStartY = 1 + (int) Math.floorMod(wh >>> 8, 2L); // starts at story 1 or 2, story 0 remains solid basin below!
            for (int y = wellStartY; y < TOTAL_LAYERS; y++) {
                voidWell[wx][y][wz] = true;
            }
        }

        // 2. Reserve stepped rooftop setbacks on ~25% of top indoor layer (gy=4) for varied multi-level skyline!
        //    When gy=4 is setback, gy=4 itself hosts an open-sky rooftop terrace (Y=54) and gy=5 above it is open sky!
        boolean[][] setback = new boolean[4][4];
        for (int x = 0; x < 4; x++) {
            for (int z = 0; z < 4; z++) {
                if (spawnRegion && x == 0 && z == 0) continue;
                if (voidWell[x][4][z]) continue;
                long sh = BackroomsNoiseField.hash3(rseed ^ 0x5E7BL, x, 4, z);
                if ((sh & 3L) == 0L) {
                    setback[x][z] = true;
                }
            }
        }

        // 3. Place guaranteed multi-story staircases connecting every story pair (0->1, 1->2, 2->3, 3->4, AND 4->5 rooftop!)
        if (!stairPool.isEmpty()) {
            for (int sy = 0; sy < INDOOR_STORIES; sy++) {
                long sth = BackroomsNoiseField.hash3(rseed ^ 0x57A1FL, sy, rx, rz);
                int tries = 0;
                while (tries < 16) {
                    PoolPattern pat = pickWeighted(stairPool, sth ^ (tries * 97L), 2, 2, 2, sy);
                    if (pat == null) break;
                    int gx = (int) Math.floorMod(sth >>> (tries % 16), (long) (5 - pat.gx));
                    int gz = (int) Math.floorMod(sth >>> ((tries + 5) % 16), (long) (5 - pat.gz));
                    // Keep chunk (0,0) open sunlit sky on gy=5 for spawn arrival deck
                    if (spawnRegion && sy + pat.gy > INDOOR_STORIES && gx == 0 && gz == 0) {
                        tries++;
                        continue;
                    }
                    if (canPlaceStair(occ, voidWell, setback, gx, sy, gz, pat)) {
                        place(placements, occ, roof, owner, pat, gx, sy, gz, sth ^ (tries * 31L), false);
                        break;
                    }
                    tries++;
                }
            }
        }

        // 4. Greedy Big-First 3D Multi-Cell & Double-Height Indoor Packing (2x2x2, 2x2x1, 1x2x2, 2x1x2, 1x2x1, 2x1x1, 1x1x2)
        int[][] multiSizes = {
                {2, 2, 2}, {2, 2, 1}, {1, 2, 2}, {2, 1, 2}, {1, 2, 1}, {2, 1, 1}, {1, 1, 2}
        };
        for (int[] dim : multiSizes) {
            List<PoolPattern> matching = filterExactSize(indoorPool, dim[0], dim[1], dim[2]);
            if (matching.isEmpty()) continue;
            for (int gy = 0; gy < INDOOR_STORIES; gy++) {
                if (gy + dim[1] > INDOOR_STORIES) continue;
                for (int gx = 0; gx <= 4 - dim[0]; gx++) {
                    for (int gz = 0; gz <= 4 - dim[2]; gz++) {
                        long ph = BackroomsNoiseField.hash3(rseed ^ (dim[0] * 131L + dim[1] * 17L + dim[2] * 7L), gx, gy, gz);
                        // Moderate placement chance so regions get rich organic mixes of sizes instead of repeating one giant piece
                        if ((ph & 3L) != 0L && (dim[0] * dim[1] * dim[2] >= 4)) continue;
                        if ((ph & 1L) != 0L && (dim[0] * dim[1] * dim[2] == 2)) continue;
                        PoolPattern pat = pickWeighted(matching, ph >>> 4, dim[0], dim[1], dim[2], gy);
                        if (pat != null && canPlace(occ, voidWell, setback, gx, gy, gz, pat, false)) {
                            place(placements, occ, roof, owner, pat, gx, gy, gz, ph, false);
                        }
                    }
                }
            }
        }

        // 5. Dense fill all remaining 1x1x1 indoor cells (skipping only voidWells and setback roof slots!)
        List<PoolPattern> indoor1x1 = filterExactSize(indoorPool, 1, 1, 1);
        for (int gy = 0; gy < INDOOR_STORIES; gy++) {
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz < 4; gz++) {
                    if (occ[gx][gy][gz] || voidWell[gx][gy][gz]) continue;
                    if (gy == 4 && setback[gx][gz]) continue;
                    long ph = BackroomsNoiseField.hash3(rseed ^ 0x1D00L, gx, gy, gz);
                    // Occasional indoor sky-courtyard on upper story 3..4
                    PoolPattern pat = null;
                    if (!courtPool.isEmpty() && gy >= 3 && (ph & 15L) == 0L && !(spawnRegion && gx == 0 && gz == 0)) {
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

        // 6. Crown the top exposed surfaces with staggered open-sky sunlit rooftop patterns!
        //    Layer gy=5 (Y=64) over full-height columns + Layer gy=4 (Y=54) over setback columns!
        if (!roofPool.isEmpty()) {
            // 6a. Big rooftop patterns first (2x1x2, 2x1x1, 1x1x2) on main rooftop layer gy=5
            int[][] roofDims = {{2, 1, 2}, {2, 1, 1}, {1, 1, 2}, {1, 1, 1}};
            for (int[] dim : roofDims) {
                List<PoolPattern> matching = filterExactSize(roofPool, dim[0], dim[1], dim[2]);
                if (matching.isEmpty()) continue;
                for (int gx = 0; gx <= 4 - dim[0]; gx++) {
                    for (int gz = 0; gz <= 4 - dim[2]; gz++) {
                        if (spawnRegion && gx == 0 && gz == 0 && (dim[0] > 1 || dim[2] > 1)) continue;
                        long ph = BackroomsNoiseField.hash3(rseed ^ 0x800FL, gx + dim[0] * 13, 5, gz + dim[2] * 29);
                        PoolPattern pat = pickWeighted(matching, ph >>> 3, dim[0], dim[1], dim[2], 5);
                        if (pat != null && canPlaceRooftop(occ, voidWell, setback, gx, 5, gz, pat)) {
                            place(placements, occ, roof, owner, pat, gx, 5, gz, ph, true);
                        }
                    }
                }
            }
            // 6b. Stepped lower rooftop terraces on setback columns (gy=4, Y=54)
            List<PoolPattern> roof1x1 = filterExactSize(roofPool, 1, 1, 1);
            for (int gx = 0; gx < 4; gx++) {
                for (int gz = 0; gz < 4; gz++) {
                    if (setback[gx][gz] && !occ[gx][4][gz] && !voidWell[gx][4][gz]) {
                        long ph = BackroomsNoiseField.hash3(rseed ^ 0x5E78L, gx, 4, gz);
                        PoolPattern pat = pickWeighted(roof1x1, ph, 1, 1, 1, 4);
                        if (pat != null) {
                            place(placements, occ, roof, owner, pat, gx, 4, gz, ph, true);
                        }
                    }
                }
            }
        }

        // 7. Span crisp arched porcelain sky-bridges across the 1-cell vertical light-wells where opposite sides are filled!
        List<CourtyardBridge> bridges = new ArrayList<>();
        for (int gx = 1; gx <= 2; gx++) {
            for (int gz = 1; gz <= 2; gz++) {
                for (int gy = 1; gy < TOTAL_LAYERS; gy++) {
                    if (!voidWell[gx][gy][gz]) continue;
                    // Bridge across every other floor so the light-well stays airy and dramatic while fully traversable!
                    if ((gy & 1) == 1 && occ[gx - 1][gy][gz] && occ[gx + 1][gy][gz]) {
                        bridges.add(new CourtyardBridge(gx, gy, gz, true));
                    } else if ((gy & 1) == 0 && occ[gx][gy][gz - 1] && occ[gx][gy][gz + 1]) {
                        bridges.add(new CourtyardBridge(gx, gy, gz, false));
                    }
                }
            }
        }

        return new SolvedRegion(rx, rz, placements, bridges, occ, roof, owner);
    }

    private static boolean canPlaceStair(boolean[][][] occ, boolean[][][] voidWell, boolean[][] setback,
                                         int gx, int gy, int gz, PoolPattern pat) {
        if (gx < 0 || gy < 0 || gz < 0 || gx + pat.gx > 4 || gy + pat.gy > TOTAL_LAYERS || gz + pat.gz > 4) {
            return false;
        }
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int y = gy; y < gy + pat.gy; y++) {
                for (int z = gz; z < gz + pat.gz; z++) {
                    if (occ[x][y][z] || voidWell[x][y][z]) {
                        return false;
                    }
                    if (y >= 4 && setback[x][z]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean canPlace(boolean[][][] occ, boolean[][][] voidWell, boolean[][] setback,
                                    int gx, int gy, int gz, PoolPattern pat, boolean isRoof) {
        if (gx < 0 || gy < 0 || gz < 0 || gx + pat.gx > 4 || gy + pat.gy > TOTAL_LAYERS || gz + pat.gz > 4) {
            return false;
        }
        if (!isRoof && gy + pat.gy > INDOOR_STORIES) {
            return false;
        }
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int y = gy; y < gy + pat.gy; y++) {
                for (int z = gz; z < gz + pat.gz; z++) {
                    if (occ[x][y][z] || voidWell[x][y][z]) {
                        return false;
                    }
                    if (!isRoof && y == 4 && setback[x][z]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean canPlaceRooftop(boolean[][][] occ, boolean[][][] voidWell, boolean[][] setback,
                                           int gx, int gy, int gz, PoolPattern pat) {
        if (gx < 0 || gz < 0 || gx + pat.gx > 4 || gz + pat.gz > 4) {
            return false;
        }
        for (int x = gx; x < gx + pat.gx; x++) {
            for (int z = gz; z < gz + pat.gz; z++) {
                if (occ[x][gy][z] || voidWell[x][gy][z] || setback[x][z]) {
                    return false;
                }
                // Only place rooftop where there is real solid structure directly below (zero floating islands!)
                if (!occ[x][gy - 1][z]) {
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
            // Relax story bounds if needed so no cell is ever left stranded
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
