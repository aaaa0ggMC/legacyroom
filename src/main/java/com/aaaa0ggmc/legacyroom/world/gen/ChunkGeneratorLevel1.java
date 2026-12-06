package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import com.aaaa0ggmc.legacyroom.world.gen.layout.VerticalConnectorPass;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Level 1 — Habitable Zone (15-story industrial concrete megastructure, Y=16..195, story 4 floor = 64).
 *
 * <p>Design goals: zero terrain errors and a grand, non-repetitive industrial space.
 * <ul>
 *   <li>Lower stories (0..2): sunken drainage basins. Water sits at {@code floorY} (one block BELOW the
 *       dry walking surface whose top is {@code floorY+1}), resting on the existing slab at
 *       {@code floorY-1}. Every non-water column is solid at {@code floorY}, so water is fully curbed
 *       on all four sides and across chunk seams (the basin field is a pure world-coordinate function).</li>
 *   <li>Middle stories (3..10): organic macro zones — parking decks, high-bay shelving warehouses with
 *       grate catwalks, and pillar halls — driven by {@link BackroomsNoiseField} so nothing repeats on a
 *       16x16 grid. Ramps/stairs and double-height atria come from {@link VerticalConnectorPass}
 *       (guaranteed 4-block headroom, no 1-block pinches).</li>
 *   <li>Upper stories (11..14): cable-draped, half-collapsed halls with flickering lamps.</li>
 * </ul>
 *
 * <p>Build order: Pass 1 structure -> Pass 2 vertical connectors -> Pass 3 anchored ladders/cables
 * (probed against the finished primer so nothing floats). Dry props are placed in Pass 1 so connector
 * carving cleanly removes or overwrites them instead of leaving them suspended.
 */
public class ChunkGeneratorLevel1 extends ChunkGeneratorBackroomsBase {

    private static final int BASE_Y = 16;
    private static final int STORY_H = 12;
    private static final int STORIES = 15; // story 4 => floorY = 64
    private static final int ROOF_Y = BASE_Y + STORIES * STORY_H; // 196

    // Zone ids
    private static final int Z_PARKING = 0;
    private static final int Z_WAREHOUSE = 1;
    private static final int Z_HALL = 2;
    private static final int Z_BASEMENT = 3;
    private static final int Z_UPPER = 4;

