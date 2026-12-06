package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLadder;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import com.aaaa0ggmc.legacyroom.world.gen.layout.VerticalConnectorPass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 2 — Pipe Dreams (17-story industrial pipe megastructure, Y=14..183, story 5 floor = Y=64).
 *
 * Deterministic multi-pass generation driven entirely by continuous world-coordinate fields,
 * so nothing repeats on the 16x16 chunk grid:
 *
 * Pass 1 paints each story from a world-space spine network: two families of bending maintenance
 * corridors (3..5 wide) per axis with wall-hugging double steam pipes, valve stations, embedded
 * ceiling lamps, hot-grate trap patches, grand two-story boiler cathedrals (macro zones), dark
 * Smiler ambush districts and hazard-door refuge alcoves welded onto the spines.
 * Pass 2 carves world-coordinate connector corridors (steam shaft landmark, threshold alcoves,
 * spawn pocket) so every landmark plugs into the spine network across chunk borders.
 * Pass 3 punches VerticalConnectorPass stairwells, then wall-backed ladder hatches, then the
 * full-height 170-block steam shaft with ring catwalks and a continuous wall-hugging iron ladder.
 * Pass 4 frames rare threshold doors and seals the bright, dry origin spawn pocket on Y=64.
 *
 * Structural guarantees: every ladder cell hugs a solid brick/concrete wall for its whole run,
 * every door stands on solid floor inside a brick frame with open air on both sides, pipes only
 * occupy the wall-adjacent column flush under the ceiling so walkable headroom is always >= 3.
 */
public class ChunkGeneratorLevel2 extends ChunkGeneratorBackroomsBase {

    private static final int BASE_Y = 14;
    private static final int STORY_H = 10;
    private static final int STORIES = 17; // Y=14..183; story 5 => floorY=64
    private static final int MAX_STORY = STORIES - 1;
    private static final int CAP_Y = BASE_Y + STORIES * STORY_H; // 184
    private static final int SPINE_SPACING = 34;
    private static final int SHAFT_SPACING = 7;
    private static final int SHAFT_SALT = 303;

    /** Immutable per-chunk block palette. */
    private static final class Pal {
        final IBlockState brick;
        final IBlockState concrete;
        final IBlockState grate;
        final IBlockState hot;
        final IBlockState pipe;
        final IBlockState valve;
        final IBlockState lamp;
        final IBlockState hazard;
        final IBlockState crate;
        final IBlockState caution;
        final IBlockState rail;
        final IBlockState ladderW; // hugs wall on -X side
        final IBlockState ladderE; // hugs wall on +X side

        Pal() {
            brick = state(ModBlocks.MAINTENANCE_BRICK);
            concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
            grate = state(ModBlocks.RUSTED_GRATE);
            hot = state(ModBlocks.HOT_GRATE);
            pipe = state(ModBlocks.STEAM_PIPE);
            valve = state(ModBlocks.VALVE_PIPE);
            lamp = state(ModBlocks.INDUSTRIAL_LAMP);
            hazard = state(ModBlocks.HAZARD_DOOR);
            crate = state(ModBlocks.SUPPLY_CRATE);
            caution = state(ModBlocks.CAUTION_STRIPE);
            rail = state(ModBlocks.BRASS_RAILING);
            ladderW = ladderState(EnumFacing.WEST);
            ladderE = ladderState(EnumFacing.EAST);
        }
    }

    private static IBlockState ladderState(EnumFacing facing) {
        if (ModBlocks.IRON_LADDER instanceof BlockPoolLadder) {
            return BlockPoolLadder.withState(ModBlocks.IRON_LADDER, facing, false);
        }
        return state(ModBlocks.IRON_LADDER);
    }

    public ChunkGeneratorLevel2(World world) {
        super(world, 0x271E2L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        Pal p = new Pal();
        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;

        // Solid foundation + roof cap; every story slab in between is painted below.
        fillBox(primer, 0, 1, 0, 15, BASE_Y - 1, 15, p.concrete);
        fillBox(primer, 0, CAP_Y, 0, 15, CAP_Y + 2, 15, p.brick);

        boolean shaftChunk = shaftHere(chunkX, chunkZ);

        // Pass 1 — continuous world-space story painting.
        for (int story = 0; story < STORIES; story++) {
            paintStory(primer, chunkX, chunkZ, wx0, wz0, story, p);
        }

        // Pass 2 — world-coordinate landmark connectors (drawn before stairwells so a
        // stairwell carving over them still leaves open walkable space).
        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            drawShaftConnectors(primer, chunkX, chunkZ, story, floorY, p);
            if (story % 4 == 1) {
                drawThresholdConnectors(primer, chunkX, chunkZ, story, floorY, p);
            }
            if (story == 5) {
                drawSpawnConnector(primer, chunkX, chunkZ, floorY, p);
            }
        }

        // Pass 3a — shared stairwell pass (never inside the steam shaft chunk).
        if (!shaftChunk) {
            VerticalConnectorPass.Palette vp = new VerticalConnectorPass.Palette(
                    p.grate, p.concrete, p.brick, p.caution, p.rail, p.lamp, p.brick);
            for (int story = 0; story < MAX_STORY; story++) {
                if (VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story, MAX_STORY, 3)) {
                    VerticalConnectorPass.carveStairwell(primer, seed, chunkX, chunkZ,
                            BASE_Y, STORY_H, story, MAX_STORY, false, vp);
                }
            }
        }

        // Pass 3b — wall-backed ladder hatches welded onto spine corridors.
        for (int story = 0; story < MAX_STORY; story++) {
            buildLadderHatches(primer, chunkX, chunkZ, wx0, wz0, story, p);
        }

        // Pass 3c — full-height steam shaft landmark.
        if (shaftChunk && !(chunkX == 0 && chunkZ == 0)) {
            buildSteamShaft(primer, p);
        }

        // Pass 3d — cathedral ladders welded LAST so no slab, stair or hatch can seal them.
        for (int story = 0; story < MAX_STORY; story++) {
            buildCathedralLadders(primer, chunkX, chunkZ, wx0, wz0, story, p);
        }

