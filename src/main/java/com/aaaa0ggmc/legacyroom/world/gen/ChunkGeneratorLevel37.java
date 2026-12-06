package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 37 — Poolrooms as a true vertical water stack.
 * Abyss wells (Y=12..53) climb into five indoor halls (Y=54, 66, 78, 90, 102)
 * and break through into an uneven open rooftop of infinity pools.
 * Spawn (8, 66, 8) is always a dry white-tile shore with three blocks of air.
 */
public class ChunkGeneratorLevel37 extends ChunkGeneratorBackroomsBase {

    private static final int ABYSS_FLOOR = 12;
    private static final int ABYSS_TOP = 53;
    private static final int HALL_BASE = 54;
    private static final int STORY_H = 12;
    private static final int HALLS = 5;
    private static final int ROOF_START = 114;
    private static final int ROOF_CAP = 152;
    private static final int[] ROOF_LEVELS = {116, 122, 128, 134, 140, 146};

    public ChunkGeneratorLevel37(World world) {
        super(world, 0x370001L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long s = seed;
        int bx = chunkX * 16;
        int bz = chunkZ * 16;
        IBlockState white = state(ModBlocks.POOL_TILE_WHITE);
        IBlockState cyan = state(ModBlocks.POOL_TILE_CYAN);
        IBlockState mosaic = state(ModBlocks.POOL_TILE_MOSAIC);
        IBlockState deep = state(ModBlocks.POOL_TILE_DEEP);
        IBlockState dark = state(ModBlocks.DARK_POOL_TILE);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);
        IBlockState pillar = state(ModBlocks.TILE_PILLAR);
        IBlockState ladder = state(ModBlocks.POOL_LADDER);
        IBlockState drain = state(ModBlocks.POOL_DRAIN);
        IBlockState water = WATER;

        fillBox(primer, 0, 1, 0, 15, ABYSS_FLOOR - 1, 15, dark);
        abyss(primer, bx, bz, dark, deep, white, ladder, drain, water, s);
        for (int hall = 0; hall < HALLS; hall++) {
            int floorY = HALL_BASE + hall * STORY_H;
            hall(primer, bx, bz, floorY, hall, white, cyan, mosaic, deep, dark, pillar, glass, ladder, drain, water, s);
        }
        roof(primer, bx, bz, white, cyan, mosaic, pillar, glass, drain, water, s);
        shafts(primer, bx, bz, white, pillar, ladder, water, s);
        if (isLandmarkChunk(s, chunkX, chunkZ, 7, 370)) {
            sanctuary(primer, white, mosaic, deep, glass, pillar, drain, ladder, water);
        }
        spawnPad(primer, white);
    }

