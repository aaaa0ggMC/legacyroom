package com.aaaa0ggmc.legacyroom.world.gen.pool;

import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Deterministic 64x64 (4x4 chunk) 3D BSP Box-Garden layout planner for Level 37 (Poolrooms).
 * <p>
 * Subdivides each 64x64 macro-region into 4..7 architectural volumes of widely varying width,
 * depth, base elevation, and height (14..44 blocks wide/deep, 10..28 blocks tall, Y=36..106),
 * deliberately shrinking footprints and dropping select leaves to carve dramatic open-sky void
 * chasms between buildings. Volumes are linked across the void by clean 5-wide white-porcelain
 * sky-bridges and stepped stair-viaducts, plus matched inter-region skyways at Y=64 on region
 * borders so the entire infinite world remains cleanly explorable with zero chunk-border seams.
 */
public final class PoolLayoutGraph {

    public static final int REGION_CHUNKS = 4;
    public static final int REGION_SIZE = REGION_CHUNKS * 16; // 64 blocks
    public static final int HUB_Y = 64; // Inter-region skyway elevation (matches Level 37 spawn at Y=66)

    public enum VolumeKind {
        OLYMPIC_NATATORIUM,  // Long indoor lap-pool hall + sunlit rooftop pool deck
        GRAND_CATHEDRAL,     // Double/triple-height soaring colonnade atrium + glass skylight dome
        SUNLIT_TERRACE,      // Open-sky high-altitude sun deck with loungers, umbrellas & infinity basin
        COLONNADE_PAVILION,  // White Roman colonnade pergola courtyard over shallow mirror water
        ROMAN_BATH_COURT,    // Concentric stepped bath hall with recessed skylights & side benches
        DIVING_TOWER         // Compact tall pavilion with deep diving well, springboards & rooftop plunge
    }

    /** One self-contained 3D architectural Poolrooms volume in region-local [0..63] XZ coordinates. */
    public static final class PoolVolume {
        public final int id;
        public final int x0, z0, x1, z1;   // inclusive local [1..62]
        public final int baseY;            // main walkable floor elevation
        public final int height;           // interior/wall height (10..28)
        public final boolean openSky;      // true = open-air rooftop terrace; false = enclosed hall with roof/skylight
        public final boolean hasUpperDeck; // true = enclosed hall ALSO carries an offset open-sky rooftop sun pool!
        public final VolumeKind kind;
        public final long salt;

        public PoolVolume(int id, int x0, int z0, int x1, int z1, int baseY, int height,
                          boolean openSky, boolean hasUpperDeck, VolumeKind kind, long salt) {
            this.id = id;
            this.x0 = x0;
            this.z0 = z0;
            this.x1 = x1;
            this.z1 = z1;
            this.baseY = baseY;
            this.height = height;
            this.openSky = openSky;
            this.hasUpperDeck = hasUpperDeck;
            this.kind = kind;
            this.salt = salt;
        }

        public int width() {
            return x1 - x0 + 1;
        }

        public int depth() {
            return z1 - z0 + 1;
        }

        public int topY() {
            return baseY + height;
        }

        public int centerX() {
            return (x0 + x1) / 2;
        }

        public int centerZ() {
            return (z0 + z1) / 2;
        }
    }

    /** Clean white-porcelain sky-bridge or stepped stair-viaduct connecting two points across void. */
    public static final class SkyBridge {
        public final int x0, y0, z0;
        public final int x1, y1, z1;
        public final boolean alongX; // true: runs along X (fixed Z=z0), false: runs along Z (fixed X=x0)

