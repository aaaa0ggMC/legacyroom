package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 37 — The Poolrooms (Jared Pike Dream Pools).
 * Five organic districts plus a rare double-height skylight sanctuary.
 * Shallow water is one block deep; abyss wells drop to Y=46. Spawn (8, 66, 8) is always dry.
 */
public class ChunkGeneratorLevel37 extends ChunkGeneratorBackroomsBase {
    private static final int TOP = 78;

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
        fillBox(primer, 0, 1, 0, 15, 60, 15, STONE);
        fillBox(primer, 0, 61, 0, 15, TOP, 15, white);
        int[] zone = new int[256];
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                int z = macroZone(s, wx, wz, 84, 5);
                zone[lx * 16 + lz] = z;
                if (z == 1) {
                    terrace(primer, lx, lz, wx, wz, white, cyan, mosaic, water, s);
                } else if (z == 2) {
                    rotunda(primer, lx, lz, wx, wz, white, cyan, mosaic, pillar, water, s);
                } else if (z == 3) {
                    tunnel(primer, lx, lz, wx, wz, white, cyan, mosaic, water, s);
                } else if (z == 4) {
                    abyss(primer, lx, lz, wx, wz, dark, deep, white, ladder, drain, water, s);
                } else {
                    arcade(primer, lx, lz, wx, wz, white, cyan, mosaic, pillar, glass, water, s);
                }
            }
        }
        link(primer, bx, bz, zone, white, s);
        if (isLandmarkChunk(s, chunkX, chunkZ, 7, 370)) {
            sanctuary(primer, white, mosaic, deep, glass, pillar, drain, ladder, water, s, chunkX, chunkZ);
        } else {
            decor(primer, zone, white, pillar, glass, drain, ladder, s, bx, bz, chunkX, chunkZ);
        }
        spawnPad(primer, white);
    }

    /** Zone 0 — 1-deep pools, raised white walks, arcade columns, uneven skylights. */
    private void arcade(ChunkPrimer primer, int lx, int lz, int wx, int wz, IBlockState white, IBlockState cyan,
                        IBlockState mosaic, IBlockState pillar, IBlockState glass, IBlockState water, long s) {
        double pool = fbm2d(s ^ 0x37A0L, wx * 0.085, wz * 0.085);
        double path = fbm2d(s ^ 0x37A1L, wx * 0.11 + 9.0, wz * 0.11);
        boolean walk = path > 0.62 || (Math.floorMod(wx + wz / 3, 11) == 0 && path > 0.42);
        boolean col = Math.floorMod(wx, 9) == 2 && Math.floorMod(wz, 9) == 4 && pool < 0.55;
        fillColumn(primer, lx, 61, walk || col ? 65 : 63, lz, walk || col ? white : (pool > 0.48 ? mosaic : cyan));
        set(primer, lx, 64, lz, !walk && !col && pool > 0.34 ? water : (walk || col ? white : AIR));
        air(primer, lx, 65, 73, lz);
        if (col) {
            fillColumn(primer, lx, 66, 73, lz, pillar);
        }
        boolean sky = fbm2d(s ^ 0x37A2L, wx * 0.06, wz * 0.06) > 0.46 && !col;
        set(primer, lx, 74, lz, sky ? glass : white);
        fillColumn(primer, lx, 75, TOP, lz, white);
        if (Math.floorMod(wx, 13) == 6 && Math.floorMod(wz, 17) == 3 && !walk) {
            set(primer, lx, 66, lz, state(ModBlocks.FLUORESCENT_LIGHT));
        }
    }

    /** Zone 1 — stacked pools at Y=62/65/68/71, stairs that die in tile, square view slits. */
    private void terrace(ChunkPrimer primer, int lx, int lz, int wx, int wz, IBlockState white, IBlockState cyan,
                         IBlockState mosaic, IBlockState water, long s) {
        double n = fbm2d(s ^ 0x37B0L, wx * 0.055, wz * 0.055);
        int step = n < 0.28 ? 62 : n < 0.48 ? 65 : n < 0.68 ? 68 : 71;
        int waterY = step + 1;
        boolean stair = Math.floorMod(wx, 8) == 1 && Math.floorMod(wz + 3, 9) < 4;
        boolean window = Math.floorMod(wx, 14) == 5 && Math.floorMod(wz, 10) == 2;
        fillColumn(primer, lx, 61, step, lz, stair ? white : (n > 0.55 ? mosaic : cyan));
        air(primer, lx, step + 1, 74, lz);
        if (!stair) {
            set(primer, lx, waterY, lz, water);
        } else {
            int rise = 65 + Math.floorMod(wx + wz, 5);
            fillColumn(primer, lx, 63, Math.min(72, rise), lz, white);
        }
        if (window) {
            set(primer, lx, 67, lz, AIR);
            set(primer, lx, 68, lz, AIR);
        }
        fillColumn(primer, lx, 75, TOP, lz, white);
        if (!stair && chance(s, wx, wz, 37, 0.04f)) {
            set(primer, lx, Math.min(73, waterY + 1), lz, state(ModBlocks.SKYLIGHT_GLASS));
        }
    }

    /** Zone 2 — 3-deep water, a ring of tile columns, unrailed 1-wide bridges, a floating island. */
    private void rotunda(ChunkPrimer primer, int lx, int lz, int wx, int wz, IBlockState white, IBlockState cyan,
                         IBlockState mosaic, IBlockState pillar, IBlockState water, long s) {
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
        int floorY = island ? 66 : 61;
        fillColumn(primer, lx, 48, floorY, lz, island || bridge || ring ? white : (dist < 5.0 ? mosaic : cyan));
        for (int y = floorY + 1; y <= 63; y++) {
            set(primer, lx, y, lz, island || bridge ? white : water);
        }
        set(primer, lx, 64, lz, island || bridge || ring ? white : water);
        air(primer, lx, 65, 73, lz);
        if (ring) {
            fillColumn(primer, lx, 65, 72, lz, pillar);
        }
        if (island) {
            set(primer, lx, 67, lz, white);
        }
        if (bridge) {
            set(primer, lx, 65, lz, white);
        }
        boolean sky = fbm2d(s ^ 0x37C1L, wx * 0.07, wz * 0.07) > 0.55 && !ring;
        set(primer, lx, 74, lz, sky ? state(ModBlocks.SKYLIGHT_GLASS) : white);
        fillColumn(primer, lx, 75, TOP, lz, white);
    }

    /** Zone 3 — arched wade-channels whose ceiling sits two blocks above the water, then opens. */
    private void tunnel(ChunkPrimer primer, int lx, int lz, int wx, int wz, IBlockState white, IBlockState cyan,
                        IBlockState mosaic, IBlockState water, long s) {
        double n = fbm2d(s ^ 0x37D0L, wx * 0.13, wz * 0.13);
        double bend = valueNoise2d(s ^ 0x37D1L, wx * 0.08, wz * 0.04);
        boolean channel = (n > 0.38 && n < 0.78) || (Math.abs(Math.floorMod(wz, 7) - 3) <= 1 && bend > 0.35);
        boolean open = fbm2d(s ^ 0x37D2L, wx * 0.05, wz * 0.05) > 0.72;
        if (!channel) {
            fillColumn(primer, lx, 61, TOP, lz, white);
            return;
        }
        fillColumn(primer, lx, 61, 62, lz, n > 0.6 ? mosaic : cyan);
        set(primer, lx, 63, lz, water);
        set(primer, lx, 64, lz, water);
        air(primer, lx, 65, open ? 72 : 66, lz);
        if (!open) {
            fillColumn(primer, lx, 67, 72, lz, white);
        }
        if (Math.floorMod(wx, 5) == 0 && Math.floorMod(wz, 4) != 0) {
            set(primer, lx, 66, lz, white);
        }
        fillColumn(primer, lx, 73, TOP, lz, white);
        if (chance(s, wx, wz, 38, 0.06f)) {
            set(primer, lx, 65, lz, ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(0));
        }
    }

    /** Zone 4 — sealed dark tile, water down to Y=46, ladders, drains, a drowned threshold. */
    private void abyss(ChunkPrimer primer, int lx, int lz, int wx, int wz, IBlockState dark, IBlockState deep,
                       IBlockState white, IBlockState ladder, IBlockState drain, IBlockState water, long s) {
        double n = fbm2d(s ^ 0x37E0L, wx * 0.07, wz * 0.07);
        boolean rim = n < 0.28 || Math.floorMod(wx, 16) < 2 || Math.floorMod(wz, 16) > 13;
        if (rim) {
            fillColumn(primer, lx, 46, 65, lz, dark);
            air(primer, lx, 66, 70, lz);
            fillColumn(primer, lx, 71, TOP, lz, dark);
            return;
        }
        set(primer, lx, 46, lz, n > 0.62 ? deep : dark);
        for (int y = 47; y <= 64; y++) {
            set(primer, lx, y, lz, water);
        }
        air(primer, lx, 65, 72, lz);
        fillColumn(primer, lx, 73, TOP, lz, dark);
        if (Math.floorMod(wx, 9) == 4 && Math.floorMod(wz, 11) == 2) {
            fillColumn(primer, lx, 47, 65, lz, ladder);
        } else if (chance(s, wx, wz, 39, 0.03f)) {
            set(primer, lx, 47, lz, door(1));
            set(primer, lx, 48, lz, door(1));
        }
        if (Math.floorMod(wx, 7) == 3 && Math.floorMod(wz, 7) == 5) {
            set(primer, lx, 46, lz, drain);
        }
        if (chance(s, wx, wz, 40, 0.05f)) {
            set(primer, lx, 71, lz, ModBlocks.FLUORESCENT_LIGHT.getStateFromMeta(0));
        }
    }

    private void decor(ChunkPrimer primer, int[] zone, IBlockState white, IBlockState pillar, IBlockState glass,
                       IBlockState drain, IBlockState ladder, long s, int bx, int bz, int chunkX, int chunkZ) {
        for (int lx = 1; lx < 15; lx++) {
            for (int lz = 1; lz < 15; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                int z = zone[lx * 16 + lz];
                if (z == 0 && Math.floorMod(wx, 9) == 5 && Math.floorMod(wz, 9) == 1) {
                    carveArchX(primer, lx, lz, 66, 70, 1, white);
                }
                if (z == 0 && Math.floorMod(wz, 11) == 6 && Math.floorMod(wx, 8) == 3) {
                    carveArchZ(primer, lx, lz, 66, 70, 1, white);
                }
                if (z == 2 && chance(s, wx, wz, 41, 0.04f)) {
                    set(primer, lx, 65, lz, pillar);
                }
            }
        }
        if ((chunkX & 3) == 1 && (chunkZ & 3) == 2) {
            placeThreshold(primer, 8, 66, 3, 1);
            set(primer, 8, 65, 3, white);
            set(primer, 8, 66, 2, AIR);
            set(primer, 8, 67, 2, AIR);
        }
        if ((chunkX & 5) == 2) {
            set(primer, 12, 63, 12, drain);
        }
        if (chance(s, chunkX, chunkZ, 42, 0.35f)) {
            fillColumn(primer, 2, 66, 68, 13, ladder);
        }
        if (chance(s, chunkX, chunkZ, 43, 0.4f)) {
            set(primer, 5, 74, 5, glass);
            set(primer, 6, 74, 5, glass);
        }
    }

    /** Landmark — Y=78 skylight hall, unladdered island, four arches, drains, doors to overworld / Level 94. */
    private void sanctuary(ChunkPrimer primer, IBlockState white, IBlockState mosaic, IBlockState deep,
                           IBlockState glass, IBlockState pillar, IBlockState drain, IBlockState ladder,
                           IBlockState water, long s, int chunkX, int chunkZ) {
        fillBox(primer, 0, 61, 0, 15, 62, 15, deep);
        fillBox(primer, 1, 63, 1, 14, 64, 14, water);
        fillBox(primer, 0, 63, 0, 15, 65, 0, white);
        fillBox(primer, 0, 63, 15, 15, 65, 15, white);
        fillBox(primer, 0, 63, 1, 0, 65, 14, white);
        fillBox(primer, 15, 63, 1, 15, 65, 14, white);
        for (int y = 66; y <= 77; y++) {
            fillBox(primer, 1, y, 1, 14, y, 14, AIR);
        }
        fillBox(primer, 2, 74, 2, 13, 74, 13, glass);
        fillBox(primer, 0, 75, 0, 15, TOP, 15, white);
        fillBox(primer, 4, 75, 4, 11, 76, 11, glass);
        fillBox(primer, 7, 63, 7, 9, 66, 9, white);
        fillBox(primer, 7, 67, 7, 9, 68, 9, AIR);
        set(primer, 8, 63, 8, mosaic);
        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI / 4.0;
            int px = 8 + (int) Math.round(Math.cos(ang) * 5.0);
            int pz = 8 + (int) Math.round(Math.sin(ang) * 5.0);
            fillColumn(primer, px, 63, 73, pz, pillar);
        }
        carveArchX(primer, 0, 8, 66, 71, 2, white);
        carveArchX(primer, 15, 8, 66, 71, 2, white);
        carveArchZ(primer, 8, 0, 66, 71, 2, white);
        carveArchZ(primer, 8, 15, 66, 71, 2, white);
        carveArchX(primer, 4, 8, 66, 70, 1, white);
        carveArchZ(primer, 8, 4, 66, 70, 1, white);
        set(primer, 3, 62, 3, drain);
        set(primer, 12, 62, 12, drain);
        set(primer, 3, 62, 12, drain);
        set(primer, 12, 62, 3, drain);
        fillColumn(primer, 1, 47, 65, 8, ladder);
        fillColumn(primer, 14, 47, 65, 8, ladder);
        placeThreshold(primer, 8, 47, 4, 2);
        placeThreshold(primer, 4, 47, 8, 1);
        set(primer, 8, 46, 4, deep);
        set(primer, 4, 46, 8, deep);
        if ((hash2d(s, chunkX, chunkZ) & 1L) == 0L) {
            set(primer, 10, 67, 8, state(ModBlocks.FLUORESCENT_LIGHT));
        }
    }

    /** Dry mouths at district borders and on a coarse lattice, so no pool seals the next one. */
    private void link(ChunkPrimer primer, int bx, int bz, int[] zone, IBlockState white, long s) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = bx + lx;
                int wz = bz + lz;
                if (!linkWalk(wx, wz, s) && !border(lx, lz, zone)) {
                    continue;
                }
                set(primer, lx, 64, lz, white);
                set(primer, lx, 65, lz, white);
                air(primer, lx, 66, 69, lz);
            }
        }
    }

    private static boolean linkWalk(int wx, int wz, long s) {
        int band = 2 + (int) Math.floorMod(hash2d(s ^ 0x37F0L, Math.floorDiv(wx, 84), Math.floorDiv(wz, 84)), 2L);
        return Math.floorMod(wx, 84) < band || Math.floorMod(wz, 84) < band
                || Math.floorMod(wx + 7, 21) == 0 || Math.floorMod(wz + 11, 23) == 0;
    }

    private static boolean border(int lx, int lz, int[] zone) {
        int here = zone[lx * 16 + lz];
        return (lx > 0 && zone[(lx - 1) * 16 + lz] != here)
                || (lz > 0 && zone[lx * 16 + (lz - 1)] != here)
                || (lx < 15 && zone[(lx + 1) * 16 + lz] != here)
                || (lz < 15 && zone[lx * 16 + (lz + 1)] != here);
    }

    /** Every teleporter landing at local (8, 66, 8) stands on dry tile with two blocks of air. */
    private void spawnPad(ChunkPrimer primer, IBlockState white) {
        fillBox(primer, 6, 64, 6, 10, 65, 10, white);
        fillBox(primer, 6, 66, 6, 10, 70, 10, AIR);
        set(primer, 8, 66, 8, AIR);
        set(primer, 8, 67, 8, AIR);
    }

    private void air(ChunkPrimer primer, int x, int y0, int y1, int z) {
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