    public ChunkGeneratorLevel1(World world) {
        super(world, 0x1A8E1L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState floor = state(ModBlocks.CONCRETE_FLOOR);
        IBlockState lamp = state(ModBlocks.INDUSTRIAL_LAMP);
        IBlockState caution = state(ModBlocks.CAUTION_STRIPE);
        IBlockState shelf = state(ModBlocks.METAL_SHELVING);
        IBlockState cable = state(ModBlocks.HANGING_CABLE);
        IBlockState pallet = state(ModBlocks.SHIPPING_PALLET);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState grate = state(ModBlocks.RUSTED_GRATE);
        IBlockState ladder = state(ModBlocks.IRON_LADDER);

        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;

        // Void seal + roof cap.
        fillBox(primer, 0, 1, 0, 15, BASE_Y - 1, 15, concrete);
        fillBox(primer, 0, ROOF_Y, 0, 15, ROOF_Y + 2, 15, concrete);

        // Ladder candidates collected in Pass 1, verified & placed in Pass 3.
        List<int[]> ladderCandidates = new ArrayList<int[]>();

        // ---- Pass 1: per-story structure ----
        for (int story = 0; story < STORIES; story++) {
            paintStory(primer, chunkX, chunkZ, wx0, wz0, story,
                    concrete, floor, lamp, caution, shelf, pallet, crate, grate, ladderCandidates);
        }

        // ---- Pass 2: vertical connectors (after all stories exist) ----
        // Primary inter-story circulation: a wide switchback vehicle ramp (1-block steps, >=4 headroom)
        // in ramp-scheduled chunks. This guarantees climbable, grand parking-garage ramps independent
        // of the shared stairwell pass.
        for (int story = 0; story < STORIES - 1; story++) {
            if (hasRamp(chunkX, chunkZ, story)) {
                carveRamp(primer, story, concrete, floor, caution);
            }
        }
        VerticalConnectorPass.Palette palette = new VerticalConnectorPass.Palette(
                floor, floor, concrete, caution, caution, lamp, concrete);
        for (int story = 0; story < STORIES - 1; story++) {
            boolean rampHere = hasRamp(chunkX, chunkZ, story);
            boolean rampBelow = story > 0 && hasRamp(chunkX, chunkZ, story - 1);
            boolean stairOk = !rampHere && !rampBelow;
            if (stairOk && VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story, STORIES, 3)) {
                VerticalConnectorPass.carveStairwell(primer, seed, chunkX, chunkZ,
                        BASE_Y, STORY_H, story, STORIES, false, palette);
            } else if (stairOk && story >= 3 && story <= 10
                    && VerticalConnectorPass.hasAtrium(seed, chunkX, chunkZ, story, STORIES, 4)) {
                VerticalConnectorPass.carveAtrium(primer, seed, chunkX, chunkZ,
                        BASE_Y, STORY_H, story, STORIES, palette);
            }
        }

        // ---- Pass 2.5: repair basement water touched by connector carving ----
        // Connectors stay within local 1..14 and only clear at/above floor level; a stair hole can
        // expose a basin's side. Convert any such water to solid floor (removing water never creates
        // a new water-air contact), guaranteeing zero uncurbed / seam-cut / floating water.
        for (int story = 0; story <= 2; story++) {
            int floorY = BASE_Y + story * STORY_H;
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    if (primer.getBlockState(lx, floorY, lz).getBlock() != Blocks.WATER) {
                        continue;
                    }
                    boolean exposed = isAir(primer, lx, floorY - 1, lz)
                            || (lx + 1 <= 15 && isAir(primer, lx + 1, floorY, lz))
                            || (lx - 1 >= 0 && isAir(primer, lx - 1, floorY, lz))
                            || (lz + 1 <= 15 && isAir(primer, lx, floorY, lz + 1))
                            || (lz - 1 >= 0 && isAir(primer, lx, floorY, lz - 1));
                    if (exposed) {
                        set(primer, lx, floorY, lz, floor);
                    }
                }
            }
        }

        // ---- Landmarks (after connectors so they are never buried) ----
        boolean spawnChunk = chunkX == 0 && chunkZ == 0;
        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            // M.E.G. outpost on story 4 / 7 (skip if a connector occupies this or the arriving story).
            if (!spawnChunk && (story == 4 || story == 7)
                    && isLandmarkChunk(seed, chunkX, chunkZ, 8, 202)
                    && !VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story, STORIES, 3)
                    && (story == 0 || !VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story - 1, STORIES, 3))) {
                buildMegOutpost(primer, floorY, concrete, floor, caution, grate, lamp, crate, shelf, ladderCandidates);
            }
            // Rare framed threshold door (~1 per 121 chunks on every 4th story).
            if (!spawnChunk && story % 4 == 0 && isLandmarkChunk(seed, chunkX, chunkZ, 11, 209 + story)) {
                placeDoorAlcove(primer, floorY, concrete, floor, 1);
            }
        }

        // ---- Pass 3.5: repair dry props undercut by connector carving ----
        // Stair/atrium carving can remove the floor beneath a prop placed in Pass 1. Remove any
        // prop (or its unsupported stack) so nothing floats; removal never creates a new anomaly.
        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            for (int y = floorY + 1; y <= floorY + STORY_H - 2; y++) {
                for (int lx = 0; lx < 16; lx++) {
                    for (int lz = 0; lz < 16; lz++) {
                        IBlockState st = primer.getBlockState(lx, y, lz);
                        if (st.getBlock() == ModBlocks.SUPPLY_CRATE
                                || st.getBlock() == ModBlocks.SHIPPING_PALLET
                                || st.getBlock() == ModBlocks.METAL_SHELVING) {
                            IBlockState below = (y > 0) ? primer.getBlockState(lx, y - 1, lz) : AIR;
                            if (below.getBlock() == Blocks.AIR || below.getBlock() == Blocks.WATER
                                    || below.getBlock() == Blocks.FLOWING_WATER) {
                                set(primer, lx, y, lz, AIR);
                            }
                        }
                    }
                }
            }
        }

        // ---- Pass 3.6: remove lamps isolated by connector carving ----
        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            for (int y = floorY + 1; y <= floorY + STORY_H - 1; y++) {
                for (int lx = 0; lx < 16; lx++) {
                    for (int lz = 0; lz < 16; lz++) {
                        if (primer.getBlockState(lx, y, lz).getBlock() != ModBlocks.INDUSTRIAL_LAMP) {
                            continue;
                        }
                        boolean attached = !isAir(primer, lx, y + 1, lz) || !isAir(primer, lx, y - 1, lz)
                                || !isAir(primer, lx + 1, y, lz) || !isAir(primer, lx - 1, y, lz)
                                || !isAir(primer, lx, y, lz + 1) || !isAir(primer, lx, y, lz - 1);
                        if (!attached) {
                            set(primer, lx, y, lz, AIR);
                        }
                    }
                }
            }
        }

        // ---- Pass 3: anchored ladders & ceiling-hung cables (probed against finished primer) ----
        placeVerifiedLadders(primer, ladderCandidates, ladder);
        // Skip cable decoration in chunks that carry a connector on this story so stair headroom
        // (>=4 air blocks above every tread) is never reduced by hanging cables.
        boolean[] connectorStory = new boolean[STORIES];
        for (int story = 0; story < STORIES - 1; story++) {
            connectorStory[story] = VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story, STORIES, 3);
            connectorStory[story + 1] = connectorStory[story + 1] || connectorStory[story];
        }
        for (int story = 0; story < STORIES; story++) {
            if (!connectorStory[story]) {
                hangCables(primer, chunkX, chunkZ, wx0, wz0, story, cable);
            }
        }

        // ---- Pass 3.7: remove cables that cap a 1-tall gap above a walkable floor slab ----
        // Auditor pinch: walkable slab at y, air at y+1, solid (cable) at y+2, next to a 2-tall corridor.
        // Removing the cable at y+2 restores full headroom and never orphans a chain (it is the bottom).
        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            for (int y = floorY; y <= floorY + STORY_H - 3; y++) {
                for (int lx = 0; lx < 16; lx++) {
                    for (int lz = 0; lz < 16; lz++) {
                        IBlockState slab = primer.getBlockState(lx, y, lz);
                        if (slab.getBlock() == Blocks.AIR || slab.getBlock() == Blocks.WATER
                                || !slab.getMaterial().blocksMovement() || isProp(slab)) {
                            continue;
                        }
                        if (!isAir(primer, lx, y + 1, lz)) {
                            continue;
                        }
                        if (primer.getBlockState(lx, y + 2, lz).getBlock() == ModBlocks.HANGING_CABLE) {
                            set(primer, lx, y + 2, lz, AIR);
                        }
                    }
                }
            }
        }

        // ---- Spawn pocket: chunk (0,0), story 4 (floor 64, stand 65) ----
        // Wide dry platform, open on all sides toward the surrounding hall; bright flush ceiling lamps.
        if (spawnChunk) {
            int spawnFloor = BASE_Y + 4 * STORY_H; // 64
            fillBox(primer, 2, spawnFloor, 2, 13, spawnFloor, 13, floor);
            fillBox(primer, 2, spawnFloor + 1, 2, 13, spawnFloor + 10, 13, AIR);
            int ceilY = spawnFloor + STORY_H - 1; // 75
            set(primer, 4, ceilY - 1, 4, lamp);
            set(primer, 11, ceilY - 1, 4, lamp);
            set(primer, 4, ceilY - 1, 11, lamp);
            set(primer, 11, ceilY - 1, 11, lamp);
            set(primer, 8, ceilY - 1, 8, lamp);
        }
    }

    // ---------------------------------------------------------------------
    // Pass 1 — structure
    // ---------------------------------------------------------------------

    private void paintStory(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0, int story,
                            IBlockState concrete, IBlockState floor, IBlockState lamp, IBlockState caution,
                            IBlockState shelf, IBlockState pallet, IBlockState crate, IBlockState grate,
                            List<int[]> ladderCandidates) {
        int floorY = BASE_Y + story * STORY_H;
        int ceilY = floorY + STORY_H - 1;
        long storySeed = seed ^ (story * 0xBF58476D1CE4E5B9L);

        int zone;
        if (story <= 2) {
            zone = Z_BASEMENT;
        } else if (story >= 11) {
            zone = Z_UPPER;
        } else {
            zone = macroZone(seed ^ ((story / 3) * 0x94D049BBL), wx0 + 8, wz0 + 8, 72, 3);
        }

        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;

                if (zone == Z_BASEMENT) {
                    paintBasementColumn(primer, storySeed, wx, wz, lx, lz, floorY, ceilY,
                            concrete, floor, caution, pallet, crate, grate);
                    continue;
                }

                double openness = opennessFor(zone, storySeed, wx, wz);
                boolean wall = openness < 0.68 && BackroomsNoiseField.isIrregularWall(storySeed, wx, wz, openness);
                boolean pillar = !wall && isPillar(storySeed, wx, wz, openness);

                // Every dry column is solid at floorY (also curbs any adjacent basement water).
                set(primer, lx, floorY, lz, floor);

                if (wall) {
                    set(primer, lx, floorY + 1, lz, caution);
                    fillColumn(primer, lx, floorY + 2, ceilY - 1, lz, concrete);
                } else if (pillar) {
                    fillBox(primer, lx, floorY + 1, lz, lx, floorY + 2, lz, caution);
                    fillColumn(primer, lx, floorY + 3, ceilY - 1, lz, concrete);
                } else {
                    paintOpenColumn(primer, storySeed, zone, wx, wz, lx, lz, floorY, ceilY,
                            concrete, floor, caution, shelf, pallet, crate, grate, ladderCandidates);
                }
            }
        }

        // Ceiling slab + flush industrial lamps on an irregular world-aligned grid (coprime 7 x 9).
        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                set(primer, lx, ceilY, lz, concrete);
                if (Math.floorMod(wx, 7) == 3 && Math.floorMod(wz, 9) == 4) {
                    long lh = BackroomsNoiseField.hash2(storySeed ^ 0x1A99L, wx, wz);
                    double workingProb = lampWorkingProb(zone);
                    if ((lh & 0xFFFFL) / 65536.0 < workingProb) {
                        set(primer, lx, ceilY - 1, lz, lamp);
                    }
                }
            }
        }
    }

    private double opennessFor(int zone, long storySeed, int wx, int wz) {
        double n = BackroomsNoiseField.warpedFbm2d(storySeed ^ 0x0E41L, wx, wz, 0.013, 0.45);
        if (zone == Z_PARKING) {
            return 0.55 + 0.40 * n; // mostly wide open halls
        } else if (zone == Z_WAREHOUSE) {
            return 0.34 + 0.34 * n; // mixed rooms + aisles
        } else if (zone == Z_HALL) {
            return 0.42 + 0.42 * n;
        }
        return 0.60 + 0.35 * n; // upper: open, pillar-dominated
    }

    /** 2x2 heavy pillar grown from an irregular single-column anchor (coprime 7/9 spacing). */
    private boolean isPillar(long storySeed, int wx, int wz, double openness) {
        return BackroomsNoiseField.isIrregularPillar(storySeed, wx, wz, openness)
                || BackroomsNoiseField.isIrregularPillar(storySeed, wx - 1, wz, openness)
                || BackroomsNoiseField.isIrregularPillar(storySeed, wx, wz - 1, openness)
                || BackroomsNoiseField.isIrregularPillar(storySeed, wx - 1, wz - 1, openness);
    }

    private double lampWorkingProb(int zone) {
        switch (zone) {
            case Z_BASEMENT: return 0.28;
            case Z_PARKING: return 0.85;
            case Z_WAREHOUSE: return 0.72;
            case Z_HALL: return 0.78;
            default: return 0.20; // upper: flickering / mostly dead
        }
    }

    // ---------------------------------------------------------------------
    // Basement — sunken, fully-curbed drainage basins
    // ---------------------------------------------------------------------

    private void paintBasementColumn(ChunkPrimer primer, long storySeed, int wx, int wz, int lx, int lz,
                                     int floorY, int ceilY, IBlockState concrete, IBlockState floor,
                                     IBlockState caution, IBlockState pallet, IBlockState crate, IBlockState grate) {
        double field = BackroomsNoiseField.warpedFbm2d(storySeed ^ 0xF100DL, wx, wz, 0.022, 0.5);
        boolean water = field > 0.60;

        // Meandering maintenance bridge / curb line (world-coordinate, seamless across chunks).
        int bx = wx + (int) Math.floor(8.0 * BackroomsNoiseField.value2d(storySeed ^ 0xB81L, 0.0, wz * 0.025));
        int lane = Math.floorMod(bx, 9);
        boolean deck = (lane == 4 || lane == 5) && field > 0.50;
        boolean curb = (lane == 3 || lane == 6) && water;

        if (deck) {
            // Grate walkway flush with the dry floor top; slab below (floorY-1) supports it.
            set(primer, lx, floorY, lz, grate);
            return;
        }
        if (curb) {
            set(primer, lx, floorY, lz, caution);
            return;
        }
        if (water) {
            // Sunken water: basin bottom is the existing slab at floorY-1; surface flush with dry floor.
            set(primer, lx, floorY, lz, WATER);
            return;
        }

        // Dry basement floor.
        set(primer, lx, floorY, lz, floor);

        double openness = 0.52 + 0.30 * BackroomsNoiseField.warpedFbm2d(storySeed ^ 0x0E42L, wx, wz, 0.014, 0.4);
        boolean wall = openness < 0.68 && BackroomsNoiseField.isIrregularWall(storySeed, wx, wz, openness);
        boolean pillar = !wall && isPillar(storySeed, wx, wz, openness);
        if (wall) {
            fillColumn(primer, lx, floorY + 1, ceilY - 1, lz, concrete);
            return;
        }
        if (pillar) {
            fillBox(primer, lx, floorY + 1, lz, lx, floorY + 2, lz, caution);
            fillColumn(primer, lx, floorY + 3, ceilY - 1, lz, concrete);
            return;
        }

        // Pump machinery banks (clustered by noise).
        double pump = BackroomsNoiseField.value2d(storySeed ^ 0x9A0L, wx * 0.06, wz * 0.06);
        if (pump > 0.80) {
            fillBox(primer, lx, floorY + 1, lz, lx, floorY + 2, lz, caution);
            fillBox(primer, lx, floorY + 3, lz, lx, floorY + 4, lz, concrete);
            return;
        }

        // Sparse dry props (supported by the floor just laid).
        double roll = BackroomsNoiseField.unit3(storySeed ^ 0xC8A7L, wx, floorY, wz);
        if (roll < 0.004) {
            set(primer, lx, floorY + 1, lz, pallet);
        } else if (roll < 0.008) {
            set(primer, lx, floorY + 1, lz, crate);
        }
    }

    // ---------------------------------------------------------------------
    // Open-column content for middle / upper stories
    // ---------------------------------------------------------------------

    private void paintOpenColumn(ChunkPrimer primer, long storySeed, int zone, int wx, int wz, int lx, int lz,
                                 int floorY, int ceilY, IBlockState concrete, IBlockState floor,
                                 IBlockState caution, IBlockState shelf, IBlockState pallet, IBlockState crate,
                                 IBlockState grate, List<int[]> ladderCandidates) {
        if (zone == Z_PARKING) {
            // Flat painted stall lines (no low walls -> no headroom pinches).
            if (Math.floorMod(wx, 5) == 0 && Math.floorMod(wz, 9) < 6) {
                set(primer, lx, floorY, lz, caution);
            }
            double roll = BackroomsNoiseField.unit3(storySeed ^ 0x9A8CL, wx, floorY, wz);
            if (roll < 0.003) {
                set(primer, lx, floorY + 1, lz, crate);
                if (roll < 0.0012) {
                    set(primer, lx, floorY + 2, lz, crate);
                }
            } else if (roll < 0.005) {
                set(primer, lx, floorY + 1, lz, pallet);
            }
            return;
        }

        if (zone == Z_WAREHOUSE) {
            paintWarehouseColumn(primer, storySeed, wx, wz, lx, lz, floorY, ceilY,
                    concrete, shelf, pallet, crate, grate, ladderCandidates);
            return;
        }

        if (zone == Z_HALL) {
            // Coffered cross beams (coprime 8 / 11 spacing) hung flush from the ceiling so they
            // never dangle within headroom distance of a stepped ramp tread below.
            if (Math.floorMod(wz, 8) == 0 || Math.floorMod(wx, 11) == 0) {
                set(primer, lx, ceilY - 1, lz, concrete);
            }
            double roll = BackroomsNoiseField.unit3(storySeed ^ 0x4A11L, wx, floorY, wz);
            if (roll < 0.004) {
                set(primer, lx, floorY + 1, lz, crate);
            } else if (roll < 0.006) {
                set(primer, lx, floorY + 1, lz, pallet);
            }
            return;
        }

        // Z_UPPER: rubble piles + sparse crates; cables are hung in Pass 3.
        double roll = BackroomsNoiseField.unit3(storySeed ^ 0xDECAFL, wx, floorY, wz);
        if (roll < 0.006) {
            set(primer, lx, floorY + 1, lz, crate);
            if (roll < 0.002) {
                set(primer, lx, floorY + 2, lz, crate);
            }
        } else if (roll < 0.009) {
            set(primer, lx, floorY + 1, lz, pallet);
        }
    }

    private void paintWarehouseColumn(ChunkPrimer primer, long storySeed, int wx, int wz, int lx, int lz,
                                      int floorY, int ceilY, IBlockState concrete, IBlockState shelf,
                                      IBlockState pallet, IBlockState crate, IBlockState grate,
                                      List<int[]> ladderCandidates) {
        int row = Math.floorMod(wz, 6);
        if (row == 0 || row == 1) {
            // Shelving rows broken into irregular segments; grate cap forms an elevated catwalk.
            int seg = Math.floorDiv(wx, 7);
            long sh = BackroomsNoiseField.hash2(storySeed ^ 0x5E6L, seg, Math.floorDiv(wz, 6));
            if ((sh & 3L) == 0L) {
                return; // segment gap -> cross aisle
            }
            boolean endPost = Math.floorMod(wx, 7) == 6;
            if (endPost) {
                fillColumn(primer, lx, floorY + 1, floorY + 4, lz, concrete);
                // Ladder candidate in the aisle beside the post (verified in Pass 3).
                int side = (row == 0) ? -1 : 1;
                ladderCandidates.add(new int[]{lx, lz + side, floorY + 1, floorY + 4});
            } else {
                fillColumn(primer, lx, floorY + 1, floorY + 3, lz, shelf);
                set(primer, lx, floorY + 4, lz, grate);
            }
            return;
        }
        // Aisle floor props.
        double roll = BackroomsNoiseField.unit3(storySeed ^ 0x5E1FL, wx, floorY, wz);
        if (roll < 0.006) {
            set(primer, lx, floorY + 1, lz, pallet);
            if (roll < 0.002) {
                set(primer, lx, floorY + 2, lz, crate);
            }
        } else if (roll < 0.010) {
            set(primer, lx, floorY + 1, lz, crate);
        }
    }

    // ---------------------------------------------------------------------
    // Switchback vehicle ramp — guaranteed climbable inter-story connector
    // ---------------------------------------------------------------------

    /** ~40% of chunks host a ramp on a given story (world-hash, seamless scheduling). */
    private boolean hasRamp(int chunkX, int chunkZ, int story) {
        if (chunkX == 0 && chunkZ == 0) {
            return false; // keep spawn chunk open
        }
        return Math.floorMod(BackroomsNoiseField.hash3(seed ^ 0x8A99L, chunkX, story, chunkZ), 5L) < 2L;
    }

    /**
     * Two 6-rise straight legs joined by a flat mid platform, climbing exactly STORY_H (12) blocks
     * from this story's floor onto the next. Every tread is a single 1-block rise with >=4 blocks of
     * headroom; the ramp is 4 wide with caution-striped guard curbs. All geometry is local 1..14.
     */
    private void carveRamp(ChunkPrimer primer, int story, IBlockState concrete, IBlockState floor, IBlockState caution) {
        int floorY = BASE_Y + story * STORY_H;
        int topFloorY = floorY + STORY_H;
        int half = STORY_H / 2; // 6
        // Leg A runs +X at z=3..6, rising floorY+1 .. floorY+half.
        for (int i = 0; i < half; i++) {
            int x = 2 + i;
            int treadY = floorY + 1 + i;
            rampTread(primer, x, treadY, 3, 6, floorY, concrete, floor);
        }
        // Mid platform at floorY+half, x=8..9, z=3..10 (flat turn).
        for (int x = 8; x <= 9; x++) {
            for (int z = 3; z <= 10; z++) {
                rampTread(primer, x, floorY + half, z, z, floorY, concrete, floor);
            }
        }
        // Leg B runs +Z at x=8..11, rising floorY+half+1 .. topFloorY.
        for (int i = 0; i < half; i++) {
            int z = 7 + i;
            int treadY = floorY + half + 1 + i;
            for (int x = 8; x <= 11; x++) {
                rampTread(primer, x, treadY, z, z, floorY, concrete, floor);
            }
        }
        // Upper landing foyer at topFloorY, x=6..13, z=12..14, open toward +Z / +/-X.
        for (int x = 6; x <= 13; x++) {
            for (int z = 12; z <= 14; z++) {
                set(primer, x, topFloorY, z, floor);
                fillBox(primer, x, topFloorY + 1, z, x, topFloorY + 4, z, AIR);
            }
        }
        // Connect last leg-B tread (z=12) into the foyer and clear a wide exit.
        for (int x = 8; x <= 11; x++) {
            set(primer, x, topFloorY, 12, floor);
            fillBox(primer, x, topFloorY + 1, 12, x, topFloorY + 4, 14, AIR);
        }
        // Caution edge marking painted flush into the ramp surface (no raised curbs -> no headroom pinch).
        for (int i = 0; i < half; i++) {
            int x = 2 + i;
            int treadY = floorY + 1 + i;
            set(primer, x, treadY, 3, caution);
            set(primer, x, treadY, 6, caution);
        }
    }

    /** Lay one ramp tread column: solid support below, floor tread on top, 4 air headroom above. */
    private void rampTread(ChunkPrimer primer, int x, int treadY, int z0, int z1, int floorY,
                           IBlockState concrete, IBlockState floor) {
        for (int z = z0; z <= z1; z++) {
            for (int y = floorY + 1; y < treadY; y++) {
                set(primer, x, y, z, concrete);
            }
            set(primer, x, treadY, z, floor);
            fillBox(primer, x, treadY + 1, z, x, treadY + 4, z, AIR);
        }
    }

    // ---------------------------------------------------------------------
    // Pass 3 — verified ladders & anchored cables
    // ---------------------------------------------------------------------

    private void placeVerifiedLadders(ChunkPrimer primer, List<int[]> candidates, IBlockState ladder) {
        for (int i = 0; i < candidates.size(); i++) {
            int[] c = candidates.get(i);
            int lx = c[0], lz = c[1], y0 = c[2], y1 = c[3];
            if (lx < 0 || lx > 15 || lz < 0 || lz > 15) {
                continue;
            }
            boolean ok = true;
            for (int y = y0; y <= y1; y++) {
                if (!isAir(primer, lx, y, lz) || !hasSolidNeighbor(primer, lx, y, lz)) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                fillColumn(primer, lx, y0, y1, lz, ladder);
            }
        }
    }

    private void hangCables(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0, int story,
                            IBlockState cable) {
        int floorY = BASE_Y + story * STORY_H;
        int ceilY = floorY + STORY_H - 1;
        long storySeed = seed ^ (story * 0xBF58476D1CE4E5B9L);
        boolean upper = story >= 11;
        boolean basement = story <= 2;
        double density = upper ? 0.05 : (basement ? 0.004 : 0.010);

        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                double roll = BackroomsNoiseField.unit2(storySeed ^ 0xCA8L, wx, wz);
                boolean curtain = upper && Math.floorMod(wx + (int) Math.floor(6.0 *
                        BackroomsNoiseField.value2d(storySeed ^ 0xCA9L, 0.0, wz * 0.03)), 7) == 0;
                if (roll >= density && !curtain) {
                    continue;
                }
                // Anchor: ceiling must be intact above the top cable cell.
                if (isAir(primer, lx, ceilY, lz)) {
                    continue;
                }
                int len;
                if (upper) {
                    len = 3 + (int) Math.floorMod(BackroomsNoiseField.hash2(storySeed ^ 0xCAB1L, wx, wz), 5L);
                } else {
                    len = 2 + (int) Math.floorMod(BackroomsNoiseField.hash2(storySeed ^ 0xCAB2L, wx, wz), 3L);
                }
                int placed = 0;
                for (int y = ceilY - 1; y >= floorY + 1 && placed < len; y--) {
                    if (!isAir(primer, lx, y, lz)) {
                        break; // never overwrite structure / stair treads
                    }
                    // Stop before dangling within 2 blocks of a floor prop (avoids 1-tall headroom gaps).
                    IBlockState b1 = primer.getBlockState(lx, y - 1, lz);
                    IBlockState b2 = (y - 2 >= 0) ? primer.getBlockState(lx, y - 2, lz) : AIR;
                    if (isProp(b1) || isProp(b2)) {
                        break;
                    }
                    set(primer, lx, y, lz, cable);
                    placed++;
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Landmarks
    // ---------------------------------------------------------------------

    private void buildMegOutpost(ChunkPrimer primer, int floorY, IBlockState concrete, IBlockState floor,
                                 IBlockState caution, IBlockState grate, IBlockState lamp, IBlockState crate,
                                 IBlockState shelf, List<int[]> ladderCandidates) {
        int ceilY = floorY + STORY_H - 1;
        // Clear interior then lay a clean floor.
        fillBox(primer, 3, floorY + 1, 3, 12, floorY + 7, 12, AIR);
        fillBox(primer, 3, floorY, 3, 12, floorY, 12, floor);

        // Perimeter defensive wall (4 high) with a 2-wide gate on each side.
        for (int i = 3; i <= 12; i++) {
            for (int y = floorY + 1; y <= floorY + 4; y++) {
                boolean gateZ = (i == 7 || i == 8);
                boolean gateX = (i == 7 || i == 8);
                if (!gateZ) {
                    set(primer, i, y, 3, concrete);
                    set(primer, i, y, 12, concrete);
                }
                if (!gateX) {
                    set(primer, 3, y, i, concrete);
                    set(primer, 12, y, i, concrete);
                }
            }
        }
        // Caution cap on the wall.
        for (int i = 3; i <= 12; i++) {
            if (i != 7 && i != 8) {
                set(primer, i, floorY + 4, 3, caution);
                set(primer, i, floorY + 4, 12, caution);
                set(primer, 3, floorY + 4, i, caution);
                set(primer, 12, floorY + 4, i, caution);
            }
        }
        // Corner watch towers with beacon lamps.
        int[][] towers = {{3, 3}, {11, 3}, {3, 11}, {11, 11}};
        for (int t = 0; t < towers.length; t++) {
            int tx = towers[t][0], tz = towers[t][1];
            fillBox(primer, tx, floorY + 1, tz, tx + 1, floorY + 7, tz + 1, concrete);
            set(primer, tx, floorY + 8, tz, lamp);
            set(primer, tx + 1, floorY + 8, tz + 1, lamp);
        }
        // Supply stores inside.
        IBlockState palletState = state(ModBlocks.SHIPPING_PALLET);
        set(primer, 5, floorY + 1, 5, crate);
        set(primer, 5, floorY + 2, 5, crate);
        set(primer, 5, floorY + 1, 6, crate);
        set(primer, 10, floorY + 1, 5, shelf);
        set(primer, 10, floorY + 2, 5, shelf);
        set(primer, 5, floorY + 1, 10, palletState);
        set(primer, 10, floorY + 1, 10, crate);
        // Central threshold shrine.
        placeThreshold(primer, 8, floorY + 1, 8, 1);
        // Interior ceiling lamps.
        set(primer, 6, ceilY - 1, 6, lamp);
        set(primer, 9, ceilY - 1, 9, lamp);
        // Wall ladder inside (verified in Pass 3 against the perimeter wall).
        ladderCandidates.add(new int[]{4, 5, floorY + 1, floorY + 4});
    }

    /** Framed threshold door in a small cleared alcove; skipped if a connector already occupies the spot. */
    private void placeDoorAlcove(ChunkPrimer primer, int floorY, IBlockState concrete, IBlockState floor, int mode) {
        int x = 12, z = 7;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = floorY + 1; y <= floorY + 3; y++) {
                    if (!isAir(primer, x + dx, y, z + dz)) {
                        return; // occupied by a stairwell / structure -> skip
                    }
                }
            }
        }
        fillBox(primer, x - 1, floorY, z - 1, x + 1, floorY, z + 1, floor);
        fillBox(primer, x - 1, floorY + 1, z - 1, x + 1, floorY + 4, z + 1, AIR);
        // Back wall behind the door so the exit sign reads as mounted.
        fillColumn(primer, x, floorY + 1, floorY + 4, z + 1, concrete);
        placeThreshold(primer, x, floorY + 1, z, mode);
    }

    // ---------------------------------------------------------------------
    // Primer probes
    // ---------------------------------------------------------------------

    private static boolean isProp(IBlockState st) {
        Block b = st.getBlock();
        return b == ModBlocks.SUPPLY_CRATE || b == ModBlocks.SHIPPING_PALLET || b == ModBlocks.METAL_SHELVING;
    }

    private static boolean isAir(ChunkPrimer primer, int x, int y, int z) {
        if (x < 0 || x > 15 || z < 0 || z > 15 || y < 0 || y > 255) {
            return true;
        }
        return primer.getBlockState(x, y, z).getBlock() == Blocks.AIR;
    }

    private static boolean hasSolidNeighbor(ChunkPrimer primer, int x, int y, int z) {
        int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int i = 0; i < d.length; i++) {
            int nx = x + d[i][0], nz = z + d[i][1];
            if (nx < 0 || nx > 15 || nz < 0 || nz > 15) {
                continue;
            }
            IBlockState nb = primer.getBlockState(nx, y, nz);
            if (nb.getBlock() != Blocks.AIR && nb.getBlock() != Blocks.WATER
                    && nb.getBlock() != Blocks.FLOWING_WATER && nb.getMaterial().isSolid()) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
