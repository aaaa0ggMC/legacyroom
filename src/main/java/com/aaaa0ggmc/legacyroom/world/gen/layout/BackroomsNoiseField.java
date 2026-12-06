package com.aaaa0ggmc.legacyroom.world.gen.layout;

/**
 * Zero-allocation, chunk-independent continuous 2D/3D noise and irregular architectural
 * partition field shared across all Backrooms dimensions.
 *
 * All queries depend strictly on world coordinates (wx, story/wy, wz) and seed so room walls,
 * corridors, open halls, decay patches, and ceiling variations cross chunk boundaries seamlessly
 * with zero 16x16 grid repetition.
 */
public final class BackroomsNoiseField {

    private static final long C1 = 0x9E3779B97F4A7C15L;
    private static final long C2 = 0xC2B2AE3D27D4EB4FL;
    private static final long C3 = 0x517CC1B727220A95L;
    private static final long M1 = 0xFF51AFD7ED558CCDL;
    private static final long M2 = 0xC4CEB9FE1A85EC53L;

    private BackroomsNoiseField() {
    }

    public static long hash3(long seed, int x, int y, int z) {
        long h = seed;
        h ^= (long) x * C1;
        h ^= (long) y * C3;
        h ^= (long) z * C2;
        h ^= h >>> 33;
        h *= M1;
        h ^= h >>> 33;
        h *= M2;
        h ^= h >>> 33;
        return h;
    }

    public static long hash2(long seed, int x, int z) {
        return hash3(seed, x, 0, z);
    }

    public static double unit2(long seed, int x, int z) {
        return (hash2(seed, x, z) & 0xFFFFFFL) / (double) 0x1000000L;
    }

