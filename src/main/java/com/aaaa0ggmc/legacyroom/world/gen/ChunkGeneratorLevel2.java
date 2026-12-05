package com.aaaa0ggmc.legacyroom.world.gen;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import java.util.Random;
/**
 * Level 2 — Pipe Dreams. Four organic macro-zones of scalding maintenance,
 * plus the rare Vertical Pipe Shaft landmark.
 */
public class ChunkGeneratorLevel2 extends ChunkGeneratorBackroomsBase {
    private static final int FLOOR = 64;
    private static final int ZONE_SIZE = 72;
    public ChunkGeneratorLevel2(World world) {
        super(world, 0x271E2L);
    }
    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, ZONE_SIZE, 4);
        boolean shaft = isLandmarkChunk(seed, chunkX, chunkZ, 7, 303);
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState grate = state(ModBlocks.RUSTED_GRATE);
        IBlockState hot = state(ModBlocks.HOT_GRATE);
        IBlockState pipe = state(ModBlocks.STEAM_PIPE);
        IBlockState valve = state(ModBlocks.VALVE_PIPE);
        IBlockState hazard = state(ModBlocks.HAZARD_DOOR);
        IBlockState ladder = state(ModBlocks.POOL_LADDER);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState lamp = state(ModBlocks.INDUSTRIAL_LAMP);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState air = AIR;
        fillBox(primer, 0, 1, 0, 15, 63, 15, STONE);
        fillBox(primer, 0, FLOOR, 0, 15, 84, 15, brick);
        if (shaft) {
            buildShaft(primer, brick, grate, hot, pipe, valve, hazard, ladder, crate, lamp, concrete, air);
        } else {
            switch (zone) {
                case 1:
                    buildBoiler(primer, chunkX, chunkZ, brick, grate, hot, pipe, valve, hazard, crate, lamp, air);
                    break;
                case 2:
                    buildSplit(primer, chunkX, chunkZ, brick, grate, hot, pipe, valve, hazard, ladder, crate, lamp, air);
                    break;
                case 3:
                    buildDarkBranch(primer, chunkX, chunkZ, brick, grate, pipe, valve, hazard, crate, air);
                    break;
                default:
                    buildTrunk(primer, chunkX, chunkZ, brick, grate, hot, pipe, valve, hazard, crate, lamp, air);
                    break;
            }
            stitchBorders(primer, wx0, wz0, zone, grate, hot, air);
        }
        ensureSpawn(primer, grate, air);
    }
    /** Zone 0 — three-wide weaving trunks, valves and scalding grates. */
    private void buildTrunk(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState brick, IBlockState grate,
                            IBlockState hot, IBlockState pipe, IBlockState valve, IBlockState hazard,
                            IBlockState crate, IBlockState lamp, IBlockState air) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                double n = fbm2d(seed ^ 0x21L, wx / 7.4, wz / 7.4);
                double cross = fbm2d(seed ^ 0x22L, wx / 18.0, wz / 5.5);
                boolean spineX = Math.abs(Math.floorMod(wz, 11) - 5) <= 1 && cross > 0.28;
                boolean spineZ = Math.abs(Math.floorMod(wx, 13) - 6) <= 1 && n > 0.22;
                boolean bulge = n > 0.72 && Math.floorMod(wx + wz, 5) != 0;
                boolean walk = spineX || spineZ || bulge;
                if (!walk) {
                    continue;
                }
                boolean scald = fbm2d(seed ^ 0x23L, wx / 4.0, wz / 4.0) > 0.58;
                set(primer, x, FLOOR, z, scald ? hot : grate);
                for (int y = 65; y <= 67; y++) {
                    set(primer, x, y, z, air);
                }
                if (Math.floorMod(wx, 4) == 0 && !walkAt(wx, wz + 2) && hashUnit(seed, wx, wz) > 0.4f) {
                    set(primer, x, 66, z + 1, Math.floorMod(wx, 8) == 0 ? valve : pipe);
                }
                if (Math.floorMod(wz, 4) == 0 && !walkAt(wx + 2, wz) && hashUnit(seed, wx, wz + 3) > 0.45f) {
                    set(primer, x + 1, 66, z, pipe);
                }
                if (hashUnit(seed ^ 7L, wx, wz) < 0.04f) {
                    set(primer, x, 68, z, lamp);
                }
                if (hashUnit(seed ^ 11L, wx, wz) < 0.018f) {
                    set(primer, x, 65, z, crate);
                }
            }
        }
        // occasional hazard frame sealing a side pocket, never the spawn column
        if (chance(seed, chunkX, chunkZ, 19, 0.55f)) {
            int hx = 2 + hashInt(seed, chunkX, chunkZ) % 4;
            fillColumn(primer, hx, 65, 67, 4, hazard);
            fillColumn(primer, hx + 2, 65, 67, 4, hazard);
            set(primer, hx + 1, 68, 4, hazard);
            set(primer, hx + 1, 65, 4, air);
            set(primer, hx + 1, 66, 4, air);
        }
        if ((chunkX & 5) == 1 && (chunkZ & 5) == 1) {
            placeThreshold(primer, 4, 65, 8, 1);
        }
    }
    private boolean walkAt(int wx, int wz) {
        double n = fbm2d(seed ^ 0x21L, wx / 7.4, wz / 7.4);
        double cross = fbm2d(seed ^ 0x22L, wx / 18.0, wz / 5.5);
        boolean spineX = Math.abs(Math.floorMod(wz, 11) - 5) <= 1 && cross > 0.28;
        boolean spineZ = Math.abs(Math.floorMod(wx, 13) - 6) <= 1 && n > 0.22;
        return spineX || spineZ || (n > 0.72 && Math.floorMod(wx + wz, 5) != 0);
    }
    private void buildBoiler(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState brick, IBlockState grate,
                             IBlockState hot, IBlockState pipe, IBlockState valve, IBlockState hazard,
                             IBlockState crate, IBlockState lamp, IBlockState air) {
        fillBox(primer, 1, 65, 1, 14, 72, 14, air);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = chunkX * 16 + x;
                boolean ring = (x >= 5 && x <= 10 && (z == 5 || z == 10)) || (z >= 5 && z <= 10 && (x == 5 || x == 10));
                set(primer, x, FLOOR, z, ring ? hot : grate);
                if (hashUnit(seed, wx, chunkZ * 16 + z) < 0.12f && !ring) {
                    set(primer, x, 65, z, pipe);
                }
            }
        }
        // central boiler mass: iron skin, steam core, valve crown
        fillBox(primer, 6, 65, 6, 9, 70, 9, pipe);
        fillBox(primer, 7, 66, 7, 8, 69, 8, hot);
        set(primer, 7, 71, 7, valve);
        set(primer, 8, 71, 8, valve);
        fillColumn(primer, 6, 65, 71, 6, valve);
        fillColumn(primer, 9, 65, 71, 9, valve);
        // radiating valve runs
        for (int i = 1; i <= 4; i++) {
            set(primer, 6 - i, 67, 7, i % 2 == 0 ? valve : pipe);
            set(primer, 9 + i, 67, 8, pipe);
            set(primer, 7, 67, 6 - i, pipe);
            set(primer, 8, 68, 9 + i, valve);
        }
        // perimeter catwalk lights and a sealed hazard alcove
        for (int i = 2; i <= 13; i += 3) {
            set(primer, i, 72, 1, lamp);
            set(primer, 1, 72, i, lamp);
        }
        fillBox(primer, 12, 65, 1, 14, 68, 3, brick);
        set(primer, 12, 65, 2, air);
        set(primer, 12, 66, 2, air);
        set(primer, 12, 67, 2, hazard);
        set(primer, 13, 65, 1, crate);
        set(primer, 14, 65, 2, crate);
        if (chance(seed, chunkX, chunkZ, 29, 0.4f)) {
            placeThreshold(primer, 2, 65, 8, 0);
        }
        // a stair that climbs into the boiler and stops — absurd maintenance
        for (int i = 0; i < 4; i++) {
            set(primer, 2 + i, 65 + i, 12, brick);
            set(primer, 2 + i, 66 + i, 12, brick);
        }
    }
    /**
     * Zone 2 — staggered galleries at Y=64 and Y=70, ladders and hazard frames.
     */
    private void buildSplit(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState brick, IBlockState grate,
                            IBlockState hot, IBlockState pipe, IBlockState valve, IBlockState hazard,
                            IBlockState ladder, IBlockState crate, IBlockState lamp, IBlockState air) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                boolean low = Math.abs(Math.floorMod(wz + (wx / 9), 10) - 4) <= 1;
                boolean high = Math.abs(Math.floorMod(wx + (wz / 8), 9) - 4) <= 1;
                if (low) {
                    set(primer, x, FLOOR, z, Math.floorMod(wx, 3) == 0 ? hot : grate);
                    set(primer, x, 65, z, air);
                    set(primer, x, 66, z, air);
                    set(primer, x, 67, z, air);
                    if (Math.floorMod(wx, 5) == 0) {
                        set(primer, x, 68, z, pipe);
                    }
                }
                if (high) {
                    set(primer, x, 69, z, grate);
                    set(primer, x, 70, z, air);
                    set(primer, x, 71, z, air);
                    set(primer, x, 72, z, air);
                    if (Math.floorMod(wz, 4) == 1) {
                        set(primer, x, 73, z, valve);
                    }
                }
                if (!low && !high && hashUnit(seed, wx, wz) < 0.08f) {
                    fillColumn(primer, x, 65, 73, z, pipe);
                }
            }
        }
        for (int x = 2; x <= 13; x += 5) {
            for (int z = 2; z <= 13; z += 5) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                boolean low = Math.abs(Math.floorMod(wz + (wx / 9), 10) - 4) <= 1;
                boolean high = Math.abs(Math.floorMod(wx + (wz / 8), 9) - 4) <= 1;
                if (low && high) {
                    fillColumn(primer, x, 65, 70, z, ladder);
                    set(primer, x, 69, z, air);
                    if (inChunk(x + 1, z)) {
                        fillColumn(primer, x + 1, 65, 67, z, hazard);
                        set(primer, x + 1, 65, z, air);
                        set(primer, x + 1, 66, z, air);
                    }
                }
            }
        }
        set(primer, 3, 70, 3, crate);
        set(primer, 12, 65, 11, crate);
        set(primer, 8, 73, 8, lamp);
        if ((chunkZ & 3) == 2) {
            placeThreshold(primer, 8, 70, 2, 1);
        }
    }
    /**
     * Zone 3 — almost lightless narrow branches. Smiler country.
     */
    private void buildDarkBranch(ChunkPrimer primer, int chunkX, int chunkZ, IBlockState brick, IBlockState grate,
                                 IBlockState pipe, IBlockState valve, IBlockState hazard, IBlockState crate,
                                 IBlockState air) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                double n = fbm2d(seed ^ 0x2DL, wx / 6.2, wz / 6.2);
                boolean vein = Math.abs(n - 0.5) < 0.11 || Math.abs(Math.floorMod(wx - wz, 17) - 8) <= 1;
                if (!vein) {
                    if (hashUnit(seed, wx, wz) < 0.05f) {
                        set(primer, x, 66, z, pipe);
                    }
                    continue;
                }
                set(primer, x, FLOOR, z, grate);
                set(primer, x, 65, z, air);
                set(primer, x, 66, z, air);
                // ceiling stays brick — no lamps
                if (hashUnit(seed ^ 3L, wx, wz) < 0.06f) {
                    set(primer, x, 66, z, valve);
                }
                if (hashUnit(seed ^ 9L, wx, wz) < 0.02f) {
                    set(primer, x, 65, z, crate);
                }
            }
        }
        // a hazard door that opens onto brick — a dead maintenance lie
        if (chance(seed, chunkX, chunkZ, 41, 0.7f)) {
            int z = 6 + (hashInt(seed, chunkX, chunkZ) % 4);
            set(primer, 14, 65, z, air);
            set(primer, 14, 66, z, air);
            set(primer, 14, 67, z, hazard);
            set(primer, 15, 65, z, brick);
            set(primer, 15, 66, z, brick);
        }
    }
    /** Landmark — vertical steam shaft Y=48..84, spiral catwalk, cold service hut. */
    private void buildShaft(ChunkPrimer primer, IBlockState brick, IBlockState grate, IBlockState hot,
                            IBlockState pipe, IBlockState valve, IBlockState hazard, IBlockState ladder,
                            IBlockState crate, IBlockState lamp, IBlockState concrete, IBlockState air) {
        fillBox(primer, 0, 47, 0, 15, 84, 15, brick);
        fillBox(primer, 4, 48, 4, 11, 83, 11, air);
        fillBox(primer, 7, 48, 7, 8, 82, 8, pipe);
        set(primer, 7, 83, 7, valve);
        set(primer, 8, 83, 8, hot);
        fillBox(primer, 4, 48, 4, 11, 48, 11, grate);
        set(primer, 7, 48, 7, air);
        set(primer, 8, 48, 8, air);
        fillBox(primer, 6, 44, 6, 9, 47, 9, hot);
        // spiral metal catwalk, one step per two blocks of height
        for (int step = 0; step < 16; step++) {
            int y = 50 + step * 2;
            int side = step % 4;
            int x;
            int z;
            if (side == 0) {
                x = 3 + (step % 3);
                z = 3;
            } else if (side == 1) {
                x = 12;
                z = 3 + (step % 3);
            } else if (side == 2) {
                x = 12 - (step % 3);
                z = 12;
            } else {
                x = 3;
                z = 12 - (step % 3);
            }
            set(primer, x, y, z, concrete);
            if (inChunk(x, z + (side == 0 || side == 2 ? 1 : 0))) {
                int zx = side == 1 ? x - 1 : (side == 3 ? x + 1 : x);
                int zz = side == 0 ? z + 1 : (side == 2 ? z - 1 : z);
                set(primer, zx, y, zz, grate);
            }
            if (step % 4 == 0) {
                set(primer, x, y + 1, z, lamp);
            }
        }
        // ladder on the west lip
        fillColumn(primer, 3, 49, 78, 8, ladder);
        // cold service hut tucked in the corner, off the steam column
        fillBox(primer, 0, 64, 0, 3, 68, 3, concrete);
        fillBox(primer, 1, 65, 1, 2, 67, 2, air);
        set(primer, 1, 65, 1, crate);
        set(primer, 2, 65, 1, crate);
        set(primer, 3, 65, 2, air);
        set(primer, 3, 66, 2, air);
        set(primer, 3, 67, 2, hazard);
        set(primer, 0, 66, 1, lamp);
        placeThreshold(primer, 1, 65, 0, 0);
        placeThreshold(primer, 2, 72, 14, 1);
        for (int i = 0; i < 16; i++) {
            set(primer, i, 64, 2, grate);
            set(primer, i, 65, 2, air);
            set(primer, i, 66, 2, air);
            set(primer, 2, 64, i, grate);
            set(primer, 2, 65, i, air);
            set(primer, 2, 66, i, air);
        }
    }
    /**
     * Deterministic Y=65..67 mouths so a trunk always meets its neighbour.
     */
    private void stitchBorders(ChunkPrimer primer, int wx0, int wz0, int zone, IBlockState grate, IBlockState hot,
                               IBlockState air) {
        int here = zone;
        mouth(primer, 0, macroZone(seed, wx0 - 1, wz0 + 8, ZONE_SIZE, 4) != here || (hash2d(seed, wx0, wz0) & 3L) != 3L, true, grate, hot, air);
        mouth(primer, 15, macroZone(seed, wx0 + 16, wz0 + 8, ZONE_SIZE, 4) != here || (hash2d(seed, wx0 + 3, wz0) & 3L) != 3L, true, grate, hot, air);
        mouth(primer, 0, macroZone(seed, wx0 + 8, wz0 - 1, ZONE_SIZE, 4) != here || (hash2d(seed, wx0, wz0 + 5) & 3L) != 3L, false, grate, hot, air);
        mouth(primer, 15, macroZone(seed, wx0 + 8, wz0 + 16, ZONE_SIZE, 4) != here || (hash2d(seed, wx0 + 9, wz0) & 3L) != 3L, false, grate, hot, air);
    }

    private void mouth(ChunkPrimer primer, int edge, boolean open, boolean alongX, IBlockState grate, IBlockState hot, IBlockState air) {
        if (!open) {
            return;
        }
        int inner = edge == 0 ? 1 : 14;
        if (alongX) {
            carveArchX(primer, edge, 8, 65, 67, 1, hot);
            set(primer, edge, FLOOR, 8, grate);
            set(primer, inner, 65, 8, air);
            set(primer, inner, 66, 8, air);
        } else {
            carveArchZ(primer, 8, edge, 65, 67, 1, hot);
            set(primer, 8, FLOOR, edge, grate);
            set(primer, 8, 65, inner, air);
        }
    }
    private void ensureSpawn(ChunkPrimer primer, IBlockState grate, IBlockState air) {
        set(primer, 8, FLOOR, 8, grate);
        set(primer, 7, FLOOR, 8, grate);
        set(primer, 9, FLOOR, 8, grate);
        set(primer, 8, FLOOR, 7, grate);
        set(primer, 8, FLOOR, 9, grate);
        for (int y = 65; y <= 67; y++) {
            set(primer, 8, y, 8, air);
            set(primer, 7, y, 8, air);
            set(primer, 9, y, 8, air);
            set(primer, 8, y, 7, air);
            set(primer, 8, y, 9, air);
        }
    }
    @Override
    public void populate(int x, int z) {
    }
    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
