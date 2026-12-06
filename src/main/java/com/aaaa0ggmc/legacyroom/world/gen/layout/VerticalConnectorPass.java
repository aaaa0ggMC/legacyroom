package com.aaaa0ggmc.legacyroom.world.gen.layout;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.ChunkPrimer;

/**
 * Post-story vertical connector pass.
 *
 * Stairs and atria are carved after every story has already filled floors, walls and ceilings,
 * so a stair landing on story+1 cannot be sealed by the next story's floor slab. Geometry is
 * fully contained in local x/z 1..14 so a single chunk is walkable without neighbouring chunks.
 *
 * Top-story hard guard: when {@code fromStory >= maxStory} every public entry returns immediately
 * and never punches a hole upward. {@code fromStory == maxStory - 1} still opens onto the roof.
 */
public final class VerticalConnectorPass {

    /** Salt shared by stairwell scheduling so every caller sees the same target chunk. */
    private static final long STAIR_SALT = 0x57A18001L;
    /** Distinct salt so atrium picks do not collide with stairwell picks. */
    private static final long ATRIUM_SALT = 0xA781A701L;
    /** Activate a macro cell's stairwell ~65% of the time. */
    private static final int STAIR_ACTIVATE_NUM = 65;
    /** Atrium activation ~25%. */
    private static final int ATRIUM_ACTIVATE_NUM = 25;
    /** Default atrium macro when the caller does not pass one (carveAtrium has no macro arg). */
    private static final int ATRIUM_MACRO = 4;
    /** Headroom above every tread, in blocks of AIR. */
    private static final int HEADROOM = 4;

    private VerticalConnectorPass() {
    }

    /**
     * Block palette for a vertical connector. Null states fall back to air on write.
     */
    public static final class Palette {
        public final IBlockState floor;
        public final IBlockState step;
        public final IBlockState wall;
        public final IBlockState trim;
        public final IBlockState rail;
        public final IBlockState light;
        public final IBlockState ceiling;

        public Palette(IBlockState floor, IBlockState step, IBlockState wall,
                       IBlockState trim, IBlockState rail, IBlockState light, IBlockState ceiling) {
            this.floor = floor;
            this.step = step;
            this.wall = wall;
            this.trim = trim;
            this.rail = rail;
            this.light = light;
            this.ceiling = ceiling;
        }
    }

    /**
     * True when this chunk should punch a stairwell from {@code fromStory} up into {@code fromStory + 1}.
     * Always false on the top story ({@code fromStory >= maxStory}) and below story 0.
     */
    public static boolean hasUpwardStairwell(long seed, int chunkX, int chunkZ,
                                             int fromStory, int maxStory, int macroChunks) {
        if (fromStory < 0 || fromStory >= maxStory) {
            return false;
        }
        if (macroChunks < 1) {
            return false;
        }
        // Never cut the spawn safe box in the origin chunk.
        if (isSpawnChunk(chunkX, chunkZ)) {
            return false;
        }
        int mc = macroChunks;
        int gx = floorDiv(chunkX, mc);
        int gz = floorDiv(chunkZ, mc);

        // 2-3 story continuous shaft: same local cell continues upward ~35%, facing is rotated
        // so the new run does not fight the flight that just arrived.
        if (fromStory > 0 && primaryStairHere(seed, chunkX, chunkZ, fromStory - 1, maxStory, mc)) {
            long cont = BackroomsNoiseField.hash3(seed ^ (STAIR_SALT + 0xC011L), gx, fromStory, gz);
            if (unsignedBelow(cont, 35)) {
                return true;
            }
        }
        return primaryStairHere(seed, chunkX, chunkZ, fromStory, maxStory, mc);
    }

    /**
     * Carve a fully walkable intra-chunk stairwell from {@code fromStory} onto the floor of
     * {@code fromStory + 1}. No-op when {@code fromStory >= maxStory}.
     *
     * @param openRoof when true and this flight is the last one (onto maxStory), the landing is an
     *                 unroofed exit pavilion instead of a sealed ceiling
     */
    public static void carveStairwell(ChunkPrimer primer, long seed, int chunkX, int chunkZ,
                                      int baseY, int storyH, int fromStory, int maxStory,
                                      boolean openRoof, Palette palette) {
        if (fromStory < 0 || fromStory >= maxStory) {
            return;
        }
        if (primer == null || palette == null || storyH < 4 || storyH > 12) {
            return;
        }
        if (isSpawnChunk(chunkX, chunkZ)) {
            return;
        }
        int floorY = baseY + fromStory * storyH;
        int topFloorY = floorY + storyH;
        // Last tread sits on topFloorY; 4-block headroom above it must stay inside 1..254.
        if (floorY < 1 || topFloorY + HEADROOM > 254) {
            return;
        }

        long pick = BackroomsNoiseField.hash3(seed ^ (STAIR_SALT + 0x5711L), chunkX, fromStory, chunkZ);
        int facing = (int) (pick & 3L);          // 0 +X, 1 -X, 2 +Z, 3 -Z
        int style = (int) ((pick >>> 2) & 1L);   // 0 straight, 1 L-return
        // Continuous shafts rotate facing so the arriving flight and the departing flight
        // do not occupy the same tread column.
        if (fromStory > 0) {
            long prev = BackroomsNoiseField.hash3(seed ^ (STAIR_SALT + 0x5711L), chunkX, fromStory - 1, chunkZ);
            int prevFacing = (int) (prev & 3L);
            if (facing == prevFacing) {
                facing = (facing + 1 + (int) ((pick >>> 8) & 1L)) & 3;
            }
        }

        boolean roof = openRoof && fromStory == maxStory - 1;
        if (style == 0) {
            carveStraight(primer, floorY, topFloorY, storyH, facing, roof, palette);
        } else {
            carveEll(primer, floorY, topFloorY, storyH, facing, roof, palette);
        }
    }

