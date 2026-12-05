package com.aaaa0ggmc.legacyroom.world.gen;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import java.util.Random;
/**
 * Level 0 — The Lobby (Wikidot / Kane Pixels).
 * Five organic macro-zones plus a rare Pitfalls hall. Borders stay open at Y=65..67.
 */
public class ChunkGeneratorLevel0 extends ChunkGeneratorBackroomsBase {
    private static final int FLOOR = 64;
    public ChunkGeneratorLevel0(World world) {
        super(world, 0x10BB00L);
    }
    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState carpet = state(ModBlocks.DAMP_CARPET);
        IBlockState stain = state(ModBlocks.STAINED_CARPET);
        IBlockState yellow = state(ModBlocks.YELLOW_WALLPAPER);
        IBlockState torn = state(ModBlocks.TORN_WALLPAPER);
        IBlockState red = state(ModBlocks.RED_WALLPAPER);
        IBlockState base = state(ModBlocks.YELLOW_WALLPAPER_BASE);
        IBlockState tile = state(ModBlocks.CEILING_TILE);
        IBlockState broken = state(ModBlocks.BROKEN_CEILING);
        IBlockState vent = state(ModBlocks.VENT_GRATE);
        IBlockState black = state(ModBlocks.BLACK_PILLAR);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState ladder = state(ModBlocks.POOL_LADDER);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState lit = light(true);
        IBlockState dark = light(false);
        fillBox(primer, 0, 1, 0, 15, 63, 15, STONE);
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 80, 5);
        boolean pit = isLandmarkChunk(seed, chunkX, chunkZ, 7, 101);
        if (pit) {
            pitfalls(primer, carpet, stain, yellow, base, tile, broken, black, crate, wood, brick, ladder, lit);
        } else if (zone == 1) {
            halls(primer, wx0, wz0, carpet, stain, yellow, torn, base, tile, black, lit, false);
        } else if (zone == 2) {
            crawl(primer, wx0, wz0, carpet, stain, yellow, torn, base, tile, broken, dark, lit, concrete);
        } else if (zone == 3) {
            halls(primer, wx0, wz0, carpet, stain, yellow, torn, base, tile, black, lit, true);
            absurd(primer, wx0, wz0, yellow, base, black);
        } else if (zone == 4) {
            redRooms(primer, chunkX, chunkZ, wx0, wz0, carpet, stain, red, torn, base, tile, broken, crate, lit, dark);
        } else {
            maze(primer, chunkX, chunkZ, wx0, wz0, carpet, stain, yellow, torn, base, tile, broken, vent, lit);
        }
        stitch(primer, wx0, wz0, zone, pit, carpet, base, lit);
        spawnPad(primer, carpet, tile, lit);
        fillBox(primer, 0, 74, 0, 15, 75, 15, concrete);
    }
    /** Zone 0 — noise walls, not an 8x8 grid. A dark plenum sits above the drop ceiling. */
    private void maze(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0,
                      IBlockState carpet, IBlockState stain, IBlockState yellow, IBlockState torn,
                      IBlockState base, IBlockState tile, IBlockState broken, IBlockState vent, IBlockState lit) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                double n = fbm2d(seed ^ 0xA11CEL, wx * 0.11, wz * 0.11);
                set(primer, lx, FLOOR, lz, fbm2d(seed ^ 0x57A1L, wx * 0.07, wz * 0.07) > 0.62 ? stain : carpet);
                if (mazeWall(wx, wz, n) && !safe(lx, lz)) {
                    set(primer, lx, 65, lz, base);
                    fillColumn(primer, lx, 66, 68, lz, chance(seed, wx, wz, 17, 0.22f) ? torn : yellow);
                } else {
                    fillColumn(primer, lx, 65, 68, lz, AIR);
                    if (chance(seed, wx, wz, 43, 0.05f)) {
                        set(primer, lx, 69, lz, vent);
                    } else if (((lx + lz) & 3) == 0 && chance(seed, wx, wz, 44, 0.55f)) {
                        set(primer, lx, 69, lz, lit);
                    }
                }
                if (chance(seed, wx, wz, 41, 0.07f)) {
                    set(primer, lx, 69, lz, broken);
                } else if (primer.getBlockState(lx, 69, lz).getBlock() == net.minecraft.init.Blocks.AIR) {
                    set(primer, lx, 69, lz, tile);
                }
                if (chance(seed, wx, wz, 51, 0.18f)) {
                    set(primer, lx, 71, lz, chance(seed, wx, wz, 52, 0.35f) ? vent : tile);
                }
                if (chance(seed, wx, wz, 53, 0.12f)) {
                    set(primer, lx, 72, lz, torn);
                }
            }
        }
        stubWall(primer, chunkX, chunkZ, wx0, wz0, yellow, torn, base);
    }
    private boolean mazeWall(int wx, int wz, double n) {
        double band = valueNoise2d(seed ^ 0xB0A7L, wx * 0.19, wz * 0.19);
        boolean thick = n > 0.58 && n < 0.74;
        boolean ridge = band > 0.71 && (Math.floorMod(wx, 5) == 0 || Math.floorMod(wz, 7) == 0);
        return (thick || ridge) && !chance(seed, wx, wz, 19, 0.38f);
    }
    /** Zone 1 ceiling at Y=73, or the lower absurd shell when absurd is true. */
    private void halls(ChunkPrimer primer, int wx0, int wz0, IBlockState carpet, IBlockState stain,
                       IBlockState yellow, IBlockState torn, IBlockState base, IBlockState tile,
                       IBlockState black, IBlockState lit, boolean absurd) {
        int ceil = absurd ? 69 : 73;
        fillBox(primer, 0, 65, 0, 15, ceil - 1, 15, AIR);
        paintFloor(primer, wx0, wz0, carpet, stain, absurd ? 0.08 : 0.05, absurd ? 0.6 : 0.7);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                set(primer, lx, ceil, lz, chance(seed, wx, wz, 71, 0.08f) ? torn : tile);
                if ((lx & 3) == 1 && (lz & 3) == 1 && chance(seed, wx, wz, 72, 0.7f)) {
                    set(primer, lx, ceil, lz, lit);
                }
                if (safe(lx, lz)) {
                    continue;
                }
                int slot = Math.floorMod(wx / 5 + wz / 7, 9);
                if (slot != 2 && slot != 5) {
                    continue;
                }
                IBlockState skin = chance(seed, wx, wz, 74, 0.2f) ? torn : yellow;
                if (!absurd && chance(seed, wx, wz, 73, 0.28f)) {
                    fillColumn(primer, lx, ceil - 3, ceil - 1, lz, skin);
                } else if (valueNoise2d(seed ^ 0xC01L, wx * 0.2, wz * 0.2) > 0.55) {
                    set(primer, lx, 65, lz, base);
                    fillColumn(primer, lx, 66, absurd ? 68 : ceil - 1, lz, skin);
                }
            }
        }
        int fx = 4 + hashInt(seed, wx0, wz0) % 6;
        int fz = 4 + hashInt(seed, wz0, wx0) % 6;
        if (!safe(fx, fz) && inChunk(fx + 2, fz)) {
            fillColumn(primer, fx, 65, 68, fz, black);
            fillColumn(primer, fx + 2, 65, 68, fz, black);
            set(primer, fx + 1, 68, fz, black);
        }
    }
    /** Zone 2 — two blocks of headroom. Most tubes are dead or simply missing. */
    private void crawl(ChunkPrimer primer, int wx0, int wz0, IBlockState carpet, IBlockState stain,
                       IBlockState yellow, IBlockState torn, IBlockState base, IBlockState tile,
                       IBlockState broken, IBlockState dark, IBlockState lit, IBlockState concrete) {
        fillBox(primer, 0, 65, 0, 15, 66, 15, AIR);
        fillBox(primer, 0, 67, 0, 15, 67, 15, tile);
        fillBox(primer, 0, 68, 0, 15, 70, 15, concrete);
        paintFloor(primer, wx0, wz0, carpet, stain, 0.09, 0.48);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                if (!safe(lx, lz) && valueNoise2d(seed ^ 0xC0A1L, wx * 0.16, wz * 0.16) > 0.66
                        && chance(seed, wx, wz, 81, 0.7f)) {
                    set(primer, lx, 65, lz, base);
                    set(primer, lx, 66, lz, chance(seed, wx, wz, 82, 0.45f) ? torn : yellow);
                }
                if (chance(seed, wx, wz, 83, 0.06f)) {
                    set(primer, lx, 67, lz, broken);
                } else if (chance(seed, wx, wz, 84, 0.05f)) {
                    set(primer, lx, 67, lz, dark);
                } else if ((lx + lz & 7) == 0 && chance(seed, wx, wz, 85, 0.3f)) {
                    set(primer, lx, 67, lz, lit);
                }
            }
        }
    }
    /** Stairs into a solid wall, a wall that stops, a floating frame, a pointless slit. */
    private void absurd(ChunkPrimer primer, int wx0, int wz0, IBlockState yellow, IBlockState base, IBlockState black) {
        int stairX = 1 + hashInt(seed, wx0, wz0) % 4;
        int stairZ = 12 + hashInt(seed, wz0, wx0) % 3;
        for (int step = 0; step < 4; step++) {
            int x = stairX + step;
            if (!safe(x, stairZ)) {
                fillColumn(primer, x, 65, 65 + step, stairZ, base);
            }
        }
        fillBox(primer, stairX + 4, 65, stairZ, Math.min(15, stairX + 6), 69, Math.min(15, stairZ + 1), yellow);
        int wallZ = 13;
        int wallEnd = 4 + hashInt(seed, wx0 + 3, wz0) % 4;
        for (int x = 1; x < wallEnd; x++) {
            if (!safe(x, wallZ)) {
                set(primer, x, 65, wallZ, base);
                fillColumn(primer, x, 66, 68, wallZ, yellow);
            }
        }
        int fz = 1 + hashInt(seed, wx0, wz0 + 9) % 3;
        fillColumn(primer, 13, 66, 68, fz, black);
        fillColumn(primer, 13, 66, 68, fz + 2, black);
        set(primer, 13, 68, fz + 1, black);
        fillColumn(primer, 14, 65, 68, 14, yellow);
        set(primer, 14, 66, 14, AIR);
    }
    /** Zone 4 — red wallpaper, crates, and a door onward to Level 2. */
    private void redRooms(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0,
                          IBlockState carpet, IBlockState stain, IBlockState red, IBlockState torn,
                          IBlockState base, IBlockState tile, IBlockState broken, IBlockState crate,
                          IBlockState lit, IBlockState dark) {
        fillBox(primer, 0, 65, 0, 15, 68, 15, AIR);
        paintFloor(primer, wx0, wz0, carpet, stain, 0.1, 0.55);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                set(primer, lx, 69, lz, (lx + lz & 3) == 1 ? (chance(seed, wx, wz, 102, 0.25f) ? dark : lit) : tile);
                if (chance(seed, wx, wz, 101, 0.1f)) {
                    set(primer, lx, 69, lz, broken);
                }
                if (!safe(lx, lz) && (Math.floorMod(wx, 9) == 0 || Math.floorMod(wz, 11) == 0)
                        && chance(seed, wx, wz, 103, 0.62f)) {
                    set(primer, lx, 65, lz, base);
                    fillColumn(primer, lx, 66, 68, lz, chance(seed, wx, wz, 104, 0.15f) ? torn : red);
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            int cx = 2 + hashInt(seed ^ 0xC8A7EL, chunkX + i, chunkZ) % 10;
            int cz = 2 + hashInt(seed ^ 0xC8A7EL, chunkX, chunkZ + i) % 10;
            if (!safe(cx, cz)) {
                set(primer, cx, 65, cz, crate);
            }
        }
        if (chance(seed, wx0, wz0, 105, 0.72f)) {
            placeThreshold(primer, 12, 65, 4, 1);
            set(primer, 11, 65, 4, AIR);
            set(primer, 11, 66, 4, AIR);
        }
    }
    /** Kane Pixels Pitfalls: 3x3 shafts drop to a fake dwelling at Y=46. */
    private void pitfalls(ChunkPrimer primer, IBlockState carpet, IBlockState stain, IBlockState yellow,
                          IBlockState base, IBlockState tile, IBlockState broken, IBlockState black,
                          IBlockState crate, IBlockState wood, IBlockState brick, IBlockState ladder, IBlockState lit) {
        fillBox(primer, 0, 47, 0, 15, 63, 15, brick);
        fillBox(primer, 0, 65, 0, 15, 70, 15, AIR);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                set(primer, lx, FLOOR, lz, fbm2d(seed, lx * 0.06, lz * 0.06) > 0.66 ? stain : carpet);
                set(primer, lx, 71, lz, (lx & 3) == 0 && (lz & 3) == 0 ? lit : (chance(seed, lx, lz, 111, 0.08f) ? broken : tile));
            }
        }
        for (int i = 0; i < 16; i++) {
            if (i < 6 || i > 9) {
                fillColumn(primer, i, 65, 68, 0, yellow);
                fillColumn(primer, i, 65, 68, 15, yellow);
                fillColumn(primer, 0, 65, 68, i, yellow);
                fillColumn(primer, 15, 65, 68, i, yellow);
                set(primer, i, 65, 0, base);
                set(primer, 0, 65, i, base);
            }
        }
        int[] pits = new int[]{2, 2, 11, 2, 2, 11, 11, 11, 6, 2};
        for (int p = 0; p < 5; p++) {
            int x0 = pits[p * 2];
            int z0 = pits[p * 2 + 1];
            fillBox(primer, x0, 47, z0, x0 + 2, 64, z0 + 2, AIR);
            fillBox(primer, x0, 46, z0, x0 + 2, 46, z0 + 2, wood);
            fillColumn(primer, x0, 47, 49, z0, brick);
            fillColumn(primer, x0 + 2, 47, 49, z0 + 2, brick);
            if (p == 0 || p == 3) {
                set(primer, x0 + 1, 47, z0 + 1, crate);
            }
        }
        placeThreshold(primer, 7, 47, 3, 0);
        fillColumn(primer, 5, 47, 65, 3, ladder);
        set(primer, 9, 65, 3, black);
        set(primer, 9, 66, 3, black);
    }
    /** Shared Y=65..67 mouths so neighbouring zones always meet. */
    private void stitch(ChunkPrimer primer, int wx0, int wz0, int zone, boolean pit,
                        IBlockState carpet, IBlockState base, IBlockState lit) {
        int here = pit ? 9 : zone;
        mouth(primer, 0, macroZone(seed, wx0 - 1, wz0 + 8, 80, 5) != here, true, carpet, base, lit);
        mouth(primer, 15, macroZone(seed, wx0 + 16, wz0 + 8, 80, 5) != here, true, carpet, base, lit);
        mouth(primer, 0, macroZone(seed, wx0 + 8, wz0 - 1, 80, 5) != here, false, carpet, base, lit);
        mouth(primer, 15, macroZone(seed, wx0 + 8, wz0 + 16, 80, 5) != here, false, carpet, base, lit);
    }
    private void mouth(ChunkPrimer primer, int edge, boolean open, boolean alongX,
                       IBlockState carpet, IBlockState base, IBlockState lit) {
        if (!open) {
            return;
        }
        int inner = edge == 0 ? 1 : 14;
        if (alongX) {
            carveArchX(primer, edge, 8, 65, 67, 1, base);
            for (int z = 6; z <= 10; z++) {
                set(primer, edge, FLOOR, z, carpet);
                set(primer, inner, FLOOR, z, carpet);
                fillColumn(primer, inner, 65, 67, z, AIR);
            }
        } else {
            carveArchZ(primer, 8, edge, 65, 67, 1, base);
            for (int x = 6; x <= 10; x++) {
                set(primer, x, FLOOR, edge, carpet);
                set(primer, x, FLOOR, inner, carpet);
                fillColumn(primer, x, 65, 67, inner, AIR);
            }
        }
        set(primer, alongX ? edge : 8, 67, alongX ? 8 : edge, lit);
    }
    private void stubWall(ChunkPrimer primer, int chunkX, int chunkZ, int wx0, int wz0,
                          IBlockState yellow, IBlockState torn, IBlockState base) {
        int sx = 2 + hashInt(seed, chunkX, chunkZ) % 8;
        int sz = 2 + hashInt(seed, chunkZ, chunkX) % 8;
        int len = 3 + hashInt(seed, wx0, wz0) % 5;
        boolean alongX = chance(seed, wx0, wz0, 61, 0.5f);
        for (int k = 0; k < len; k++) {
            int x = alongX ? sx + k : sx;
            int z = alongX ? sz : sz + k;
            if (inChunk(x, z) && !safe(x, z)) {
                set(primer, x, 65, z, base);
                set(primer, x, 66, z, chance(seed, x, z, 62, 0.4f) ? torn : yellow);
            }
        }
    }
    private void paintFloor(ChunkPrimer primer, int wx0, int wz0, IBlockState carpet, IBlockState stain,
                            double scale, double cut) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                set(primer, lx, FLOOR, lz, fbm2d(seed ^ 0x57A1L, (wx0 + lx) * scale, (wz0 + lz) * scale) > cut ? stain : carpet);
            }
        }
    }
    /** Every teleporter landing at local (8, 65, 8) has carpet underfoot and two blocks of air. */
    private void spawnPad(ChunkPrimer primer, IBlockState carpet, IBlockState tile, IBlockState lit) {
        fillBox(primer, 6, FLOOR, 6, 10, FLOOR, 10, carpet);
        fillBox(primer, 6, 65, 6, 10, 67, 10, AIR);
        set(primer, 8, 68, 8, lit);
        set(primer, 8, 69, 8, tile);
    }
    private static boolean safe(int x, int z) {
        return x >= 6 && x <= 10 && z >= 6 && z <= 10;
    }
    private IBlockState light(boolean lit) {
        Block block = ModBlocks.FLUORESCENT_LIGHT;
        if (block == null) {
            return AIR;
        }
        // PropertyBool LIT: meta 0 is buzzing, meta 1 is the dead tube.
        return block.getStateFromMeta(lit ? 0 : 1);
    }
    @Override
    public void populate(int x, int z) {
    }
    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
