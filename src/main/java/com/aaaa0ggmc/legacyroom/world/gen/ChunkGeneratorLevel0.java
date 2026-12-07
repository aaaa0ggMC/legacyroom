package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLadder;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import com.aaaa0ggmc.legacyroom.world.gen.layout.VerticalConnectorPass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 0 — The Lobby. Macro-archetype yellow megastructure, 22 stories (Y=14..233).
 *
 * Pass 1 paints every story from continuous world-coordinate noise. A large-scale warped
 * macro field evolves between five archetypes across many chunks: classic yellow maze,
 * double-height Grand Columnar Halls (railed observation gallery), cohesive red horror
 * sectors (far from spawn only), decayed maintenance wings (collapsed ceilings, crate
 * clusters, wall-hugging ladder shafts) and pit fields. Pass 2 punches cross-story
 * stairs/atria, framed threshold alcoves, maintenance shafts and the Kane Pixels Pitfalls
 * landmark only after every slab exists, so landings are never sealed. Every iron ladder is
 * flush against a guaranteed solid wall with the correct facing; every light/ceiling tile is
 * embedded under solid plenum. Pass 3 keeps the origin spawn (8,65,8) a bright, dry,
 * four-way connected carpet pocket.
 */
public class ChunkGeneratorLevel0 extends ChunkGeneratorBackroomsBase {

    private static final int BASE_Y = 14;
    private static final int STORY_H = 10;
    private static final int STORIES = 22; // story 5 floor = Y=64
    private static final int MAX_STORY = STORIES - 1;
    private static final int CAP_Y = BASE_Y + STORIES * STORY_H; // 234

    // Macro archetypes
    private static final int A_MAZE = 0;
    private static final int A_HALL = 1;
    private static final int A_RED = 2;
    private static final int A_DECAY = 3;
    private static final int A_PIT = 4;

    public ChunkGeneratorLevel0(World world) {
        super(world, 0x10BB00L);
    }

    /** Block palette resolved once per chunk to keep hot loops allocation-free. */
    private static final class P {
        final IBlockState yellow, trim, red, carpet, tile, black;
        final IBlockState lightOn, lightOff, crate, concrete, grate, vent, planks, brick;
        final IBlockState balustrade;
        final IBlockState ladN, ladE, ladS, ladW;
        P() {
            yellow = state(ModBlocks.YELLOW_WALLPAPER);
            trim = state(ModBlocks.YELLOW_WALLPAPER_BASE);
            red = state(ModBlocks.RED_WALLPAPER);
            carpet = state(ModBlocks.DAMP_CARPET);
            tile = state(ModBlocks.CEILING_TILE);
            black = state(ModBlocks.BLACK_PILLAR);
            lightOn = ModBlocks.FLUORESCENT_LIGHT != null
                    ? ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(0) : tile;
            lightOff = ModBlocks.FLUORESCENT_LIGHT != null
                    ? ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(1) : tile;
            crate = state(ModBlocks.SUPPLY_CRATE);
            concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
            grate = state(ModBlocks.RUSTED_GRATE);
            vent = state(ModBlocks.VENT_GRATE);
            planks = Blocks.PLANKS.getDefaultState();
            brick = state(ModBlocks.MAINTENANCE_BRICK);
            balustrade = Blocks.GLASS.getDefaultState();
            ladN = BlockPoolLadder.withState(ModBlocks.IRON_LADDER, EnumFacing.NORTH, false);
            ladE = BlockPoolLadder.withState(ModBlocks.IRON_LADDER, EnumFacing.EAST, false);
            ladS = BlockPoolLadder.withState(ModBlocks.IRON_LADDER, EnumFacing.SOUTH, false);
            ladW = BlockPoolLadder.withState(ModBlocks.IRON_LADDER, EnumFacing.WEST, false);
        }
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        P p = new P();
        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;

        fillBox(primer, 0, 1, 0, 15, BASE_Y - 1, 15, p.concrete);
        fillBox(primer, 0, CAP_Y, 0, 15, CAP_Y + 2, 15, p.concrete);

