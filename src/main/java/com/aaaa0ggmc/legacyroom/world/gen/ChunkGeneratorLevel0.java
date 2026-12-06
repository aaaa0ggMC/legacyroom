package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockMarchingSurface;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import com.aaaa0ggmc.legacyroom.world.gen.layout.MarchingField;
import com.aaaa0ggmc.legacyroom.world.gen.layout.VerticalConnectorPass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 0 — The Lobby. Two-pass organic yellow megastructure.
 *
 * Pass 1 paints 22 independent stories (Y=14..233, story 5 floor = Y=64) from a continuous
 * noise field: tightness, halls, decay and rare red rooms slide across many chunks with no
 * 16x16 grid. Pass 2 punches cross-story stairs, atria and the Kane Pixels Pitfalls landmark
 * only after every slab exists, so landings are never sealed. Pass 3 keeps the origin spawn
 * at Y=64 a solid, lit carpet pocket.
 */
public class ChunkGeneratorLevel0 extends ChunkGeneratorBackroomsBase {

    private static final int BASE_Y = 14;
    private static final int STORY_H = 10;
    private static final int STORIES = 22; // story 0..21; maxStory = 21; story 5 floor = Y=64
    private static final int MAX_STORY = STORIES - 1;
    private static final int CAP_Y = BASE_Y + STORIES * STORY_H; // 234

    public ChunkGeneratorLevel0(World world) {
        super(world, 0x10BB00L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState yellow = state(ModBlocks.YELLOW_WALLPAPER);
        IBlockState baseTrim = state(ModBlocks.YELLOW_WALLPAPER_BASE);
        IBlockState torn = state(ModBlocks.TORN_WALLPAPER);
        IBlockState red = state(ModBlocks.RED_WALLPAPER);
        IBlockState carpet = state(ModBlocks.DAMP_CARPET);
        IBlockState stain = state(ModBlocks.STAINED_CARPET);
        IBlockState tile = state(ModBlocks.CEILING_TILE);
        IBlockState brokenCeil = state(ModBlocks.BROKEN_CEILING);
        IBlockState black = state(ModBlocks.BLACK_PILLAR);
        IBlockState lightOn = ModBlocks.FLUORESCENT_LIGHT != null
                ? ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(0) : tile;
        IBlockState lightOff = ModBlocks.FLUORESCENT_LIGHT != null
                ? ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(1) : tile;
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState ladder = state(ModBlocks.IRON_LADDER);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState grate = state(ModBlocks.RUSTED_GRATE);
        IBlockState vent = state(ModBlocks.VENT_GRATE);
        IBlockState planks = Blocks.PLANKS.getDefaultState();
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);

        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;

        // Void seal only. ChunkPrimer starts empty; every other air cell stays unwritten.
        fillBox(primer, 0, 1, 0, 15, BASE_Y - 1, 15, concrete);
        fillBox(primer, 0, CAP_Y, 0, 15, CAP_Y + 2, 15, concrete);

        // Pass 1 — continuous noise field, one story at a time. No fixed fake stairs.
        for (int story = 0; story < STORIES; story++) {
            paintStory(primer, chunkX, chunkZ, wx0, wz0, story,
                    yellow, baseTrim, torn, red, carpet, stain, tile, brokenCeil,
                    black, lightOn, lightOff, crate, concrete, grate, vent);
        }

        // Pass 2 — vertical connectors & rare framed threshold doors after all stories exist.
        VerticalConnectorPass.Palette palette = new VerticalConnectorPass.Palette(
                carpet, carpet, yellow, baseTrim, black, lightOn, tile);
        for (int story = 0; story < STORIES - 1; story++) {
            if (VerticalConnectorPass.hasUpwardStairwell(seed, chunkX, chunkZ, story, MAX_STORY, 3)) {
                VerticalConnectorPass.carveStairwell(primer, seed, chunkX, chunkZ,
                        BASE_Y, STORY_H, story, MAX_STORY, false, palette);
            } else if (VerticalConnectorPass.hasAtrium(seed, chunkX, chunkZ, story, MAX_STORY, 4)) {
                VerticalConnectorPass.carveAtrium(primer, seed, chunkX, chunkZ,
                        BASE_Y, STORY_H, story, MAX_STORY, palette);
            }
            // Rare framed threshold exit alcove (~1 per 121 chunks on every 3rd story)
            if ((story % 3 == 2) && isLandmarkChunk(seed, chunkX, chunkZ, 11, 109 + story)
                    && !(chunkX == 0 && chunkZ == 0)) {
                int floorY = BASE_Y + story * STORY_H;
                boolean redZone = BackroomsNoiseField.noise3d(seed ^ 0x8ED00L,
                        (wx0 + 8) * 0.008, story * 0.35, (wz0 + 8) * 0.008) > 0.72;
                carveExitAlcove(primer, floorY, carpet, black, redZone ? 1 : 0);
            }
        }

        // Kane Pixels "Pitfalls": main lobby (story 5) drops two stories into a fake house.
        if (isLandmarkChunk(seed, chunkX, chunkZ, 9, 101) && !(chunkX == 0 && chunkZ == 0)) {
            carvePitfalls(primer, carpet, yellow, tile, planks, brick, crate, ladder);
        }

        // Pass 3 — origin spawn is always a bright, solid pocket on Y=64.
        if (chunkX == 0 && chunkZ == 0) {
            sealSpawn(primer, carpet, tile, lightOn);
        }
    }