    public static double unit3(long seed, int x, int y, int z) {
        return (hash3(seed, x, y, z) & 0xFFFFFFL) / (double) 0x1000000L;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /**
     * Smooth C2-continuous 2D value noise in [0, 1].
     */
    public static double value2d(long seed, double x, double z) {
        int ix = (int) Math.floor(x);
        int iz = (int) Math.floor(z);
        double fx = fade(x - ix);
        double fz = fade(z - iz);
        double a = unit2(seed, ix, iz);
        double b = unit2(seed, ix + 1, iz);
        double c = unit2(seed, ix, iz + 1);
        double d = unit2(seed, ix + 1, iz + 1);
        return lerp(lerp(a, b, fx), lerp(c, d, fx), fz);
    }

    /**
     * Smooth C2-continuous 3D value noise in [0, 1] for subtle vertical architectural coherence.
     */
    public static double noise3d(long seed, double x, double y, double z) {
        int ix = (int) Math.floor(x);
        int iy = (int) Math.floor(y);
        int iz = (int) Math.floor(z);
        double fx = fade(x - ix);
        double fy = fade(y - iy);
        double fz = fade(z - iz);

        double c000 = unit3(seed, ix, iy, iz);
        double c100 = unit3(seed, ix + 1, iy, iz);
        double c010 = unit3(seed, ix, iy + 1, iz);
        double c110 = unit3(seed, ix + 1, iy + 1, iz);
        double c001 = unit3(seed, ix, iy, iz + 1);
        double c101 = unit3(seed, ix + 1, iy, iz + 1);
        double c011 = unit3(seed, ix, iy + 1, iz + 1);
        double c111 = unit3(seed, ix + 1, iy + 1, iz + 1);

        double x00 = lerp(c000, c100, fx);
        double x10 = lerp(c010, c110, fx);
        double x01 = lerp(c001, c101, fx);
        double x11 = lerp(c011, c111, fx);
        return lerp(lerp(x00, x10, fy), lerp(x01, x11, fy), fz);
    }

    /**
     * 3-octave 2D FBM in [0, 1].
     */
    public static double fbm2d(long seed, double x, double z) {
        double v = 0.0;
        v += value2d(seed, x, z) * 0.55;
        v += value2d(seed ^ C1, x * 2.03 + 17.3, z * 2.03 - 11.7) * 0.30;
        v += value2d(seed ^ C2, x * 4.11 - 29.1, z * 4.11 + 23.4) * 0.15;
        return v;
    }

    /**
     * Domain-warped 2D FBM in [0, 1]: breaks axis-aligned repetition across multi-chunk expanses.
     */
    public static double warpedFbm2d(long seed, double wx, double wz, double scale, double warpAmp) {
        double sx = wx * scale;
        double sz = wz * scale;
        double dx = (value2d(seed ^ 0x11112222L, sx * 0.75 + 5.2, sz * 0.75 + 1.3) - 0.5) * 2.0 * warpAmp;
        double dz = (value2d(seed ^ 0x33334444L, sx * 0.75 - 8.7, sz * 0.75 + 6.4) - 0.5) * 2.0 * warpAmp;
        return fbm2d(seed, sx + dx, sz + dz);
    }

    /**
     * Ridged 2D noise in [0, 1] where ridges peak near 1.0 (ideal for organic winding corridors / pool channels).
     */
    public static double ridged2d(long seed, double wx, double wz, double scale) {
        double n = warpedFbm2d(seed, wx, wz, scale, 0.45);
        return 1.0 - Math.abs(2.0 * n - 1.0);
    }

    /**
     * Evaluates whether world coordinate (wx, wz) on a given story lies on an organic,
     * non-16x16-aligned architectural room/corridor wall.
     *
     * Uses coprime macro/micro irregular cell tiling (cells of 7 and 11 blocks) with random
     * wall omission (merging rooms into 14x11, 21x11, L-shapes, and long corridors) and wide
     * deterministic doorways so spaces remain navigable and never feel chunk-aligned.
     *
     * @param openness continuous [0, 1] openness from warped noise:
     *                 &lt; 0.36 tight nested rooms/corridors,
     *                 0.36..0.68 mixed medium rooms &amp; halls,
     *                 &gt;= 0.68 wide open halls (walls suppressed, pillars take over).
     */
    public static boolean isIrregularWall(long storySeed, int wx, int wz, double openness) {
        if (openness >= 0.68) {
            return false;
        }
        // Choose cell stride organically from low-frequency noise (7, 9, or 11 — all coprime to 16!)
        double scalePick = value2d(storySeed ^ 0x7A1100L, wx * 0.018, wz * 0.018);
        int cellW = scalePick < 0.35 ? 7 : (scalePick < 0.72 ? 9 : 11);
        int cellD = value2d(storySeed ^ 0x7A1101L, wx * 0.018 + 31.0, wz * 0.018 - 19.0) < 0.5 ? 9 : 13;

        // Slight per-band offset so wall lines stagger rather than running infinitely straight
        int bandZ = Math.floorDiv(wz, cellD);
        int bandX = Math.floorDiv(wx, cellW);
        int staggerX = (int) Math.floorMod(hash2(storySeed ^ 0xA01L, 0, bandZ), (long) cellW);
        int staggerZ = (int) Math.floorMod(hash2(storySeed ^ 0xA02L, bandX, 0), (long) cellD);

        int shiftedX = wx + staggerX;
        int shiftedZ = wz + staggerZ;
        int cx = Math.floorDiv(shiftedX, cellW);
        int cz = Math.floorDiv(shiftedZ, cellD);
        int lx = Math.floorMod(shiftedX, cellW);
        int lz = Math.floorMod(shiftedZ, cellD);

        // Wall survival probability decreases smoothly with openness
        double keepProb = openness < 0.36 ? 0.68 : 0.42;

        // West boundary wall of irregular cell (cx, cz)
        if (lx == 0) {
            long eh = hash2(storySeed ^ 0xE001L, cx, cz);
            double roll = (eh & 0xFFFFL) / 65536.0;
            if (roll < keepProb) {
                int doorPos = 2 + (int) Math.floorMod(eh >>> 16, (long) Math.max(1, cellD - 4));
                int doorHalf = ((eh >>> 32) & 3L) == 0L ? 2 : 1; // 3-wide or 5-wide doorway
                boolean hasDoor = ((eh >>> 36) & 7L) != 0L; // 87.5% edges have doorways
                if (!hasDoor || Math.abs(lz - doorPos) > doorHalf) {
                    return true;
                }
            }
        }

        // North boundary wall of irregular cell (cx, cz)
        if (lz == 0) {
            long eh = hash2(storySeed ^ 0xE002L, cx, cz);
            double roll = (eh & 0xFFFFL) / 65536.0;
            if (roll < keepProb) {
                int doorPos = 2 + (int) Math.floorMod(eh >>> 16, (long) Math.max(1, cellW - 4));
                int doorHalf = ((eh >>> 32) & 3L) == 0L ? 2 : 1;
                boolean hasDoor = ((eh >>> 36) & 7L) != 0L;
                if (!hasDoor || Math.abs(lx - doorPos) > doorHalf) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Organic pillar placement in open halls (coprime 7/9 spacing with irregular jitter &amp; omissions).
     */
    public static boolean isIrregularPillar(long storySeed, int wx, int wz, double openness) {
        if (openness < 0.62) {
            return false;
        }
        int step = value2d(storySeed ^ 0x911A0L, wx * 0.02, wz * 0.02) < 0.5 ? 7 : 9;
        int cx = Math.floorDiv(wx, step);
        int cz = Math.floorDiv(wz, step);
        long ph = hash2(storySeed ^ 0x911A1L, cx, cz);
        // 25% pillars omitted for eerie irregular voids
        if ((ph & 3L) == 0L) {
            return false;
        }
        int px = 1 + (int) Math.floorMod(ph >>> 4, (long) (step - 2));
        int pz = 1 + (int) Math.floorMod(ph >>> 12, (long) (step - 2));
        return Math.floorMod(wx, step) == px && Math.floorMod(wz, step) == pz;
    }
}