    /**
     * True when this chunk should open a cross-story atrium from {@code fromStory} up through
     * the floor of {@code fromStory + 1}. Always false on the top story.
     */
    public static boolean hasAtrium(long seed, int chunkX, int chunkZ,
                                    int fromStory, int maxStory, int macroChunks) {
        if (fromStory < 0 || fromStory >= maxStory) {
            return false;
        }
        if (macroChunks < 1) {
            return false;
        }
        if (isSpawnChunk(chunkX, chunkZ)) {
            return false;
        }
        // Never share a chunk with a stairwell on this story or the one below.
        if (hasUpwardStairwell(seed, chunkX, chunkZ, fromStory, maxStory, macroChunks)) {
            return false;
        }
        if (fromStory > 0 && hasUpwardStairwell(seed, chunkX, chunkZ, fromStory - 1, maxStory, macroChunks)) {
            return false;
        }
        int mc = macroChunks;
        int gx = floorDiv(chunkX, mc);
        int gz = floorDiv(chunkZ, mc);
        long h = BackroomsNoiseField.hash3(seed ^ ATRIUM_SALT, gx, fromStory, gz);
        if (!unsignedBelow(h, ATRIUM_ACTIVATE_NUM)) {
            return false;
        }
        int tx = gx * mc + (int) Math.floorMod(h >>> 17, (long) mc);
        int tz = gz * mc + (int) Math.floorMod(h >>> 29, (long) mc);
        return chunkX == tx && chunkZ == tz;
    }

    /**
     * Carve a railed atrium opening through the floor of {@code fromStory + 1}.
     * No-op when {@code fromStory >= maxStory}. Uses a 4-chunk macro and ~25% activation,
     * and refuses chunks that already host a stairwell.
     */
    public static void carveAtrium(ChunkPrimer primer, long seed, int chunkX, int chunkZ,
                                   int baseY, int storyH, int fromStory, int maxStory,
                                   Palette palette) {
        if (fromStory < 0 || fromStory >= maxStory) {
            return;
        }
        if (primer == null || palette == null || storyH < 4) {
            return;
        }
        if (!hasAtrium(seed, chunkX, chunkZ, fromStory, maxStory, ATRIUM_MACRO)) {
            return;
        }
        int floorY = baseY + fromStory * storyH;
        int topFloorY = floorY + storyH;
        if (floorY < 1 || topFloorY + HEADROOM > 254) {
            return;
        }
        long pick = BackroomsNoiseField.hash3(seed ^ (ATRIUM_SALT + 0x51L), chunkX, fromStory, chunkZ);
        boolean wide = (pick & 1L) == 0L;
        carveAtriumOpening(primer, floorY, topFloorY, wide, palette);
    }

    // ---------------------------------------------------------------------
    // Scheduling
    // ---------------------------------------------------------------------

    /** Primary (non-continuation) stairwell: one target chunk per macro cell, ~65% active. */
    private static boolean primaryStairHere(long seed, int chunkX, int chunkZ,
                                            int fromStory, int maxStory, int macroChunks) {
        if (fromStory < 0 || fromStory >= maxStory || macroChunks < 1) {
            return false;
        }
        if (isSpawnChunk(chunkX, chunkZ)) {
            return false;
        }
        int gx = floorDiv(chunkX, macroChunks);
        int gz = floorDiv(chunkZ, macroChunks);
        long h = BackroomsNoiseField.hash3(seed ^ STAIR_SALT, gx, fromStory, gz);
        if (!unsignedBelow(h, STAIR_ACTIVATE_NUM)) {
            return false;
        }
        int tx = gx * macroChunks + (int) Math.floorMod(h >>> 17, (long) macroChunks);
        int tz = gz * macroChunks + (int) Math.floorMod(h >>> 29, (long) macroChunks);
        return chunkX == tx && chunkZ == tz;
    }

