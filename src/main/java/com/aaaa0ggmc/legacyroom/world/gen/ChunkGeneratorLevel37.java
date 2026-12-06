package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 37 — The Poolrooms (Modular 3D Box-Garden / Pattern Architecture).
 * <p>
 * Built from interconnected 16x16x10 architectural room patterns (plus 2x2 fused 32x32 grand
 * natatorium cathedrals) sharing standardized 6-wide cardinal arched water-and-walkway portals,
 * crowned by a flat, serene open-sky sunlit rooftop pool terrace at Y=70.
 * <p>
 * Every water basin is strictly level and enclosed inside porcelain tile walls (zero jagged cliffs
 * or spilled floating waterfalls), and each pattern includes randomized internal POI anchor slots
 * populated with 3D pool props (loungers, umbrellas, diving boards, lane ropes, lifebuoys, showers,
 * stainless handrails, tiled benches, and climbable pool ladders).
 */
public class ChunkGeneratorLevel37 extends ChunkGeneratorBackroomsBase {

    public static final int BASE_Y = 24;
    public static final int STORY_H = 10;
    public static final int INDOOR_STORIES = 5; // stories 0..4 => floorY = 24, 34, 44, 54, 64
    public static final int SPAWN_STORY = 4;    // floorY = 64, dry spawn deck at Y=65, player stands at Y=66!
    public static final int ROOF_Y = BASE_Y + INDOOR_STORIES * STORY_H; // 74 (open-sky sunlit rooftop)