        public SkyBridge(int x0, int y0, int z0, int x1, int y1, int z1, boolean alongX) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.x1 = x1;
            this.y1 = y1;
            this.z1 = z1;
            this.alongX = alongX;
        }
    }

    public static final class PoolRegion {
        public final int rx, rz;
        public final List<PoolVolume> volumes;
        public final List<SkyBridge> bridges;
        public final int eastGateZ;
        public final int westGateZ;
        public final int southGateX;
        public final int northGateX;

        PoolRegion(int rx, int rz, List<PoolVolume> volumes, List<SkyBridge> bridges,
                   int eastGateZ, int westGateZ, int southGateX, int northGateX) {
            this.rx = rx;
            this.rz = rz;
            this.volumes = volumes;
            this.bridges = bridges;
            this.eastGateZ = eastGateZ;
            this.westGateZ = westGateZ;
            this.southGateX = southGateX;
            this.northGateX = northGateX;
        }
    }

    // Small thread-safe LRU cache (64 regions = 1024 chunks) so chunk gen stays sub-millisecond
    private static final Map<Long, PoolRegion> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<Long, PoolRegion>(96, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Long, PoolRegion> eldest) {
                    return size() > 64;
                }
            });

    private PoolLayoutGraph() {
    }

    public static PoolRegion getRegion(long seed, int rx, int rz) {
        long key = BackroomsNoiseField.hash3(seed ^ 0x37B59L, rx, 0, rz);
        PoolRegion cached = CACHE.get(key);
        if (cached != null && cached.rx == rx && cached.rz == rz) {
            return cached;
        }
        PoolRegion built = buildRegion(seed, rx, rz);
        CACHE.put(key, built);
        return built;
    }

    /** Shared inter-region sky-bridge Z coordinate on the border between (rx, rz) and (rx+1, rz). */
    public static int sharedEastGateZ(long seed, int rx, int rz) {
        long h = BackroomsNoiseField.hash2(seed ^ 0x37E6A7L, rx, rz);
        return 14 + (int) Math.floorMod(h, 36L); // [14..49]
    }

    /** Shared inter-region sky-bridge X coordinate on the border between (rx, rz) and (rx, rz+1). */
    public static int sharedSouthGateX(long seed, int rx, int rz) {
        long h = BackroomsNoiseField.hash2(seed ^ 0x3756A7L, rx, rz);
        return 14 + (int) Math.floorMod(h, 36L); // [14..49]
    }

    private static final class Leaf {
        int x0, z0, x1, z1;
        Leaf(int x0, int z0, int x1, int z1) {
            this.x0 = x0;
            this.z0 = z0;
            this.x1 = x1;
            this.z1 = z1;
        }
        int w() { return x1 - x0 + 1; }
        int d() { return z1 - z0 + 1; }
    }

    private static PoolRegion buildRegion(long seed, int rx, int rz) {
        long rseed = BackroomsNoiseField.hash2(seed ^ 0x379E61L, rx, rz);
        boolean spawnRegion = (rx == 0 && rz == 0);

        // 1. BSP subdivide [2..61] x [2..61] into 4..7 unequal rectangles
        List<Leaf> leaves = new ArrayList<>();
        leaves.add(new Leaf(2, 2, 61, 61));

        int targetSplits = 3 + (int) Math.floorMod(rseed, 4L); // 3..6 splits => 4..7 leaves
        for (int iter = 0; iter < targetSplits; iter++) {
            // Pick the largest splittable leaf
            int bestIdx = -1;
            int bestArea = 0;
            for (int i = 0; i < leaves.size(); i++) {
                Leaf lf = leaves.get(i);
                boolean canX = lf.w() >= 30;
                boolean canZ = lf.d() >= 30;
                if ((canX || canZ) && lf.w() * lf.d() > bestArea) {
                    bestArea = lf.w() * lf.d();
                    bestIdx = i;
                }
            }
            if (bestIdx < 0) {
                break;
            }
            Leaf lf = leaves.remove(bestIdx);
            long sh = BackroomsNoiseField.hash3(rseed, iter, bestIdx, lf.x0 * 31 + lf.z0);
            boolean splitX;
            if (lf.w() >= 30 && lf.d() >= 30) {
                if (lf.w() > lf.d() + 8) {
                    splitX = true;
                } else if (lf.d() > lf.w() + 8) {
                    splitX = false;
                } else {
                    splitX = (sh & 1L) == 0L;
                }
            } else {
                splitX = lf.w() >= 30;
            }
            if (splitX) {
                int minCut = lf.x0 + 14;
                int maxCut = lf.x1 - 14;
                int cut = minCut + (int) Math.floorMod(sh >>> 4, (long) Math.max(1, maxCut - minCut + 1));
                leaves.add(new Leaf(lf.x0, lf.z0, cut - 1, lf.z1));
                leaves.add(new Leaf(cut, lf.z0, lf.x1, lf.z1));
            } else {
                int minCut = lf.z0 + 14;
                int maxCut = lf.z1 - 14;
                int cut = minCut + (int) Math.floorMod(sh >>> 4, (long) Math.max(1, maxCut - minCut + 1));
                leaves.add(new Leaf(lf.x0, lf.z0, lf.x1, cut - 1));
                leaves.add(new Leaf(lf.x0, cut, lf.x1, lf.z1));
            }
        }

        // 2. Convert leaves into staggered 3D PoolVolumes with deliberate open-sky void margins & void dropouts
        List<PoolVolume> volumes = new ArrayList<>();
        // Staggered elevation tiers (52..78) paired with wildly varied heights (10..28) -> tops span Y=62..106!
        int[] baseTiers = {54, 60, 64, 68, 74};
        int[] heights = {10, 14, 18, 22, 27};

        for (int i = 0; i < leaves.size(); i++) {
            Leaf lf = leaves.get(i);
            long vh = BackroomsNoiseField.hash3(rseed ^ 0x7010L, i, lf.x0, lf.z0);

            boolean containsSpawn = spawnRegion && lf.x0 <= 8 && lf.x1 >= 8 && lf.z0 <= 8 && lf.z1 >= 8;

            // Leave ~20% of non-spawn leaves as pure open-sky void chasms for dramatic sightlines!
            if (!containsSpawn && volumes.size() >= 2 && (vh & 7L) == 0L && leaves.size() >= 4) {
                continue;
            }

            // Shrink footprint asymmetrically by 2..5 blocks per side to create real void gaps between volumes
            int maxPadX = Math.max(0, (lf.w() - 12) / 2);
            int maxPadZ = Math.max(0, (lf.d() - 12) / 2);
            int padL = containsSpawn ? 0 : Math.min(maxPadX, 1 + (int) ((vh >>> 4) % 4L));
            int padR = containsSpawn ? 1 : Math.min(maxPadX, 1 + (int) ((vh >>> 8) % 4L));
            int padT = containsSpawn ? 0 : Math.min(maxPadZ, 1 + (int) ((vh >>> 12) % 4L));
            int padB = containsSpawn ? 1 : Math.min(maxPadZ, 1 + (int) ((vh >>> 16) % 4L));

            int x0 = lf.x0 + padL;
            int x1 = lf.x1 - padR;
            int z0 = lf.z0 + padT;
            int z1 = lf.z1 - padB;
            if (x1 - x0 < 10 || z1 - z0 < 10) {
                x0 = lf.x0 + 1;
                x1 = lf.x1 - 1;
                z0 = lf.z0 + 1;
                z1 = lf.z1 - 1;
            }
            if (containsSpawn) {
                x0 = Math.min(x0, 2);
                z0 = Math.min(z0, 2);
                x1 = Math.max(x1, 15);
                z1 = Math.max(z1, 15);
            }

            int w = x1 - x0 + 1;
            int d = z1 - z0 + 1;

            int baseY = containsSpawn ? HUB_Y : baseTiers[(int) Math.floorMod(vh >>> 20, (long) baseTiers.length)];
            int h = heights[(int) Math.floorMod(vh >>> 24, (long) heights.length)];

            // Pick architectural archetype suited to this volume's aspect ratio & size
            VolumeKind kind;
            boolean openSky;
            boolean hasUpperDeck;
            if (containsSpawn) {
                kind = VolumeKind.SUNLIT_TERRACE;
                openSky = true;
                hasUpperDeck = false;
                h = 12;
            } else if (w >= 22 && d >= 22) {
                kind = VolumeKind.GRAND_CATHEDRAL;
                openSky = false;
                hasUpperDeck = (vh & 16L) != 0L;
                h = 20 + (int) ((vh >>> 28) % 9L); // 20..28 soaring cathedral!
            } else if (Math.abs(w - d) >= 9) {
                kind = VolumeKind.OLYMPIC_NATATORIUM;
                openSky = (vh & 32L) != 0L;
                hasUpperDeck = !openSky;
                h = openSky ? 10 : (12 + (int) ((vh >>> 28) % 6L));
            } else if (w <= 17 && d <= 17 && (vh & 3L) == 0L) {
                kind = VolumeKind.DIVING_TOWER;
                openSky = (vh & 64L) != 0L;
                hasUpperDeck = !openSky;
                h = 16 + (int) ((vh >>> 28) % 10L); // Tall slender tower!
            } else {
                int roll = (int) Math.floorMod(vh >>> 32, 3L);
                if (roll == 0) {
                    kind = VolumeKind.SUNLIT_TERRACE;
                    openSky = true;
                    hasUpperDeck = false;
                    h = 10;
                } else if (roll == 1) {
                    kind = VolumeKind.COLONNADE_PAVILION;
                    openSky = (vh & 128L) != 0L;
                    hasUpperDeck = !openSky && (vh & 256L) != 0L;
                    h = 11 + (int) ((vh >>> 28) % 7L);
                } else {
                    kind = VolumeKind.ROMAN_BATH_COURT;
                    openSky = false;
                    hasUpperDeck = (vh & 128L) != 0L;
                    h = 13 + (int) ((vh >>> 28) % 8L);
                }
            }

            volumes.add(new PoolVolume(volumes.size(), x0, z0, x1, z1, baseY, h, openSky, hasUpperDeck, kind, vh));
        }

        // 3. Build crisp white-porcelain sky-bridges & stepped viaducts linking all volumes into 1 connected graph
        List<SkyBridge> bridges = new ArrayList<>();
        connectVolumes(volumes, bridges);

        // 4. Add guaranteed inter-region sky-bridge gates at Y=HUB_Y on all 4 region edges
        int eastGateZ = sharedEastGateZ(seed, rx, rz);
        int westGateZ = sharedEastGateZ(seed, rx - 1, rz);
        int southGateX = sharedSouthGateX(seed, rx, rz);
        int northGateX = sharedSouthGateX(seed, rx, rz - 1);

        if (!volumes.isEmpty()) {
            connectGate(volumes, bridges, 63, HUB_Y, eastGateZ, true);
            connectGate(volumes, bridges, 0, HUB_Y, westGateZ, true);
            connectGate(volumes, bridges, southGateX, HUB_Y, 63, false);
            connectGate(volumes, bridges, northGateX, HUB_Y, 0, false);
        }

        return new PoolRegion(rx, rz, volumes, bridges, eastGateZ, westGateZ, southGateX, northGateX);
    }

    /** Connect every volume in the region into a clean spanning graph + 1 extra loop via orthogonal sky-bridges. */
    private static void connectVolumes(List<PoolVolume> vols, List<SkyBridge> bridges) {
        int n = vols.size();
        if (n < 2) {
            return;
        }
        boolean[] connected = new boolean[n];
        connected[0] = true;
        for (int step = 1; step < n; step++) {
            int bestA = -1, bestB = -1;
            int bestDist = Integer.MAX_VALUE;
            for (int a = 0; a < n; a++) {
                if (!connected[a]) continue;
                for (int b = 0; b < n; b++) {
                    if (connected[b]) continue;
                    int dist = Math.abs(vols.get(a).centerX() - vols.get(b).centerX())
                            + Math.abs(vols.get(a).centerZ() - vols.get(b).centerZ());
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestA = a;
                        bestB = b;
                    }
                }
            }
            if (bestA >= 0 && bestB >= 0) {
                connected[bestB] = true;
                addOrthogonalBridge(vols.get(bestA), vols.get(bestB), bridges);
            }
        }
        // Extra loop between first & last volume for circular exploration
        if (n >= 3) {
            addOrthogonalBridge(vols.get(0), vols.get(n - 1), bridges);
        }
    }

    private static void addOrthogonalBridge(PoolVolume a, PoolVolume b, List<SkyBridge> bridges) {
        int dy = Math.abs(a.baseY - b.baseY);
        // Check if Z spans overlap -> direct X-bridge (extend into decks if needed so |dy| <= steps => 1:1 walkable!)
        int oz0 = Math.max(a.z0 + 3, b.z0 + 3);
        int oz1 = Math.min(a.z1 - 3, b.z1 - 3);
        if (oz0 <= oz1) {
            int bz = (oz0 + oz1) / 2;
            PoolVolume left = a.x1 < b.x0 ? a : b;
            PoolVolume right = left == a ? b : a;
            if (left.x1 < right.x0) {
                int sx = left.x1;
                int ex = right.x0;
                int deficit = dy - (ex - sx);
                if (deficit > 0) {
                    int backL = Math.min((deficit + 1) / 2, Math.max(0, left.width() / 2 - 2));
                    int backR = Math.min(deficit - backL, Math.max(0, right.width() / 2 - 2));
                    sx -= backL;
                    ex += backR;
                }
                if (ex - sx >= dy) {
                    bridges.add(new SkyBridge(sx, left.baseY, bz, ex, right.baseY, bz, true));
                    return;
                }
            }
        }
        // Check if X spans overlap -> direct Z-bridge
        int ox0 = Math.max(a.x0 + 3, b.x0 + 3);
        int ox1 = Math.min(a.x1 - 3, b.x1 - 3);
        if (ox0 <= ox1) {
            int bx = (ox0 + ox1) / 2;
            PoolVolume top = a.z1 < b.z0 ? a : b;
            PoolVolume bot = top == a ? b : a;
            if (top.z1 < bot.z0) {
                int sz = top.z1;
                int ez = bot.z0;
                int deficit = dy - (ez - sz);
                if (deficit > 0) {
                    int backT = Math.min((deficit + 1) / 2, Math.max(0, top.depth() / 2 - 2));
                    int backB = Math.min(deficit - backT, Math.max(0, bot.depth() / 2 - 2));
                    sz -= backT;
                    ez += backB;
                }
                if (ez - sz >= dy) {
                    bridges.add(new SkyBridge(bx, top.baseY, sz, bx, bot.baseY, ez, false));
                    return;
                }
            }
        }
        // Otherwise 2-segment L-bridge with elevation split proportional to segment lengths (always <= 1:1 slope!)
        int ax = a.centerX();
        int az = a.centerZ();
        int bx = b.centerX();
        int bz = b.centerZ();
        int startX = bx > ax ? a.x1 : a.x0;
        int endZ = az > bz ? b.z1 : b.z0;
        int len1 = Math.abs(bx - startX);
        int len2 = Math.abs(endZ - az);
        int totalLen = Math.max(1, len1 + len2);
        int midY = a.baseY + (int) Math.round((double) (b.baseY - a.baseY) * len1 / totalLen);
        bridges.add(new SkyBridge(startX, a.baseY, az, bx, midY, az, true));
        bridges.add(new SkyBridge(bx, midY, az, bx, b.baseY, endZ, false));
    }

    private static void connectGate(List<PoolVolume> vols, List<SkyBridge> bridges,
                                    int gx, int gy, int gz, boolean fromXEdge) {
        PoolVolume nearest = vols.get(0);
        int best = Integer.MAX_VALUE;
        for (PoolVolume v : vols) {
            int d = Math.abs(v.centerX() - gx) + Math.abs(v.centerZ() - gz);
            if (d < best) {
                best = d;
                nearest = v;
            }
        }
        int dy = Math.abs(nearest.baseY - gy);
        if (fromXEdge) {
            int targetX = (gx == 63) ? nearest.x1 : nearest.x0;
            int targetZ = clamp(gz, nearest.z0 + 3, nearest.z1 - 3);
            int spanX = Math.abs(targetX - gx);
            if (targetZ == gz && spanX >= dy) {
                bridges.add(new SkyBridge(gx, gy, gz, targetX, nearest.baseY, gz, true));
            } else {
                // Step smoothly along all 3 legs proportional to length so slope never exceeds 1:1
                int midX = (gx == 63) ? Math.min(61, Math.max(targetX + 2, 54)) : Math.max(2, Math.min(targetX - 2, 9));
                int l1 = Math.abs(midX - gx);
                int l2 = Math.abs(targetZ - gz);
                int l3 = Math.abs(targetX - midX);
                int tot = Math.max(1, l1 + l2 + l3);
                int y1 = gy + (int) Math.round((double) (nearest.baseY - gy) * l1 / tot);
                int y2 = gy + (int) Math.round((double) (nearest.baseY - gy) * (l1 + l2) / tot);
                bridges.add(new SkyBridge(gx, gy, gz, midX, y1, gz, true));
                bridges.add(new SkyBridge(midX, y1, gz, midX, y2, targetZ, false));
                bridges.add(new SkyBridge(midX, y2, targetZ, targetX, nearest.baseY, targetZ, true));
            }
        } else {
            int targetZ = (gz == 63) ? nearest.z1 : nearest.z0;
            int targetX = clamp(gx, nearest.x0 + 3, nearest.x1 - 3);
            int spanZ = Math.abs(targetZ - gz);
            if (targetX == gx && spanZ >= dy) {
                bridges.add(new SkyBridge(gx, gy, gz, gx, nearest.baseY, targetZ, false));
            } else {
                int midZ = (gz == 63) ? Math.min(61, Math.max(targetZ + 2, 54)) : Math.max(2, Math.min(targetZ - 2, 9));
                int l1 = Math.abs(midZ - gz);
                int l2 = Math.abs(targetX - gx);
                int l3 = Math.abs(targetZ - midZ);
                int tot = Math.max(1, l1 + l2 + l3);
                int y1 = gy + (int) Math.round((double) (nearest.baseY - gy) * l1 / tot);
                int y2 = gy + (int) Math.round((double) (nearest.baseY - gy) * (l1 + l2) / tot);
                bridges.add(new SkyBridge(gx, gy, gz, gx, y1, midZ, false));
                bridges.add(new SkyBridge(gx, y1, midZ, targetX, y2, midZ, true));
                bridges.add(new SkyBridge(targetX, y2, midZ, targetX, nearest.baseY, targetZ, false));
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