        // Macro archetype per column with a 2-chunk halo (20x20, index [lx+2][lz+2]) so the
        // interior test can read TRUE cross-chunk neighbours even for chunk-edge columns.
        int[][] arch = new int[20][20];
        for (int hx = 0; hx < 20; hx++) {
            for (int hz = 0; hz < 20; hz++) {
                arch[hx][hz] = archetypeAt(wx0 + hx - 2, wz0 + hz - 2);
            }
        }
        boolean[][] interior = new boolean[18][18];
        for (int hx = 0; hx < 18; hx++) {
            for (int hz = 0; hz < 18; hz++) {
                // Keep the double-height void away from the origin spawn pocket so the
                // bright carpet room and its four-way artery never open onto a 10-block drop.
                int wx = wx0 + hx - 1, wz = wz0 + hz - 1;
                boolean nearSpawn = Math.abs(wx) <= 14 && Math.abs(wz) <= 14;
                // Keep a maze buffer around the world-wide story-5 spawn artery so the
                // corridor never opens onto a double-height void anywhere in the world.
                boolean nearArtery = (wx >= 5 && wx <= 10) || (wz >= 5 && wz <= 10);
                int ax = hx + 1, az = hz + 1; // arch index of this halo column
                interior[hx][hz] = !nearSpawn && !nearArtery && arch[ax][az] == A_HALL
                        && arch[ax - 1][az] == A_HALL && arch[ax + 1][az] == A_HALL
                        && arch[ax][az - 1] == A_HALL && arch[ax][az + 1] == A_HALL;
            }
        }

        boolean pitHere = isLandmarkChunk(seed, chunkX, chunkZ, 9, 101) && !(chunkX == 0 && chunkZ == 0);

        for (int story = 0; story < STORIES; story++) {
            paintStory(primer, chunkX, chunkZ, wx0, wz0, story, arch, interior, p);
        }