    public ChunkGeneratorLevel37(World world) {
        super(world, 0x373737L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        Palette p = new Palette(this);

        // Clean watertight sub-base under story 0
        fillBox(primer, 0, 1, 0, 15, BASE_Y - 5, 15, p.dark);
        fillBox(primer, 0, BASE_Y - 4, 0, 15, BASE_Y - 1, 15, p.white);

        // Pass 1: 5 clean indoor modular box-garden stories
        for (int story = 0; story < INDOOR_STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            buildIndoorModule(primer, chunkX, chunkZ, story, floorY, p);
        }

        // Pass 2: Open-sky high-altitude sunlit rooftop pool terrace (Y=70, eternal sky above)
        buildRooftopModule(primer, chunkX, chunkZ, p);

        // Pass 3: Cross-story staircases (strictly connecting story -> story+1, including story 4 -> rooftop!)
        for (int story = 0; story < INDOOR_STORIES; story++) {
            if (hasStairModule(seed, chunkX, chunkZ, story)) {
                carvePoolStaircase(primer, BASE_Y + story * STORY_H, story == INDOOR_STORIES - 1, p);
            }
        }

        // Pass 4: Safe dry porcelain spawn sanctuary at chunk (0, 0) story 4 (Y=60..69, landing at Y=62)
        if (chunkX == 0 && chunkZ == 0) {
            buildSpawnSanctuary(primer, BASE_Y + SPAWN_STORY * STORY_H, p);
        }
    }

    // ---------------------------------------------------------------------
    // Connectivity & Pattern Selection
    // ---------------------------------------------------------------------

    /** Symmetric shared-edge portal test: neighboring modules always agree on arched openings. */
    public static boolean isEdgeOpen(long seed, int cx, int cz, int story, EnumFacing dir) {
        if (dir == EnumFacing.NORTH) {
            return isEdgeOpen(seed, cx, cz - 1, story, EnumFacing.SOUTH);
        }
        if (dir == EnumFacing.WEST) {
            return isEdgeOpen(seed, cx - 1, cz, story, EnumFacing.EAST);
        }
        // Spanning comb guarantees 100% single connected component & zero isolated rooms:
        // even-X columns run N-S, even-Z rows run E-W, and every odd-X room opens EAST into the even-X column.
        if (dir == EnumFacing.SOUTH && (cx & 1) == 0) {
            return true;
        }
        if (dir == EnumFacing.EAST && ((cz & 1) == 0 || (cx & 1) != 0)) {
            return true;
        }
        long salt = (dir == EnumFacing.SOUTH ? 0x3750L : 0x37EAL) ^ (story * 0x9E3779B9L);
        return (hash2d(seed ^ salt, cx, cz) & 3L) != 0L; // 75% extra loops for rich exploration
    }

    /** 2x2 fused 32x32 grand cathedral on macro 4x4 grid (stories 2..4, skipping spawn 0,0). */
    public static boolean isCathedralCell(long seed, int cx, int cz, int story) {
        if (story < 2) {
            return false;
        }
        int gx = Math.floorDiv(cx, 4);
        int gz = Math.floorDiv(cz, 4);
        if (gx == 0 && gz == 0) {
            return false;
        }
        int lx = Math.floorMod(cx, 4);
        int lz = Math.floorMod(cz, 4);
        if (lx > 1 || lz > 1) {
            return false;
        }
        return (hash2d(seed ^ (story * 0xCA7EL), gx, gz) & 3L) == 0L;
    }

    /** Clean staircase module: 1 per 3x3 chunks per story (never overlapping a 2x2 cathedral or spawn). */
    public static boolean hasStairModule(long seed, int cx, int cz, int story) {
        if (cx == 0 && cz == 0) {
            return false;
        }
        if (isCathedralCell(seed, cx, cz, story)
                || (story + 1 < INDOOR_STORIES && isCathedralCell(seed, cx, cz, story + 1))) {
            return false;
        }
        int gx = Math.floorDiv(cx, 3);
        int gz = Math.floorDiv(cz, 3);
        long h = hash2d(seed ^ (0x57A1L + story * 0x1337L), gx, gz);
        int tx = gx * 3 + (int) Math.floorMod(h, 3L);
        int tz = gz * 3 + (int) Math.floorMod(h >>> 8, 3L);
        return cx == tx && cz == tz;
    }

    // ---------------------------------------------------------------------
    // Indoor Modular Box-Garden Patterns
    // ---------------------------------------------------------------------

    private void buildIndoorModule(ChunkPrimer primer, int cx, int cz, int story, int floorY, Palette p) {
        int ceilY = floorY + STORY_H - 1;
        long h = hash2d(seed ^ (story * 0x9E3779B97F4A7C15L), cx, cz);

        // 1. Clean porcelain architectural shell (solid walls, level ceiling, level subfloor)
        fillBox(primer, 0, floorY - 3, 0, 15, floorY, 15, p.white);
        fillBox(primer, 0, floorY + 1, 0, 15, ceilY, 15, p.white);
        fillBox(primer, 1, floorY + 1, 1, 14, ceilY - 1, 14, AIR);
        fillBox(primer, 0, ceilY, 0, 15, ceilY, 15, p.white);

        // 2. Select pattern (or 2x2 fused cathedral)
        if (isCathedralCell(seed, cx, cz, story)) {
            int qx = Math.floorMod(cx, 4); // 0 or 1
            int qz = Math.floorMod(cz, 4); // 0 or 1
            patternGrandCathedralQuadrant(primer, floorY, ceilY, qx, qz, story == INDOOR_STORIES - 1, h, p);
        } else {
            int pat = (int) Math.floorMod(h, 7L);
            switch (pat) {
                case 0:  patternLapPool(primer, floorY, ceilY, h, p); break;
                case 1:  patternColonnadeBasin(primer, floorY, ceilY, h, p); break;
                case 2:  patternSteppedRomanBath(primer, floorY, ceilY, h, p); break;
                case 3:  patternCrossAqueduct(primer, floorY, ceilY, h, p); break;
                case 4:  patternDivingWell(primer, floorY, ceilY, h, p); break;
                case 5:  patternSereneRotunda(primer, floorY, ceilY, story == INDOOR_STORIES - 1, h, p); break;
                default: patternTiledGallery(primer, floorY, ceilY, h, p); break;
            }
        }

        // 3. Carve standardized 6-wide cardinal arched sockets so neighboring patterns connect cleanly
        if (isEdgeOpen(seed, cx, cz, story, EnumFacing.NORTH)) {
            carvePortalZ(primer, 0, floorY, p);
        }
        if (isEdgeOpen(seed, cx, cz, story, EnumFacing.SOUTH)) {
            carvePortalZ(primer, 15, floorY, p);
        }
        if (isEdgeOpen(seed, cx, cz, story, EnumFacing.WEST)) {
            carvePortalX(primer, 0, floorY, p);
        }
        if (isEdgeOpen(seed, cx, cz, story, EnumFacing.EAST)) {
            carvePortalX(primer, 15, floorY, p);
        }

        // 4. Soft skylight lighting strip in ceiling (or translucent glass to open sky on top indoor story)
        IBlockState skyBlock = (story == INDOOR_STORIES - 1) ? p.glass : p.glass;
        fillBox(primer, 7, ceilY, 7, 8, ceilY, 8, skyBlock);

        // 5. Rare landmark threshold door (~1 per 121 chunks on story 2)
        if (story == 2 && isLandmarkChunk(seed, cx, cz, 11, 371) && !(cx == 0 && cz == 0)) {
            fillBox(primer, 1, floorY, 1, 4, floorY + 1, 4, p.white);
            fillBox(primer, 1, floorY + 2, 1, 4, floorY + 5, 4, AIR);
            placeThreshold(primer, 2, floorY + 2, 2, (h & 1L) == 0L ? 1 : 2);
        }
    }

    /** Standardized 6-wide arched portal on North (z=0) or South (z=15) wall: dry curbs at x=5,10 + calm water at x=6..9. */
    private void carvePortalZ(ChunkPrimer primer, int z, int floorY, Palette p) {
        fillBox(primer, 5, floorY, z, 10, floorY, z, p.white);
        set(primer, 5, floorY + 1, z, p.white);
        set(primer, 10, floorY + 1, z, p.white);
        fillBox(primer, 6, floorY + 1, z, 9, floorY + 1, z, WATER);
        fillBox(primer, 5, floorY + 2, z, 10, floorY + 5, z, AIR);
        fillBox(primer, 6, floorY + 6, z, 9, floorY + 6, z, AIR);
    }

    /** Standardized 6-wide arched portal on West (x=0) or East (x=15) wall: dry curbs at z=5,10 + calm water at z=6..9. */
    private void carvePortalX(ChunkPrimer primer, int x, int floorY, Palette p) {
        fillBox(primer, x, floorY, 5, x, floorY, 10, p.white);
        set(primer, x, floorY + 1, 5, p.white);
        set(primer, x, floorY + 1, 10, p.white);
        fillBox(primer, x, floorY + 1, 6, x, floorY + 1, 9, WATER);
        fillBox(primer, x, floorY + 2, 5, x, floorY + 5, 10, AIR);
        fillBox(primer, x, floorY + 6, 6, x, floorY + 6, 9, AIR);
    }

    /** Pattern 0: Olympic-style sunken lap pool with lane ropes, diving board, ladder, handrail & drains. */
    private void patternLapPool(ChunkPrimer primer, int floorY, int ceilY, long h, Palette p) {
        // Dry white porcelain perimeter deck at floorY+1
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 1, 14, p.white);
        // Sunken 2-deep swimming basin (x=3..12, z=3..12): floor at floorY-1, water at floorY..floorY+1
        fillBox(primer, 3, floorY - 1, 3, 12, floorY - 1, 12, p.cyan);
        fillBox(primer, 3, floorY, 3, 12, floorY + 1, 12, WATER);
        // Deep-blue underwater swim lane guide lines
        fillBox(primer, 5, floorY - 1, 4, 5, floorY - 1, 11, p.deep);
        fillBox(primer, 10, floorY - 1, 4, 10, floorY - 1, 11, p.deep);
        set(primer, 5, floorY - 1, 8, p.drain);
        set(primer, 10, floorY - 1, 8, p.drain);
        // 3D floating lane rope dividing the two swim lanes
        IBlockState ropeNS = BlockDirectionalShaped.withFacing(ModBlocks.POOL_LANE_ROPE, EnumFacing.NORTH);
        for (int z = 3; z <= 12; z++) {
            set(primer, 8, floorY + 2, z, ropeNS);
        }
        // Climbable stainless pool ladders on East/West basin walls
        fillColumn(primer, 3, floorY, floorY + 2, 4, p.ladder);
        fillColumn(primer, 12, floorY, floorY + 2, 11, p.ladder);
        // Random POI slots on the dry porcelain deck
        if ((h & 4L) != 0L) {
            set(primer, 5, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.SOUTH));
        }
        set(primer, 2, floorY + 2, 4, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.NORTH));
        if ((h & 8L) != 0L) {
            set(primer, 2, floorY + 2, 13, BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.EAST));
        } else {
            set(primer, 2, floorY + 2, 13, p.buoy);
        }
        if ((h & 16L) != 0L) {
            set(primer, 13, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
        }
        // Long overhead skylight trough
        fillBox(primer, 5, ceilY, 3, 10, ceilY, 12, p.glass);
    }

    /** Pattern 1: Serene colonnade wading basin with 4 white tiled pillars, recessed dome, & deck benches. */
    private void patternColonnadeBasin(ChunkPrimer primer, int floorY, int ceilY, long h, Palette p) {
        fillBox(primer, 1, floorY, 1, 14, floorY, 14, p.mosaic);
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 1, 14, WATER);
        // Dry tiled corner promenades
        fillBox(primer, 1, floorY + 1, 1, 3, floorY + 1, 3, p.white);
        fillBox(primer, 12, floorY + 1, 1, 14, floorY + 1, 3, p.white);
        fillBox(primer, 1, floorY + 1, 12, 3, floorY + 1, 14, p.white);
        fillBox(primer, 12, floorY + 1, 12, 14, floorY + 1, 14, p.white);
        // 4 classical white porcelain pillars
        int[] pts = {4, 11};
        for (int px : pts) {
            for (int pz : pts) {
                fillColumn(primer, px, floorY, ceilY - 1, pz, p.pillar);
            }
        }
        // Subtle coffered ceiling border
        fillBox(primer, 4, ceilY - 1, 4, 11, ceilY - 1, 4, p.white);
        fillBox(primer, 4, ceilY - 1, 11, 11, ceilY - 1, 11, p.white);
        fillBox(primer, 4, ceilY - 1, 5, 4, ceilY - 1, 10, p.white);
        fillBox(primer, 11, ceilY - 1, 5, 11, ceilY - 1, 10, p.white);
        fillBox(primer, 6, ceilY, 6, 9, ceilY, 9, p.glass);
        // Random internal POIs
        set(primer, 2, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
        if ((h & 4L) != 0L) {
            set(primer, 13, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.WEST));
        }
        if ((h & 8L) != 0L) {
            set(primer, 2, floorY + 2, 13, p.buoy);
        }
        if ((h & 32L) == 0L) {
            set(primer, 13, floorY + 2, 13, p.crate);
        }
    }

    /** Pattern 2: Concentric stepped Roman bath descending cleanly into a calm central turquoise pool. */
    private void patternSteppedRomanBath(ChunkPrimer primer, int floorY, int ceilY, long h, Palette p) {
        // Outer dry terrace
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 1, 14, p.white);
        // First shallow submerged step (3..12)
        fillBox(primer, 3, floorY, 3, 12, floorY, 12, p.cyan);
        fillBox(primer, 3, floorY + 1, 3, 12, floorY + 1, 12, WATER);
        // Inner deeper basin (5..10)
        fillBox(primer, 5, floorY - 1, 5, 10, floorY - 1, 10, p.mosaic);
        fillBox(primer, 5, floorY, 5, 10, floorY + 1, 10, WATER);
        set(primer, 7, floorY - 1, 7, p.drain);
        set(primer, 8, floorY - 1, 8, p.drain);
        // Entry stainless handrails on North & South steps
        set(primer, 6, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.NORTH));
        set(primer, 9, floorY + 2, 13, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.NORTH));
        // Dry corner benches & props
        set(primer, 2, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.SOUTH));
        set(primer, 13, floorY + 2, 13, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.NORTH));
        if ((h & 4L) != 0L) {
            set(primer, 13, floorY + 2, 2, p.buoy);
        }
        fillBox(primer, 6, ceilY, 6, 9, ceilY, 9, p.glass);
    }

    /** Pattern 3: Intersecting cross-vaulted porcelain canals with 4 dry corner alcoves. */
    private void patternCrossAqueduct(ChunkPrimer primer, int floorY, int ceilY, long h, Palette p) {
        // 4 raised dry porcelain corner platforms
        fillBox(primer, 1, floorY + 1, 1, 4, floorY + 1, 4, p.white);
        fillBox(primer, 11, floorY + 1, 1, 14, floorY + 1, 4, p.white);
        fillBox(primer, 1, floorY + 1, 11, 4, floorY + 1, 14, p.white);
        fillBox(primer, 11, floorY + 1, 11, 14, floorY + 1, 14, p.white);
        // Cross canal floor & shallow water (5..10 along X and Z)
        fillBox(primer, 1, floorY, 5, 14, floorY, 10, p.cyan);
        fillBox(primer, 5, floorY, 1, 10, floorY, 14, p.cyan);
        fillBox(primer, 1, floorY + 1, 6, 14, floorY + 1, 9, WATER);
        fillBox(primer, 6, floorY + 1, 1, 9, floorY + 1, 14, WATER);
        // Dry curb edges along canals
        fillBox(primer, 1, floorY + 1, 5, 4, floorY + 1, 5, p.white);
        fillBox(primer, 11, floorY + 1, 5, 14, floorY + 1, 5, p.white);
        fillBox(primer, 1, floorY + 1, 10, 4, floorY + 1, 10, p.white);
        fillBox(primer, 11, floorY + 1, 10, 14, floorY + 1, 10, p.white);
        // 4 framing pillars at the central intersection
        fillColumn(primer, 5, floorY + 1, ceilY - 1, 5, p.pillar);
        fillColumn(primer, 10, floorY + 1, ceilY - 1, 5, p.pillar);
        fillColumn(primer, 5, floorY + 1, ceilY - 1, 10, p.pillar);
        fillColumn(primer, 10, floorY + 1, ceilY - 1, 10, p.pillar);
        // Corner alcove POIs
        set(primer, 2, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
        set(primer, 13, floorY + 2, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.WEST));
        if ((h & 4L) != 0L) {
            set(primer, 2, floorY + 2, 13, p.buoy);
        }
        if ((h & 8L) != 0L) {
            set(primer, 13, floorY + 2, 13, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.WEST));
        }
    }

    /** Pattern 4: Deep turquoise diving well with cantilevered 3D diving board, ladder, & drains. */
    private void patternDivingWell(ChunkPrimer primer, int floorY, int ceilY, long h, Palette p) {
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 1, 14, p.white);
        // 3-block deep diving basin (4..11): bottom at floorY-2, water floorY-1..floorY+1
        fillBox(primer, 4, floorY - 2, 4, 11, floorY - 2, 11, p.deep);
        fillBox(primer, 4, floorY - 1, 4, 11, floorY + 1, 11, WATER);
        set(primer, 6, floorY - 2, 6, p.drain);
        set(primer, 9, floorY - 2, 9, p.drain);
        // Cantilevered 3D diving board on North deck pointing SOUTH into the well
        set(primer, 7, floorY + 2, 3, BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.SOUTH));
        if ((h & 4L) != 0L) {
            set(primer, 8, floorY + 2, 12, BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.NORTH));
        }
        // Climbable stainless ladders on East & West basin walls
        fillColumn(primer, 4, floorY - 1, floorY + 2, 8, p.ladder);
        fillColumn(primer, 11, floorY - 1, floorY + 2, 7, p.ladder);
        set(primer, 3, floorY + 2, 8, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.EAST));
        set(primer, 2, floorY + 2, 2, p.buoy);
        set(primer, 13, floorY + 2, 13, BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.NORTH));
        fillBox(primer, 5, ceilY, 5, 10, ceilY, 10, p.glass);
    }

    /** Pattern 5: Circular rotunda pool with central mosaic island, 8-pillar ring & glass oculus. */
    private void patternSereneRotunda(ChunkPrimer primer, int floorY, int ceilY, boolean topIndoor, long h, Palette p) {
        for (int x = 1; x <= 14; x++) {
            for (int z = 1; z <= 14; z++) {
                double dx = x - 7.5;
                double dz = z - 7.5;
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r < 2.2) {
                    set(primer, x, floorY, z, p.mosaic);
                    set(primer, x, floorY + 1, z, p.white);
                } else if (r < 5.8) {
                    set(primer, x, floorY - 1, z, p.cyan);
                    set(primer, x, floorY, z, WATER);
                    set(primer, x, floorY + 1, z, WATER);
                } else {
                    set(primer, x, floorY + 1, z, p.white);
                }
            }
        }
        // Dry stone walkways from North/South to central island
        fillBox(primer, 7, floorY + 1, 1, 8, floorY + 1, 14, p.white);
        // 8 symmetrical ring pillars
        int[][] ring = {{4, 3}, {11, 3}, {3, 6}, {12, 6}, {3, 9}, {12, 9}, {4, 12}, {11, 12}};
        for (int[] rp : ring) {
            fillColumn(primer, rp[0], floorY, ceilY - 1, rp[1], p.pillar);
        }
        // Central island POI + oculus glass
        set(primer, 7, floorY + 2, 7, (h & 4L) != 0L ? p.buoy : BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
        fillBox(primer, 6, ceilY, 6, 9, ceilY, 9, p.glass);
        if (topIndoor) {
            fillBox(primer, 5, ceilY, 6, 10, ceilY, 9, p.glass);
        }
    }

    /** Pattern 6: Iconic minimalist Poolrooms narrow arched wading gallery. */
    private void patternTiledGallery(ChunkPrimer primer, int floorY, int ceilY, long h, Palette p) {
        // Fill solid tiled side piers leaving crisp 6-wide crossed corridors with ribbed arches
        fillBox(primer, 1, floorY + 1, 1, 4, ceilY - 1, 4, p.white);
        fillBox(primer, 11, floorY + 1, 1, 14, ceilY - 1, 4, p.white);
        fillBox(primer, 1, floorY + 1, 11, 4, ceilY - 1, 14, p.white);
        fillBox(primer, 11, floorY + 1, 11, 14, ceilY - 1, 14, p.white);
        // Calm shallow turquoise canal
        fillBox(primer, 1, floorY, 5, 14, floorY, 10, p.cyan);
        fillBox(primer, 5, floorY, 1, 10, floorY, 14, p.cyan);
        fillBox(primer, 1, floorY + 1, 6, 14, floorY + 1, 9, WATER);
        fillBox(primer, 6, floorY + 1, 1, 9, floorY + 1, 14, WATER);
        // Overhead transverse arch ribs
        for (int i : new int[]{3, 12}) {
            fillBox(primer, 5, ceilY - 2, i, 10, ceilY - 1, i, p.white);
            fillBox(primer, 6, ceilY - 2, i, 9, ceilY - 2, i, AIR);
            fillBox(primer, i, ceilY - 2, 5, i, ceilY - 1, 10, p.white);
            fillBox(primer, i, ceilY - 2, 6, i, ceilY - 2, 9, AIR);
        }
        // Wall-recessed shower or lifebuoy
        if ((h & 4L) != 0L) {
            set(primer, 5, floorY + 2, 5, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.NORTH));
        }
        fillBox(primer, 7, ceilY, 2, 8, ceilY, 13, p.glass);
    }

    /** 2x2 Fused 32x32 Grand Poolrooms Cathedral quadrant (qx, qz in {0, 1}). */
    private void patternGrandCathedralQuadrant(ChunkPrimer primer, int floorY, int ceilY,
                                               int qx, int qz, boolean topIndoor, long h, Palette p) {
        // Remove shared interior chunk walls so the 4 quadrants fuse into one sweeping 32x32 hall!
        if (qx == 0) {
            fillBox(primer, 15, floorY + 1, 1, 15, ceilY - 1, 14, AIR);
            fillBox(primer, 15, floorY, 1, 15, floorY, 14, p.cyan);
        } else {
            fillBox(primer, 0, floorY + 1, 1, 0, ceilY - 1, 14, AIR);
            fillBox(primer, 0, floorY, 1, 0, floorY, 14, p.cyan);
        }
        if (qz == 0) {
            fillBox(primer, 1, floorY + 1, 15, 14, ceilY - 1, 15, AIR);
            fillBox(primer, 1, floorY, 15, 14, floorY, 15, p.cyan);
        } else {
            fillBox(primer, 1, floorY + 1, 0, 14, ceilY - 1, 0, AIR);
            fillBox(primer, 1, floorY, 0, 14, floorY, 0, p.cyan);
        }
        // Center seam corner open
        int cx = qx == 0 ? 15 : 0;
        int cz = qz == 0 ? 15 : 0;
        fillBox(primer, cx, floorY + 1, cz, cx, ceilY - 1, cz, AIR);

        // Outer dry porcelain promenade (3 blocks wide on outer walls) + vast 2-deep central turquoise pool
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 1, 14, p.white);
        int px0 = qx == 0 ? 4 : 0;
        int px1 = qx == 0 ? 15 : 11;
        int pz0 = qz == 0 ? 4 : 0;
        int pz1 = qz == 0 ? 15 : 11;
        fillBox(primer, px0, floorY - 1, pz0, px1, floorY - 1, pz1, p.mosaic);
        fillBox(primer, px0, floorY, pz0, px1, floorY + 1, pz1, WATER);

        // Grand colonnade pillars along pool rim
        int pilX = qx == 0 ? 3 : 12;
        int pilZ = qz == 0 ? 3 : 12;
        fillColumn(primer, pilX, floorY, ceilY - 1, 8, p.pillar);
        fillColumn(primer, 8, floorY, ceilY - 1, pilZ, p.pillar);
        fillColumn(primer, pilX, floorY, ceilY - 1, pilZ, p.pillar);

        // Overhead cathedral glass dome panels
        fillBox(primer, px0 + 1, ceilY, pz0 + 1, px1 - 1, ceilY, pz1 - 1, p.glass);
        if (topIndoor) {
            fillBox(primer, px0, ceilY, pz0, px1, ceilY, pz1, p.glass);
        }

        // Rich 3D Poolrooms furniture along the grand promenade
        int deckX = qx == 0 ? 2 : 13;
        int deckZ = qz == 0 ? 2 : 13;
        EnumFacing towardCenterX = qx == 0 ? EnumFacing.EAST : EnumFacing.WEST;
        EnumFacing towardCenterZ = qz == 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
        set(primer, deckX, floorY + 2, 6, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, towardCenterX));
        set(primer, deckX, floorY + 2, 10, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, towardCenterX));
        set(primer, 6, floorY + 2, deckZ, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, towardCenterZ));
        set(primer, 10, floorY + 2, deckZ, BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, towardCenterZ));
        fillColumn(primer, qx == 0 ? 4 : 11, floorY, floorY + 2, 8, p.ladder);
        if ((h & 2L) == 0L) {
            set(primer, deckX, floorY + 2, deckZ, p.buoy);
        }
    }

    // ---------------------------------------------------------------------
    // Cross-Story Staircase (Walkable 10-block rise, dry porcelain steps + handrails)
    // ---------------------------------------------------------------------

    private void carvePoolStaircase(ChunkPrimer primer, int floorY, boolean toRoof, Palette p) {
        int topFloorY = floorY + STORY_H;
        // Clear clean 4-wide x 12-long stairwell atrium from floorY+1 up to topFloorY+5 (or open sky on roof)
        int clearTop = toRoof ? ROOF_Y + 6 : topFloorY + 6;
        fillBox(primer, 3, floorY + 1, 5, 13, clearTop, 10, AIR);
        // Lower entry dry landing (x=3, z=6..9)
        fillBox(primer, 2, floorY, 5, 4, floorY + 1, 10, p.white);
        // 10 clean 1-block-rise porcelain stairs along x=4..13 (z=6..8, 3 blocks wide!)
        for (int step = 0; step < STORY_H; step++) {
            int sx = 4 + step;
            int sy = floorY + 1 + step;
            fillBox(primer, sx, floorY, 6, sx, sy, 8, p.white);
            // Guarantee generous 5-block vertical headroom above every single tread
            fillBox(primer, sx, sy + 1, 6, sx, sy + 5, 8, AIR);
            // Low protective side curbs along z=5 and z=9
            set(primer, sx, sy, 5, p.white);
            set(primer, sx, sy, 9, p.white);
        }
        // Upper dry arrival deck at x=14, z=5..10 (flush with topFloorY or ROOF_Y!)
        int arrivalY = toRoof ? ROOF_Y : topFloorY + 1;
        fillBox(primer, 13, arrivalY - 1, 5, 15, arrivalY, 10, p.white);
        fillBox(primer, 13, arrivalY + 1, 5, 15, arrivalY + 5, 10, AIR);
        // Stainless handrails framing top & bottom entrances
        set(primer, 3, floorY + 2, 5, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.EAST));
        set(primer, 14, arrivalY + 1, 5, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.EAST));
        set(primer, 14, arrivalY + 1, 10, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.EAST));
    }

    // ---------------------------------------------------------------------
    // Open-Sky High-Altitude Sunlit Rooftop Pool Terrace (Y = 70)
    // ---------------------------------------------------------------------

    private void buildRooftopModule(ChunkPrimer primer, int cx, int cz, Palette p) {
        // Clear open sunlit sky above ROOF_Y
        fillBox(primer, 0, ROOF_Y + 1, 0, 15, ROOF_Y + 16, 15, AIR);
        // Uniform crisp white porcelain rooftop promenade deck at ROOF_Y (every chunk connects flat!)
        fillBox(primer, 0, ROOF_Y, 0, 15, ROOF_Y, 15, p.white);

        // If this chunk is part of a 2x2 grand cathedral below, leave a dramatic flush skylight terrace!
        if (isCathedralCell(seed, cx, cz, INDOOR_STORIES - 1)) {
            int qx = Math.floorMod(cx, 4);
            int qz = Math.floorMod(cz, 4);
            int gx0 = qx == 0 ? 4 : 0;
            int gx1 = qx == 0 ? 15 : 11;
            int gz0 = qz == 0 ? 4 : 0;
            int gz1 = qz == 0 ? 15 : 11;
            fillBox(primer, gx0, ROOF_Y, gz0, gx1, ROOF_Y, gz1, p.glass);
            // Sun loungers & umbrellas framing the glass oculus
            int lx = qx == 0 ? 2 : 13;
            EnumFacing face = qx == 0 ? EnumFacing.EAST : EnumFacing.WEST;
            set(primer, lx, ROOF_Y + 1, 5, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, face));
            set(primer, lx, ROOF_Y + 1, 10, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, face));
            set(primer, lx, ROOF_Y + 1, 8, p.umbrella);
            return;
        }

        long h = hash2d(seed ^ 0x37800FL, cx, cz);
        int pat = (int) Math.floorMod(h, 4L);
        if (pat == 0) {
            // Rooftop Sunlit Lap Pool (water surface flat & calm at Y=70, strictly inside walled white basin!)
            fillBox(primer, 3, ROOF_Y - 2, 3, 12, ROOF_Y - 2, 12, p.cyan);
            fillBox(primer, 3, ROOF_Y - 1, 3, 12, ROOF_Y, 12, WATER);
            fillBox(primer, 5, ROOF_Y - 2, 4, 5, ROOF_Y - 2, 11, p.deep);
            fillBox(primer, 10, ROOF_Y - 2, 4, 10, ROOF_Y - 2, 11, p.deep);
            IBlockState ropeNS = BlockDirectionalShaped.withFacing(ModBlocks.POOL_LANE_ROPE, EnumFacing.NORTH);
            for (int z = 3; z <= 12; z++) {
                set(primer, 8, ROOF_Y + 1, z, ropeNS);
            }
            fillColumn(primer, 3, ROOF_Y - 1, ROOF_Y + 1, 4, p.ladder);
            set(primer, 5, ROOF_Y + 1, 2, BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.SOUTH));
            set(primer, 14, ROOF_Y + 1, 5, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.WEST));
            set(primer, 14, ROOF_Y + 1, 10, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.WEST));
            if ((h & 4L) != 0L) {
                set(primer, 14, ROOF_Y + 1, 8, p.umbrella);
            }
            set(primer, 2, ROOF_Y + 1, 13, p.buoy);
        } else if (pat == 1) {
            // Sunlit Roman Colonnade Mirror Court
            fillBox(primer, 4, ROOF_Y - 1, 4, 11, ROOF_Y - 1, 11, p.mosaic);
            fillBox(primer, 4, ROOF_Y, 4, 11, ROOF_Y, 11, WATER);
            for (int px : new int[]{3, 12}) {
                for (int pz : new int[]{3, 12}) {
                    fillColumn(primer, px, ROOF_Y + 1, ROOF_Y + 6, pz, p.pillar);
                }
            }
            // Crisp white pergola header beams linking the 4 columns
            fillBox(primer, 3, ROOF_Y + 7, 3, 12, ROOF_Y + 7, 3, p.white);
            fillBox(primer, 3, ROOF_Y + 7, 12, 12, ROOF_Y + 7, 12, p.white);
            fillBox(primer, 3, ROOF_Y + 7, 4, 3, ROOF_Y + 7, 11, p.white);
            fillBox(primer, 12, ROOF_Y + 7, 4, 12, ROOF_Y + 7, 11, p.white);
            set(primer, 7, ROOF_Y + 1, 2, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
            set(primer, 8, ROOF_Y + 1, 13, BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.NORTH));
        } else if (pat == 2) {
            // Skylight Promenade Deck (translucent floor windows peering down into Story 4 indoor pools!)
            fillBox(primer, 5, ROOF_Y, 5, 10, ROOF_Y, 10, p.glass);
            fillBox(primer, 5, ROOF_Y - 1, 5, 10, ROOF_Y - 1, 10, p.glass);
            set(primer, 2, ROOF_Y + 1, 4, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
            set(primer, 2, ROOF_Y + 1, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
            set(primer, 2, ROOF_Y + 1, 7, p.umbrella);
            set(primer, 13, ROOF_Y + 1, 7, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.WEST));
            if ((h & 8L) != 0L) {
                set(primer, 13, ROOF_Y + 1, 12, p.crate);
            }
        } else {
            // Elevated Sun Lounge & Plunge Pool Plaza
            fillBox(primer, 5, ROOF_Y - 1, 5, 10, ROOF_Y - 1, 10, p.cyan);
            fillBox(primer, 5, ROOF_Y, 5, 10, ROOF_Y, 10, WATER);
            set(primer, 5, ROOF_Y + 1, 4, BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.NORTH));
            set(primer, 3, ROOF_Y + 1, 7, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
            set(primer, 12, ROOF_Y + 1, 7, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.WEST));
            set(primer, 3, ROOF_Y + 1, 10, p.umbrella);
            set(primer, 12, ROOF_Y + 1, 4, p.buoy);
        }

        // Rare sunlit rooftop threshold portal (~1 per 121 chunks)
        if (isLandmarkChunk(seed, cx, cz, 11, 372) && !(cx == 0 && cz == 0)) {
            fillBox(primer, 6, ROOF_Y, 1, 9, ROOF_Y, 3, p.white);
            fillBox(primer, 6, ROOF_Y + 1, 1, 9, ROOF_Y + 4, 3, AIR);
            placeThreshold(primer, 7, ROOF_Y + 1, 2, (h & 1L) == 0L ? 2 : 1);
        }
    }

    /** Chunk (0, 0) Story 4 Spawn Sanctuary: dry serene porcelain deck with skylight & pool props. */
    private void buildSpawnSanctuary(ChunkPrimer primer, int floorY, Palette p) {
        int ceilY = floorY + STORY_H - 1;
        fillBox(primer, 1, floorY, 1, 14, floorY, 14, p.mosaic);
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 1, 14, WATER);
        fillBox(primer, 1, floorY + 2, 1, 14, ceilY - 1, 14, AIR);
        // Central dry island + 4 walkways to the 4 cardinal portals
        fillBox(primer, 5, floorY + 1, 5, 10, floorY + 1, 10, p.white);
        fillBox(primer, 7, floorY + 1, 1, 8, floorY + 1, 14, p.white);
        fillBox(primer, 1, floorY + 1, 7, 14, floorY + 1, 8, p.white);
        for (int px : new int[]{4, 11}) {
            for (int pz : new int[]{4, 11}) {
                fillColumn(primer, px, floorY, ceilY - 1, pz, p.pillar);
            }
        }
        // Bright translucent glass oculus directly to sunlit rooftop above!
        fillBox(primer, 5, ceilY, 5, 10, ceilY, 10, p.glass);
        fillBox(primer, 5, ROOF_Y, 5, 10, ROOF_Y, 10, p.glass);
        // Iconic Poolrooms props visible on arrival
        set(primer, 5, floorY + 2, 5, p.buoy);
        set(primer, 10, floorY + 2, 5, BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.SOUTH));
        set(primer, 5, floorY + 2, 10, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.NORTH));
        set(primer, 10, floorY + 2, 10, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.WEST));
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }

    private static final class Palette {
        final IBlockState white;
        final IBlockState cyan;
        final IBlockState mosaic;
        final IBlockState deep;
        final IBlockState dark;
        final IBlockState pillar;
        final IBlockState glass;
        final IBlockState ladder;
        final IBlockState drain;
        final IBlockState buoy;
        final IBlockState umbrella;
        final IBlockState crate;

        Palette(ChunkGeneratorBackroomsBase g) {
            this.white = g.state(ModBlocks.POOL_TILE_WHITE);
            this.cyan = g.state(ModBlocks.POOL_TILE_CYAN);
            this.mosaic = g.state(ModBlocks.POOL_TILE_MOSAIC);
            this.deep = g.state(ModBlocks.POOL_TILE_DEEP);
            this.dark = g.state(ModBlocks.DARK_POOL_TILE);
            this.pillar = g.state(ModBlocks.TILE_PILLAR);
            this.glass = g.state(ModBlocks.SKYLIGHT_GLASS);
            this.ladder = g.state(ModBlocks.POOL_LADDER);
            this.drain = g.state(ModBlocks.POOL_DRAIN);
            this.buoy = g.state(ModBlocks.POOL_BUOY_RING);
            this.umbrella = g.state(ModBlocks.POOL_UMBRELLA);
            this.crate = g.state(ModBlocks.SUPPLY_CRATE);
        }
    }
}