    private static boolean isSpawnChunk(int chunkX, int chunkZ) {
        return chunkX == 0 && chunkZ == 0;
    }

    /** True when the low 32 bits of {@code h} fall in the bottom {@code percent} percent. */
    private static boolean unsignedBelow(long h, int percent) {
        long u = h & 0xFFFFFFFFL;
        // compare u / 2^32 < percent / 100 without floating point
        return u * 100L < (0x100000000L * (long) percent);
    }

    private static int floorDiv(int a, int b) {
        int q = a / b;
        int r = a % b;
        if (r != 0 && ((a < 0) != (b < 0))) {
            q--;
        }
        return q;
    }

    // ---------------------------------------------------------------------
    // Style 0 — 2-wide straight run
    // ---------------------------------------------------------------------

    /**
     * Straight 2-wide flight. Local frame before rotation (facing +X), all coordinates in 1..14.
     *
     * <pre>
     *   storyH == 10 (the Level 0 case):
     *     mouth    u = 1..2,  v = 5..8     4 wide x 4 tall approach
     *     treads   u = 2..11, v = 6..7     10 rises, one block each; last tread ON topFloorY
     *     foyer    u = 11..14, v = 4..9    4 deep x 6 wide, except the stair mouth u = 11, v = 6..7
     * </pre>
     * Shorter flights keep the same mouth and a 4-deep foyer packed against u = 14.
     * Each tread has {@link #HEADROOM} blocks of air above it. Support under a tread is wall,
     * and never overwrites an earlier tread in the same column.
     */
    private static void carveStraight(ChunkPrimer primer, int floorY, int topFloorY, int storyH,
                                      int facing, boolean openRoof, Palette palette) {
        int steps = storyH;
        int runStart = 2;
        int runEnd = runStart + steps - 1;
        int widthA = 6;
        int widthB = 7;
        int mouthU0 = 1;
        int mouthU1 = 2;
        int mouthV0 = 5;
        int mouthV1 = 8;
        // Foyer is always 4 deep and 6 wide, packed at the far end, and always contains the last tread.
        int landU1 = 14;
        int landU0 = landU1 - 3;
        if (landU0 > runEnd) {
            landU0 = runEnd;
        }
        if (landU0 < 1) {
            landU0 = 1;
        }
        int landV0 = 4;
        int landV1 = 9;

        IBlockState step = orAir(palette.step);
        IBlockState wall = orAir(palette.wall);
        IBlockState floor = orAir(palette.floor);
        IBlockState rail = orAir(palette.rail);
        IBlockState light = orAir(palette.light);
        IBlockState ceiling = orAir(palette.ceiling);

        // Approach: 4 wide (v 5..8) x 2 deep (u 1..2) x 4 tall.
        for (int u = mouthU0; u <= mouthU1; u++) {
            for (int v = mouthV0; v <= mouthV1; v++) {
                put(primer, facing, u, floorY, v, floor);
                clearColumn(primer, facing, u, floorY + 1, floorY + HEADROOM, v);
            }
        }

        for (int i = 0; i < steps; i++) {
            int u = runStart + i;
            int treadY = floorY + 1 + i; // i == steps-1 -> topFloorY
            for (int v = widthA; v <= widthB; v++) {
                // Support down to this story's floor, but never refill a cell this loop just cleared
                // on a previous (lower) tread of the same column. Straight runs are one column per
                // rise, so the only shared column is the mouth overlapping u == runStart.
                for (int y = floorY + 1; y < treadY; y++) {
                    put(primer, facing, u, y, v, wall);
                }
                put(primer, facing, u, treadY, v, step);
                clearColumn(primer, facing, u, treadY + 1, treadY + HEADROOM, v);
            }
        }
        // Mouth overlap (u == 2, v == 6..7) was floored then immediately used as step 0.
        // Re-clear the non-tread mouth cells so the 4-wide approach stays open.
        for (int u = mouthU0; u <= mouthU1; u++) {
            for (int v = mouthV0; v <= mouthV1; v++) {
                if (u == runStart && v >= widthA && v <= widthB) {
                    continue;
                }
                put(primer, facing, u, floorY, v, floor);
                clearColumn(primer, facing, u, floorY + 1, floorY + HEADROOM, v);
            }
        }

        // Landing foyer. The stair mouth (last tread column) is NOT floored over.
        paveLanding(primer, facing, landU0, landU1, landV0, landV1,
                runEnd, widthA, widthB, topFloorY, floor);
        clearLandingVolume(primer, facing, landU0, landU1, landV0, landV1, topFloorY);
        // Last tread sits ON topFloorY; keep its 4-block headroom (already inside the foyer clear).
        for (int v = widthA; v <= widthB; v++) {
            put(primer, facing, runEnd, topFloorY, v, step);
            clearColumn(primer, facing, runEnd, topFloorY + 1, topFloorY + HEADROOM, v);
        }
        railLanding(primer, facing, landU0, landU1, landV0, landV1, runEnd, widthA, widthB, topFloorY, rail);

        if (openRoof) {
            buildRoofPavilion(primer, facing, landU0, landU1, landV0, landV1, runEnd, widthA, widthB,
                    topFloorY, palette);
        } else {
            // Embed landing lights flush inside the upper story's real ceiling instead of hanging a low slab.
            int ceilY = findCeilingY(primer, facing, landU0 + 1, 6, topFloorY, storyH);
            for (int u = landU0; u <= landU1; u++) {
                for (int v = landV0; v <= landV1; v++) {
                    if (u == runEnd && v >= widthA && v <= widthB) {
                        continue;
                    }
                    if (ceilY > topFloorY + HEADROOM + 1) {
                        clearColumn(primer, facing, u, topFloorY + HEADROOM + 1, ceilY - 1, v);
                    }
                    boolean lamp = (u == landU0 + 1 || u == landU0 + 2) && (v == 6 || v == 7);
                    put(primer, facing, u, ceilY, v, lamp ? light : ceiling);
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Style 1 — L-shaped 90-degree return
    // ---------------------------------------------------------------------

    /**
     * L-return stairwell. Local frame before rotation (first leg +X, second leg +Z), all in 1..14.
     *
     * <pre>
     *   storyH == 10:
     *     mouth     u = 1..2, v = 3..6      4 wide approach
     *     leg A     u = 3..7, v = 4..5      5 rises, last tread at floorY+5
     *     mid       u = 8..9, v = 4..5      2x2 rest platform at floorY+5
     *     leg B     u = 8..9, v = 6..10     5 rises, last tread ON topFloorY at v = 10
     *     foyer     u = 6..9, v = 11..14    4x4x4 landing, open back toward v = 10
     * </pre>
     * Shorter legal flights slide the turn earlier so leg B still ends on the foyer lip
     * ({@code lastBv + 1 == 11}). The two legs never share a column, so support fill cannot
     * erase a tread. Total rise is {@code half + rest == storyH}; the last B tread is the upper floor.
     */
    private static void carveEll(ChunkPrimer primer, int floorY, int topFloorY, int storyH,
                                 int facing, boolean openRoof, Palette palette) {
        int half = storyH / 2;
        int rest = storyH - half;
        // Tightly joined L-return geometry:
        //   mouth:  u = 1..2,          v = 3..6
        //   leg A:  u = 3..(2+half),   v = 4..5
        //   mid:    u = (3+half)..(4+half), v = 4..5
        //   leg B:  u = midU0..midU1,  v = 6..(5+rest)
        //   foyer:  u = (midU0-1)..(midU1+1), v = (6+rest)..(9+rest)
        int legAu0 = 3;
        int legAu1 = legAu0 + half - 1;
        int midU0 = legAu1 + 1;
        int midU1 = midU0 + 1;
        int legAv0 = 4;
        int legAv1 = 5;
        int midV0 = 4;
        int midV1 = 5;
        int legBu0 = midU0;
        int legBu1 = midU1;
        int legBv0 = 6;
        int lastBv = legBv0 + rest - 1;
        int foyerV0 = lastBv + 1;
        int foyerV1 = foyerV0 + 3;
        int foyerU0 = midU0 - 1;
        int foyerU1 = midU1 + 1;
        if (half < 2 || rest < 2 || half > 5 || rest > 5 || foyerU0 < 1 || foyerU1 > 14 || foyerV1 > 14) {
            return;
        }

        IBlockState step = orAir(palette.step);
        IBlockState wall = orAir(palette.wall);
        IBlockState floor = orAir(palette.floor);
        IBlockState rail = orAir(palette.rail);
        IBlockState light = orAir(palette.light);
        IBlockState ceiling = orAir(palette.ceiling);

        // First-floor mouth, 4 wide x 2 deep x 4 tall, in front of leg A.
        for (int u = 1; u <= 2; u++) {
            for (int v = 3; v <= 6; v++) {
                put(primer, facing, u, floorY, v, floor);
                clearColumn(primer, facing, u, floorY + 1, floorY + HEADROOM, v);
            }
        }

        // Leg A: +U. Last tread height is floorY+half (the mid platform height).
        for (int i = 0; i < half; i++) {
            int u = legAu0 + i;
            int treadY = floorY + 1 + i;
            for (int v = legAv0; v <= legAv1; v++) {
                for (int y = floorY + 1; y < treadY; y++) {
                    put(primer, facing, u, y, v, wall);
                }
                put(primer, facing, u, treadY, v, step);
                clearColumn(primer, facing, u, treadY + 1, treadY + HEADROOM, v);
            }
        }

        int midY = floorY + half;
        for (int u = midU0; u <= midU1; u++) {
            for (int v = midV0; v <= midV1; v++) {
                for (int y = floorY + 1; y < midY; y++) {
                    put(primer, facing, u, y, v, wall);
                }
                put(primer, facing, u, midY, v, step);
                clearColumn(primer, facing, u, midY + 1, midY + HEADROOM, v);
            }
        }

        // Leg B: +V, no column shared with leg A or the mid platform.
        for (int i = 0; i < rest; i++) {
            int v = legBv0 + i;
            int treadY = midY + 1 + i; // i == rest-1 -> topFloorY
            for (int u = legBu0; u <= legBu1; u++) {
                for (int y = floorY + 1; y < treadY; y++) {
                    put(primer, facing, u, y, v, wall);
                }
                put(primer, facing, u, treadY, v, step);
                clearColumn(primer, facing, u, treadY + 1, treadY + HEADROOM, v);
            }
        }

        // Upper foyer 4 x 4 x 4. Open on the side facing leg B (v == 11 is a solid floor;
        // the hole is the last B column at v == lastBv, which is outside this box).
        for (int u = foyerU0; u <= foyerU1; u++) {
            for (int v = foyerV0; v <= foyerV1; v++) {
                put(primer, facing, u, topFloorY, v, floor);
                clearColumn(primer, facing, u, topFloorY + 1, topFloorY + HEADROOM, v);
            }
        }
        // Door from the last B tread into the foyer. Normally lastBv + 1 == foyerV0.
        // If the platform had to slide (storyH == 9) the last tread already sits on the foyer lip.
        for (int u = legBu0; u <= legBu1; u++) {
            put(primer, facing, u, topFloorY, lastBv, step);
            clearColumn(primer, facing, u, topFloorY + 1, topFloorY + HEADROOM, lastBv);
            if (lastBv + 1 == foyerV0) {
                put(primer, facing, u, topFloorY, foyerV0, floor);
                clearColumn(primer, facing, u, topFloorY + 1, topFloorY + HEADROOM, foyerV0);
            }
        }

        // Rails on closed sides, leaving both the stair mouth (v == foyerV0) and opposite exit (v == foyerV1) open.
        for (int u = foyerU0; u <= foyerU1; u++) {
            for (int v = foyerV0; v <= foyerV1; v++) {
                boolean edge = u == foyerU0 || u == foyerU1 || v == foyerV0 || v == foyerV1;
                boolean opening = (v == foyerV0 && u >= legBu0 && u <= legBu1);
                boolean exitDoor = (v == foyerV1 && u >= legBu0 && u <= legBu1);
                if (edge && !opening && !exitDoor) {
                    put(primer, facing, u, topFloorY + 1, v, rail);
                }
            }
        }
        if (foyerV1 + 1 <= 15) {
            for (int u = legBu0; u <= legBu1; u++) {
                clearColumn(primer, facing, u, topFloorY + 1, topFloorY + HEADROOM, foyerV1 + 1);
            }
        }

        if (openRoof) {
            buildEllRoof(primer, facing, foyerU0, foyerU1, foyerV0, foyerV1, legBu0, legBu1, topFloorY, palette);
        } else {
            int ceilY = findCeilingY(primer, facing, legBu0, foyerV0 + 1, topFloorY, storyH);
            for (int u = foyerU0; u <= foyerU1; u++) {
                for (int v = foyerV0; v <= foyerV1; v++) {
                    if (v == foyerV0 && u >= legBu0 && u <= legBu1) {
                        continue;
                    }
                    if (ceilY > topFloorY + HEADROOM + 1) {
                        clearColumn(primer, facing, u, topFloorY + HEADROOM + 1, ceilY - 1, v);
                    }
                    boolean lamp = (u == legBu0 || u == legBu1) && (v == foyerV0 + 1 || v == foyerV0 + 2);
                    put(primer, facing, u, ceilY, v, lamp ? light : ceiling);
                }
            }
        }

        // Keep the compiler honest about the leg-A end coordinate (used by the self-check contract).
        if (legAu1 < legAu0) {
            return;
        }
    }

    // ---------------------------------------------------------------------
    // Atrium
    // ---------------------------------------------------------------------

    /**
     * 6x6 (or 8x6) void through the upper floor, 1-high rail with a walkable rim inside 1..14,
     * and four corner posts tying the two stories together.
     *
     * Hole is interior; the rail sits one block outside it and still leaves a corridor at the
     * chunk rim (x/z 1..2 or 1..3). Posts stand on the hole corners so a player on the upper
     * floor can look down without stepping off.
     */
    private static void carveAtriumOpening(ChunkPrimer primer, int floorY, int topFloorY,
                                           boolean wide, Palette palette) {
        int x0 = wide ? 4 : 5;
        int x1 = wide ? 11 : 10; // 8 wide or 6 wide
        int z0 = 5;
        int z1 = 10;             // 6 deep
        IBlockState rail = orAir(palette.rail);
        IBlockState wall = orAir(palette.wall);
        IBlockState floor = orAir(palette.floor);
        IBlockState light = orAir(palette.light);
        IBlockState trim = orAir(palette.trim);
        IBlockState air = Blocks.AIR.getDefaultState();

        // Punch the shaft from just above this story's floor all the way up to the upper story's real ceiling,
        // clearing any Pass-1 pillars/walls that would otherwise stand inside the open atrium shaft.
        int upperCeilY = findCeilingYRaw(primer, (x0 + x1) / 2, (z0 + z1) / 2, topFloorY, topFloorY - floorY);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = floorY + 1; y < upperCeilY; y++) {
                    putRaw(primer, x, y, z, air);
                }
            }
        }

        // Rail ring on the upper floor, one block outside the hole, plus clean walkable perimeter around it.
        int rx0 = x0 - 1;
        int rx1 = x1 + 1;
        int rz0 = z0 - 1;
        int rz1 = z1 + 1;
        for (int x = rx0; x <= rx1; x++) {
            for (int z = rz0; z <= rz1; z++) {
                boolean edge = x == rx0 || x == rx1 || z == rz0 || z == rz1;
                if (!edge) {
                    continue;
                }
                putRaw(primer, x, topFloorY, z, floor);
                putRaw(primer, x, topFloorY + 1, z, rail);
                clearRaw(primer, x, topFloorY + 2, upperCeilY - 1, z);
            }
        }
        // Clear 1-block-wide walkable promenade just outside the rail ring so upper-story walls never block it.
        int wx0 = Math.max(1, rx0 - 1);
        int wx1 = Math.min(14, rx1 + 1);
        int wz0 = Math.max(1, rz0 - 1);
        int wz1 = Math.min(14, rz1 + 1);
        for (int x = wx0; x <= wx1; x++) {
            for (int z = wz0; z <= wz1; z++) {
                if (x >= rx0 && x <= rx1 && z >= rz0 && z <= rz1) {
                    continue;
                }
                putRaw(primer, x, topFloorY, z, floor);
                clearRaw(primer, x, topFloorY + 1, upperCeilY - 1, z);
            }
        }

        // Four corner posts from this story's floor up through the rail.
        int[][] posts = {
                {x0, z0}, {x0, z1}, {x1, z0}, {x1, z1}
        };
        for (int i = 0; i < posts.length; i++) {
            int px = posts[i][0];
            int pz = posts[i][1];
            for (int y = floorY + 1; y <= topFloorY; y++) {
                putRaw(primer, px, y, pz, (y == floorY + 1) ? trim : wall);
            }
            // Post cap sits in the rail ring so the corner reads as a column, not a gap.
            putRaw(primer, px, topFloorY + 1, pz, wall);
        }

        // Embed a pair of lights flush into the upper story's real ceiling above the atrium rim
        // (never hang a floating block below the ceiling).
        if (light.getBlock() != Blocks.AIR) {
            putRaw(primer, rx0 + 2, upperCeilY, rz0, light);
            putRaw(primer, rx1 - 2, upperCeilY, rz1, light);
        }
    }

    private static int findCeilingY(ChunkPrimer primer, int facing, int u, int v, int topFloorY, int storyH) {
        int x = localX(facing, u, v);
        int z = localZ(facing, u, v);
        return findCeilingYRaw(primer, x, z, topFloorY, storyH);
    }

    private static int findCeilingYRaw(ChunkPrimer primer, int x, int z, int topFloorY, int storyH) {
        int minY = topFloorY + HEADROOM + 1;
        int maxY = Math.min(254, topFloorY + Math.max(HEADROOM + 1, storyH - 1));
        for (int y = minY; y <= maxY; y++) {
            if (x >= 0 && x <= 15 && z >= 0 && z <= 15 && primer.getBlockState(x, y, z).getBlock() != Blocks.AIR) {
                return y;
            }
        }
        return minY;
    }

    // ---------------------------------------------------------------------
    // Landing helpers
    // ---------------------------------------------------------------------

    private static void paveLanding(ChunkPrimer primer, int facing,
                                    int u0, int u1, int v0, int v1,
                                    int openingU, int openingV0, int openingV1,
                                    int topFloorY, IBlockState floor) {
        for (int u = u0; u <= u1; u++) {
            for (int v = v0; v <= v1; v++) {
                boolean opening = (u == openingU && v >= openingV0 && v <= openingV1);
                if (!opening) {
                    put(primer, facing, u, topFloorY, v, floor);
                }
            }
        }
    }

    private static void clearLandingVolume(ChunkPrimer primer, int facing,
                                           int u0, int u1, int v0, int v1, int topFloorY) {
        for (int u = u0; u <= u1; u++) {
            for (int v = v0; v <= v1; v++) {
                clearColumn(primer, facing, u, topFloorY + 1, topFloorY + HEADROOM, v);
            }
        }
    }

    /** 1-high rail around the landing perimeter, leaving both the stair mouth and the opposite exit open. */
    private static void railLanding(ChunkPrimer primer, int facing,
                                    int u0, int u1, int v0, int v1,
                                    int openingU, int openingV0, int openingV1,
                                    int topFloorY, IBlockState rail) {
        int midV = (v0 + v1) / 2;
        int exitEdgeU = (openingU == u0) ? u1 : u0;
        for (int u = u0; u <= u1; u++) {
            for (int v = v0; v <= v1; v++) {
                boolean edge = u == u0 || u == u1 || v == v0 || v == v1;
                boolean opening = (u == openingU && v >= openingV0 && v <= openingV1);
                boolean exitDoor = (u == exitEdgeU && v >= midV && v <= midV + 1);
                if (edge && !opening && !exitDoor) {
                    put(primer, facing, u, topFloorY + 1, v, rail);
                }
            }
        }
        // Also clear 1 block outside the exit doorway on the upper floor so players walk seamlessly into story+1
        int outsideU = (exitEdgeU == u1) ? u1 + 1 : u0 - 1;
        if (outsideU >= 0 && outsideU <= 15) {
            for (int v = midV; v <= midV + 1; v++) {
                clearColumn(primer, facing, outsideU, topFloorY + 1, topFloorY + HEADROOM, v);
            }
        }
    }

    /**
     * Unroofed exit pavilion: three low walls, open on the side opposite the stair
     * so the player walks out under the sky. The stair mouth itself is not walled.
     */
    private static void buildRoofPavilion(ChunkPrimer primer, int facing,
                                          int u0, int u1, int v0, int v1,
                                          int openingU, int openingV0, int openingV1,
                                          int topFloorY, Palette palette) {
        IBlockState trim = orAir(palette.trim);
        IBlockState wall = orAir(palette.wall);
        // Far side (max U) and both flanks. Min U is the open exit (and the stair mouth).
        for (int v = v0; v <= v1; v++) {
            put(primer, facing, u1, topFloorY + 1, v, wall);
            put(primer, facing, u1, topFloorY + 2, v, trim);
        }
        for (int u = u0; u <= u1; u++) {
            if (u == openingU) {
                continue;
            }
            put(primer, facing, u, topFloorY + 1, v0, wall);
            put(primer, facing, u, topFloorY + 2, v0, trim);
            put(primer, facing, u, topFloorY + 1, v1, wall);
            put(primer, facing, u, topFloorY + 2, v1, trim);
        }
        // Open exit: the min-U edge between the flank walls, except the stair mouth.
        for (int v = v0 + 1; v <= v1 - 1; v++) {
            if (v >= openingV0 && v <= openingV1) {
                continue;
            }
            clearColumn(primer, facing, u0, topFloorY + 1, topFloorY + 3, v);
        }
    }

    /** Three low walls around the L foyer, open toward the stair (min V, between the side walls). */
    private static void buildEllRoof(ChunkPrimer primer, int facing,
                                     int u0, int u1, int v0, int v1,
                                     int openU0, int openU1, int topFloorY, Palette palette) {
        IBlockState trim = orAir(palette.trim);
        IBlockState wall = orAir(palette.wall);
        for (int u = u0; u <= u1; u++) {
            put(primer, facing, u, topFloorY + 1, v1, wall);
            put(primer, facing, u, topFloorY + 2, v1, trim);
        }
        for (int v = v0; v <= v1; v++) {
            put(primer, facing, u0, topFloorY + 1, v, wall);
            put(primer, facing, u0, topFloorY + 2, v, trim);
            put(primer, facing, u1, topFloorY + 1, v, wall);
            put(primer, facing, u1, topFloorY + 2, v, trim);
        }
        for (int u = openU0; u <= openU1; u++) {
            clearColumn(primer, facing, u, topFloorY + 1, topFloorY + 3, v0);
        }
    }

    // ---------------------------------------------------------------------
    // Rotation + bounded writes
    // ---------------------------------------------------------------------

    /**
     * Map a local (u, v) in the +X frame onto chunk-local x/z.
     * 0 +X, 1 -X, 2 +Z, 3 -Z. u is the run axis, v the width axis.
     * Reflection through 15 keeps a 1..14 local box inside 1..14 after every turn.
     */
    private static int localX(int facing, int u, int v) {
        switch (facing & 3) {
            case 0: return u;          // +X
            case 1: return 15 - u;     // -X
            case 2: return v;          // +Z (run along Z, width along X)
            default: return 15 - v;    // -Z
        }
    }

    private static int localZ(int facing, int u, int v) {
        switch (facing & 3) {
            case 0: return v;          // +X
            case 1: return 15 - v;     // -X
            case 2: return u;          // +Z
            default: return 15 - u;    // -Z
        }
    }

    private static void put(ChunkPrimer primer, int facing, int u, int y, int v, IBlockState state) {
        putRaw(primer, localX(facing, u, v), y, localZ(facing, u, v), state);
    }

    private static void clearColumn(ChunkPrimer primer, int facing, int u, int y0, int y1, int v) {
        clearRaw(primer, localX(facing, u, v), y0, y1, localZ(facing, u, v));
    }

    private static void clearRaw(ChunkPrimer primer, int x, int y0, int y1, int z) {
        IBlockState air = Blocks.AIR.getDefaultState();
        int lo = y0 < y1 ? y0 : y1;
        int hi = y0 < y1 ? y1 : y0;
        for (int y = lo; y <= hi; y++) {
            putRaw(primer, x, y, z, air);
        }
    }

    /**
     * Bounded write. Refuses anything outside chunk x/z 0..15 or world y 1..254.
     * Null states become air.
     */
    public static void putRaw(ChunkPrimer primer, int x, int y, int z, IBlockState state) {
        if (primer == null) {
            return;
        }
        if (x < 0 || x > 15 || z < 0 || z > 15 || y < 1 || y > 254) {
            return;
        }
        primer.setBlockState(x, y, z, orAir(state));
    }

    private static IBlockState orAir(IBlockState state) {
        if (state == null || state.getBlock() == null) {
            return Blocks.AIR.getDefaultState();
        }
        return state;
    }

    /**
     * Geometry self-check used by offline tests.
     *
     * @return true when every straight-run and L-return local coordinate used for the given
     *         story height lands in x/z 1..14 for all 4 facings, each tread has 4 blocks of
     *         headroom, the straight foyer is at least 4 deep, and the L foyer is 4x4.
     */
    public static boolean geometrySelfCheck(int storyH) {
        if (storyH < 4 || storyH > 10) {
            return false;
        }
        for (int facing = 0; facing < 4; facing++) {
            if (!straightInBounds(storyH, facing)) {
                return false;
            }
            if (!ellInBounds(storyH, facing)) {
                return false;
            }
        }
        return HEADROOM >= 4;
    }

    private static boolean straightInBounds(int storyH, int facing) {
        int steps = storyH;
        int runStart = 2;
        int runEnd = runStart + steps - 1;
        if (runEnd > 14 || runStart < 1 || steps < 4) {
            return false;
        }
        for (int u = 1; u <= 2; u++) {
            for (int v = 5; v <= 8; v++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        for (int i = 0; i < steps; i++) {
            int u = runStart + i;
            for (int v = 6; v <= 7; v++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        int landU1 = 14;
        int landU0 = landU1 - 3;
        if (landU0 > runEnd) {
            landU0 = runEnd;
        }
        int depth = landU1 - landU0 + 1;
        int width = 9 - 4 + 1;
        if (depth < 4 || width < 5) {
            return false;
        }
        if (runEnd < landU0 || runEnd > landU1) {
            return false;
        }
        for (int u = landU0; u <= landU1; u++) {
            for (int v = 4; v <= 9; v++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean ellInBounds(int storyH, int facing) {
        int half = storyH / 2;
        int rest = storyH - half;
        if (half < 2 || rest < 2 || half > 5 || rest > 5) {
            return false;
        }
        if (half + rest != storyH) {
            return false;
        }
        int legAu0 = 3;
        int legAu1 = legAu0 + half - 1;
        int midU0 = legAu1 + 1;
        int midU1 = midU0 + 1;
        int midV0 = 4;
        int midV1 = 5;
        int legBv0 = 6;
        int lastBv = legBv0 + rest - 1;
        int foyerV0 = lastBv + 1;
        int foyerV1 = foyerV0 + 3;
        int foyerU0 = midU0 - 1;
        int foyerU1 = midU1 + 1;
        if (legAu1 >= midU0 || legBv0 <= midV1 || foyerU0 < 1 || foyerU1 > 14 || foyerV1 > 14) {
            return false;
        }
        for (int u = 1; u <= 2; u++) {
            for (int v = 3; v <= 6; v++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        for (int u = legAu0; u <= legAu1; u++) {
            for (int v = midV0; v <= midV1; v++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        for (int u = midU0; u <= midU1; u++) {
            for (int v = midV0; v <= midV1; v++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        for (int i = 0; i < rest; i++) {
            int v = legBv0 + i;
            for (int u = midU0; u <= midU1; u++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        if ((foyerU1 - foyerU0 + 1) < 4 || (foyerV1 - foyerV0 + 1) < 4) {
            return false;
        }
        for (int u = foyerU0; u <= foyerU1; u++) {
            for (int v = foyerV0; v <= foyerV1; v++) {
                if (!inPlay(facing, u, v)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean inPlay(int facing, int u, int v) {
        int x = localX(facing, u, v);
        int z = localZ(facing, u, v);
        return x >= 1 && x <= 14 && z >= 1 && z <= 14;
    }

    /** Exposed so tests can confirm the top-story short-circuit without a world. */
    public static boolean rejectsTopStory(int fromStory, int maxStory) {
        return fromStory < 0 || fromStory >= maxStory;
    }
}