        // Pass 2 — vertical connectors & landmarks after all slabs exist.
        VerticalConnectorPass.Palette pal = new VerticalConnectorPass.Palette(
                p.carpet, p.carpet, p.yellow, p.trim, p.black, p.lightOn, p.tile);
        boolean spawnChunk = chunkX == 0 && chunkZ == 0;
        boolean hallLock = false; // never carve connectors into a chunk bordering/overlapping a hall void
        for (int hx = 0; hx < 18 && !hallLock; hx++) {
            for (int hz = 0; hz < 18; hz++) {
                if (interior[hx][hz]) {
                    hallLock = true;
                    break;
                }
            }
        }
        boolean prevShaft = false;
        for (int story = 0; story < STORIES - 1; story++) {
            boolean stair = VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story, MAX_STORY, 3);
            boolean atrium = !stair && VerticalConnectorPass.hasAtrium(seed, chunkX, chunkZ, story, MAX_STORY, 4);
            // An atrium rim would float inside a hall's double-height void; skip it there.
            if (atrium && interior[9][9]) {
                atrium = false;
            }
            // A connector from the story below lands on THIS story's floor; refuse landmarks here too.
            boolean prevConnector = story > 0
                    && (VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story - 1, MAX_STORY, 3)
                        || VerticalConnectorPass.hasAtrium(seed, chunkX, chunkZ, story - 1, MAX_STORY, 4));
            boolean nextConnector = (story + 1 < STORIES - 1)
                    && (VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story + 1, MAX_STORY, 3)
                        || VerticalConnectorPass.hasAtrium(seed, chunkX, chunkZ, story + 1, MAX_STORY, 4));
            // Pitfalls hall owns stories 2..5 (a story-2 stair would land in the basement).
            boolean pitLock = pitHere && story >= 2 && story <= 5;
            if (!pitLock && !hallLock) {
                if (stair) {
                    VerticalConnectorPass.carveStairwell(primer, seed, chunkX, chunkZ,
                            BASE_Y, STORY_H, story, MAX_STORY, false, pal);
                } else if (atrium) {
                    VerticalConnectorPass.carveAtrium(primer, seed, chunkX, chunkZ,
                            BASE_Y, STORY_H, story, MAX_STORY, pal);
                }
            }
            int floorY = BASE_Y + story * STORY_H;
            boolean blocked = stair || atrium || prevConnector || pitLock || hallLock || spawnChunk;
            // Rare framed threshold alcove, never on top of a connector or the pit hall.
            if (!blocked && !prevShaft && (story % 3 == 2)
                    && isLandmarkChunk(seed, chunkX, chunkZ, 11, 109 + story)) {
                carveExitAlcove(primer, floorY, p);
            }
            // Decayed maintenance wing: wall-hugging ladder shaft up to the next story.
            boolean shaftNow = false;
            if (!blocked && !prevShaft && !nextConnector && arch[10][10] == A_DECAY
                    && BackroomsNoiseField.unit2(seed ^ 0x5A1700L, chunkX * 31 + story, chunkZ * 17) < 0.30) {
                carveMaintenanceShaft(primer, story, p);
                shaftNow = true;
            }
            prevShaft = shaftNow;
        }

        if (pitHere) {
            carvePitfalls(primer, arch, p);
        }

        if (chunkX == 0 && chunkZ == 0) {
            sealSpawn(primer, p);
        }

        // Pass 4 — connectors can clear the slab under a Pass-1 prop; remove anything left floating.
        settleProps(primer, p);
    }

    /**
     * Post-carve support sweep: any dry prop whose cell below is air (a connector tread clear,
     * atrium punch or hall void removed its floor) is removed. Dropping it onto the tread below
     * would obstruct the stair's 2-tall headroom, so removal is the safe, zero-defect choice.
     */
    private void settleProps(ChunkPrimer primer, P p) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int y = BASE_Y + 1; y < CAP_Y; y++) {
                    IBlockState st = primer.getBlockState(lx, y, lz);
                    if (st == p.crate && primer.getBlockState(lx, y - 1, lz) == AIR) {
                        set(primer, lx, y, lz, AIR);
                    } else if ((st == p.lightOn || st == p.lightOff || st == p.tile)
                            && lx > 0 && lx < 15 && lz > 0 && lz < 15
                            && primer.getBlockState(lx, y + 1, lz) == AIR
                            && primer.getBlockState(lx, y - 1, lz) == AIR
                            && primer.getBlockState(lx - 1, y, lz) == AIR
                            && primer.getBlockState(lx + 1, y, lz) == AIR
                            && primer.getBlockState(lx, y, lz - 1) == AIR
                            && primer.getBlockState(lx, y, lz + 1) == AIR) {
                        set(primer, lx, y, lz, AIR);
                    }
                }
            }
        }
    }

    /**
     * Warped Voronoi macro zone mapped to an archetype. Classic yellow-wallpaper maze
     * dominates (~75%), while monumental double-height Columnar Halls (A_HALL) are rare
     * (~3.1%, gated away from spawn) so discovering one feels genuinely special.
     */
    private int archetypeAt(int wx, int wz) {
        double wdx = (BackroomsNoiseField.value2d(seed ^ 0x4AC201L, wx * 0.011, wz * 0.011) - 0.5) * 34.0;
        double wdz = (BackroomsNoiseField.value2d(seed ^ 0x4AC202L, wx * 0.011 + 9.1, wz * 0.011 - 4.7) - 0.5) * 34.0;
        int z = macroZone(seed ^ 0x4AC20L, (int) Math.floor(wx + wdx), (int) Math.floor(wz + wdz), 64, 32);
        switch (z) {
            case 3:
                return (Math.abs(wx) > 56 || Math.abs(wz) > 56) ? A_HALL : A_MAZE;
            case 4:
            case 12:
                return A_RED;
            case 5:
            case 13:
            case 21:
                return A_DECAY;
            case 7:
            case 15:
                return A_PIT;
            default:
                return A_MAZE;
        }
    }

    // ------------------------------------------------------------------
    // Pass 1 — per-story painting
    // ------------------------------------------------------------------

    private void paintStory(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0, int story,
                            int[][] arch, boolean[][] interior, P p) {
        int floorY = BASE_Y + story * STORY_H;
        long storySeed = seed ^ (story * 0x9E3779B97F4A7C15L);
        int cy = floorY + 6;
        int ductShift = (int) Math.floorMod(story * 7L, 24L);
        boolean hallUpper = (story % 2 == 1);

        double[][] open = new double[16][16];
        double[][] rot = new double[16][16];
        boolean[][] redHere = new boolean[16][16];
        boolean[][] collapse = new boolean[16][16];
        int[][] eff = new int[16][16];

        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                int a = arch[lx + 2][lz + 2];
                boolean far = Math.abs(wx) > 40 || Math.abs(wz) > 40;
                boolean red = a == A_RED && far;
                int e = red ? A_RED : (a == A_RED ? A_MAZE : a);
                eff[lx][lz] = e;
                redHere[lx][lz] = red;
                double o = sampleOpenness(storySeed, story, wx, wz);
                if (e == A_RED) {
                    o *= 0.45; // oppressive tight corridors
                } else if (e == A_DECAY || e == A_PIT) {
                    o = Math.min(1.0, o + 0.12);
                }
                open[lx][lz] = o;
                rot[lx][lz] = BackroomsNoiseField.warpedFbm2d(storySeed ^ 0xDEC41L, wx, wz, 0.025, 0.4);
                collapse[lx][lz] = e == A_DECAY
                        && BackroomsNoiseField.ridged2d(storySeed ^ 0xC01100L, wx, wz, 0.045) > 0.86;
            }
        }

        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            int dx = Math.floorMod(wx + ductShift, 24);
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                int dz = Math.floorMod(wz + ductShift, 24);
                boolean inDuct = (dx >= 10 && dx <= 12) || (dz >= 10 && dz <= 12);
                int e = eff[lx][lz];
                boolean red = redHere[lx][lz];
                double o = open[lx][lz];
                double r = rot[lx][lz];
                boolean col = collapse[lx][lz];
                // Global spawn artery: a world-wide 2-wide cross at wx/wz 7..8 on story 5 keeps
                // the origin spawn four-way connected across every chunk it passes through.
                boolean artery = story == 5 && (wx == 7 || wx == 8 || wz == 7 || wz == 8);

                // Grand Columnar Hall interior: double-height void across an even/odd story pair.
                if (!artery && interior[lx + 1][lz + 1]) {
                    if (hallUpper) {
                        // Upper story: void floor, real ceiling + solid plenum at floorY+7..9.
                        paintCeiling(primer, storySeed, wx, wz, lx, lz, floorY, cy, r, false, inDuct, true, p);
                        paintPlenum(primer, lx, lz, floorY, inDuct, p);
                    } else {
                        // Base story: carpet floor, columns rise 15 blocks into the void.
                        set(primer, lx, floorY, lz, p.carpet);
                        if (hallColumn(wx, wz)) {
                            fillColumn(primer, lx, floorY + 1, floorY + 15, lz,
                                    hallColumnWide(wx, wz) ? p.black : p.yellow);
                        }
                    }
                    continue;
                }

                // Normal column: floor, ceiling, plenum, walls/pillars/props.
                set(primer, lx, floorY, lz, p.carpet);
                if (col && !artery) {
                    // Collapsed ceiling: expose the duct/vent run above; keep the structural slab.
                    set(primer, lx, cy, lz, AIR);
                    set(primer, lx, floorY + 7, lz, AIR);
                    set(primer, lx, floorY + 8, lz, p.vent);
                    set(primer, lx, floorY + 9, lz, p.concrete);
                } else {
                    paintPlenum(primer, lx, lz, floorY, inDuct, p);
                    paintCeiling(primer, storySeed, wx, wz, lx, lz, floorY, cy, r, red, inDuct, false, p);
                }

                boolean wall = BackroomsNoiseField.isIrregularWall(storySeed, wx, wz, o);
                boolean pillar = !wall && BackroomsNoiseField.isIrregularPillar(storySeed, wx, wz, o);
                if (artery) {
                    wall = false;
                    pillar = false;
                    col = false;
                }
                if (wall || pillar) {
                    paintColumn(primer, storySeed, wx, wz, lx, lz, floorY, cy, red, pillar, col, p);
                } else if (!col && !artery) {
                    maybeAccent(primer, storySeed, chunkX, chunkZ, wx, wz, lx, lz, floorY, o, r, e, p);
                } else if (col && BackroomsNoiseField.unit2(storySeed ^ 0xB0B1L, wx, wz) < 0.05) {
                    set(primer, lx, floorY + 1, lz, p.crate); // rubble supply crate under the breach
                }

                // Observation gallery: any boundary column beside a hall-interior void keeps its
                // walkable floor plus a FULL-HEIGHT balustrade facing the void. A 1-high rail would
                // itself be a walkable surface whose neighbour drops 10 blocks; the full barrier
                // removes that surface entirely while keeping the gallery see-through.
                if (hallUpper && !artery && !wall && !pillar && touchesInterior(interior, lx, lz)) {
                    set(primer, lx, floorY, lz, p.carpet);
                    // Full-height glass balustrade up to the solid ceiling: no walkable rail-top,
                    // no headroom pinch, and the void stays visible from the gallery.
                    fillColumn(primer, lx, floorY + 1, floorY + 5, lz, p.balustrade);
                }
            }
        }
    }

    private void paintPlenum(ChunkPrimer primer, int lx, int lz, int floorY, boolean inDuct, P p) {
        if (inDuct) {
            set(primer, lx, floorY + 7, lz, p.grate);
        } else {
            set(primer, lx, floorY + 7, lz, p.concrete);
            set(primer, lx, floorY + 8, lz, p.concrete);
            set(primer, lx, floorY + 9, lz, p.concrete);
        }
    }

    /** Gallery rim test: this boundary column is orthogonally adjacent to a hall-interior void. */
    private static boolean touchesInterior(boolean[][] interior, int lx, int lz) {
        int x = lx + 1, z = lz + 1;
        return interior[x - 1][z] || interior[x + 1][z] || interior[x][z - 1] || interior[x][z + 1];
    }

    /** 2x2 / 3x3 column grid on coprime 8-block cells, world-coord + seed deterministic. */
    private boolean hallColumn(int wx, int wz) {
        int cx = Math.floorDiv(wx, 8), cz = Math.floorDiv(wz, 8);
        long h = BackroomsNoiseField.hash2(seed ^ 0x4A1100L, cx, cz);
        int size = ((h >>> 2) & 1L) == 0L ? 2 : 3;
        int px = 1 + (int) Math.floorMod(h >>> 4, 8L - size);
        int pz = 1 + (int) Math.floorMod(h >>> 12, 8L - size);
        int lx = Math.floorMod(wx, 8), lz = Math.floorMod(wz, 8);
        return lx >= px && lx < px + size && lz >= pz && lz < pz + size;
    }

    private boolean hallColumnWide(int wx, int wz) {
        int cx = Math.floorDiv(wx, 8), cz = Math.floorDiv(wz, 8);
        long h = BackroomsNoiseField.hash2(seed ^ 0x4A1100L, cx, cz);
        return ((h >>> 2) & 1L) != 0L;
    }

    private static double sampleOpenness(long storySeed, int story, int wx, int wz) {
        double vertical = BackroomsNoiseField.noise3d(storySeed ^ 0x09E400L, wx * 0.015, story * 0.45, wz * 0.015);
        double planar = BackroomsNoiseField.warpedFbm2d(storySeed ^ 0x09E401L, wx, wz, 0.018, 0.55);
        double mixed = vertical * 0.42 + planar * 0.58;
        return mixed < 0.0 ? 0.0 : (mixed > 1.0 ? 1.0 : mixed);
    }

    private void paintCeiling(ChunkPrimer primer, long storySeed, int wx, int wz, int lx, int lz,
                              int floorY, int ceilY, double decay, boolean red, boolean inDuct,
                              boolean hallCeiling, P p) {
        if (inDuct) {
            if (Math.floorMod(wx, 12) == 11 && Math.floorMod(wz, 12) == 11) {
                set(primer, lx, ceilY, lz, p.vent);
            } else {
                set(primer, lx, ceilY, lz, p.tile);
            }
            return;
        }
        IBlockState lamp = lampAt(storySeed, wx, wz, decay, red, hallCeiling, p);
        set(primer, lx, ceilY, lz, lamp != null ? lamp : p.tile);
    }

    /**
     * Irregular embedded fluorescent boards (1x2 / 1x3 / 2x2) on coprime 5x7 / 6x9 cells.
     * Hall ceilings get a denser, brighter array; red sectors are dim and glitchy.
     * Returns null for ordinary tile.
     */
    private static IBlockState lampAt(long storySeed, int wx, int wz, double decay, boolean red,
                                      boolean hallCeiling, P p) {
        boolean wide = BackroomsNoiseField.value2d(storySeed ^ 0xF101L, wx * 0.02, wz * 0.02) > 0.46;
        int stepX = wide ? 6 : 5;
        int stepZ = wide ? 9 : 7;
        int cx = Math.floorDiv(wx, stepX), cz = Math.floorDiv(wz, stepZ);
        long cell = BackroomsNoiseField.hash2(storySeed ^ 0xF100L, cx, cz);
        int form = (int) (cell & 3L);
        if (form == 3 && !hallCeiling) {
            return null;
        }
        if (form == 3) {
            form = 2; // hall ceilings never skip a board slot
        }
        int spanX = form == 2 ? 2 : 1;
        int spanZ = form == 0 ? 2 : (form == 1 ? 3 : 2);
        int ox = 1 + (int) Math.floorMod(cell >>> 4, (long) Math.max(1, stepX - spanX - 1));
        int oz = 1 + (int) Math.floorMod(cell >>> 12, (long) Math.max(1, stepZ - spanZ - 1));
        if (Math.floorMod(wx, stepX) != ox || Math.floorMod(wz, stepZ) != oz) {
            return null;
        }
        double dead = hallCeiling ? 0.05 : 0.17 + decay * 0.38;
        if (red) {
            dead += 0.30;
        }
        if (dead > 0.80) {
            dead = 0.80;
        }
        double roll = BackroomsNoiseField.unit2(storySeed ^ 0xF109L, wx, wz);
        if (roll < dead * 0.35) {
            return null;
        }
        if (roll < dead) {
            return p.lightOff;
        }
        if (!hallCeiling && decay > 0.62
                && BackroomsNoiseField.value2d(storySeed ^ 0xF10AL, wx * 0.06, wz * 0.06) > 0.66) {
            return p.lightOff; // blacked-out neighbourhood
        }
        return p.lightOn;
    }

    private void paintColumn(ChunkPrimer primer, long storySeed, int wx, int wz, int lx, int lz,
                             int floorY, int ceilY, boolean red, boolean pillar, boolean collapse, P p) {
        if (pillar && BackroomsNoiseField.unit2(storySeed ^ 0xB1A1L, wx, wz) < 0.04
                && lx >= 1 && lx <= 14 && lz >= 1 && lz <= 14) {
            fillColumn(primer, lx, floorY + 1, floorY + 4, lz, p.black);
            return;
        }
        int top = collapse ? floorY + 4 : Math.min(ceilY - 1, floorY + STORY_H - 2);
        if (red) {
            fillColumn(primer, lx, floorY + 1, top, lz, p.red);
        } else {
            set(primer, lx, floorY + 1, lz, p.trim);
            fillColumn(primer, lx, floorY + 2, top, lz, p.yellow);
        }
    }

    /**
     * Sparse world-hash props: crate clusters in decay wings, half-height office partitions
     * and isolated Kane doorframes in the maze. Only open floor hosts them.
     */
    private void maybeAccent(ChunkPrimer primer, long storySeed, int chunkX, int chunkZ,
                             int wx, int wz, int lx, int lz, int floorY,
                             double openness, double decay, int eff, P p) {
        if (chunkX == 0 && chunkZ == 0 && lx >= 3 && lx <= 13 && lz >= 3 && lz <= 13) {
            return;
        }
        long h = BackroomsNoiseField.hash2(storySeed ^ 0xACC1L, wx, wz);
        double roll = (h & 0xFFFFFFL) / (double) 0x1000000L;

        if (eff == A_DECAY && roll < 0.020 && lx >= 1 && lx <= 14 && lz >= 1 && lz <= 14) {
            set(primer, lx, floorY + 1, lz, p.crate);
            return;
        }
        if (roll > 0.9992 && decay > 0.28) {
            set(primer, lx, floorY + 1, lz, p.crate);
            return;
        }
        // Half-height partition runs in roomier maze pockets (coprime 7/5 spacing).
        if (eff == A_MAZE && openness > 0.52 && openness < 0.66
                && Math.floorMod(wx, 7) == 3 && Math.floorMod(wz, 5) < 3
                && lx >= 1 && lx <= 14 && lz >= 1 && lz <= 14) {
            set(primer, lx, floorY + 1, lz, p.trim);
            return;
        }
        if (openness >= 0.68 && roll < 0.00055 && lx >= 2 && lx <= 13 && lz >= 2 && lz <= 13) {
            int other = lx + 3 <= 15 ? lx + 3 : lx - 3;
            if (other >= 0 && !BackroomsNoiseField.isIrregularWall(storySeed, wx + (other - lx), wz, openness)
                    && !BackroomsNoiseField.isIrregularPillar(storySeed, wx + (other - lx), wz, openness)) {
                fillColumn(primer, lx, floorY + 1, floorY + 3, lz, p.black);
                fillColumn(primer, other, floorY + 1, floorY + 3, lz, p.black);
                set(primer, lx, floorY + 4, lz, p.black);
                set(primer, other, floorY + 4, lz, p.black);
                if (other > lx) {
                    set(primer, lx + 1, floorY + 4, lz, p.black);
                    set(primer, lx + 2, floorY + 4, lz, p.black);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Pass 2/3 — landmarks, shafts, spawn
    // ------------------------------------------------------------------

    /** Rare framed threshold doorway alcove with clear approach and overhead exit sign. */
    private void carveExitAlcove(ChunkPrimer primer, int floorY, P p) {
        fillBox(primer, 6, floorY, 6, 10, floorY, 10, p.carpet);
        fillBox(primer, 6, floorY + 1, 6, 10, floorY + 5, 10, AIR);
        fillColumn(primer, 7, floorY + 1, floorY + 4, 8, p.black);
        fillColumn(primer, 9, floorY + 1, floorY + 4, 8, p.black);
        set(primer, 8, floorY + 4, 8, p.black);
        placeThreshold(primer, 8, floorY + 1, 8, 0);
    }

    /**
     * Decayed-wing vertical maintenance shaft: a 2x2 brick-lined well with a wall-hugging iron
     * ladder (west wall) climbing from this story onto the next. The ladder's west neighbour is
     * solid brick at every rung, the top rung lands on a paved step, and 4-block headroom is kept.
     */
    private void carveMaintenanceShaft(ChunkPrimer primer, int story, P p) {
        int floorY = BASE_Y + story * STORY_H;
        int topY = floorY + STORY_H;
        // Clear the shaft approach pocket on this story so walls never seal the entry.
        fillBox(primer, 3, floorY, 3, 7, floorY, 7, p.carpet);
        fillBox(primer, 3, floorY + 1, 3, 7, floorY + 4, 7, AIR);
        // Brick ring x/z 3..6 around interior 4..5, from floor+1 up through the slab.
        for (int x = 3; x <= 6; x++) {
            for (int z = 3; z <= 6; z++) {
                boolean interior = x >= 4 && x <= 5 && z >= 4 && z <= 5;
                if (interior) {
                    fillColumn(primer, x, floorY + 1, floorY + 9, z, AIR);
                } else {
                    fillColumn(primer, x, floorY + 1, floorY + 9, z, p.brick);
                }
            }
        }
        // South entry gap (door-sized) so the shaft is reachable from the wing floor.
        fillBox(primer, 4, floorY + 1, 6, 5, floorY + 3, 6, AIR);
        // Wall-hugging ladder on the west interior column, facing EAST toward brick at x=3.
        fillColumn(primer, 4, floorY + 1, topY, 4, p.ladE);
        // Upper landing: pave 3 of the 4 shaft cells, leave the ladder cell open; rail the far side.
        set(primer, 5, topY, 4, p.carpet);
        set(primer, 4, topY, 5, p.carpet);
        set(primer, 5, topY, 5, p.carpet);
        set(primer, 3, topY, 4, p.brick);
        set(primer, 4, topY, 3, p.brick);
        set(primer, 3, topY + 1, 4, p.black);
        set(primer, 4, topY + 1, 3, p.black);
        // East exit onto the upper story: pave + clear so the landing connects to the floor.
        fillBox(primer, 6, topY, 4, 7, topY, 5, p.carpet);
        fillBox(primer, 6, topY + 1, 4, 7, topY + 4, 5, AIR);
        set(primer, 6, topY + 1, 3, p.black);
        set(primer, 6, topY + 1, 6, p.black);
        // Headroom above the landing and ladder exit.
        fillBox(primer, 4, topY + 1, 4, 5, topY + 4, 5, AIR);
        set(primer, 4, topY, 4, p.ladE);
    }

    /**
     * Kane Pixels Pitfalls landmark. A checkerboard grid of 3x3 wells drops from the story-5
     * lobby (Y=64) through a voided story 4 into an explorable brick basement (Y=44). One well
     * is a ladder well: its west row is solid brick full-height and an iron ladder hugs it, so
     * a fallen player can climb back out. The basement has brick corridors, crates and a secret
     * threshold door. Edge corridors guarantee the hall connects to neighbouring chunks
     * (suppressed on sides that open onto a hall void, where a balustrade guards the rim instead).
     */
    private void carvePitfalls(ChunkPrimer primer, int[][] arch, P p) {
        int top = BASE_Y + 5 * STORY_H;   // 64
        int bottom = BASE_Y + 3 * STORY_H; // 44

        // Clear the whole hall volume (basement air + voided story 4 + lobby air).
        fillBox(primer, 1, bottom + 1, 1, 14, top + 5, 14, AIR);

        // Basement floor + perimeter brick walls with door gaps.
        fillBox(primer, 1, bottom, 1, 14, bottom, 14, p.planks);
        for (int i = 1; i <= 14; i++) {
            fillColumn(primer, i, bottom + 1, bottom + 4, 1, p.brick);
            fillColumn(primer, i, bottom + 1, bottom + 4, 14, p.brick);
            fillColumn(primer, 1, bottom + 1, bottom + 4, i, p.brick);
            fillColumn(primer, 14, bottom + 1, bottom + 4, i, p.brick);
        }
        fillBox(primer, 7, bottom + 1, 1, 8, bottom + 3, 1, AIR);
        fillBox(primer, 7, bottom + 1, 14, 8, bottom + 3, 14, AIR);
        fillBox(primer, 1, bottom + 1, 7, 1, bottom + 3, 8, AIR);
        fillBox(primer, 14, bottom + 1, 7, 14, bottom + 3, 8, AIR);
        // Interior brick corridors forming four quadrant rooms with connecting gaps.
        for (int i = 2; i <= 13; i++) {
            if (i != 4 && i != 5 && i != 10 && i != 11) {
                fillColumn(primer, 7, bottom + 1, bottom + 3, i, p.brick);
                fillColumn(primer, i, bottom + 1, bottom + 3, 7, p.brick);
            }
        }
        // Embed glitch lights flush in solid brick wall runs (never in a door gap or floating).
        set(primer, 7, bottom + 2, 2, p.lightOn);
        set(primer, 2, bottom + 2, 7, p.lightOn);
        set(primer, 12, bottom + 2, 7, p.lightOff);
        set(primer, 7, bottom + 2, 12, p.lightOn);
        set(primer, 10, bottom + 1, 10, p.crate);
        set(primer, 4, bottom + 1, 10, p.crate);
        // Secret threshold door in the south-east quadrant, framed and reachable.
        fillBox(primer, 11, bottom, 11, 13, bottom, 13, p.planks);
        fillBox(primer, 11, bottom + 1, 11, 13, bottom + 3, 13, AIR);
        placeThreshold(primer, 12, bottom + 1, 12, 0);

        // Story-5 lobby grid floor: carpet everywhere except the four 3x3 wells.
        fillBox(primer, 1, top, 1, 14, top, 14, p.carpet);
        int[] centers = {4, 11};
        for (int px : centers) {
            for (int pz : centers) {
                fillBox(primer, px - 1, bottom + 1, pz - 1, px + 1, top, pz + 1, AIR);
            }
        }
        // Ladder well at (4,4): solid brick west row full-height, ladder hugging it.
        fillColumn(primer, 3, bottom + 1, top, 3, p.brick);
        fillColumn(primer, 3, bottom + 1, top, 4, p.brick);
        fillColumn(primer, 3, bottom + 1, top, 5, p.brick);
        fillColumn(primer, 4, bottom + 1, top, 4, p.ladE);
        // Pave the east row of the ladder well mouth so the top rung has a safe step.
        fillBox(primer, 5, top, 3, 5, top, 5, p.carpet);
        // Staggered catch ledges in the other wells: each 3x3 well gets three 1-wide stepping
        // ledges on alternating sides, so any fall breaks into <=6-block drops and a player can
        // walk the ledges down to the basement (or jump the 1-block gaps back up).
        int[][] otherWells = {{11, 4}, {4, 11}, {11, 11}};
        for (int w = 0; w < otherWells.length; w++) {
            int px = otherWells[w][0];
            int pz = otherWells[w][1];
            fillBox(primer, px - 1, bottom + 14, pz - 1, px + 1, bottom + 14, pz - 1, p.brick);
            fillBox(primer, px - 1, bottom + 9, pz + 1, px + 1, bottom + 9, pz + 1, p.brick);
            fillBox(primer, px - 1, bottom + 4, pz - 1, px + 1, bottom + 4, pz - 1, p.brick);
        }
        // Lobby ceiling lights (the real ceiling/plenum at top+6..9 survived the clear).
        set(primer, 7, top + 6, 7, p.lightOn);
        set(primer, 8, top + 6, 8, p.lightOn);
        set(primer, 2, top + 6, 2, p.lightOn);
        set(primer, 13, top + 6, 13, p.lightOn);
        // Edge corridors so the hall is never sealed by neighbouring chunk walls. A side whose
        // neighbour is a double-height hall void gets a balustrade instead of an open drop.
        boolean voidWest = arch[1][9] == A_HALL;   // world wx0-1, corridor z7..8
        boolean voidEast = arch[18][9] == A_HALL;  // world wx0+16
        boolean voidNorth = arch[9][1] == A_HALL;  // world wz0-1, corridor x7..8
        boolean voidSouth = arch[9][18] == A_HALL; // world wz0+16
        if (!voidWest) {
            fillBox(primer, 0, top + 1, 7, 0, top + 4, 8, AIR);
            set(primer, 0, top, 7, p.carpet);
            set(primer, 0, top, 8, p.carpet);
        } else {
            fillColumn(primer, 0, top + 1, top + STORY_H - 2, 7, p.balustrade);
            fillColumn(primer, 0, top + 1, top + STORY_H - 2, 8, p.balustrade);
        }
        if (!voidEast) {
            fillBox(primer, 15, top + 1, 7, 15, top + 4, 8, AIR);
            set(primer, 15, top, 7, p.carpet);
            set(primer, 15, top, 8, p.carpet);
        } else {
            fillColumn(primer, 15, top + 1, top + STORY_H - 2, 7, p.balustrade);
            fillColumn(primer, 15, top + 1, top + STORY_H - 2, 8, p.balustrade);
        }
        if (!voidNorth) {
            fillBox(primer, 7, top + 1, 0, 8, top + 4, 0, AIR);
            set(primer, 7, top, 0, p.carpet);
            set(primer, 8, top, 0, p.carpet);
        } else {
            fillBox(primer, 7, top + 1, 0, 8, top + STORY_H - 2, 0, p.balustrade);
        }
        if (!voidSouth) {
            fillBox(primer, 7, top + 1, 15, 8, top + 4, 15, AIR);
            set(primer, 7, top, 15, p.carpet);
            set(primer, 8, top, 15, p.carpet);
        } else {
            fillBox(primer, 7, top + 1, 15, 8, top + STORY_H - 2, 15, p.balustrade);
        }
    }

    /**
     * Origin spawn pocket: bright, dry, spacious carpet room at (8,65,8) with four-way
     * connectivity. The cross corridors are enforced world-coord-wide in paintStory so the
     * neighbouring chunks keep them open too.
     */
    private void sealSpawn(ChunkPrimer primer, P p) {
        int floorY = BASE_Y + 5 * STORY_H; // 64
        fillBox(primer, 4, floorY, 4, 12, floorY, 12, p.carpet);
        fillBox(primer, 4, floorY + 1, 4, 12, floorY + 5, 12, AIR);
        set(primer, 6, floorY + 6, 6, p.lightOn);
        set(primer, 10, floorY + 6, 6, p.lightOn);
        set(primer, 6, floorY + 6, 10, p.lightOn);
        set(primer, 10, floorY + 6, 10, p.lightOn);
        set(primer, 8, floorY + 6, 8, p.lightOn);
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