    private void paintStory(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0, int story,
                            IBlockState yellow, IBlockState baseTrim, IBlockState torn, IBlockState red,
                            IBlockState carpet, IBlockState stain, IBlockState tile, IBlockState brokenCeil,
                            IBlockState black, IBlockState lightOn, IBlockState lightOff,
                            IBlockState crate, IBlockState concrete, IBlockState grate, IBlockState vent) {
        int floorY = BASE_Y + story * STORY_H;
        long storySeed = seed ^ (story * 0x9E3779B97F4A7C15L);
        double[][] openness = new double[16][16];
        double[][] decay = new double[16][16];
        boolean[][] redRoom = new boolean[16][16];

        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                openness[lx][lz] = sampleOpenness(storySeed, story, wx, wz);
                decay[lx][lz] = BackroomsNoiseField.warpedFbm2d(storySeed ^ 0xDEC41L, wx, wz, 0.025, 0.4);
                redRoom[lx][lz] = BackroomsNoiseField.noise3d(seed ^ 0x8ED00L,
                        wx * 0.008, story * 0.35, wz * 0.008) > 0.80;
            }
        }

        // Uniform architectural ceiling elevation (floorY + 6) with solid structural plenum above
        // and neat, orthogonal 2-high maintenance air ducts every 24 blocks instead of a messy jagged crawlspace.
        int cy = floorY + 6;
        int ductShift = (int) Math.floorMod(story * 7L, 24L);

        for (int lx = 0; lx < 16; lx++) {
            int wx = wx0 + lx;
            int dx = Math.floorMod(wx + ductShift, 24);
            for (int lz = 0; lz < 16; lz++) {
                int wz = wz0 + lz;
                int dz = Math.floorMod(wz + ductShift, 24);
                double open = openness[lx][lz];
                double rot = decay[lx][lz];
                boolean redHere = redRoom[lx][lz];
                boolean wall = BackroomsNoiseField.isIrregularWall(storySeed, wx, wz, open);
                boolean pillar = !wall && BackroomsNoiseField.isIrregularPillar(storySeed, wx, wz, open);

                set(primer, lx, floorY, lz, floorOf(storySeed, wx, wz));

                // Clean structural slab above ceiling (floorY+7..floorY+9), with tidy maintenance ducts
                boolean inDuct = (dx >= 10 && dx <= 12) || (dz >= 10 && dz <= 12);
                if (inDuct) {
                    set(primer, lx, floorY + 7, lz, grate);
                    // floorY+8..floorY+9 remain clean 2-high air duct corridor under next story's floor
                } else {
                    set(primer, lx, floorY + 7, lz, concrete);
                    set(primer, lx, floorY + 8, lz, concrete);
                    set(primer, lx, floorY + 9, lz, concrete);
                }

                paintCeiling(primer, storySeed, wx, wz, lx, lz, floorY, cy, rot, redHere, inDuct,
                        tile, brokenCeil, vent, lightOn, lightOff);
                if (wall || pillar) {
                    boolean wallX = BackroomsNoiseField.isIrregularWall(storySeed, wx - 1, wz, open)
                            || BackroomsNoiseField.isIrregularWall(storySeed, wx + 1, wz, open);
                    boolean wallZ = BackroomsNoiseField.isIrregularWall(storySeed, wx, wz - 1, open)
                            || BackroomsNoiseField.isIrregularWall(storySeed, wx, wz + 1, open);
                    boolean alongZ = !wallX && wallZ;
                    paintColumn(primer, storySeed, wx, wz, lx, lz, floorY, cy, redHere, pillar, alongZ,
                            baseTrim, black);
                } else {
                    maybeAccent(primer, storySeed, chunkX, chunkZ, wx, wz, lx, lz, floorY, cy,
                            open, rot, redHere, black, crate);
                }
            }
        }
    }

    /**
     * Continuous openness in [0, 1]. noise3d gives neighbouring stories a faint large-scale echo
     * without copying their floor plan; warped FBM breaks any leftover axis alignment.
     */
    private static double sampleOpenness(long storySeed, int story, int wx, int wz) {
        double vertical = BackroomsNoiseField.noise3d(storySeed ^ 0x09E400L, wx * 0.015, story * 0.45, wz * 0.015);
        double planar = BackroomsNoiseField.warpedFbm2d(storySeed ^ 0x09E401L, wx, wz, 0.018, 0.55);
        double mixed = vertical * 0.42 + planar * 0.58;
        if (mixed < 0.0) {
            return 0.0;
        }
        return mixed > 1.0 ? 1.0 : mixed;
    }

    private static IBlockState floorOf(long storySeed, int wx, int wz) {
        int mask = MarchingField.horizontalMask(storySeed ^ 0x57A1L, wx, wz, 0.560, 0.032, 0.15);
        return BlockMarchingSurface.withMask(ModBlocks.DAMP_CARPET, mask);
    }

    private void paintCeiling(ChunkPrimer primer, long storySeed, int wx, int wz, int lx, int lz,
                              int floorY, int ceilY, double decay, boolean red, boolean inDuct,
                              IBlockState tile, IBlockState brokenCeil, IBlockState vent,
                              IBlockState lightOn, IBlockState lightOff) {
        if (inDuct && (Math.floorMod(wx, 12) == 11 && Math.floorMod(wz, 12) == 11)) {
            set(primer, lx, ceilY, lz, vent);
            return;
        }
        IBlockState lamp = lampAt(storySeed, wx, wz, decay, red, tile, lightOn, lightOff);
        if (lamp != null) {
            set(primer, lx, ceilY, lz, lamp);
        } else {
            int cmask = MarchingField.horizontalMask(storySeed ^ 0xCE17L, wx, wz, 0.575, 0.030, 0.16);
            if (cmask == 15 && decay > 0.78 && BackroomsNoiseField.unit2(storySeed ^ 0x70A1L, wx, wz) > 0.80) {
                set(primer, lx, ceilY, lz, brokenCeil);
            } else {
                set(primer, lx, ceilY, lz, BlockMarchingSurface.withMask(ModBlocks.CEILING_TILE, cmask));
            }
        }
    }

    /**
     * Irregular embedded fluorescent boards. Cell size is 5x7 or 6x9 (neither divides 16 evenly)
     * and each board is a 1x2, 1x3 or 2x2 plate offset inside its cell. Dead rate rises with decay.
     * Meta 0 is lit; meta 1 is dark. Returns null when this column is ordinary tile.
     */
    private static IBlockState lampAt(long storySeed, int wx, int wz, double decay, boolean red,
                                      IBlockState tile, IBlockState lightOn, IBlockState lightOff) {
        boolean wide = BackroomsNoiseField.value2d(storySeed ^ 0xF101L, wx * 0.02, wz * 0.02) > 0.46;
        int stepX = wide ? 6 : 5;
        int stepZ = wide ? 9 : 7;
        int cx = Math.floorDiv(wx, stepX);
        int cz = Math.floorDiv(wz, stepZ);
        long cell = BackroomsNoiseField.hash2(storySeed ^ 0xF100L, cx, cz);
        int form = (int) (cell & 3L); // 0 = 1x2, 1 = 1x3, 2 = 2x2, 3 = skip
        if (form == 3) {
            return null;
        }
        int spanX = form == 2 ? 2 : 1;
        int spanZ = form == 0 ? 2 : (form == 1 ? 3 : 2);
        int ox = 1 + (int) Math.floorMod(cell >>> 4, (long) Math.max(1, stepX - spanX - 1));
        int oz = 1 + (int) Math.floorMod(cell >>> 12, (long) Math.max(1, stepZ - spanZ - 1));
        int localX = Math.floorMod(wx, stepX);
        int localZ = Math.floorMod(wz, stepZ);
        // One representative column per board. Painting every cell of a 1x2/2x2 plate
        // would stack lights and look like a mechanical grid.
        if (localX != ox || localZ != oz) {
            return null;
        }

        double dead = 0.17 + decay * 0.38;
        if (red) {
            dead += 0.12;
        }
        if (dead > 0.72) {
            dead = 0.72;
        }
        double roll = BackroomsNoiseField.unit2(storySeed ^ 0xF109L, wx, wz);
        if (roll < dead * 0.35) {
            return null;
        }
        if (roll < dead) {
            return lightOff;
        }
        // Decay darkens whole neighbourhoods without turning every panel into a random flicker.
        if (decay > 0.62 && BackroomsNoiseField.value2d(storySeed ^ 0xF10AL, wx * 0.06, wz * 0.06) > 0.66) {
            return lightOff;
        }
        return lightOn;
    }

    private void paintColumn(ChunkPrimer primer, long storySeed, int wx, int wz, int lx, int lz,
                             int floorY, int ceilY, boolean red, boolean pillar, boolean alongZ,
                             IBlockState baseTrim, IBlockState black) {
        if (pillar && BackroomsNoiseField.unit2(storySeed ^ 0xB1A1L, wx, wz) < 0.04
                && lx >= 1 && lx <= 14 && lz >= 1 && lz <= 14) {
            fillColumn(primer, lx, floorY + 1, floorY + 4, lz, black);
            set(primer, lx, floorY + 4, lz, black);
            return;
        }
        net.minecraft.block.Block wallBlock = red ? ModBlocks.RED_WALLPAPER : ModBlocks.YELLOW_WALLPAPER;
        int top = Math.min(ceilY - 1, floorY + STORY_H - 2);
        int startY = red ? floorY + 1 : floorY + 2;
        if (!red) {
            set(primer, lx, floorY + 1, lz, baseTrim);
        }
        for (int y = startY; y <= top; y++) {
            int mask = MarchingField.wallMask(storySeed ^ 0x70A0L, wx, y, wz, alongZ, floorY, ceilY, 0.645);
            set(primer, lx, y, lz, BlockMarchingSurface.withMask(wallBlock, mask));
        }
        if (pillar && !red) {
            set(primer, lx, top, lz, baseTrim);
        }
    }

    /**
     * Sparse, hash-placed props. Coordinates come from world hashes, never a per-chunk fixed slot,
     * and only open floor (not walls or pillars) can host them.
     */
    private void maybeAccent(ChunkPrimer primer, long storySeed, int chunkX, int chunkZ,
                             int wx, int wz, int lx, int lz, int floorY, int ceilY,
                             double openness, double decay, boolean red,
                             IBlockState black, IBlockState crate) {
        if (chunkX == 0 && chunkZ == 0 && lx >= 4 && lx <= 12 && lz >= 4 && lz <= 12) {
            return;
        }
        long h = BackroomsNoiseField.hash2(storySeed ^ 0xACC1L, wx, wz);
        double roll = (h & 0xFFFFFFL) / (double) 0x1000000L;

        if (openness >= 0.68 && roll < 0.00055 && lx >= 2 && lx <= 13 && lz >= 2 && lz <= 13) {
            // Isolated Kane doorway: two black jambs and a lintel, only if both feet are free.
            int other = lx + 3 <= 15 ? lx + 3 : lx - 3;
            if (other >= 0 && !BackroomsNoiseField.isIrregularWall(storySeed, wx + (other - lx), wz, openness)
                    && !BackroomsNoiseField.isIrregularPillar(storySeed, wx + (other - lx), wz, openness)) {
                fillColumn(primer, lx, floorY + 1, floorY + 3, lz, black);
                fillColumn(primer, other, floorY + 1, floorY + 3, lz, black);
                set(primer, lx, floorY + 4, lz, black);
                set(primer, other, floorY + 4, lz, black);
                if (other > lx) {
                    set(primer, lx + 1, floorY + 4, lz, black);
                    set(primer, lx + 2, floorY + 4, lz, black);
                }
            }
            return;
        }

        if (roll > 0.9992 && decay > 0.28) {
            set(primer, lx, floorY + 1, lz, crate);
        }
    }

    /**
     * Rare framed threshold doorway alcove carved in pass 2 with clear approach and overhead exit sign.
     */
    private void carveExitAlcove(ChunkPrimer primer, int floorY, IBlockState carpet, IBlockState frame, int mode) {
        fillBox(primer, 6, floorY, 6, 10, floorY, 10, carpet);
        fillBox(primer, 6, floorY + 1, 6, 10, floorY + 5, 10, AIR);
        fillColumn(primer, 7, floorY + 1, floorY + 4, 8, frame);
        fillColumn(primer, 9, floorY + 1, floorY + 4, 8, frame);
        set(primer, 8, floorY + 4, 8, frame);
        placeThreshold(primer, 8, floorY + 1, 8, mode);
    }

    /**
     * Cross-story pit landmark, carved in pass 2 so the stories below cannot refill the shaft.
     * Four 3x3 wells drop from story 5 (Y=64) through story 4 onto the fake house at story 3.
     */
    private void carvePitfalls(ChunkPrimer primer, IBlockState carpet, IBlockState yellow,
                               IBlockState tile, IBlockState planks, IBlockState brick,
                               IBlockState crate, IBlockState ladder) {
        int top = BASE_Y + 5 * STORY_H;
        int bottom = BASE_Y + 3 * STORY_H;
        fillBox(primer, 1, top, 1, 14, top, 14, carpet);
        fillBox(primer, 1, top + 1, 1, 14, top + 5, 14, AIR);
        fillBox(primer, 1, top + 6, 1, 14, top + 6, 14, tile);

        int[] centers = {4, 11};
        for (int px : centers) {
            for (int pz : centers) {
                fillBox(primer, px - 1, bottom + 1, pz - 1, px + 1, top, pz + 1, AIR);
            }
        }

        fillBox(primer, 1, bottom, 1, 14, bottom, 14, planks);
        fillBox(primer, 1, bottom + 1, 1, 14, bottom + 5, 14, AIR);
        for (int i = 1; i <= 14; i++) {
            fillColumn(primer, i, bottom + 1, bottom + 4, 1, brick);
            fillColumn(primer, i, bottom + 1, bottom + 4, 14, brick);
            fillColumn(primer, 1, bottom + 1, bottom + 4, i, brick);
            fillColumn(primer, 14, bottom + 1, bottom + 4, i, brick);
        }
        // Door-sized gap in the fake house, plus a climb back out of the nearest well.
        fillBox(primer, 7, bottom + 1, 1, 8, bottom + 3, 1, AIR);
        fillColumn(primer, 3, bottom + 1, top, 3, ladder);
        set(primer, 8, bottom + 1, 8, crate);
        placeThreshold(primer, 12, bottom + 1, 8, 0);
        fillColumn(primer, 2, top + 1, top + 4, 2, yellow);
        fillColumn(primer, 13, top + 1, top + 4, 13, yellow);
    }

    private void sealSpawn(ChunkPrimer primer, IBlockState carpet, IBlockState tile, IBlockState lightOn) {
        int floorY = BASE_Y + 5 * STORY_H; // 64
        fillBox(primer, 5, floorY, 5, 11, floorY, 11, carpet);
        fillBox(primer, 5, floorY + 1, 5, 11, floorY + 5, 11, AIR);
        fillBox(primer, 5, floorY + 6, 5, 11, floorY + 6, 11, tile);
        set(primer, 6, floorY + 6, 6, lightOn);
        set(primer, 10, floorY + 6, 10, lightOn);
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