    /** Sealed dark culverts and giant flooded wells. Ladders continue into the first hall. */
    private void abyss(ChunkPrimer primer, int bx, int bz, IBlockState dark, IBlockState deep, IBlockState white,
                       IBlockState ladder, IBlockState drain, IBlockState water, long s) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                double n = fbm2d(s ^ 0x37E0L, wx * 0.07, wz * 0.07);
                boolean culvert = Math.abs(Math.floorMod(wz, 11) - 5) <= 1
                        || Math.abs(Math.floorMod(wx + 4, 13) - 6) <= 1;
                boolean well = inWell(wx, wz, s);
                if (well) {
                    set(primer, lx, ABYSS_FLOOR, lz, n > 0.55 ? drain : deep);
                    for (int y = ABYSS_FLOOR + 1; y <= ABYSS_TOP; y++) {
                        set(primer, lx, y, lz, water);
                    }
                } else if (culvert) {
                    fillColumn(primer, lx, ABYSS_FLOOR, ABYSS_FLOOR + 1, lz, dark);
                    set(primer, lx, ABYSS_FLOOR + 2, lz, water);
                    set(primer, lx, ABYSS_FLOOR + 3, lz, water);
                    for (int y = ABYSS_FLOOR + 4; y <= ABYSS_TOP - 1; y++) {
                        set(primer, lx, y, lz, AIR);
                    }
                    set(primer, lx, ABYSS_TOP, lz, dark);
                } else {
                    fillColumn(primer, lx, ABYSS_FLOOR, ABYSS_TOP, lz, n > 0.62 ? deep : dark);
                }
            }
        }
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                if (!ladderHere(wx, wz, s) && !wellRim(wx, wz, s)) {
                    continue;
                }
                int top = ladderHere(wx, wz, s) ? HALL_BASE + 4 : ABYSS_TOP + 1;
                fillColumn(primer, lx, ABYSS_FLOOR + 1, top, lz, ladder);
                set(primer, lx, ABYSS_FLOOR, lz, dark);
            }
        }
        if (isLandmarkChunk(s, bx >> 4, bz >> 4, 11, 371)) {
            placeThreshold(primer, 8, ABYSS_FLOOR + 4, 4, 1);
            set(primer, 8, ABYSS_FLOOR + 3, 4, dark);
            set(primer, 7, ABYSS_FLOOR + 4, 4, AIR);
            set(primer, 9, ABYSS_FLOOR + 4, 4, AIR);
        }
    }

    /**
     * One indoor water hall. floorY is the walk/pool rim; water sits one above it.
     * Hall 0 is the spawn hall (floor at 66).
     */
    private void hall(ChunkPrimer primer, int bx, int bz, int floorY, int hall, IBlockState white, IBlockState cyan,
                      IBlockState mosaic, IBlockState deep, IBlockState dark, IBlockState pillar, IBlockState glass,
                      IBlockState ladder, IBlockState drain, IBlockState water, long s) {
        int waterY = floorY + 1;
        int ceilY = floorY + STORY_H - 1;
        long hs = s ^ (hall * 0x9E3779B97F4A7C15L);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                int zone = macroZone(hs, wx, wz, 84, 5);
                boolean stair = stairCell(wx, wz, s);
                boolean shaft = lightWell(wx, wz, s);
                boolean col = columnCell(wx, wz, hall);
                if (stair) {
                    stairColumn(primer, lx, lz, wx, wz, floorY, white);
                    continue;
                }
                if (shaft) {
                    set(primer, lx, floorY, lz, white);
                    set(primer, lx, waterY, lz, water);
                    air(primer, lx, waterY + 1, ceilY, lz);
                    if ((wx + wz) % 5 == 0) {
                        set(primer, lx, floorY, lz, drain);
                    }
                    continue;
                }
                if (zone == 1) {
                    terraceColumn(primer, lx, lz, wx, wz, floorY, white, cyan, mosaic, water, hs);
                } else if (zone == 2) {
                    rotundaColumn(primer, lx, lz, wx, wz, floorY, white, cyan, mosaic, pillar, water, hs);
                } else if (zone == 3) {
                    tunnelColumn(primer, lx, lz, wx, wz, floorY, white, cyan, mosaic, water, hs);
                } else if (zone == 4) {
                    deepColumn(primer, lx, lz, wx, wz, floorY, dark, deep, white, drain, water, hs);
                } else {
                    arcadeColumn(primer, lx, lz, wx, wz, floorY, white, cyan, mosaic, pillar, water, hs);
                }
                if (col && zone != 3) {
                    fillColumn(primer, lx, waterY + 1, ceilY - 1, lz, pillar);
                    set(primer, lx, floorY, lz, white);
                    set(primer, lx, waterY, lz, white);
                }
                if (hall == HALLS - 1) {
                    boolean sky = fbm2d(hs ^ 0x37A2L, wx * 0.06, wz * 0.06) > 0.42 && !col;
                    set(primer, lx, ceilY, lz, sky ? glass : white);
                } else if (!col && Math.floorMod(wx, 7) == 2 && Math.floorMod(wz, 9) == 4) {
                    set(primer, lx, ceilY, lz, state(ModBlocks.FLUORESCENT_LIGHT));
                }
            }
        }
        linkHall(primer, bx, bz, floorY, white, hs);
        if ((hash2d(hs, bx >> 4, bz >> 4) & 7L) == 1L) {
            carveArchX(primer, 0, 8, waterY + 1, waterY + 4, 1, white);
            carveArchX(primer, 15, 8, waterY + 1, waterY + 4, 1, white);
            carveArchZ(primer, 8, 0, waterY + 1, waterY + 4, 1, white);
            carveArchZ(primer, 8, 15, waterY + 1, waterY + 4, 1, white);
        }
    }

    private void arcadeColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, IBlockState white,
                              IBlockState cyan, IBlockState mosaic, IBlockState pillar, IBlockState water, long s) {
        double pool = fbm2d(s ^ 0x37A0L, wx * 0.085, wz * 0.085);
        double path = fbm2d(s ^ 0x37A1L, wx * 0.11 + 9.0, wz * 0.11);
        boolean walk = path > 0.62 || (Math.floorMod(wx + wz / 3, 11) == 0 && path > 0.42);
        int waterY = floorY + 1;
        int ceilY = floorY + STORY_H - 1;
        fillColumn(primer, lx, floorY - 2, floorY, lz, walk ? white : (pool > 0.48 ? mosaic : cyan));
        set(primer, lx, waterY, lz, walk ? white : (pool > 0.34 ? water : AIR));
        air(primer, lx, waterY + 1, ceilY - 1, lz);
        if (Math.floorMod(wx, 13) == 6 && Math.floorMod(wz, 17) == 3 && !walk) {
            set(primer, lx, waterY + 2, lz, state(ModBlocks.FLUORESCENT_LIGHT));
        }
    }

    private void terraceColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, IBlockState white,
                               IBlockState cyan, IBlockState mosaic, IBlockState water, long s) {
        double n = fbm2d(s ^ 0x37B0L, wx * 0.055, wz * 0.055);
        int rise = n < 0.28 ? 0 : n < 0.48 ? 1 : n < 0.68 ? 2 : 3;
        int step = floorY + rise;
        int waterY = step + 1;
        int ceilY = floorY + STORY_H - 1;
        boolean stair = Math.floorMod(wx, 8) == 1 && Math.floorMod(wz + 3, 9) < 4;
        fillColumn(primer, lx, floorY - 2, step, lz, stair ? white : (n > 0.55 ? mosaic : cyan));
        air(primer, lx, step + 1, ceilY - 1, lz);
        if (!stair && waterY < ceilY - 1) {
            set(primer, lx, waterY, lz, water);
        }
        if (Math.floorMod(wx, 14) == 5 && Math.floorMod(wz, 10) == 2) {
            set(primer, lx, Math.min(ceilY - 2, floorY + 5), lz, AIR);
            set(primer, lx, Math.min(ceilY - 1, floorY + 6), lz, AIR);
        }
    }

    private void rotundaColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, IBlockState white,
                               IBlockState cyan, IBlockState mosaic, IBlockState pillar, IBlockState water, long s) {
        int cellX = Math.floorDiv(wx, 18);
        int cellZ = Math.floorDiv(wz, 18);
        long h = hash2d(s ^ 0x37C0L, cellX, cellZ);
        double dx = wx - ((cellX + 0.5) * 18.0 + ((h & 7L) - 3));
        double dz = wz - ((cellZ + 0.5) * 18.0 + (((h >>> 4) & 7L) - 3));
        double dist = Math.sqrt(dx * dx + dz * dz);
        boolean ring = dist > 4.2 && dist < 6.4 && Math.floorMod((int) Math.round(Math.atan2(dz, dx) * 6.0), 2) == 0;
        boolean island = dist < 2.4;
        boolean bridge = (Math.abs(dx) < 1.2 && Math.abs(dz) < 8.5 || Math.abs(dz) < 1.2 && Math.abs(dx) < 8.5)
                && dist > 2.2 && dist < 9.0;
        int waterY = floorY + 1;
        int ceilY = floorY + STORY_H - 1;
        fillColumn(primer, lx, floorY - 3, floorY, lz, island || bridge || ring ? white : (dist < 5.0 ? mosaic : cyan));
        if (island || bridge || ring) {
            set(primer, lx, waterY, lz, white);
            if (bridge) {
                set(primer, lx, waterY + 1, lz, white);
            }
        } else {
            set(primer, lx, waterY, lz, water);
            set(primer, lx, waterY + 1, lz, water);
            set(primer, lx, waterY + 2, lz, water);
        }
        air(primer, lx, island || bridge ? waterY + 2 : waterY + 3, ceilY - 1, lz);
        if (ring) {
            fillColumn(primer, lx, waterY + 1, ceilY - 2, lz, pillar);
        }
    }

    private void tunnelColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, IBlockState white,
                              IBlockState cyan, IBlockState mosaic, IBlockState water, long s) {
        double n = fbm2d(s ^ 0x37D0L, wx * 0.13, wz * 0.13);
        double bend = valueNoise2d(s ^ 0x37D1L, wx * 0.08, wz * 0.04);
        boolean channel = (n > 0.38 && n < 0.78) || (Math.abs(Math.floorMod(wz, 7) - 3) <= 1 && bend > 0.35);
        int waterY = floorY + 1;
        int ceilY = floorY + STORY_H - 1;
        boolean open = fbm2d(s ^ 0x37D2L, wx * 0.05, wz * 0.05) > 0.72;
        if (!channel) {
            fillColumn(primer, lx, floorY - 2, ceilY, lz, white);
            return;
        }
        fillColumn(primer, lx, floorY - 2, floorY, lz, n > 0.6 ? mosaic : cyan);
        set(primer, lx, waterY, lz, water);
        set(primer, lx, waterY + 1, lz, water);
        int archTop = open ? ceilY - 2 : waterY + 3;
        air(primer, lx, waterY + 2, archTop, lz);
        if (!open) {
            fillColumn(primer, lx, archTop + 1, ceilY, lz, white);
        }
        if (chance(s, wx, wz, 38, 0.06f)) {
            set(primer, lx, waterY + 2, lz, state(ModBlocks.FLUORESCENT_LIGHT));
        }
    }

    private void deepColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, IBlockState dark,
                            IBlockState deep, IBlockState white, IBlockState drain, IBlockState water, long s) {
        double n = fbm2d(s ^ 0x37E1L, wx * 0.07, wz * 0.07);
        boolean rim = n < 0.28 || Math.floorMod(wx, 16) < 2 || Math.floorMod(wz, 16) > 13;
        int waterY = floorY + 1;
        int ceilY = floorY + STORY_H - 1;
        if (rim) {
            fillColumn(primer, lx, floorY - 2, waterY, lz, dark);
            air(primer, lx, waterY + 1, ceilY - 1, lz);
            set(primer, lx, ceilY, lz, dark);
            return;
        }
        fillColumn(primer, lx, floorY - 4, floorY - 1, lz, n > 0.6 ? deep : dark);
        if (Math.floorMod(wx, 7) == 3 && Math.floorMod(wz, 7) == 5) {
            set(primer, lx, floorY - 1, lz, drain);
        }
        for (int y = floorY; y <= waterY + 2; y++) {
            set(primer, lx, y, lz, water);
        }
        air(primer, lx, waterY + 3, ceilY - 1, lz);
        set(primer, lx, ceilY, lz, dark);
    }

    /** Dry mouths so neighbouring halls always meet. */
    private void linkHall(ChunkPrimer primer, int bx, int bz, int floorY, IBlockState white, long s) {
        int waterY = floorY + 1;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                if (!linkWalk(wx, wz, s)) {
                    continue;
                }
                set(primer, lx, floorY, lz, white);
                set(primer, lx, waterY, lz, white);
                air(primer, lx, waterY + 1, waterY + 3, lz);
            }
        }
    }

    /**
     * Open rooftop terraces. Height is chosen per 32x32 plot, then nudged inside
     * 16x16 so neighbouring pools step rather than form one flat sheet.
     */
    private void roof(ChunkPrimer primer, int bx, int bz, IBlockState white, IBlockState cyan, IBlockState mosaic,
                      IBlockState pillar, IBlockState glass, IBlockState drain, IBlockState water, long s) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                int deck = roofDeck(wx, wz, s);
                int lip = deck + 1;
                boolean bridge = roofBridge(wx, wz, s);
                boolean roman = romanArch(wx, wz, s);
                boolean dive = diveBoard(wx, wz, s);
                if (bridge) {
                    int by = bridgeY(wx, wz, s);
                    fillColumn(primer, lx, ROOF_START, by, lz, white);
                    air(primer, lx, by + 1, ROOF_CAP, lz);
                    continue;
                }
                fillColumn(primer, lx, ROOF_START, deck, lz, deckKind(wx, wz, deck, white, cyan, mosaic));
                boolean edge = isInfinityEdge(wx, wz, s, deck);
                if (edge) {
                    set(primer, lx, lip, lz, water);
                    spill(primer, lx, lz, wx, wz, lip, water, s);
                } else if (roman) {
                    set(primer, lx, lip, lz, white);
                    fillColumn(primer, lx, lip + 1, Math.min(ROOF_CAP, lip + 6), lz, pillar);
                    if (Math.floorMod(wx, 5) == 2) {
                        set(primer, lx, lip + 6, lz, white);
                    }
                } else if (dive) {
                    set(primer, lx, lip, lz, white);
                    set(primer, lx, lip + 1, lz, white);
                    set(primer, lx, lip + 2, lz, white);
                } else {
                    boolean pool = fbm2d(s ^ 0x37AAL, wx * 0.09, wz * 0.09) > 0.38;
                    set(primer, lx, lip, lz, pool ? water : white);
                    air(primer, lx, lip + 1, ROOF_CAP, lz);
                }
                if (Math.floorMod(wx, 17) == 8 && Math.floorMod(wz, 19) == 4) {
                    set(primer, lx, deck, lz, drain);
                }
            }
        }
        roofStairs(primer, bx, bz, white, s);
        if (isLandmarkChunk(s, bx >> 4, bz >> 4, 11, 372)) {
            int dx = 4 + (hashInt(s, bx, bz) % 7);
            int dz = 4 + (hashInt(s ^ 3L, bx, bz) % 7);
            int deck = roofDeck(bx + dx, bz + dz, s);
            placeThreshold(primer, dx, deck + 2, dz, (hash2d(s, bx, bz) & 1L) == 0L ? 2 : 1);
            set(primer, dx, deck + 1, dz, white);
            set(primer, dx, deck + 2, dz - 1, AIR);
            set(primer, dx, deck + 3, dz - 1, AIR);
        }
        if (chance(s, bx >> 4, bz >> 4, 43, 0.25f)) {
            set(primer, 5, ROOF_START, 5, glass);
            set(primer, 6, ROOF_START, 5, glass);
        }
    }

    /** Stair runs and stainless ladders that punch every hall and the roof. */
    private void shafts(ChunkPrimer primer, int bx, int bz, IBlockState white, IBlockState pillar,
                        IBlockState ladder, IBlockState water, long s) {
        for (int lx = 1; lx < 15; lx++) {
            for (int lz = 1; lz < 15; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                if (ladderHere(wx, wz, s)) {
                    fillColumn(primer, lx, ABYSS_FLOOR + 1, ROOF_START + 2, lz, ladder);
                    set(primer, lx, ABYSS_FLOOR, lz, state(ModBlocks.DARK_POOL_TILE));
                }
                if (!lightWell(wx, wz, s)) {
                    continue;
                }
                air(primer, lx, HALL_BASE + 2, ROOF_START - 1, lz);
                set(primer, lx, HALL_BASE, lz, white);
                for (int hall = 0; hall < HALLS; hall++) {
                    int waterY = HALL_BASE + hall * STORY_H + 1;
                    set(primer, lx, waterY, lz, water);
                }
                if ((wx & 1) == 0 && (wz & 1) == 0) {
                    fillColumn(primer, lx, HALL_BASE + 2, ROOF_START - 2, lz, water);
                }
            }
        }
    }

    private void stairColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, IBlockState white) {
        int waterY = floorY + 1;
        int ceilY = floorY + STORY_H - 1;
        int phase = Math.floorMod(wx + wz, STORY_H);
        int stepTop = floorY + phase;
        if (stepTop > ceilY - 2) {
            stepTop = ceilY - 2;
        }
        fillColumn(primer, lx, floorY - 1, stepTop, lz, white);
        air(primer, lx, stepTop + 1, ceilY, lz);
        if (phase == 0) {
            set(primer, lx, waterY, lz, AIR);
        }
    }

    private void roofStairs(ChunkPrimer primer, int bx, int bz, IBlockState white, long s) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                if (!roofStair(wx, wz, s)) {
                    continue;
                }
                int here = roofDeck(wx, wz, s);
                int east = roofDeck(wx + 1, wz, s);
                int south = roofDeck(wx, wz + 1, s);
                int low = Math.min(here, Math.min(east, south));
                int high = Math.max(here, Math.max(east, south));
                if (high - low < 4 && !stairCell(wx, wz, s) && !inSpawnPad(wx, wz)) {
                    continue;
                }
                int rise = Math.floorMod(wx + wz, 6);
                int top = Math.min(ROOF_CAP - 2, low + 1 + rise);
                fillColumn(primer, lx, low, top, lz, white);
                air(primer, lx, top + 1, Math.min(ROOF_CAP, top + 3), lz);
            }
        }
    }

    private static boolean inSpawnPad(int wx, int wz) {
        return wx >= 5 && wx <= 11 && wz >= 5 && wz <= 11;
    }

    private void spill(ChunkPrimer primer, int lx, int lz, int wx, int wz, int lip, IBlockState water, long s) {
        int neighbor = Math.min(roofDeck(wx - 1, wz, s), Math.min(roofDeck(wx + 1, wz, s),
                Math.min(roofDeck(wx, wz - 1, s), roofDeck(wx, wz + 1, s))));
        int fall = lip - 1;
        int stop = Math.max(ROOF_START, neighbor + 2);
        if (fall > stop) {
            fillColumn(primer, lx, stop, fall, lz, water);
        }
    }

    /** Landmark skylight hall on the spawn story, still dry at the landing. */
    private void sanctuary(ChunkPrimer primer, IBlockState white, IBlockState mosaic, IBlockState deep,
                           IBlockState glass, IBlockState pillar, IBlockState drain, IBlockState ladder,
                           IBlockState water) {
        int floorY = 66;
        fillBox(primer, 1, floorY - 1, 1, 14, floorY, 14, deep);
        fillBox(primer, 1, floorY + 1, 1, 14, floorY + 2, 14, water);
        fillBox(primer, 0, floorY, 0, 15, floorY + 1, 0, white);
        fillBox(primer, 0, floorY, 15, 15, floorY + 1, 15, white);
        fillBox(primer, 0, floorY, 1, 0, floorY + 1, 14, white);
        fillBox(primer, 15, floorY, 1, 15, floorY + 1, 14, white);
        for (int y = floorY + 2; y <= floorY + 10; y++) {
            fillBox(primer, 1, y, 1, 14, y, 14, AIR);
        }
        fillBox(primer, 2, floorY + 9, 2, 13, floorY + 9, 13, glass);
        fillBox(primer, 7, floorY, 7, 9, floorY + 1, 9, white);
        set(primer, 8, floorY, 8, mosaic);
        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI / 4.0;
            int px = 8 + (int) Math.round(Math.cos(ang) * 5.0);
            int pz = 8 + (int) Math.round(Math.sin(ang) * 5.0);
            fillColumn(primer, px, floorY, floorY + 8, pz, pillar);
        }
        carveArchX(primer, 0, 8, floorY + 2, floorY + 6, 2, white);
        carveArchX(primer, 15, 8, floorY + 2, floorY + 6, 2, white);
        carveArchZ(primer, 8, 0, floorY + 2, floorY + 6, 2, white);
        carveArchZ(primer, 8, 15, floorY + 2, floorY + 6, 2, white);
        set(primer, 3, floorY - 1, 3, drain);
        set(primer, 12, floorY - 1, 12, drain);
        fillColumn(primer, 1, ABYSS_FLOOR + 1, floorY + 1, 8, ladder);
        fillColumn(primer, 14, ABYSS_FLOOR + 1, floorY + 1, 8, ladder);
        placeThreshold(primer, 8, ABYSS_FLOOR + 4, 4, 2);
        placeThreshold(primer, 4, ABYSS_FLOOR + 4, 8, 1);
    }

    private void spawnPad(ChunkPrimer primer, IBlockState white) {
        fillBox(primer, 6, 64, 6, 10, 65, 10, white);
        fillBox(primer, 6, 66, 6, 10, 69, 10, AIR);
        set(primer, 8, 65, 8, white);
        set(primer, 8, 66, 8, AIR);
        set(primer, 8, 67, 8, AIR);
        set(primer, 8, 68, 8, AIR);
    }

    private static int roofIndex(int wx, int wz, long s) {
        int plotX = wx >> 5;
        int plotZ = wz >> 5;
        long h = hash2d(s ^ 0x37709L, plotX, plotZ);
        int base = (int) Math.floorMod(h, (long) ROOF_LEVELS.length);
        int sub = (int) Math.floorMod(hash2d(s ^ 0x3707L, wx >> 4, wz >> 4), 3L) - 1;
        int idx = base + sub;
        if (idx < 0) {
            idx = 0;
        }
        if (idx >= ROOF_LEVELS.length) {
            idx = ROOF_LEVELS.length - 1;
        }
        return idx;
    }

    private static int roofDeck(int wx, int wz, long s) {
        return ROOF_LEVELS[roofIndex(wx, wz, s)];
    }

    private static boolean isInfinityEdge(int wx, int wz, long s, int deck) {
        int west = roofDeck(wx - 1, wz, s);
        int east = roofDeck(wx + 1, wz, s);
        int north = roofDeck(wx, wz - 1, s);
        int south = roofDeck(wx, wz + 1, s);
        return deck > west + 3 || deck > east + 3 || deck > north + 3 || deck > south + 3;
    }

    private static boolean inWell(int wx, int wz, long s) {
        int cellX = Math.floorDiv(wx, 24);
        int cellZ = Math.floorDiv(wz, 24);
        long h = hash2d(s ^ 0x37E2L, cellX, cellZ);
        if ((h & 3L) == 0L) {
            return false;
        }
        double dx = wx - ((cellX + 0.5) * 24.0);
        double dz = wz - ((cellZ + 0.5) * 24.0);
        return dx * dx + dz * dz < 36.0;
    }

    private static boolean wellRim(int wx, int wz, long s) {
        return inWell(wx, wz, s) && !inWell(wx + 1, wz, s);
    }

    private static boolean ladderHere(int wx, int wz, long s) {
        return Math.floorMod(wx, 18) == 4 && Math.floorMod(wz, 22) == 7
                && (hash2d(s ^ 0x1ADDE2L, wx >> 4, wz >> 4) & 3L) != 0L;
    }

    private static boolean stairCell(int wx, int wz, long s) {
        boolean alongX = Math.floorMod(hash2d(s ^ 0x57A12L, wx >> 5, wz >> 5), 2L) == 0L;
        if (alongX) {
            return Math.abs(Math.floorMod(wx, 28) - 6) <= 1 && Math.floorMod(wz, 16) < 12;
        }
        return Math.abs(Math.floorMod(wz, 28) - 6) <= 1 && Math.floorMod(wx, 16) < 12;
    }

    private static boolean lightWell(int wx, int wz, long s) {
        int cellX = Math.floorDiv(wx, 20);
        int cellZ = Math.floorDiv(wz, 20);
        long h = hash2d(s ^ 0x11E17L, cellX, cellZ);
        if ((h & 3L) == 0L) {
            return false;
        }
        int ox = (int) (8 + (h & 3L));
        int oz = (int) (8 + ((h >>> 4) & 3L));
        int dx = Math.floorMod(wx, 20) - ox;
        int dz = Math.floorMod(wz, 20) - oz;
        return dx * dx + dz * dz <= 2;
    }

    private static boolean columnCell(int wx, int wz, int hall) {
        return Math.floorMod(wx + hall, 9) == 2 && Math.floorMod(wz + hall * 2, 9) == 4;
    }

    private static boolean roofBridge(int wx, int wz, long s) {
        long h = hash2d(s ^ 0xB21D6EL, wx >> 5, wz >> 5);
        if ((h & 3L) != 1L) {
            return false;
        }
        boolean alongX = (h & 4L) == 0L;
        if (alongX) {
            return Math.abs(Math.floorMod(wz, 32) - 16) <= 1 && Math.floorMod(wx, 32) > 8 && Math.floorMod(wx, 32) < 24;
        }
        return Math.abs(Math.floorMod(wx, 32) - 16) <= 1 && Math.floorMod(wz, 32) > 8 && Math.floorMod(wz, 32) < 24;
    }

    private static int bridgeY(int wx, int wz, long s) {
        int a = roofDeck(wx, wz, s);
        int b = roofDeck(wx + 16, wz, s);
        int c = roofDeck(wx, wz + 16, s);
        int mid = (a + Math.max(b, c)) / 2;
        if (mid < 122) {
            mid = 122;
        }
        if (mid > 146) {
            mid = 146;
        }
        return mid;
    }

    private static boolean romanArch(int wx, int wz, long s) {
        return Math.floorMod(wx, 23) == 11 && Math.floorMod(wz, 23) == 5
                && chance(s, wx >> 4, wz >> 4, 71, 0.45f);
    }

    private static boolean diveBoard(int wx, int wz, long s) {
        return Math.floorMod(wx, 19) == 3 && Math.abs(Math.floorMod(wz, 19) - 9) <= 1
                && chance(s, wx >> 3, wz >> 3, 72, 0.3f);
    }

    private static boolean roofStair(int wx, int wz, long s) {
        return stairCell(wx, wz, s) || Math.floorMod(wx + 3, 15) == 0 || Math.floorMod(wz + 5, 17) == 0;
    }

    private static IBlockState deckKind(int wx, int wz, int deck, IBlockState white, IBlockState cyan, IBlockState mosaic) {
        int pick = Math.floorMod(wx + wz + deck, 5);
        if (pick == 0) {
            return cyan;
        }
        if (pick == 1) {
            return mosaic;
        }
        return white;
    }

    private static boolean linkWalk(int wx, int wz, long s) {
        int band = 2 + (int) Math.floorMod(hash2d(s ^ 0x37F0L, Math.floorDiv(wx, 84), Math.floorDiv(wz, 84)), 2L);
        return Math.floorMod(wx, 84) < band || Math.floorMod(wz, 84) < band
                || Math.floorMod(wx + 7, 21) == 0 || Math.floorMod(wz + 11, 23) == 0;
    }

    private void air(ChunkPrimer primer, int x, int y0, int y1, int z) {
        if (y1 < y0) {
            return;
        }
        for (int y = y0; y <= y1; y++) {
            set(primer, x, y, z, AIR);
        }
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