        // Pass 4a — framed threshold doors (after every slab & connector exists).
        for (int story = 0; story < STORIES; story++) {
            if (story % 4 == 1 && isLandmarkChunk(seed, chunkX, chunkZ, 11, 309 + story)
                    && !(chunkX == 0 && chunkZ == 0) && !shaftChunk
                    && !VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story, MAX_STORY, 3)
                    && (story == 0 || !VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story - 1, MAX_STORY, 3))) {
                int floorY = BASE_Y + story * STORY_H;
                long dh = hash2d(storySeed(seed, story) ^ 0xD002L, chunkX, chunkZ);
                int mode = ((dh >>> 6) & 3L) == 0L ? 1 : 0;
                carveThresholdAlcove(primer, floorY, mode, p);
            }
        }

        // Pass 4b — bright dry spawn pocket on story 5.
        if (chunkX == 0 && chunkZ == 0) {
            sealSpawn(primer, p);
        }
    }

    // ------------------------------------------------------------------
    // World-space spine network
    // ------------------------------------------------------------------

    private static long storySeed(long seed, int story) {
        return seed ^ (story * 0x94D049BB133111EBL);
    }

    private boolean shaftHere(int chunkX, int chunkZ) {
        int gx = Math.floorDiv(chunkX, SHAFT_SPACING);
        int gz = Math.floorDiv(chunkZ, SHAFT_SPACING);
        int[] t = shaftTarget(seed, gx, gz);
        return t[0] == chunkX && t[1] == chunkZ;
    }

    private static int[] shaftTarget(long seed, int gx, int gz) {
        long h = hash2d(seed ^ (SHAFT_SALT * 0x9E3779B97F4A7C15L), gx, gz);
        int tx = gx * SHAFT_SPACING + (int) Math.floorMod(h, (long) SHAFT_SPACING);
        int tz = gz * SHAFT_SPACING + (int) Math.floorMod(h >>> 16, (long) SHAFT_SPACING);
        return new int[]{tx, tz};
    }

    /** True when the secondary (branch) spine family exists for this line & story. */
    private static boolean familyActive(long ss, int family, int line, int story) {
        if (family == 0) {
            return true;
        }
        return BackroomsNoiseField.unit2(ss ^ 0x5B12L, line * 3 + family, story) > 0.42;
    }

    /** Bending center of a Z-running spine (x drifts slowly with wz). */
    private static int spineZCenter(long ss, int family, int line, int wz, int story) {
        double bend = (BackroomsNoiseField.value2d(ss ^ (0x5B10L + family * 7919L),
                wz * 0.045, story * 0.37 + family * 11.3) - 0.5) * 10.0;
        double wiggle = (BackroomsNoiseField.value2d(ss ^ 0x5B13L,
                wz * 0.16, story * 0.9 + family * 5.1) - 0.5) * 2.4;
        return line * SPINE_SPACING + (family == 0 ? 17 : 0) + (int) Math.round(bend + wiggle);
    }

    private static int spineZHalf(long ss, int family, int line, int wz, int story) {
        return 1 + (BackroomsNoiseField.value2d(ss ^ (0x5B11L + family * 104729L),
                wz * 0.09, line * 3.17 + story * 0.71) > 0.62 ? 1 : 0);
    }

    /** Bending center of an X-running spine (z drifts slowly with wx). */
    private static int spineXCenter(long ss, int family, int line, int wx, int story) {
        double bend = (BackroomsNoiseField.value2d(ss ^ (0x6C20L + family * 7919L),
                wx * 0.045, story * 0.41 + family * 7.7) - 0.5) * 10.0;
        double wiggle = (BackroomsNoiseField.value2d(ss ^ 0x6C23L,
                wx * 0.16, story * 0.83 + family * 3.9) - 0.5) * 2.4;
        return line * SPINE_SPACING + (family == 0 ? 17 : 0) + (int) Math.round(bend + wiggle);
    }

    private static int spineXHalf(long ss, int family, int line, int wx, int story) {
        return 1 + (BackroomsNoiseField.value2d(ss ^ (0x6C21L + family * 104729L),
                wx * 0.09, line * 2.71 + story * 0.63) > 0.62 ? 1 : 0);
    }

    private static boolean onSpineZ(long ss, int wx, int wz, int story) {
        for (int f = 0; f < 2; f++) {
            int off = f == 0 ? 17 : 0;
            int n0 = Math.floorDiv(wx - 8 - off, SPINE_SPACING);
            int n1 = Math.floorDiv(wx + 8 - off, SPINE_SPACING);
            for (int n = n0; n <= n1; n++) {
                if (!familyActive(ss, f, n, story)) {
                    continue;
                }
                if (Math.abs(wx - spineZCenter(ss, f, n, wz, story)) <= spineZHalf(ss, f, n, wz, story)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean onSpineX(long ss, int wx, int wz, int story) {
        for (int f = 0; f < 2; f++) {
            int off = f == 0 ? 17 : 0;
            int m0 = Math.floorDiv(wz - 8 - off, SPINE_SPACING);
            int m1 = Math.floorDiv(wz + 8 - off, SPINE_SPACING);
            for (int m = m0; m <= m1; m++) {
                if (!familyActive(ss, f, m, story)) {
                    continue;
                }
                if (Math.abs(wz - spineXCenter(ss, f, m, wx, story)) <= spineXHalf(ss, f, m, wx, story)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean darkDistrict(long seed, int wx, int wz, int story) {
        return BackroomsNoiseField.value2d(seed ^ 0xDA2CL, wx * 0.013, wz * 0.013 + story * 0.61) > 0.72;
    }

    private static boolean cathedralZone(long seed, int wx, int wz, int story) {
        int pair = story / 2;
        return macroZone(seed ^ (pair * 0x517CC1B7L), wx, wz, 88, 5) == 2;
    }

    // ------------------------------------------------------------------
    // Pass 1 — story painting
    // ------------------------------------------------------------------

    private void paintStory(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0, int story, Pal p) {
        int floorY = BASE_Y + story * STORY_H;
        long ss = storySeed(seed, story);

        // Corridor mask with a 1-cell halo so wall bands & pipe backing resolve across borders.
        boolean[][] cor = new boolean[18][18];
        for (int lx = -1; lx <= 16; lx++) {
            for (int lz = -1; lz <= 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                cor[lx + 1][lz + 1] = onSpineZ(ss, wx, wz, story) || onSpineX(ss, wx, wz, story);
            }
        }

        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                boolean corridor = cor[lx + 1][lz + 1];
                boolean wall = !corridor && (cor[lx][lz + 1] || cor[lx + 2][lz + 1]
                        || cor[lx + 1][lz] || cor[lx + 1][lz + 2]);
                boolean cathedral = cathedralZone(seed, wx, wz, story);
                boolean dark = darkDistrict(seed, wx, wz, story);
                boolean lowerHall = cathedral && (story % 2 == 0);
                boolean upperHall = cathedral && (story % 2 == 1);

                // --- floor slab ---
                if (upperHall) {
                    // Two-story void: catwalk grid, boiler cores and spine bridges stay solid.
                    if (boilerCoreCell(wx, wz)) {
                        set(primer, lx, floorY, lz, p.concrete);
                    } else if (cathedralLadderLattice(wx, wz, story)) {
                        // Potential ladder shaft hole through the catwalk (world-lattice test,
                        // chunk-agnostic so the hole is identical from every chunk). Pass 3d
                        // fills the rung or restores the catwalk pad if conflicts forbid it.
                    } else if (corridor || catwalkCell(wx, wz) || lx == 0 || lx == 15 || lz == 0 || lz == 15) {
                        set(primer, lx, floorY, lz, p.grate);
                        // Chunk-rim girder lip: the void never meets a normal-story floor
                        // across a seam without a solid plenum underneath it.
                        if (lx == 0 || lx == 15 || lz == 0 || lz == 15) {
                            fillColumn(primer, lx, floorY - 3, floorY - 1, lz, p.brick);
                        }
                    }
                } else if (corridor || lowerHall) {
                    // Hot trap patches: small isolated pockets (never long bands), always
                    // bypassable along the corridor; never near the spawn pocket.
                    boolean hot = !nearSpawn(story, wx, wz)
                            && Math.floorMod(wx, 3) != 2 && Math.floorMod(wz, 3) != 2
                            && BackroomsNoiseField.value2d(ss ^ 0x7A07L, wx * 0.11, wz * 0.11) > 0.86
                            && BackroomsNoiseField.unit2(ss ^ 0x7A08L, wx, wz) < 0.5;
                    set(primer, lx, floorY, lz, hot ? p.hot : p.grate);
                } else {
                    set(primer, lx, floorY, lz, p.brick);
                }

                // --- ceiling + structural plenum ---
                if (lowerHall) {
                    // Open upward into the cathedral void (roof belongs to the upper story).
                } else {
                    // Upper hall keeps a normal ceiling at +6; the grand 16-block height comes
                    // from the lower story having no ceiling (open through the catwalk void).
                    set(primer, lx, floorY + 6, lz, p.brick);
                    set(primer, lx, floorY + 7, lz, p.concrete);
                    set(primer, lx, floorY + 8, lz, p.concrete);
                    set(primer, lx, floorY + 9, lz, p.concrete);
                    if (upperHall && BackroomsNoiseField.unit2(ss ^ 0x1A4DL, wx, wz) < 0.05) {
                        set(primer, lx, floorY + 6, lz, p.lamp);
                    }
                }

                // --- walls / columns ---
                if (lowerHall) {
                    paintCathedralLower(primer, lx, lz, wx, wz, floorY, story, p);
                } else if (upperHall) {
                    paintCathedralUpper(primer, lx, lz, wx, wz, floorY, story, p);
                } else if (wall) {
                    fillColumn(primer, lx, floorY + 1, floorY + 5, lz, p.brick);
                }

                // --- corridor dressing: wall-hugging pipes + embedded ceiling lamps ---
                if (corridor && !cathedral) {
                    boolean wallW = !cor[lx][lz + 1];
                    boolean wallN = !cor[lx + 1][lz];
                    boolean wallE = !cor[lx + 2][lz + 1];
                    boolean wallS = !cor[lx + 1][lz + 2];
                    if (wallW || wallN || wallE || wallS) {
                        // Double pipe run flush under the ceiling, only in the wall-adjacent column.
                        boolean valveStation = wallW ? (Math.floorMod(wz, 6) == 0)
                                : wallE ? (Math.floorMod(wz, 5) == 0)
                                : wallN ? (Math.floorMod(wx, 6) == 0)
                                : (Math.floorMod(wx, 5) == 0);
                        set(primer, lx, floorY + 4, lz, valveStation ? p.valve : p.pipe);
                        set(primer, lx, floorY + 5, lz, p.pipe);
                    } else if (!dark && BackroomsNoiseField.unit2(ss ^ 0x1A4DL, wx, wz) < 0.055) {
                        set(primer, lx, floorY + 6, lz, p.lamp);
                    } else if (dark && BackroomsNoiseField.unit2(ss ^ 0x1A4DL, wx, wz) < 0.010) {
                        set(primer, lx, floorY + 6, lz, p.lamp);
                    }
                }
            }
        }

        // Refuge alcoves welded onto Z-spines (world coordinates, seamless across chunks).
        buildRefugeAlcoves(primer, wx0, wz0, story, floorY, ss, cor, p);
    }

    private static boolean nearSpawn(int story, int wx, int wz) {
        return story == 5 && wx >= -8 && wx <= 24 && wz >= -8 && wz <= 24;
    }

    /** Catwalk grid over the cathedral void (upper story floor). */
    private static boolean catwalkCell(int wx, int wz) {
        int mx = Math.floorMod(wx, 11);
        int mz = Math.floorMod(wz, 13);
        return mx == 3 || mx == 7 || mz == 4 || mz == 8;
    }

    /** 3x3 boiler core footprint on an 11x13 world lattice. */
    private static boolean boilerCoreCell(int wx, int wz) {
        int mx = Math.floorMod(wx, 11);
        int mz = Math.floorMod(wz, 13);
        return mx >= 4 && mx <= 6 && mz >= 5 && mz <= 7;
    }

    /**
     * World-lattice ladder cell on the west face of a boiler core: valid only when the whole
     * 2x2 neighbourhood belongs to the SAME cathedral zone pair, so the backing core is
     * guaranteed solid and the ladder never hangs at macro-zone borders. Chunk-agnostic:
     * every chunk agrees on the hole; Pass 3d decides rung vs restored pad.
     */
    private boolean cathedralLadderLattice(int wx, int wz, int story) {
        if (story >= MAX_STORY) {
            return false; // top story has no catwalk above; never ladder into the roof cap
        }
        if (Math.floorMod(wx, 11) != 3 || Math.floorMod(wz, 13) != 6) {
            return false;
        }
        return cathedralZone(seed, wx, wz, story)
                && cathedralZone(seed, wx + 1, wz, story)
                && cathedralZone(seed, wx, wz - 1, story)
                && cathedralZone(seed, wx + 1, wz - 1, story);
    }

    private void paintCathedralLower(ChunkPrimer primer, int lx, int lz, int wx, int wz,
                                     int floorY, int story, Pal p) {
        int mx = Math.floorMod(wx, 11);
        int mz = Math.floorMod(wz, 13);
        if (boilerCoreCell(wx, wz)) {
            // Stepped multi-tier boiler core rising through both stories.
            boolean center = mx == 5 && mz == 6;
            fillColumn(primer, lx, floorY + 1, floorY + (center ? 14 : 9), lz, p.concrete);
            if (center) {
                set(primer, lx, floorY + 15, lz, p.valve);
            }
            return;
        }
        if (mx == 0 && mz == 0) {
            // Grand colonnade pillar tying floor to the 15-block ceiling.
            fillColumn(primer, lx, floorY + 1, floorY + 15, lz, p.brick);
            set(primer, lx, floorY + 1, lz, p.caution);
            return;
        }
        if (cathedralLadderLattice(wx, wz, story)) {
            // Potential ladder cell — left open by Pass 1; Pass 3d welds the ladder last
            // (or restores the hall dressing) so nothing can overwrite the climb.
            return;
        }
        // High-altitude pipe bridges crossing the void (never inside the core or ladder exit).
        if (mz == 6 && mx != 3) {
            set(primer, lx, floorY + 11, lz, Math.floorMod(wx, 7) == 0 ? p.valve : p.pipe);
        }
        if (mx == 5 && mz != 6) {
            set(primer, lx, floorY + 13, lz, Math.floorMod(wz, 7) == 0 ? p.valve : p.pipe);
        }
    }

    private void paintCathedralUpper(ChunkPrimer primer, int lx, int lz, int wx, int wz,
                                     int floorY, int story, Pal p) {
        int mx = Math.floorMod(wx, 11);
        int mz = Math.floorMod(wz, 13);
        if (boilerCoreCell(wx, wz)) {
            // Core continues up from the lower story; valve crown on the center column.
            if (!(mx == 5 && mz == 6)) {
                fillColumn(primer, lx, floorY + 1, floorY + 4, lz, p.concrete);
            }
            return;
        }
        if (catwalkCell(wx, wz) || cathedralLadderLattice(wx, wz, story - 1)) {
            // No valve stations on catwalks: they would block the walkway and ladder exits.
            return;
        }
        // Pipe bridges seen from above (same world lattice as the lower pass; never on ladder exit).
        if (mz == 6 && mx != 3) {
            set(primer, lx, floorY + 1, lz, Math.floorMod(wx, 7) == 0 ? p.valve : p.pipe);
        }
        if (mx == 5 && mz != 6) {
            set(primer, lx, floorY + 3, lz, Math.floorMod(wz, 7) == 0 ? p.valve : p.pipe);
        }
    }

    // ------------------------------------------------------------------
    // Refuge alcoves (hazard door + supply crate) welded onto spine edges
    // ------------------------------------------------------------------

    private void buildRefugeAlcoves(ChunkPrimer primer, int wx0, int wz0, int story, int floorY,
                                    long ss, boolean[][] cor, Pal p) {
        for (int lz = -2; lz <= 17; lz++) {
            int wz = wz0 + lz;
            if (Math.floorMod(wz, 29) != 13) {
                continue;
            }
            int n0 = Math.floorDiv(wx0 - 12 - 17, SPINE_SPACING);
            int n1 = Math.floorDiv(wx0 + 27 - 17, SPINE_SPACING);
            for (int n = n0; n <= n1; n++) {
                long gate = BackroomsNoiseField.hash2(ss ^ 0xA1C0L, n, Math.floorDiv(wz, 29));
                double roll = (gate & 0xFFFFFFL) / (double) 0x1000000L;
                boolean dark = darkDistrict(seed, wx0 + 8, wz, story);
                if (roll > (dark ? 0.55 : 0.30)) {
                    continue;
                }
                int center = spineZCenter(ss, 0, n, wz, story);
                int half = spineZHalf(ss, 0, n, wz, story);
                int doorX = center + half + 1;
                if (doorX + 5 < wx0 || doorX - 1 > wx0 + 15) {
                    continue;
                }
                if (nearSpawn(story, doorX, wz)) {
                    continue;
                }
                // World-space conflict gate: a stairwell or steam shaft anywhere in the
                // alcove footprint (incl. its porch & shell) skips the WHOLE alcove from
                // every chunk, so a chamber is never half-drawn across a chunk border.
                if (footprintBlocked(story, story, doorX - 2, doorX + 5, wz - 2, wz + 2)) {
                    continue;
                }
                // Never build a refuge chamber inside a cathedral hall: the lower hall has
                // no ceiling, so the chamber's walls would become exposed walkable tops
                // over the void. Skip the whole alcove world-consistently instead.
                boolean cathedralClash = false;
                for (int wx = doorX - 2; wx <= doorX + 5 && !cathedralClash; wx++) {
                    for (int dz = -2; dz <= 2 && !cathedralClash; dz++) {
                        if (cathedralZone(seed, wx, wz + dz, story)) {
                            cathedralClash = true;
                        }
                    }
                }
                if (cathedralClash) {
                    continue;
                }
                // Never wall off another corridor crossing the alcove footprint.
                boolean clash = false;
                for (int dx = 0; dx <= 5 && !clash; dx++) {
                    for (int dz = -2; dz <= 2 && !clash; dz++) {
                        int cx = doorX + dx - wx0 + 1;
                        int cz = wz + dz - wz0 + 1;
                        if (cx >= 0 && cx < 18 && cz >= 0 && cz < 18 && cor[cx][cz]) {
                            clash = true;
                        }
                    }
                }
                if (clash) {
                    continue;
                }
                // Door porch: guarantee >= 2 open approach cells on the corridor side even
                // where a wide spine would otherwise put its wall-hugging pipe run in the way.
                // Spans wz-1..wz+1 so the door's north/south sides never get sealed by pipes.
                for (int dx = -2; dx <= -1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        int x = doorX + dx - wx0;
                        int z = wz + dz - wz0;
                        set(primer, x, floorY, z, p.grate);
                        fillColumn(primer, x, floorY + 1, floorY + 4, z, AIR);
                    }
                }
                // Frame columns + lintel (solid brick wrapping the 2-high door).
                fillColumn(primer, doorX - wx0, floorY + 1, floorY + 4, wz - 1 - wz0, p.brick);
                fillColumn(primer, doorX - wx0, floorY + 1, floorY + 4, wz + 1 - wz0, p.brick);
                fillColumn(primer, doorX - wx0, floorY + 3, floorY + 4, wz - wz0, p.brick);
                // Door: solid concrete floor beneath, open spine air west, room air east.
                set(primer, doorX - wx0, floorY, wz - wz0, p.concrete);
                set(primer, doorX - wx0, floorY + 1, wz - wz0, p.hazard);
                set(primer, doorX - wx0, floorY + 2, wz - wz0, p.hazard);
                // 4x3 refuge room east of the door.
                for (int dx = 1; dx <= 4; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        int x = doorX + dx - wx0;
                        int z = wz + dz - wz0;
                        set(primer, x, floorY, z, p.concrete);
                        fillColumn(primer, x, floorY + 1, floorY + 4, z, AIR);
                    }
                }
                // Room shell so the refuge reads as a chamber.
                for (int dx = 0; dx <= 5; dx++) {
                    int x = doorX + dx - wx0;
                    fillColumn(primer, x, floorY + 1, floorY + 5, wz - 2 - wz0, p.brick);
                    fillColumn(primer, x, floorY + 1, floorY + 5, wz + 2 - wz0, p.brick);
                }
                fillColumn(primer, doorX + 5 - wx0, floorY + 1, floorY + 5, wz - 1 - wz0, p.brick);
                fillColumn(primer, doorX + 5 - wx0, floorY + 1, floorY + 5, wz - wz0, p.brick);
                fillColumn(primer, doorX + 5 - wx0, floorY + 1, floorY + 5, wz + 1 - wz0, p.brick);
                // Room ceiling with one embedded lamp; crate against the back wall.
                for (int dx = 1; dx <= 4; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        set(primer, doorX + dx - wx0, floorY + 5, wz + dz - wz0, p.brick);
                    }
                }
                set(primer, doorX + 3 - wx0, floorY + 1, wz + 1 - wz0, p.crate);
                set(primer, doorX + 2 - wx0, floorY + 5, wz - wz0, p.lamp);
            }
        }
    }

    // ------------------------------------------------------------------
    // Pass 2 — world-coordinate connectors
    // ------------------------------------------------------------------

    /** Horizontal connector corridor at floorY, rows rowZ0..rowZ1, world x from..to. */
    private void carveConnectorX(ChunkPrimer primer, int wx0, int wz0, int floorY,
                                 int rowZ0, int rowZ1, int fromX, int toX, Pal p) {
        int lo = Math.min(fromX, toX);
        int hi = Math.max(fromX, toX);
        for (int wx = Math.max(lo, wx0); wx <= Math.min(hi, wx0 + 15); wx++) {
            for (int wz = Math.max(rowZ0, wz0); wz <= Math.min(rowZ1, wz0 + 15); wz++) {
                int lx = wx - wx0;
                int lz = wz - wz0;
                set(primer, lx, floorY, lz, p.grate);
                fillColumn(primer, lx, floorY + 1, floorY + 4, lz, AIR);
            }
        }
    }

    /** Every chunk draws the segment of any nearby shaft's connector that crosses it. */
    private void drawShaftConnectors(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, Pal p) {
        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;
        long ss = storySeed(seed, story);
        int gx0 = Math.floorDiv(chunkX - 3, SHAFT_SPACING);
        int gx1 = Math.floorDiv(chunkX + 3, SHAFT_SPACING);
        int gz0 = Math.floorDiv(chunkZ - 3, SHAFT_SPACING);
        int gz1 = Math.floorDiv(chunkZ + 3, SHAFT_SPACING);
        for (int gx = gx0; gx <= gx1; gx++) {
            for (int gz = gz0; gz <= gz1; gz++) {
                int[] t = shaftTarget(seed, gx, gz);
                if (t[0] == 0 && t[1] == 0) {
                    continue;
                }
                int rowZ = t[1] * 16 + 7;
                if (rowZ + 2 < wz0 || rowZ > wz0 + 15) {
                    continue;
                }
                int shaftWx = t[0] * 16 + 8;
                int n = Math.floorDiv(shaftWx - 17, SPINE_SPACING);
                int center = spineZCenter(ss, 0, n, rowZ + 1, story);
                int half = spineZHalf(ss, 0, n, rowZ + 1, story);
                // Carve both directions so the shaft mouth always meets open corridor air,
                // even when the spine bends far away from the shaft.
                carveConnectorX(primer, wx0, wz0, floorY, rowZ, rowZ + 2,
                        t[0] * 16 + 13, center + half, p);
                carveConnectorX(primer, wx0, wz0, floorY, rowZ, rowZ + 2,
                        center - half, t[0] * 16 + 2, p);
            }
        }
    }

    private void drawThresholdConnectors(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, Pal p) {
        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;
        long ss = storySeed(seed, story);
        int gx0 = Math.floorDiv(chunkX - 1, 11);
        int gx1 = Math.floorDiv(chunkX + 1, 11);
        int gz0 = Math.floorDiv(chunkZ - 1, 11);
        int gz1 = Math.floorDiv(chunkZ + 1, 11);
        for (int gx = gx0; gx <= gx1; gx++) {
            for (int gz = gz0; gz <= gz1; gz++) {
                long h = hash2d(seed ^ ((309 + story) * 0x9E3779B97F4A7C15L), gx, gz);
                int tx = gx * 11 + (int) Math.floorMod(h, 11L);
                int tz = gz * 11 + (int) Math.floorMod(h >>> 16, 11L);
                if (tx == 0 && tz == 0) {
                    continue;
                }
                int rowZ = tz * 16 + 7;
                if (rowZ + 2 < wz0 || rowZ > wz0 + 15) {
                    continue;
                }
                int doorWx = tx * 16 + 8;
                int n = Math.floorDiv(doorWx - 17, SPINE_SPACING);
                int center = spineZCenter(ss, 0, n, rowZ + 1, story);
                int half = spineZHalf(ss, 0, n, rowZ + 1, story);
                carveConnectorX(primer, wx0, wz0, floorY, rowZ, rowZ + 2,
                        tx * 16 + 10, center + half, p);
                carveConnectorX(primer, wx0, wz0, floorY, rowZ, rowZ + 2,
                        center - half, tx * 16 + 6, p);
            }
        }
    }

    private void drawSpawnConnector(ChunkPrimer primer, int chunkX, int chunkZ, int floorY, Pal p) {
        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;
        long ss = storySeed(seed, 5);
        // East-west plug: rows z=7..9, from the pocket to the nearest Z-spine on each side.
        if (wz0 <= 9 && wz0 + 15 >= 7) {
            int center = spineZCenter(ss, 0, 0, 8, 5);
            int half = spineZHalf(ss, 0, 0, 8, 5);
            carveConnectorX(primer, wx0, wz0, floorY, 7, 9, 8, center + half, p);
            int nWest = Math.floorDiv(-8 - 17, SPINE_SPACING);
            int cWest = spineZCenter(ss, 0, nWest, 8, 5);
            int hWest = spineZHalf(ss, 0, nWest, 8, 5);
            carveConnectorX(primer, wx0, wz0, floorY, 7, 9, cWest - hWest, 8, p);
        }
        // North-south plug: columns x=7..9, from the pocket to the nearest X-spine on each side.
        if (wx0 <= 9 && wx0 + 15 >= 7) {
            int center = spineXCenter(ss, 0, 0, 8, 5);
            int half = spineXHalf(ss, 0, 0, 8, 5);
            carveConnectorZ(primer, wx0, wz0, floorY, 7, 9, 8, center + half, p);
            int mNorth = Math.floorDiv(-8 - 17, SPINE_SPACING);
            int cNorth = spineXCenter(ss, 0, mNorth, 8, 5);
            int hNorth = spineXHalf(ss, 0, mNorth, 8, 5);
            carveConnectorZ(primer, wx0, wz0, floorY, 7, 9, cNorth - hNorth, 8, p);
        }
    }

    /** Vertical (Z-running) connector corridor at floorY, columns colX0..colX1, world z from..to. */
    private void carveConnectorZ(ChunkPrimer primer, int wx0, int wz0, int floorY,
                                 int colX0, int colX1, int fromZ, int toZ, Pal p) {
        int lo = Math.min(fromZ, toZ);
        int hi = Math.max(fromZ, toZ);
        for (int wz = Math.max(lo, wz0); wz <= Math.min(hi, wz0 + 15); wz++) {
            for (int wx = Math.max(colX0, wx0); wx <= Math.min(colX1, wx0 + 15); wx++) {
                int lx = wx - wx0;
                int lz = wz - wz0;
                set(primer, lx, floorY, lz, p.grate);
                fillColumn(primer, lx, floorY + 1, floorY + 4, lz, AIR);
            }
        }
    }

    // ------------------------------------------------------------------
    // Pass 3b — ladder hatches
    // ------------------------------------------------------------------

    /**
     * True when any chunk touched by the world-space footprint hosts a stairwell whose band
     * (fromStory-1 .. fromStory+1, since a flight also fills the next story's plenum) overlaps
     * {@code bandLo..bandHi}, or a steam shaft. Evaluated identically from every chunk so a
     * cross-border feature is either drawn whole or skipped whole (never half-drawn).
     */
    private boolean footprintBlocked(int bandLo, int bandHi, int x0, int x1, int z0, int z1) {
        for (int cx = Math.floorDiv(x0, 16); cx <= Math.floorDiv(x1, 16); cx++) {
            for (int cz = Math.floorDiv(z0, 16); cz <= Math.floorDiv(z1, 16); cz++) {
                if (shaftHere(cx, cz)) {
                    return true;
                }
                for (int s = Math.max(0, bandLo - 1); s <= Math.min(MAX_STORY - 1, bandHi + 1); s++) {
                    if (VerticalConnectorPass.hasUpwardStairwell(seed, cx, cz, s, MAX_STORY, 3)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void buildLadderHatches(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0,
                                    int story, Pal p) {
        int floorY = BASE_Y + story * STORY_H;
        long ss = storySeed(seed, story);
        long ssNext = storySeed(seed, story + 1);
        for (int lz = -1; lz <= 16; lz++) {
            int wz = wz0 + lz;
            if (Math.floorMod(wz, 23) != 11) {
                continue;
            }
            int n0 = Math.floorDiv(wx0 - 10 - 17, SPINE_SPACING);
            int n1 = Math.floorDiv(wx0 + 25 - 17, SPINE_SPACING);
            for (int n = n0; n <= n1; n++) {
                if (BackroomsNoiseField.unit2(ss ^ 0x7A77L, n, Math.floorDiv(wz, 23)) < 0.45) {
                    continue;
                }
                int center = spineZCenter(ss, 0, n, wz, story);
                int half = spineZHalf(ss, 0, n, wz, story);
                int hatchX = center - half;
                int wallX = hatchX - 1;
                if (hatchX + 1 < wx0 || wallX > wx0 + 15) {
                    continue;
                }
                if (nearSpawn(story, hatchX, wz) || nearSpawn(story + 1, hatchX, wz)) {
                    continue;
                }
                // Vertical deconfliction: a neighbouring story's hatch on the same world row
                // must keep its wall band + hole clear of this ladder column (and vice versa),
                // otherwise one story seals the other's top exit. Symmetric world-space rule.
                boolean stackClash = false;
                for (int s = story - 1; s <= story + 1 && !stackClash; s++) {
                    if (s == story || s < 0 || s >= MAX_STORY) {
                        continue;
                    }
                    long sss = storySeed(seed, s);
                    int otherX = spineZCenter(sss, 0, n, wz, s) - spineZHalf(sss, 0, n, wz, s);
                    if (Math.abs(otherX - hatchX) <= 2) {
                        stackClash = true;
                    }
                }
                if (stackClash) {
                    continue;
                }
                // World-space conflict test (chunk-agnostic, identical from every chunk):
                // no stairwell / steam shaft inside the hatch + landing + weld footprint.
                int cNext = spineZCenter(ssNext, 0, n, wz, story + 1);
                int hNext = spineZHalf(ssNext, 0, n, wz, story + 1);
                int fpX0 = Math.min(wallX, Math.min(hatchX, cNext - hNext));
                int fpX1 = Math.max(hatchX + 1, cNext + hNext);
                if (footprintBlocked(story - 1, story + 1, fpX0, fpX1, wz - 1, wz + 2)) {
                    continue;
                }
                // Never punch through a cathedral catwalk / boiler core: those cells own
                // their own wall-backed ladder lattice (paintCathedralLower). The whole
                // footprint incl. the exit headroom row must stay outside both story zones.
                boolean catClash = false;
                for (int wx = fpX0; wx <= fpX1 && !catClash; wx++) {
                    for (int dz = -1; dz <= 2 && !catClash; dz++) {
                        if (cathedralZone(seed, wx, wz + dz, story)
                                || cathedralZone(seed, wx, wz + dz, story + 1)) {
                            catClash = true;
                        }
                    }
                }
                if (catClash) {
                    continue;
                }
                // 2x2 shaft hole through ceiling & plenum.
                for (int dx = 0; dx <= 1; dx++) {
                    for (int dz = 0; dz <= 1; dz++) {
                        fillColumn(primer, hatchX + dx - wx0, floorY + 1, floorY + 9, wz + dz - wz0, AIR);
                    }
                }
                // 2x2 landing on the next floor: three grate pads, ladder column stays open.
                set(primer, hatchX - wx0, floorY + 10, wz + 1 - wz0, p.grate);
                set(primer, hatchX + 1 - wx0, floorY + 10, wz - wz0, p.grate);
                set(primer, hatchX + 1 - wx0, floorY + 10, wz + 1 - wz0, p.grate);
                // Weld the landing into the next story's spine network.
                carveConnectorX(primer, wx0, wz0, floorY + 10, wz, wz + 1, hatchX + 1, cNext + hNext, p);
                carveConnectorX(primer, wx0, wz0, floorY + 10, wz + 1, wz + 1, cNext - hNext, hatchX, p);
                // Exit headroom: 3 clear blocks above the whole 2x2 landing.
                for (int dx = 0; dx <= 1; dx++) {
                    for (int dz = 0; dz <= 1; dz++) {
                        fillColumn(primer, hatchX + dx - wx0, floorY + 11, floorY + 13, wz + dz - wz0, AIR);
                    }
                }
                // Wall band + continuous ladder LAST so nothing seals the climb.
                fillColumn(primer, wallX - wx0, floorY + 1, floorY + 10, wz - wz0, p.brick);
                fillColumn(primer, hatchX - wx0, floorY + 1, floorY + 10, wz - wz0, p.ladderW);
            }
        }
    }

    // ------------------------------------------------------------------
    // Pass 3d — cathedral ladders (welded after stairs/hatches/shaft)
    // ------------------------------------------------------------------

    /**
     * Wall-backed ladder from the cathedral hall floor up onto the catwalk grid, hugging the
     * boiler core's west face. Runs only on the lattice cells reserved by Pass 1. Any conflict
     * (stairwell band, steam shaft, neighbouring hatch) is evaluated world-consistently and
     * restores a solid catwalk pad + hall dressing instead of leaving a half-built climb.
     */
    private void buildCathedralLadders(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0,
                                       int story, Pal p) {
        if (story % 2 != 0) {
            return; // ladders rise from the lower hall of each cathedral pair
        }
        int floorY = BASE_Y + story * STORY_H;
        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                if (!cathedralLadderLattice(wx, wz, story)) {
                    continue;
                }
                boolean blocked = footprintBlocked(story - 1, story + 1, wx - 1, wx + 1, wz - 1, wz + 1);
                if (!blocked) {
                    // A ladder hatch on either story may cross this cell's column.
                    for (int s = story; s <= story + 1 && !blocked; s++) {
                        long sss = storySeed(seed, s);
                        int nn = Math.floorDiv(wx - 17, SPINE_SPACING);
                        for (int n = nn - 1; n <= nn + 1 && !blocked; n++) {
                            for (int hz = wz - 13; hz <= wz + 13 && !blocked; hz++) {
                                if (Math.floorMod(hz, 23) != 11) {
                                    continue;
                                }
                                int hx = spineZCenter(sss, 0, n, hz, s) - spineZHalf(sss, 0, n, hz, s);
                                if (hx >= wx - 2 && hx <= wx + 1 && hz >= wz - 1 && hz <= wz) {
                                    blocked = true;
                                }
                            }
                        }
                    }
                }
                if (blocked || lx >= 15) {
                    // Restore what Pass 1 reserved: catwalk pad above, open hall below.
                    set(primer, lx, floorY + 10, lz, p.grate);
                    fillColumn(primer, lx, floorY + 1, floorY + 9, lz, AIR);
                    fillColumn(primer, lx, floorY + 11, floorY + 13, lz, AIR);
                    continue;
                }
                // Re-assert backing core & clear the climb, then weld the continuous ladder
                // up to the catwalk floor level so the top rung exits onto the walkway.
                fillColumn(primer, lx + 1, floorY + 1, floorY + 10, lz, p.concrete);
                fillColumn(primer, lx, floorY + 1, floorY + 9, lz, AIR);
                fillColumn(primer, lx, floorY + 1, floorY + 10, lz, p.ladderE);
                fillColumn(primer, lx, floorY + 11, floorY + 13, lz, AIR);
            }
        }
    }

    // ------------------------------------------------------------------
    // Pass 3c — full-height steam shaft landmark
    // ------------------------------------------------------------------

    private void buildSteamShaft(ChunkPrimer primer, Pal p) {
        int topY = CAP_Y - 1; // 183
        int topRingY = BASE_Y + MAX_STORY * STORY_H; // 174
        // Clear the whole 170-block well.
        fillBox(primer, 3, BASE_Y + 1, 3, 12, topY, 12, AIR);
        fillBox(primer, 3, BASE_Y, 3, 12, BASE_Y, 12, p.concrete);

        // Central concrete + steam column spanning the full height.
        for (int y = BASE_Y + 1; y <= topY; y++) {
            set(primer, 7, y, 7, p.concrete);
            set(primer, 8, y, 8, p.concrete);
            set(primer, 7, y, 8, (y % 6 == 0) ? p.valve : p.pipe);
            set(primer, 8, y, 7, p.pipe);
        }

        for (int story = 0; story < STORIES; story++) {
            int y = BASE_Y + story * STORY_H;
            // Ring catwalk (2 wide) around the well wall.
            for (int lx = 3; lx <= 12; lx++) {
                for (int lz = 3; lz <= 12; lz++) {
                    if (lx <= 4 || lx >= 11 || lz <= 4 || lz >= 11) {
                        set(primer, lx, y, lz, p.grate);
                    }
                }
            }
            // 2x2 ladder landing pad welded to the ring; ladder hugs the central column.
            set(primer, 5, y, 7, p.grate);
            set(primer, 5, y, 8, p.grate);
            set(primer, 6, y, 8, p.grate);
            fillBox(primer, 5, y + 1, 7, 6, y + 3, 8, AIR);
            if (story < MAX_STORY) {
                // Crossing pipe bridge high above catwalk headroom.
                for (int lx = 3; lx <= 12; lx++) {
                    set(primer, lx, y + 6, 9, (lx % 5 == 0) ? p.valve : p.pipe);
                }
                // Corner lamps hugging the envelope wall, each backed by solid brick so a
                // lamp never floats isolated where the neighbouring chunk opens into a void.
                set(primer, 3, y + 6, 3, p.lamp);
                set(primer, 2, y + 6, 3, p.brick);
                set(primer, 3, y + 6, 2, p.brick);
                set(primer, 12, y + 6, 12, p.lamp);
                set(primer, 13, y + 6, 12, p.brick);
                set(primer, 12, y + 6, 13, p.brick);
            }
            // Four-way entry cuts into the chunk's own connector rows.
            fillBox(primer, 7, y + 1, 0, 9, y + 4, 2, AIR);
            fillBox(primer, 7, y + 1, 13, 9, y + 4, 15, AIR);
            fillBox(primer, 0, y + 1, 7, 2, y + 4, 9, AIR);
            fillBox(primer, 13, y + 1, 7, 15, y + 4, 9, AIR);
            for (int i = 0; i <= 2; i++) {
                for (int j = 7; j <= 9; j++) {
                    set(primer, j, y, i, p.grate);
                    set(primer, j, y, 15 - i, p.grate);
                    set(primer, i, y, j, p.grate);
                    set(primer, 15 - i, y, j, p.grate);
                }
            }
            if (story == 5) {
                set(primer, 11, y + 1, 4, p.crate);
                set(primer, 4, y + 1, 11, p.crate);
            }
        }
        // Continuous wall-hugging ladder from the well floor up to the top ring floor level
        // (Y=174). The cell above the top rung stays open air; the grate landing pad beside
        // it at (5,174,7) is welded by the story loop, so the exit is never sealed.
        fillColumn(primer, 6, BASE_Y + 1, topRingY, 7, p.ladderE);
        fillBox(primer, 6, topRingY + 1, 7, 6, topRingY + 3, 7, AIR);
    }

    // ------------------------------------------------------------------
    // Pass 4 — threshold alcove & spawn
    // ------------------------------------------------------------------

    private void carveThresholdAlcove(ChunkPrimer primer, int floorY, int mode, Pal p) {
        fillBox(primer, 6, floorY, 6, 10, floorY, 10, p.concrete);
        fillBox(primer, 6, floorY + 1, 6, 10, floorY + 5, 10, AIR);
        fillColumn(primer, 7, floorY + 1, floorY + 4, 8, p.brick);
        fillColumn(primer, 9, floorY + 1, floorY + 4, 8, p.brick);
        set(primer, 8, floorY + 4, 8, p.brick);
        placeThreshold(primer, 8, floorY + 1, 8, mode);
    }

    private void sealSpawn(ChunkPrimer primer, Pal p) {
        int floorY = BASE_Y + 5 * STORY_H; // 64
        fillBox(primer, 5, floorY, 5, 11, floorY, 11, p.grate);
        fillBox(primer, 5, floorY + 1, 5, 11, floorY + 5, 11, AIR);
        fillBox(primer, 5, floorY + 6, 5, 11, floorY + 6, 11, p.brick);
        set(primer, 6, floorY + 6, 6, p.lamp);
        set(primer, 10, floorY + 6, 10, p.lamp);
        set(primer, 8, floorY + 6, 8, p.lamp);
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
