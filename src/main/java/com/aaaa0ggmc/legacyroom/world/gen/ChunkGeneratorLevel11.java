package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 11 — The Endless City. Neon avenues, back-alley arcades,
 * a glitched skyline, and a rare empty metro station.
 */
public class ChunkGeneratorLevel11 extends ChunkGeneratorBackroomsBase {

    private static final int STREET = 64;

    public ChunkGeneratorLevel11(World world) {
        super(world, 0x11AE00L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 96, 4);
        IBlockState stone = Blocks.STONE.getDefaultState();
        IBlockState road = state(ModBlocks.ASPHALT_ROAD);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        IBlockState cross = state(ModBlocks.ROAD_CROSSWALK);
        fillBox(primer, 0, 1, 0, 15, STREET - 1, 15, stone);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int kind = roadKind(wx0 + x, wz0 + z);
                if (kind == 2) {
                    set(primer, x, STREET, z, cross);
                } else if (kind == 1) {
                    set(primer, x, STREET, z, road);
                } else {
                    set(primer, x, STREET, z, walk);
                }
            }
        }
        if (isLandmarkChunk(seed, chunkX, chunkZ, 7, 110)) {
            emptyMetro(primer, chunkX, chunkZ);
        } else if (zone == 0) {
            neonAvenue(primer, wx0, wz0);
        } else if (zone == 1) {
            backAlley(primer, wx0, wz0);
        } else if (zone == 2) {
            glitchedSkyline(primer, wx0, wz0);
        } else {
            nightPlaza(primer, wx0, wz0);
        }
        if (chunkX == 0 && chunkZ == 0) {
            fillBox(primer, 6, STREET, 6, 9, STREET, 9, walk);
            fillBox(primer, 6, STREET + 1, 6, 9, STREET + 3, 9, AIR);
        }
    }

    /** 0 sidewalk, 1 asphalt, 2 zebra crossing. 10-block roads every 32. */
    static int roadKind(int wx, int wz) {
        int mx = Math.floorMod(wx, 32);
        int mz = Math.floorMod(wz, 32);
        boolean roadX = mx < 10;
        boolean roadZ = mz < 10;
        if (roadX && roadZ) {
            return 2;
        }
        if (roadX || roadZ) {
            return 1;
        }
        return 0;
    }

    private void neonAvenue(ChunkPrimer primer, int wx0, int wz0) {
        for (int slot = 0; slot < 2; slot++) {
            int ox = 11 + slot * 0;
            int oz = slot == 0 ? 11 : 12;
            if (roadKind(wx0 + ox, wz0 + oz) != 0) {
                ox = 14;
                oz = 14;
            }
            if (roadKind(wx0 + ox, wz0 + oz) != 0) {
                continue;
            }
            int width = 5 + (hashInt(seed ^ 0xB11L, wx0 + slot, wz0) % 3);
            int depth = 4 + (hashInt(seed ^ 0xB12L, wx0, wz0 + slot) % 2);
            int height = 28 + (hashInt(seed ^ 0xB13L, wx0 + ox, wz0 + oz) % 33);
            int x0 = slot == 0 ? 11 : 1;
            int z0 = 11;
            if (x0 <= 9 && x0 + width > 6) {
                width = Math.max(4, 6 - x0);
            }
            buildTower(primer, x0, z0, width, depth, height, hash2d(seed, wx0 + ox, wz0 + oz));
        }
        if (roadKind(wx0 + 12, wz0 + 12) == 0) {
            set(primer, 12, STREET + 1, 12, state(ModBlocks.VENDING_MACHINE));
        }
        if (roadKind(wx0 + 13, wz0 + 11) == 0) {
            set(primer, 13, STREET + 1, 11, state(ModBlocks.NEON_SIGN_AMBER));
        }
    }

    private void buildTower(ChunkPrimer primer, int x0, int z0, int width, int depth, int height, long h) {
        int x1 = Math.min(15, x0 + width - 1);
        int z1 = Math.min(15, z0 + depth - 1);
        if (x1 - x0 < 3 || z1 - z0 < 3) {
            return;
        }
        int top = Math.min(250, STREET + height);
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState cyan = state(ModBlocks.NEON_PANEL_CYAN);
        IBlockState magenta = state(ModBlocks.NEON_PANEL_MAGENTA);
        IBlockState amber = state(ModBlocks.NEON_SIGN_AMBER);
        int band = 5 + (int) (h & 3L);
        for (int y = STREET + 1; y <= top; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    boolean shell = x == x0 || x == x1 || z == z0 || z == z1;
                    if (!shell) {
                        if (y == top) {
                            set(primer, x, y, z, concrete);
                        }
                        continue;
                    }
                    int rel = y - STREET;
                    if (rel % band == 0) {
                        int color = (int) ((h + rel) & 3L);
                        set(primer, x, y, z, color == 0 ? cyan : color == 1 ? magenta : amber);
                    } else if ((rel & 7) == 0) {
                        set(primer, x, y, z, concrete);
                    } else {
                        set(primer, x, y, z, glass);
                    }
                }
            }
        }
        int doorX = Math.min(x1 - 1, x0 + 2);
        set(primer, doorX, STREET + 1, z0, AIR);
        set(primer, doorX, STREET + 2, z0, AIR);
        set(primer, doorX + 1, STREET + 1, z0, AIR);
        if ((h & 3L) == 0L && inChunk(doorX, z0 + 2)) {
            set(primer, doorX, STREET + 1, z0 + 2, state(ModBlocks.SUPPLY_CRATE));
        }
        int ax = Math.min(x1, x0 + 1);
        fillColumn(primer, ax, top + 1, Math.min(252, top + 4), z0, concrete);
        set(primer, ax, Math.min(253, top + 5), z0, state(ModBlocks.NEON_PANEL_CYAN));
    }

    private void backAlley(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState cyan = state(ModBlocks.NEON_PANEL_CYAN);
        IBlockState magenta = state(ModBlocks.NEON_PANEL_MAGENTA);
        IBlockState amber = state(ModBlocks.NEON_SIGN_AMBER);
        int alley = 6 + (hashInt(seed ^ 0xA11E1L, wx0 >> 4, wz0 >> 4) % 3);
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                if (x >= alley && x <= alley + 4) {
                    continue;
                }
                int top = 36 + (hashInt(seed, wx0 + x, wz0 + (z >> 2)) % 28);
                for (int y = STREET + 1; y <= STREET + top && y < 250; y++) {
                    boolean face = x == alley - 1 || x == alley + 5 || x == 0 || x == 15;
                    if (face && (y - STREET) % 6 == 0) {
                        set(primer, x, y, z, ((x + y) & 1) == 0 ? cyan : magenta);
                    } else if (face) {
                        set(primer, x, y, z, glass);
                    } else if ((y & 15) == 0) {
                        set(primer, x, y, z, concrete);
                    }
                }
            }
        }
        for (int z = 1; z <= 14; z += 4) {
            int bridgeY = STREET + 14 + (hashInt(seed, wx0, wz0 + z) % 10);
            for (int x = Math.max(0, alley - 1); x <= Math.min(15, alley + 5); x++) {
                set(primer, x, bridgeY, z, concrete);
                set(primer, x, bridgeY + 1, z, amber);
            }
        }
        fillBox(primer, alley, STREET + 1, 1, alley + 3, STREET + 3, 4, AIR);
        fillBox(primer, alley, STREET + 1, 1, alley + 3, STREET + 4, 1, glass);
        set(primer, alley, STREET + 1, 1, AIR);
        set(primer, alley, STREET + 2, 1, AIR);
        set(primer, alley + 1, STREET + 1, 2, state(ModBlocks.VENDING_MACHINE));
        set(primer, alley + 2, STREET + 1, 3, state(ModBlocks.SUPPLY_CRATE));
        set(primer, alley + 1, STREET + 3, 1, magenta);
        set(primer, alley + 4, STREET, alley + 2, state(ModBlocks.ASPHALT_ROAD));
    }

    private void glitchedSkyline(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState seam = state(ModBlocks.GLITCH_SEAM);
        IBlockState amber = state(ModBlocks.NEON_SIGN_AMBER);
        buildTower(primer, 1, 11, 5, 4, 40, hash2d(seed, wx0, wz0));
        int cut = STREET + 16 + (hashInt(seed, wx0, wz0) % 8);
        fillBox(primer, 1, cut, 11, 5, cut + 3, 14, AIR);
        fillBox(primer, 1, cut + 4, 11, 7, cut + 4, 15, concrete);
        for (int x = 1; x <= 5; x++) {
            set(primer, x, cut + 2, 13, seam);
            set(primer, x, cut + 5, 12, brick);
        }
        fillBox(primer, 9, STREET + 1, 1, 14, STREET + 22, 6, glass);
        fillBox(primer, 10, STREET + 8, 2, 13, STREET + 18, 5, brick);
        fillBox(primer, 10, STREET + 9, 2, 13, STREET + 16, 5, AIR);
        set(primer, 11, STREET + 10, 3, amber);
        for (int x = 8; x <= 14; x++) {
            if (roadKind(wx0 + x, wz0 + 8) == 1 || x >= 9) {
                set(primer, x, STREET, 8, state(ModBlocks.ASPHALT_ROAD));
                set(primer, x, STREET + 1, 8, AIR);
                if (x >= 10 && x <= 13) {
                    set(primer, x, STREET + 1, 8, glass);
                    set(primer, x, STREET + 2, 8, seam);
                }
            }
        }
        set(primer, 12, STREET + 1, 12, state(ModBlocks.VENDING_MACHINE));
    }

    private void nightPlaza(ChunkPrimer primer, int wx0, int wz0) {
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        IBlockState cyan = state(ModBlocks.NEON_PANEL_CYAN);
        IBlockState magenta = state(ModBlocks.NEON_PANEL_MAGENTA);
        IBlockState amber = state(ModBlocks.NEON_SIGN_AMBER);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        for (int x = 2; x <= 13; x++) {
            for (int z = 2; z <= 13; z++) {
                set(primer, x, STREET, z, walk);
            }
        }
        for (int y = STREET + 1; y <= STREET + 11; y++) {
            IBlockState band = ((y - STREET) % 3) == 0 ? cyan : ((y - STREET) % 3) == 1 ? magenta : amber;
            set(primer, 8, y, 8, band);
            if ((y & 1) == 0) {
                set(primer, 7, y, 8, concrete);
                set(primer, 9, y, 8, concrete);
            }
        }
        for (int i = 0; i < 4; i++) {
            int x = 3 + (hashInt(seed ^ 0x71L, wx0, i) % 4);
            int z = 3 + i * 3;
            if (z > 13) {
                z = 12;
            }
            set(primer, x, STREET + 1, z, state(ModBlocks.VENDING_MACHINE));
            set(primer, 14 - i, STREET + 1, 4, state(ModBlocks.VENDING_MACHINE));
        }
        set(primer, 5, STREET + 1, 10, state(ModBlocks.SUPPLY_CRATE));
        fillBox(primer, 2, STREET + 1, 2, 3, STREET + 6, 3, concrete);
        set(primer, 2, STREET + 7, 2, cyan);
        set(primer, 3, STREET + 7, 3, magenta);
    }

    /** Empty metro: stairs down to a striped platform and a black twin tunnel. */
    private void emptyMetro(ChunkPrimer primer, int chunkX, int chunkZ) {
        IBlockState tile = state(ModBlocks.METRO_TILE);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        boolean alongX = (hash2d(seed, chunkX, chunkZ) & 1L) == 0L;
        fillBox(primer, 4, 53, 2, 11, STREET, 13, AIR);
        for (int y = 53; y <= STREET; y++) {
            set(primer, 5, y, 4, concrete);
            set(primer, 10, y, 4, concrete);
            set(primer, 5, y, 11, concrete);
            set(primer, 10, y, 11, concrete);
        }
        for (int step = 0; step < 10; step++) {
            int y = STREET - step;
            int z = 3 + step;
            if (z > 13 || y < 54) {
                break;
            }
            fillBox(primer, 6, y, z, 9, y, z, walk);
            fillBox(primer, 6, y + 1, z, 9, STREET, z, AIR);
        }
        fillBox(primer, 3, 52, 1, 12, 52, 14, tile);
        fillBox(primer, 3, 53, 1, 12, 56, 1, tile);
        fillBox(primer, 3, 53, 14, 12, 56, 14, tile);
        if (alongX) {
            fillBox(primer, 0, 53, 5, 15, 57, 7, AIR);
            fillBox(primer, 0, 53, 9, 15, 57, 11, AIR);
            for (int x = 0; x < 16; x++) {
                set(primer, x, 52, 6, state(ModBlocks.ASPHALT_ROAD));
                set(primer, x, 52, 10, state(ModBlocks.ASPHALT_ROAD));
                if ((x & 3) == 0) {
                    set(primer, x, 53, 4, tile);
                    set(primer, x, 53, 12, tile);
                }
            }
        } else {
            fillBox(primer, 4, 53, 0, 6, 57, 15, AIR);
            fillBox(primer, 9, 53, 0, 11, 57, 15, AIR);
            for (int z = 0; z < 16; z++) {
                set(primer, 5, 52, z, state(ModBlocks.ASPHALT_ROAD));
                set(primer, 10, 52, z, state(ModBlocks.ASPHALT_ROAD));
            }
        }
        set(primer, 4, 53, 8, state(ModBlocks.VENDING_MACHINE));
        set(primer, 12, 53, 8, state(ModBlocks.SUPPLY_CRATE));
        placeThreshold(primer, 4, 53, 13, 0);
        placeThreshold(primer, 8, 53, 2, 1);
        placeThreshold(primer, 12, 53, 13, 2);
        fillBox(primer, 6, STREET, 6, 9, STREET, 9, walk);
        set(primer, 7, 57, 8, state(ModBlocks.NEON_PANEL_CYAN));
        set(primer, 8, 57, 8, state(ModBlocks.NEON_PANEL_MAGENTA));
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
