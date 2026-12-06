package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 11 — The Endless Neon City.
 *
 * A fully world-coordinate driven megacity. Every query is a pure function of (seed, wx, wz)
 * so structures span chunk borders seamlessly and the 16x16 chunk grid is never visible.
 *
 * Layout per 32x32 plot (local coords):
 *   0..9   asphalt avenue / zebra intersection (roadKind)
 *   10..11 sidewalk ring (lamps, vending, skyway piers / access stairs)
 *   12..29 buildable core (skyscrapers / arcades / plazas)
 *   30..31 sidewalk ring
 * On rows where pz % 64 == 0 the skyway deck occupies local z 10..13 at Y=82, so buildings
 * there start at local z 14 and never intersect the viaduct.
 *
 * Features:
 * - Four skyscraper archetypes: stepped setback art-deco towers, twin towers with a high glass
 *   skybridge, glitched brutalist monoliths, neon back-alley arcades. Footprints 10x10..20x18,
 *   heights 30..115, enterable lobbies, spiral stair cores, terraces, helipads, neon spires,
 *   facade billboards.
 * - Elevated skyway viaduct (Y=82) along X every 64 blocks, piers on the sidewalk ring, neon
 *   railings and solid 1-step access stairs every 64 blocks.
 * - Continuous twin-bore metro (Y=52..58) along BOTH axes every 64 blocks, station halls with
 *   ticket booths, neon canopies, 1-block-step stairs and short link corridors into the bores.
 * - Grand neon plazas with holographic obelisk, sunken amphitheater and glowing bench rows.
 * - A welcome island guarantees the exact spawn (8,66,8) stands on a raised pedestrian plateau
 *   one smooth step above the Y=64 street.
 */
public class ChunkGeneratorLevel11 extends ChunkGeneratorBackroomsBase {

    private static final int STREET = 64;
    private static final int DECK = 82;

    public ChunkGeneratorLevel11(World world) {
        super(world, 0x11AE00L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        fillBox(primer, 0, 1, 0, 15, STREET - 1, 15, STONE);
        metroTunnels(primer, wx0, wz0);
        IBlockState road = state(ModBlocks.ASPHALT_ROAD);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        IBlockState cross = state(ModBlocks.ROAD_CROSSWALK);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int kind = roadKind(wx0 + x, wz0 + z);
                set(primer, x, STREET, z, kind == 2 ? cross : kind == 1 ? road : walk);
            }
        }
        int cx0 = Math.floorDiv(wx0 - 31, 32);
        int cx1 = Math.floorDiv(wx0 + 5, 32);
        int cz0 = Math.floorDiv(wz0 - 31, 32);
        int cz1 = Math.floorDiv(wz0 + 5, 32);
        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                renderPlot(primer, wx0, wz0, cx, cz);
            }
        }
        int ax0 = Math.floorDiv(wx0 - 95, 64);
        int ax1 = Math.floorDiv(wx0 - 29, 64);
        int az0 = Math.floorDiv(wz0 - 95, 64);
        int az1 = Math.floorDiv(wz0 - 29, 64);
        for (int a = ax0; a <= ax1; a++) {
            for (int b = az0; b <= az1; b++) {
                if (stationAt(a, b)) {
                    renderStation(primer, wx0, wz0, 64 * a + 44, 64 * b + 44);
                }
            }
        }
        skyway(primer, wx0, wz0);
        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                streetFurniture(primer, wx0, wz0, 32 * cx, 32 * cz);
            }
        }
        welcomeIsland(primer, wx0, wz0);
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

    private void ws(ChunkPrimer p, int ox, int oz, int wx, int y, int wz, IBlockState st) {
        set(p, wx - ox, y, wz - oz, st);
    }

    private void wf(ChunkPrimer p, int ox, int oz, int x0, int y0, int z0, int x1, int y1, int z1, IBlockState st) {
        int lx0 = Math.max(x0, ox) - ox;
        int lx1 = Math.min(x1, ox + 15) - ox;
        int lz0 = Math.max(z0, oz) - oz;
        int lz1 = Math.min(z1, oz + 15) - oz;
        if (lx0 > lx1 || lz0 > lz1) {
            return;
        }
        fillBox(p, lx0, y0, lz0, lx1, y1, lz1, st);
    }

    private IBlockState neon(long h) {
        int c = (int) Math.floorMod(h, 3L);
        return c == 0 ? state(ModBlocks.NEON_PANEL_CYAN)
                : c == 1 ? state(ModBlocks.NEON_PANEL_MAGENTA) : state(ModBlocks.NEON_SIGN_AMBER);
    }

    private int plotKind(int cx, int cz) {
        if (cx == 0 && cz == 0) {
            return 4;
        }
        if ((cx & 1) == 1 && (cz & 1) == 1 && stationAt(cx >> 1, cz >> 1)) {
            return 4;
        }
        long h = hash2d(seed ^ 0xC17E11L, cx, cz);
        int r = (int) Math.floorMod(h >>> 8, 20L);
        if (r < 6) {
            return 0;
        }
        if (r < 11) {
            return 1;
        }
        if (r < 15) {
            return 2;
        }
        if (r < 18) {
            return 3;
        }
        return 4;
    }

    private boolean stationAt(int a, int b) {
        if (a == 0 && b == 0) {
            return false;
        }
        return chance(seed, a, b, 0x5EED, 0.5f);
    }

    private int towerHeight(int cx, int cz, long h) {
        double wave = fbm2d(seed ^ 0x51DE11L, cx * 0.37, cz * 0.37);
        double u = (h & 0xFFFFL) / 65536.0;
        double v = 0.55 * wave + 0.45 * u;
        return 30 + (int) (85.0 * v * v * (3.0 - 2.0 * v));
    }

    /** Building north edge; keeps clear of the skyway deck lane on pz % 64 == 0 rows. */
    private int buildZ0(int pz, int d, long h) {
        if ((pz & 63) == 0) {
            return pz + 14 + (int) Math.floorMod(h >>> 28, (long) Math.max(1, 18 - d));
        }
        return pz + 12 + (int) Math.floorMod(h >>> 28, (long) Math.max(1, 20 - d));
    }

    private void renderPlot(ChunkPrimer p, int ox, int oz, int cx, int cz) {
        int px = 32 * cx;
        int pz = 32 * cz;
        long h = hash2d(seed ^ 0xB10C11L, cx, cz);
        int kind = plotKind(cx, cz);
        if (kind == 0) {
            setbackTower(p, ox, oz, px, pz, h);
        } else if (kind == 1) {
            twinTowers(p, ox, oz, px, pz, h);
        } else if (kind == 2) {
            glitchMonolith(p, ox, oz, px, pz, h);
        } else if (kind == 3) {
            neonArcade(p, ox, oz, px, pz, h);
        } else {
            neonPlaza(p, ox, oz, px, pz, h, cx, cz);
        }
    }

    // ------------------------------------------------------------------
    // Shared building helpers
    // ------------------------------------------------------------------

    /**
     * 3x3 spiral stair inside a 5x5 shaft. Steps are single blocks on the 8-cell perimeter,
     * so a cell is only reused 8 levels later (7 blocks of headroom, never a pinch).
     * yBase/yTop are standing-floor levels; midFloors are intermediate standing levels.
     */
    private void spiralCore(ChunkPrimer p, int ox, int oz, int sx, int sz, int yBase, int yTop,
                            int[] midFloors, IBlockState wall) {
        boolean up = yTop > yBase;
        int lo = Math.min(yBase, yTop);
        int hi = Math.max(yBase, yTop);
        wf(p, ox, oz, sx, lo, sz, sx + 4, hi + 4, sz + 4, wall);
        wf(p, ox, oz, sx + 1, lo + 1, sz + 1, sx + 3, hi + 3, sz + 3, AIR);
        int[][] cells = {{0, 0}, {1, 0}, {2, 0}, {2, 1}, {2, 2}, {1, 2}, {0, 2}, {0, 1}};
        int n = hi - lo;
        IBlockState step = state(ModBlocks.INDUSTRIAL_CONCRETE);
        for (int i = 0; i <= n; i++) {
            int[] c = cells[i & 7];
            int y = up ? yBase + i : yBase - i;
            ws(p, ox, oz, sx + 1 + c[0], y, sz + 1 + c[1], step);
        }
        // After ALL treads are placed: carve 3-tall headroom above every tread (feet, head,
        // clearance). Doing this per-tread would let a later lap's lower tread refill an
        // earlier lap's headroom; the final pass guarantees no pinch anywhere in the shaft.
        for (int i = 0; i <= n; i++) {
            int[] c = cells[i & 7];
            int y = up ? yBase + i : yBase - i;
            wf(p, ox, oz, sx + 1 + c[0], y + 1, sz + 1 + c[1], sx + 1 + c[0], y + 3, sz + 1 + c[1], AIR);
        }
        // First lap: fill solid from the shaft floor up to each tread so no air pocket is
        // ever trapped between floor and tread (a 1-high pocket under a later tread would
        // be an auditor headroom pinch). Upper laps keep their open spiral headroom.
        for (int i = 0; i <= Math.min(7, n); i++) {
            int[] c = cells[i & 7];
            int y = up ? yBase + i : yBase - i;
            wf(p, ox, oz, sx + 1 + c[0], lo + 1, sz + 1 + c[1], sx + 1 + c[0], y, sz + 1 + c[1], step);
        }
        carveDoor(p, ox, oz, sx, sz, cells[0], up ? yBase : yBase + 1);
        carveDoor(p, ox, oz, sx, sz, cells[n & 7], yTop + 1);
        if (midFloors != null) {
            for (int m : midFloors) {
                int i = m - yBase;
                if (i > 0 && i < n) {
                    carveDoor(p, ox, oz, sx, sz, cells[i & 7], m + 1);
                }
            }
        }
        // Guaranteed south doors (the south side always faces open interior / landing pads),
        // independent of the spiral phase, so entry and every exit are always passable.
        // The step just inside the south door (perimeter cell {1,2}) is exactly floor+1,
        // so a player can always step up onto it regardless of the spiral phase.
        int entryY = up ? yBase : yBase + 1;
        ws(p, ox, oz, sx + 2, entryY, sz + 4, AIR);
        ws(p, ox, oz, sx + 2, entryY + 1, sz + 4, AIR);
        ws(p, ox, oz, sx + 2, yTop + 1, sz + 4, AIR);
        ws(p, ox, oz, sx + 2, yTop + 2, sz + 4, AIR);
        if (midFloors != null) {
            for (int m : midFloors) {
                if (m > Math.min(yBase, yTop) && m < Math.max(yBase, yTop)) {
                    ws(p, ox, oz, sx + 2, m + 1, sz + 4, AIR);
                    ws(p, ox, oz, sx + 2, m + 2, sz + 4, AIR);
                }
            }
        }
    }

    /** Carve a 1-wide 2-high doorway through the shaft wall, bottom at y. */
    private void carveDoor(ChunkPrimer p, int ox, int oz, int sx, int sz, int[] c, int y) {
        int wx;
        int wz;
        if (c[0] == 0) {
            wx = sx; wz = sz + 1 + c[1];
        } else if (c[0] == 2) {
            wx = sx + 4; wz = sz + 1 + c[1];
        } else if (c[1] == 0) {
            wx = sx + 1 + c[0]; wz = sz;
        } else {
            wx = sx + 1 + c[0]; wz = sz + 4;
        }
        ws(p, ox, oz, wx, y, wz, AIR);
        ws(p, ox, oz, wx, y + 1, wz, AIR);
    }

    /** Solid landing pad around a stair shaft exit so stepping out never drops into void. */
    private void landingPad(ChunkPrimer p, int ox, int oz, int sx, int sz, int y) {
        wf(p, ox, oz, sx - 1, y, sz - 1, sx + 5, y, sz + 5, state(ModBlocks.SIDEWALK_TILE));
    }

    /** Hollow glass shell with concrete mullion bands and neon belt lines. */
    private void shell(ChunkPrimer p, int ox, int oz, int x0, int z0, int x1, int z1,
                       int y0, int y1, long color, boolean lobby) {
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        for (int y = y0; y <= y1; y++) {
            int rel = y - STREET;
            boolean belt = !lobby && rel % 6 == 0;
            boolean mullion = !lobby && (rel & 7) == 0;
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (x != x0 && x != x1 && z != z0 && z != z1) {
                        continue;
                    }
                    if (belt) {
                        ws(p, ox, oz, x, y, z, neon(color + rel));
                    } else if (mullion) {
                        ws(p, ox, oz, x, y, z, concrete);
                    } else {
                        ws(p, ox, oz, x, y, z, glass);
                    }
                }
            }
        }
    }

    private void parapet(ChunkPrimer p, int ox, int oz, int x0, int z0, int x1, int z1, int y, long color) {
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        for (int x = x0; x <= x1; x++) {
            ws(p, ox, oz, x, y, z0, concrete);
            ws(p, ox, oz, x, y, z1, concrete);
        }
        for (int z = z0 + 1; z < z1; z++) {
            ws(p, ox, oz, x0, y, z, concrete);
            ws(p, ox, oz, x1, y, z, concrete);
        }
        ws(p, ox, oz, x0, y, z0, neon(color));
        ws(p, ox, oz, x1, y, z0, neon(color + 1));
        ws(p, ox, oz, x0, y, z1, neon(color + 2));
        ws(p, ox, oz, x1, y, z1, neon(color));
    }

    /** Rooftop helipad ring, antenna spire and a maintenance closet with a threshold door. */
    private void roofDeck(ChunkPrimer p, int ox, int oz, int x0, int z0, int x1, int z1,
                          int deckY, long color, long h) {
        IBlockState amber = state(ModBlocks.NEON_SIGN_AMBER);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        int cx = (x0 + x1) / 2;
        int cz = (z0 + z1) / 2;
        if (x1 - x0 >= 6 && z1 - z0 >= 6) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                        ws(p, ox, oz, cx + dx, deckY + 1, cz + dz, ((dx + dz) & 1) == 0 ? amber : concrete);
                    }
                }
            }
            ws(p, ox, oz, cx, deckY + 1, cz, state(ModBlocks.NEON_PANEL_CYAN));
        }
        int ax = x1 - 1;
        int az = z0 + 1;
        int spireTop = Math.min(250, deckY + 5 + (int) Math.floorMod(h >>> 6, 4L));
        for (int y = deckY + 1; y <= spireTop; y++) {
            ws(p, ox, oz, ax, y, az, y == spireTop ? neon(color) : concrete);
        }
        int hx = x0 + 2;
        int hz = z1 - 2;
        if (x1 - x0 >= 8 && z1 - z0 >= 8 && Math.abs(hx - cx) > 3) {
            wf(p, ox, oz, hx - 1, deckY + 1, hz - 1, hx + 1, deckY + 3, hz + 1, concrete);
            wf(p, ox, oz, hx, deckY + 1, hz, hx, deckY + 2, hz, AIR);
            ws(p, ox, oz, hx + 1, deckY + 1, hz, AIR);
            ws(p, ox, oz, hx + 1, deckY + 2, hz, AIR);
            ws(p, ox, oz, hx + 2, deckY + 1, hz, AIR);
            ws(p, ox, oz, hx + 2, deckY + 2, hz, AIR);
            placeThreshold(p, hx + 1 - ox, deckY + 1, hz - oz, 0);
        }
    }

    private void billboard(ChunkPrimer p, int ox, int oz, int x0, int x1, int zFace, int y0, int y1, long color) {
        if (y0 <= STREET + 8 || x1 - x0 < 3) {
            return;
        }
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                boolean frame = x == x0 || x == x1 || y == y0 || y == y1;
                ws(p, ox, oz, x, y, zFace, frame ? concrete : neon(color + x * 3L + y));
            }
        }
    }

    // ------------------------------------------------------------------
    // Archetype 0 — stepped setback art-deco skyscraper
    // ------------------------------------------------------------------

    private void setbackTower(ChunkPrimer p, int ox, int oz, int px, int pz, long h) {
        int w = 14 + (int) Math.floorMod(h >>> 4, 7L);    // 14..20
        int d = 14 + (int) Math.floorMod(h >>> 12, 5L);   // 14..18
        int x0 = px + 10 + (int) Math.floorMod(h >>> 20, (long) (22 - w));
        int z0 = buildZ0(pz, d, h);
        int x1 = x0 + w - 1;
        int z1 = z0 + d - 1;
        int top = STREET + towerHeight(px / 32, pz / 32, h);
        int lobbyTop = STREET + 8;
        int f1 = STREET + 20;
        int f2 = Math.max(f1 + 12, top - 12);
        int i1 = 1;
        int i2 = 3;
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        long color = hash2d(seed ^ 0xC010L, px, pz);
        shell(p, ox, oz, x0, z0, x1, z1, STREET + 1, lobbyTop, color, true);
        wf(p, ox, oz, x0 + 1, STREET + 1, z0 + 1, x1 - 1, lobbyTop - 1, z1 - 1, AIR);
        int doorX = (x0 + x1) / 2;
        wf(p, ox, oz, doorX - 1, STREET + 1, z1, doorX + 1, STREET + 3, z1, AIR);
        ws(p, ox, oz, doorX, STREET + 4, z1, neon(color));
        ws(p, ox, oz, x0 + 2, STREET + 1, z0 + 2, state(ModBlocks.VENDING_MACHINE));
        ws(p, ox, oz, x0 + 3, STREET + 1, z0 + 2, state(ModBlocks.VENDING_MACHINE));
        wf(p, ox, oz, x1 - 4, STREET + 1, z0 + 2, x1 - 2, STREET + 1, z0 + 2, concrete);
        ws(p, ox, oz, x1 - 3, STREET + 2, z0 + 2, state(ModBlocks.NEON_SIGN_AMBER));
        if ((h & 3L) == 0L) {
            ws(p, ox, oz, x0 + 2, STREET + 1, z1 - 3, state(ModBlocks.SUPPLY_CRATE));
        }
        // Lobby roof terrace (full footprint so stair exits always have ground).
        wf(p, ox, oz, x0, lobbyTop, z0, x1, lobbyTop, z1, walk);
        parapet(p, ox, oz, x0, z0, x1, z1, lobbyTop + 1, color);
        // Mid stage.
        int mx0 = x0 + i1, mx1 = x1 - i1, mz0 = z0 + i1, mz1 = z1 - i1;
        shell(p, ox, oz, mx0, mz0, mx1, mz1, lobbyTop + 1, f1 - 1, color ^ 0x55L, false);
        wf(p, ox, oz, mx0 + 1, lobbyTop + 1, mz0 + 1, mx1 - 1, f1 - 1, mz1 - 1, AIR);
        wf(p, ox, oz, mx0, f1, mz0, mx1, f1, mz1, walk);
        parapet(p, ox, oz, mx0, mz0, mx1, mz1, f1 + 1, color ^ 0x55L);
        // Crown stage.
        int ux0 = x0 + i2, ux1 = x1 - i2, uz0 = z0 + i2, uz1 = z1 - i2;
        shell(p, ox, oz, ux0, uz0, ux1, uz1, f1 + 1, f2 - 1, color ^ 0xAA33L, false);
        wf(p, ox, oz, ux0 + 1, f1 + 1, uz0 + 1, ux1 - 1, f2 - 1, uz1 - 1, AIR);
        wf(p, ox, oz, ux0, f2, uz0, ux1, f2, uz1, concrete);
        parapet(p, ox, oz, ux0, uz0, ux1, uz1, f2 + 1, color);
        roofDeck(p, ox, oz, ux0, uz0, ux1, uz1, f2, color, h);
        // Stair shaft in the crown SW corner: fully inside crown interior (min 8x8).
        int sx = ux0 + 1;
        int sz = uz0 + 1;
        // Solid pads around the shaft on the mid terrace and roof so every possible exit
        // direction lands on ground (the lobby terrace already spans the full footprint).
        wf(p, ox, oz, sx - 1, f1, sz - 1, sx + 5, f1, sz + 5, walk);
        wf(p, ox, oz, sx - 1, f2, sz - 1, sx + 5, f2, sz + 5, concrete);
        spiralCore(p, ox, oz, sx, sz, STREET + 1, f2, new int[]{lobbyTop, f1}, concrete);
        // Clear the parapet wall directly south of the roof exit door (headroom).
        wf(p, ox, oz, sx + 2, f2 + 1, sz + 5, sx + 2, f2 + 3, sz + 5, AIR);
        billboard(p, ox, oz, mx0 + 1, mx1 - 1, mz1, f1 - 10, f1 - 5, color);
    }

    // ------------------------------------------------------------------
    // Archetype 1 — twin towers + high glass skybridge
    // ------------------------------------------------------------------

    private void twinTowers(ChunkPrimer p, int ox, int oz, int px, int pz, long h) {
        int d = 10 + (int) Math.floorMod(h >>> 12, 9L);
        int x0 = px + 10;
        int x1 = px + 31;
        int z0 = buildZ0(pz, d, h);
        int z1 = z0 + d - 1;
        int top = STREET + Math.max(52, towerHeight(px / 32, pz / 32, h));
        int bridgeY = Math.min(top - 6, STREET + 31 + (int) Math.floorMod(h >>> 16, 12L));
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        long color = hash2d(seed ^ 0x7A11L, px, pz);
        int gap0 = px + 20;
        int gap1 = px + 21;
        for (int t = 0; t < 2; t++) {
            int tx0 = t == 0 ? x0 : gap1 + 1;
            int tx1 = t == 0 ? gap0 - 1 : x1;
            shell(p, ox, oz, tx0, z0, tx1, z1, STREET + 1, top - 1, color + t * 7L, false);
            wf(p, ox, oz, tx0 + 1, STREET + 1, z0 + 1, tx1 - 1, top - 1, z1 - 1, AIR);
            wf(p, ox, oz, tx0, top, z0, tx1, top, z1, concrete);
            parapet(p, ox, oz, tx0, z0, tx1, z1, top + 1, color);
            roofDeck(p, ox, oz, tx0, z0, tx1, z1, top, color, h + t);
            int doorX = (tx0 + tx1) / 2;
            wf(p, ox, oz, doorX - 1, STREET + 1, z1, doorX + 1, STREET + 3, z1, AIR);
            ws(p, ox, oz, doorX, STREET + 4, z1, neon(color + t));
            ws(p, ox, oz, tx0 + 1, STREET + 1, z0 + 2, state(ModBlocks.VENDING_MACHINE));
            // Stair core away from the gap wall; solid bridge-floor pad around the shaft.
            int sx = t == 0 ? tx0 + 2 : tx1 - 6;
            int sz = z0 + 1;
            wf(p, ox, oz, sx - 1, bridgeY, sz - 1, sx + 5, bridgeY, sz + 5, walk);
            spiralCore(p, ox, oz, sx, sz, STREET + 1, top, new int[]{bridgeY}, concrete);
            wf(p, ox, oz, sx + 2, top + 1, sz + 5, sx + 2, top + 3, sz + 5, AIR);
            // Bridge door on the gap-facing wall aligned with the landing pad.
            int wallX = t == 0 ? tx1 : tx0;
            int doorZ = sz + 2;
            ws(p, ox, oz, wallX, bridgeY + 1, doorZ, AIR);
            ws(p, ox, oz, wallX, bridgeY + 2, doorZ, AIR);
            int padX0 = t == 0 ? wallX - 3 : wallX + 1;
            wf(p, ox, oz, padX0, bridgeY, doorZ - 1, padX0 + 2, bridgeY, doorZ + 1, walk);
            wf(p, ox, oz, padX0, bridgeY + 1, doorZ - 1, padX0 + 2, bridgeY + 3, doorZ + 1, AIR);
        }
        // Glass skybridge across the gap with neon underside lights.
        wf(p, ox, oz, gap0, bridgeY, z0 + 2, gap1, bridgeY, z0 + 4, glass);
        wf(p, ox, oz, gap0, bridgeY + 1, z0 + 2, gap1, bridgeY + 3, z0 + 2, glass);
        wf(p, ox, oz, gap0, bridgeY + 1, z0 + 4, gap1, bridgeY + 3, z0 + 4, glass);
        wf(p, ox, oz, gap0, bridgeY - 4, z0 + 3, gap1, bridgeY - 1, z0 + 3, concrete);
        ws(p, ox, oz, gap0, bridgeY - 1, z0 + 3, neon(color));
        ws(p, ox, oz, gap1, bridgeY - 1, z0 + 3, neon(color + 1));
        ws(p, ox, oz, gap0, STREET + 1, z1 - 2, state(ModBlocks.VENDING_MACHINE));
        ws(p, ox, oz, gap1, STREET + 1, z1 - 2, state(ModBlocks.VENDING_MACHINE));
        if ((h & 1L) == 0L) {
            ws(p, ox, oz, gap0, STREET + 1, z0 + 2, state(ModBlocks.SUPPLY_CRATE));
        }
        billboard(p, ox, oz, x0 + 2, gap0 - 2, z1, bridgeY - 8, bridgeY - 3, color);
    }

    // ------------------------------------------------------------------
    // Archetype 2 — glitched brutalist monolith
    // ------------------------------------------------------------------

    private void glitchMonolith(ChunkPrimer p, int ox, int oz, int px, int pz, long h) {
        int w = 12 + (int) Math.floorMod(h >>> 4, 7L);    // 12..18
        int d = 10 + (int) Math.floorMod(h >>> 12, 7L);   // 10..16
        int x0 = px + 11 + (int) Math.floorMod(h >>> 20, (long) (20 - w));
        int z0 = buildZ0(pz, d, h);
        int x1 = x0 + w - 1;
        int z1 = z0 + d - 1;
        int top = STREET + towerHeight(px / 32, pz / 32, h);
        int cut0 = STREET + 18 + (int) Math.floorMod(h >>> 36, 10L);
        int cut1 = cut0 + 4;
        int drift = 1 + (int) Math.floorMod(h >>> 44, 2L);
        int dx = ((h >>> 50) & 1L) == 0L ? drift : -drift;
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState seam = state(ModBlocks.GLITCH_SEAM);
        long color = hash2d(seed ^ 0x6117L, px, pz);
        shell(p, ox, oz, x0, z0, x1, z1, STREET + 1, cut0 - 1, color, false);
        wf(p, ox, oz, x0 + 1, STREET + 1, z0 + 1, x1 - 1, cut0 - 1, z1 - 1, AIR);
        // Glitch band: exposed brick skeleton + emissive seams (perimeter only, interior open).
        for (int x = x0; x <= x1; x++) {
            ws(p, ox, oz, x, cut0, z0, brick);
            ws(p, ox, oz, x, cut0, z1, brick);
            ws(p, ox, oz, x, cut0 + 1, z0, ((x & 1) == 0) ? seam : brick);
            ws(p, ox, oz, x, cut0 + 1, z1, ((x & 1) == 0) ? brick : seam);
            ws(p, ox, oz, x, cut1, z0, brick);
            ws(p, ox, oz, x, cut1, z1, brick);
        }
        for (int z = z0; z <= z1; z++) {
            ws(p, ox, oz, x0, cut0, z, brick);
            ws(p, ox, oz, x1, cut0, z, brick);
            ws(p, ox, oz, x0, cut0 + 1, z, brick);
            ws(p, ox, oz, x1, cut0 + 1, z, brick);
            ws(p, ox, oz, x0, cut1, z, seam);
            ws(p, ox, oz, x1, cut1, z, seam);
        }
        wf(p, ox, oz, x0, cut1 + 1, z0, x1, cut1 + 1, z1, concrete);
        // Stair core: street -> drift-band slab -> roof, anchored in the lower SW corner.
        int sx = x0 + 1;
        int sz = z0 + 1;
        // Drifted upper body, clamped so the stair shaft always stays under the roof.
        int ux0 = Math.max(px + 10, Math.min(x0, x0 + dx));
        int ux1 = ux0 + w - 1;
        shell(p, ox, oz, ux0, z0, ux1, z1, cut1 + 2, top - 1, color ^ 0x99L, false);
        wf(p, ox, oz, ux0 + 1, cut1 + 2, z0 + 1, ux1 - 1, top - 1, z1 - 1, AIR);
        wf(p, ox, oz, ux0, top, z0, ux1, top, z1, concrete);
        parapet(p, ox, oz, ux0, z0, ux1, z1, top + 1, color);
        // Support ribs under the cantilevered part (never inside the stair shaft).
        for (int x = ux0 + 1; x <= ux1 - 1; x += 3) {
            if ((x < x0 || x > x1) && (x < sx || x > sx + 4)) {
                ws(p, ox, oz, x, cut1, z0, brick);
                ws(p, ox, oz, x, cut1, z1, brick);
            }
        }
        int doorX = (x0 + x1) / 2;
        wf(p, ox, oz, doorX - 1, STREET + 1, z1, doorX + 1, STREET + 3, z1, AIR);
        ws(p, ox, oz, doorX, STREET + 4, z1, seam);
        ws(p, ox, oz, x0 + 2, STREET + 1, z0 + 2, state(ModBlocks.VENDING_MACHINE));
        ws(p, ox, oz, x1 - 2, STREET + 1, z0 + 2, state(ModBlocks.SUPPLY_CRATE));
        // Solid pad around the shaft on the band slab, then the continuous spiral.
        wf(p, ox, oz, sx - 1, cut1 + 1, sz - 1, sx + 5, cut1 + 1, sz + 5, concrete);
        spiralCore(p, ox, oz, sx, sz, STREET + 1, top, new int[]{cut1 + 1}, brick);
        wf(p, ox, oz, sx + 2, top + 1, sz + 5, sx + 2, top + 3, sz + 5, AIR);
        roofDeck(p, ox, oz, ux0, z0, ux1, z1, top, color, h);
        billboard(p, ox, oz, x0 + 2, x1 - 2, z1, cut0 - 8, cut0 - 3, color ^ 0x77L);
    }

    // ------------------------------------------------------------------
    // Archetype 3 — neon back-alley arcade
    // ------------------------------------------------------------------

    private void neonArcade(ChunkPrimer p, int ox, int oz, int px, int pz, long h) {
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        long color = hash2d(seed ^ 0xA11E11L, px, pz);
        int alley0 = px + 18 + (int) Math.floorMod(h >>> 4, 3L);
        int alley1 = alley0 + 3;
        int z0 = (pz & 63) == 0 ? pz + 14 : pz + 12;
        int z1 = pz + 29;
        int hL = 20 + (int) Math.floorMod(h >>> 8, 16L);
        int hR = 20 + (int) Math.floorMod(h >>> 16, 16L);
        wf(p, ox, oz, px + 12, STREET, pz + 12, px + 29, STREET, pz + 29, walk);
        for (int side = 0; side < 2; side++) {
            int wx0 = side == 0 ? px + 12 : alley1 + 1;
            int wx1 = side == 0 ? alley0 - 1 : px + 29;
            int top = STREET + (side == 0 ? hL : hR);
            for (int x = wx0; x <= wx1; x++) {
                for (int z = z0; z <= z1; z++) {
                    boolean face = x == wx0 || x == wx1 || z == z0 || z == z1;
                    if (!face) {
                        ws(p, ox, oz, x, top, z, concrete);
                        continue;
                    }
                    boolean alleyFace = side == 0 ? x == wx1 : x == wx0;
                    for (int y = STREET + 1; y <= top; y++) {
                        int rel = y - STREET;
                        if (alleyFace && rel % 5 == 0) {
                            ws(p, ox, oz, x, y, z, neon(color + rel + side * 3L));
                        } else if (alleyFace) {
                            ws(p, ox, oz, x, y, z, glass);
                        } else {
                            ws(p, ox, oz, x, y, z, (rel & 7) == 0 ? concrete : brick);
                        }
                    }
                }
            }
            // Shopfront doorways with recessed 3-deep alcoves along the alley face.
            int faceX = side == 0 ? wx1 : wx0;
            int inDir = side == 0 ? -1 : 1;
            for (int z = z0 + 2; z <= z1 - 2; z += 6) {
                for (int k = 0; k <= 2; k++) {
                    int ax = faceX + inDir * k;
                    wf(p, ox, oz, ax, STREET + 1, z, ax, STREET + 3, z, AIR);
                }
                int backX = faceX + inDir * 2;
                ws(p, ox, oz, backX, STREET + 1, z, state(ModBlocks.VENDING_MACHINE));
                if (((z + side) & 3) == 0) {
                    ws(p, ox, oz, faceX + inDir, STREET + 1, z + 1, state(ModBlocks.SUPPLY_CRATE));
                }
            }
        }
        // Overhead ad bridges across the alley.
        for (int z = z0 + 3; z <= z1 - 3; z += 5) {
            int bridgeY = STREET + 8 + (int) Math.floorMod(hash2d(seed ^ 0xADB0L, px, z), 6L);
            wf(p, ox, oz, alley0, bridgeY, z, alley1, bridgeY, z, concrete);
            for (int x = alley0; x <= alley1; x++) {
                ws(p, ox, oz, x, bridgeY + 1, z, neon(color + x + z));
            }
        }
        // Hidden threshold door alcove at the alley's north end.
        int alcX = alley0 + 1;
        wf(p, ox, oz, alcX - 1, STREET + 1, z0 - 1, alcX + 1, STREET + 3, z0 - 1, brick);
        wf(p, ox, oz, alcX - 1, STREET + 1, z0, alcX + 1, STREET + 3, z0 + 1, AIR);
        placeThreshold(p, alcX - ox, STREET + 1, z0 - 1 - oz, 2);
        ws(p, ox, oz, alcX, STREET + 1, z0 - 2, AIR);
        ws(p, ox, oz, alcX, STREET + 2, z0 - 2, AIR);
        ws(p, ox, oz, alcX + 2, STREET + 1, z0 + 1, state(ModBlocks.SUPPLY_CRATE));
        // Neon lamp posts down the alley edge.
        for (int z = z0 + 1; z <= z1 - 1; z += 4) {
            ws(p, ox, oz, alley0, STREET + 1, z, concrete);
            ws(p, ox, oz, alley0, STREET + 2, z, concrete);
            ws(p, ox, oz, alley0, STREET + 3, z, neon(color + z));
        }
    }

    // ------------------------------------------------------------------
    // Archetype 4 — grand neon plaza (+ spawn welcome variant)
    // ------------------------------------------------------------------

    private void neonPlaza(ChunkPrimer p, int ox, int oz, int px, int pz, long h, int cx, int cz) {
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState metro = state(ModBlocks.METRO_TILE);
        long color = hash2d(seed ^ 0x912AL, px, pz);
        boolean spawn = cx == 0 && cz == 0;
        boolean station = (cx & 1) == 1 && (cz & 1) == 1 && stationAt(cx >> 1, cz >> 1);
        wf(p, ox, oz, px + 12, STREET, pz + 12, px + 29, STREET, pz + 29, walk);
        int ocx = px + (station ? 27 : 24);
        int ocz = pz + (station ? 27 : 24);
        for (int x = Math.max(px + 12, ocx - 5); x <= Math.min(px + 29, ocx + 5); x++) {
            for (int z = Math.max(pz + 12, ocz - 5); z <= Math.min(pz + 29, ocz + 5); z++) {
                if (Math.abs(x - ocx) + Math.abs(z - ocz) <= 5) {
                    ws(p, ox, oz, x, STREET, z, metro);
                }
            }
        }
        // Holographic obelisk: stepped core wrapped in rotating neon bands.
        int obTop = STREET + 14 + (spawn ? 4 : (int) Math.floorMod(h >>> 8, 6L));
        wf(p, ox, oz, ocx - 1, STREET + 1, ocz - 1, ocx + 1, STREET + 2, ocz + 1, concrete);
        for (int y = STREET + 3; y <= obTop; y++) {
            int shrink = (y - STREET) > (obTop - STREET) * 2 / 3 ? 0 : 1;
            for (int dx = -shrink; dx <= shrink; dx++) {
                for (int dz = -shrink; dz <= shrink; dz++) {
                    boolean edge = Math.abs(dx) == shrink || Math.abs(dz) == shrink || shrink == 0;
                    ws(p, ox, oz, ocx + dx, y, ocz + dz,
                            edge ? neon(color + y) : state(ModBlocks.TOWER_GLASS));
                }
            }
        }
        ws(p, ox, oz, ocx, obTop + 1, ocz, state(ModBlocks.NEON_PANEL_CYAN));
        ws(p, ox, oz, ocx, obTop + 2, ocz, state(ModBlocks.NEON_PANEL_MAGENTA));
        if (!spawn && !station) {
            // Sunken amphitheater: 3 descending square rings around a glowing stage.
            int scx = px + 16;
            int scz = pz + 16;
            for (int r = 3; r >= 1; r--) {
                int depth = 3 - r + 1; // 1..3 below street
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        int y = STREET - depth;
                        ws(p, ox, oz, scx + dx, y, scz + dz, ((dx + dz) & 1) == 0 ? metro : walk);
                        wf(p, ox, oz, scx + dx, y + 1, scz + dz, scx + dx, STREET + 2, scz + dz, AIR);
                    }
                }
            }
            ws(p, ox, oz, scx, STREET - 3, scz, state(ModBlocks.NEON_PANEL_MAGENTA));
            wf(p, ox, oz, scx, STREET - 2, scz, scx, STREET + 2, scz, AIR);
            ws(p, ox, oz, scx, STREET - 2, scz, state(ModBlocks.NEON_PANEL_CYAN));
        }
        for (int i = 0; i < 4; i++) {
            int bx = px + 14 + i * 4;
            int bz = pz + (station ? 28 : 27);
            if (station && bx + 1 >= px + 26) {
                continue; // keep clear of the station obelisk
            }
            ws(p, ox, oz, bx, STREET + 1, bz, concrete);
            ws(p, ox, oz, bx + 1, STREET + 1, bz, concrete);
            ws(p, ox, oz, bx, STREET + 2, bz, neon(color + i));
        }
        if (!station) {
            ws(p, ox, oz, px + 13, STREET + 1, pz + 25, state(ModBlocks.VENDING_MACHINE));
            ws(p, ox, oz, px + 14, STREET + 1, pz + 25, state(ModBlocks.VENDING_MACHINE));
            ws(p, ox, oz, px + 28, STREET + 1, pz + 13, state(ModBlocks.VENDING_MACHINE));
            if ((h & 1L) == 0L) {
                ws(p, ox, oz, px + 28, STREET + 1, pz + 15, state(ModBlocks.SUPPLY_CRATE));
            }
        }
    }

    // ------------------------------------------------------------------
    // Continuous metro network — twin bores every 64 on BOTH axes
    // ------------------------------------------------------------------

    /** Bore corridor: wz mod 64 in [28..39] runs along X; wx mod 64 in [28..39] runs along Z. */
    private void metroTunnels(ChunkPrimer p, int wx0, int wz0) {
        IBlockState tile = state(ModBlocks.METRO_TILE);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState road = state(ModBlocks.ASPHALT_ROAD);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                int mz = Math.floorMod(wz, 64);
                int mx = Math.floorMod(wx, 64);
                boolean boreZ = mz >= 28 && mz <= 39;
                boolean boreX = mx >= 28 && mx <= 39;
                if (!boreZ && !boreX) {
                    continue;
                }
                wf(p, wx0, wz0, wx, 52, wz, wx, 58, wz, concrete);
                wf(p, wx0, wz0, wx, 53, wz, wx, 57, wz, AIR);
                if (boreZ && boreX) {
                    ws(p, wx0, wz0, wx, 52, wz, tile);
                    // Junction columns live only on platform corners; track lanes
                    // (off 0..3 / 8..11 on both axes) stay fully open for through traffic.
                    int offX = mx - 28;
                    int offZ = mz - 28;
                    boolean platX = offX >= 4 && offX <= 7;
                    boolean platZ = offZ >= 4 && offZ <= 7;
                    if (platX && platZ && offX % 4 == 0 && offZ % 4 == 0) {
                        wf(p, wx0, wz0, wx, 53, wz, wx, 57, wz, concrete);
                    }
                } else if (boreZ) {
                    int off = mz - 28;
                    if (off >= 4 && off <= 7) {
                        ws(p, wx0, wz0, wx, 52, wz, tile);
                        ws(p, wx0, wz0, wx, 53, wz, tile);
                        if ((wx & 7) == 0 && (off == 4 || off == 7)) {
                            ws(p, wx0, wz0, wx, 54, wz, neon(hash2d(seed, wx, wz)));
                        }
                    } else {
                        ws(p, wx0, wz0, wx, 52, wz, road);
                        if ((wx & 15) == 0 && (off == 0 || off == 11)) {
                            ws(p, wx0, wz0, wx, 55, wz, state(ModBlocks.NEON_PANEL_CYAN));
                        }
                    }
                } else {
                    int off = mx - 28;
                    if (off >= 4 && off <= 7) {
                        ws(p, wx0, wz0, wx, 52, wz, tile);
                        ws(p, wx0, wz0, wx, 53, wz, tile);
                        if ((wz & 7) == 0 && (off == 4 || off == 7)) {
                            ws(p, wx0, wz0, wx, 54, wz, neon(hash2d(seed, wx, wz)));
                        }
                    } else {
                        ws(p, wx0, wz0, wx, 52, wz, road);
                        if ((wz & 15) == 0 && (off == 0 || off == 11)) {
                            ws(p, wx0, wz0, wx, 55, wz, state(ModBlocks.NEON_PANEL_MAGENTA));
                        }
                    }
                }
            }
        }
    }

    /**
     * Station at (sx, sz) = (64a+44, 64b+44): footprint x sx..sx+14, z sz..sz+12 sits fully
     * inside plot (2a+1, 2b+1) local 12..26 / 12..24 (a plaza plot). Stairs descend along +z
     * from street 64 to platform 53; link corridors at track level connect east into the
     * Z-running bore and south into the X-running bore.
     */
    private void renderStation(ChunkPrimer p, int ox, int oz, int sx, int sz) {
        IBlockState tile = state(ModBlocks.METRO_TILE);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        long color = hash2d(seed ^ 0x57A7L, sx, sz);
        int x0 = sx;
        int x1 = sx + 14;
        int z0 = sz;
        int z1 = sz + 13;
        wf(p, ox, oz, x0, 52, z0, x1, 52, z1, tile);
        wf(p, ox, oz, x0, 53, z0, x1, 63, z1, concrete);
        // Grand hall (roof slab at 59 keeps 5 blocks of headroom over the 58 air ceiling).
        wf(p, ox, oz, x0, 59, z0, x1, 59, z1, concrete);
        wf(p, ox, oz, x0 + 1, 53, z0 + 1, x1 - 1, 58, z1 - 1, AIR);
        wf(p, ox, oz, x0 + 1, 53, z0 + 1, x1 - 1, 53, z1 - 1, tile);
        for (int x = x0 + 7; x <= x1 - 2; x += 4) {
            for (int z = z0 + 3; z <= z1 - 3; z += 4) {
                wf(p, ox, oz, x, 54, z, x, 58, z, concrete);
                ws(p, ox, oz, x, 55, z, neon(color + x + z));
            }
        }
        for (int z = z0 + 2; z <= z1 - 2; z += 3) {
            ws(p, ox, oz, x1 - 1, 54, z, state(ModBlocks.VENDING_MACHINE));
        }
        ws(p, ox, oz, x1 - 2, 54, z0 + 2, state(ModBlocks.SUPPLY_CRATE));
        ws(p, ox, oz, x0 + 6, 54, z1 - 2, state(ModBlocks.SUPPLY_CRATE));
        // East link corridor into the next Z-running bore's track bed (roofed, never leaks
        // into the station stair pit which lives at x0+1..x0+4).
        int boreXStart = sx - Math.floorMod(sx, 64) + 64 + 28;
        wf(p, ox, oz, x1, 53, z0 + 5, boreXStart + 3, 53, z0 + 7, tile);
        wf(p, ox, oz, x1, 54, z0 + 5, boreXStart + 3, 57, z0 + 7, AIR);
        wf(p, ox, oz, x1, 58, z0 + 5, boreXStart + 3, 59, z0 + 7, concrete);
        // South link corridor into the next X-running bore's track bed.
        int boreZStart = sz - Math.floorMod(sz, 64) + 64 + 28;
        wf(p, ox, oz, x0 + 9, 53, z1, x0 + 11, 53, boreZStart + 3, tile);
        wf(p, ox, oz, x0 + 9, 54, z1, x0 + 11, 57, boreZStart + 3, AIR);
        wf(p, ox, oz, x0 + 9, 58, z1, x0 + 11, 59, boreZStart + 3, concrete);
        // Straight 4-wide stair: solid risers y=64 at z0+1 down to y=54 at z0+11,
        // then one final step onto the hall floor (53) at z0+12.
        int stairX0 = x0 + 1;
        int stairX1 = x0 + 4;
        for (int i = 0; i <= 10; i++) {
            int y = STREET - i;
            int z = z0 + 1 + i;
            wf(p, ox, oz, stairX0, 53, z, stairX1, y, z, i == 10 ? tile : walk);
            wf(p, ox, oz, stairX0, y + 1, z, stairX1, Math.min(67, y + 4), z, AIR);
        }
        // Final headroom pass over every step (single-row clears above would be refilled
        // by the next step's riser body, pinching the previous step's head cell).
        for (int i = 0; i <= 10; i++) {
            int y = STREET - i;
            int z = z0 + 1 + i;
            wf(p, ox, oz, stairX0, y + 1, z, stairX1, Math.min(67, y + 4), z, AIR);
        }
        wf(p, ox, oz, stairX0, 54, z0 + 12, stairX1, 58, z0 + 12, AIR);
        // Stair side walls up through street level (stop before the landing so it stays open).
        wf(p, ox, oz, stairX0 - 1, 54, z0 + 1, stairX0 - 1, 66, z0 + 11, concrete);
        wf(p, ox, oz, stairX1 + 1, 54, z0 + 1, stairX1 + 1, 66, z0 + 11, concrete);
        // Landing floor already tile from the hall; make sure headroom above landing is clear.
        wf(p, ox, oz, stairX0, 54, z0 + 12, stairX1, 63, z0 + 12, AIR);
        // Re-open bore cells where the link corridors cross them: corridor floors sit at
        // 53 (one above the track bed at 52), which would wall off through traffic.
        for (int wx = x1; wx <= boreXStart + 3; wx++) {
            for (int wz = z0 + 5; wz <= z0 + 7; wz++) {
                int offX = Math.floorMod(wx, 64) - 28;
                if (offX >= 0 && offX <= 11) {
                    ws(p, ox, oz, wx, 52, wz, tile);
                    wf(p, ox, oz, wx, 53, wz, wx, 57, wz, AIR);
                    if (offX >= 4 && offX <= 7) {
                        ws(p, ox, oz, wx, 53, wz, tile);
                    }
                }
            }
        }
        for (int wx = x0 + 9; wx <= x0 + 11; wx++) {
            for (int wz = z1; wz <= boreZStart + 3; wz++) {
                int offZ = Math.floorMod(wz, 64) - 28;
                if (offZ >= 0 && offZ <= 11) {
                    ws(p, ox, oz, wx, 52, wz, tile);
                    wf(p, ox, oz, wx, 53, wz, wx, 57, wz, AIR);
                    if (offZ >= 4 && offZ <= 7) {
                        ws(p, ox, oz, wx, 53, wz, tile);
                    }
                }
            }
        }
        // Street mouth + neon canopy (roof kept 5 above street so the mouth has full headroom).
        wf(p, ox, oz, stairX0, STREET, z0 + 1, stairX1, STREET, z0 + 1, walk);
        wf(p, ox, oz, stairX0, STREET + 1, z0 + 1, stairX1, STREET + 3, z0 + 1, AIR);
        wf(p, ox, oz, stairX0 - 1, STREET + 1, z0, stairX0 - 1, STREET + 4, z0, concrete);
        wf(p, ox, oz, stairX1 + 1, STREET + 1, z0, stairX1 + 1, STREET + 4, z0, concrete);
        wf(p, ox, oz, stairX0 - 1, STREET + 5, z0, stairX1 + 1, STREET + 5, z0 + 2, glass);
        for (int x = stairX0 - 1; x <= stairX1 + 1; x++) {
            ws(p, ox, oz, x, STREET + 5, z0, neon(color + x));
        }
        ws(p, ox, oz, stairX0, STREET + 1, z0, state(ModBlocks.VENDING_MACHINE));
        ws(p, ox, oz, stairX1, STREET + 1, z0, state(ModBlocks.VENDING_MACHINE));
        // Glass guard rails along the open pit edges (stop before the landing row).
        for (int z = z0 + 2; z <= z0 + 11; z++) {
            ws(p, ox, oz, stairX0 - 1, STREET + 1, z, glass);
            ws(p, ox, oz, stairX1 + 1, STREET + 1, z, glass);
        }
        ws(p, ox, oz, (stairX0 + stairX1) / 2, STREET + 6, z0 + 1, state(ModBlocks.NEON_PANEL_CYAN));
    }

    // ------------------------------------------------------------------
    // Elevated skyway viaduct — Y=82 deck along X every 64 blocks
    // ------------------------------------------------------------------

    /** Deck occupies wz mod 64 in [10..13] (sidewalk ring north of the mz=0 avenue). */
    private void skyway(ChunkPrimer p, int wx0, int wz0) {
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        IBlockState glass = state(ModBlocks.TOWER_GLASS);
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int wx = wx0 + x;
                int wz = wz0 + z;
                int mz = Math.floorMod(wz, 64);
                if (mz < 10 || mz > 13) {
                    continue;
                }
                boolean edge = mz == 10 || mz == 13;
                ws(p, wx0, wz0, wx, DECK, wz, edge ? concrete : walk);
                if (edge) {
                    ws(p, wx0, wz0, wx, DECK + 1, wz, glass);
                    if ((wx & 7) == 0) {
                        ws(p, wx0, wz0, wx, DECK + 2, wz, neon(hash2d(seed ^ 0x5151L, wx, wz)));
                    }
                }
                if (!edge && (wx & 7) == 4) {
                    ws(p, wx0, wz0, wx, DECK - 1, wz, state(ModBlocks.NEON_PANEL_CYAN));
                }
                // Piers every 32 at wx mod 32 = 16..17: exactly on the sidewalk ring, never in the roadway.
                if (Math.floorMod(wx, 32) >= 16 && Math.floorMod(wx, 32) <= 17 && edge) {
                    wf(p, wx0, wz0, wx, STREET - 3, wz, wx, DECK - 1, wz, concrete);
                    ws(p, wx0, wz0, wx, STREET + 3, wz, neon(hash2d(seed ^ 0x9E1L, wx, wz)));
                }
            }
        }
        // Access stairs every 64: 18 solid risers climbing 65..82 on ring lanes mz 11..12,
        // starting at wx mod 32 = 10 so no riser ever touches the roadway. A chunk must
        // render every stair whose column span [bx, bx+17] / lane span [bz, bz+1]
        // intersects it, otherwise risers vanish at chunk borders.
        int k0 = Math.floorDiv(wx0 - 59, 64);
        int k1 = Math.floorDiv(wx0 - 27, 64);
        int j0 = Math.floorDiv(wz0 - 12, 64);
        int j1 = Math.floorDiv(wz0 + 4, 64);
        for (int k = k0; k <= k1; k++) {
            for (int j = j0; j <= j1; j++) {
                int bx = 64 * k + 42;
                int bz = 64 * j + 11;
                for (int i = 0; i <= 17; i++) {
                    int y = STREET + 1 + i;
                    int sx = bx + i;
                    // Single-wide stair on lane bz only: lane bz+1 keeps its deck slab so
                    // the viaduct walkway stays continuous past every access stair.
                    // Clear the headroom envelope FIRST (a later, taller riser's solid
                    // fill would otherwise wall off the previous step's headroom).
                    wf(p, wx0, wz0, sx, y + 1, bz, sx, y + 4, bz, AIR);
                    wf(p, wx0, wz0, sx, STREET + 1, bz, sx, y, bz, concrete);
                }
                // Guard the hatch where the stair sinks below deck level: glass rail on
                // the open side so deck walkers cannot drop into the stairwell.
                for (int i = 13; i <= 15; i++) {
                    ws(p, wx0, wz0, bx + i, DECK + 1, bz, glass);
                }
                // Landing merges onto the deck; open the railing above the top step.
                wf(p, wx0, wz0, bx + 17, DECK + 1, bz, bx + 18, DECK + 3, bz + 1, AIR);
                wf(p, wx0, wz0, bx + 18, DECK, bz, bx + 18, DECK, bz + 1, walk);
                // Vending pair beside the stair mouth on the ring (bz+2), never blocking
                // the approach lane bz-1 that players walk in from the avenue.
                ws(p, wx0, wz0, bx, STREET + 1, bz + 2, state(ModBlocks.VENDING_MACHINE));
                ws(p, wx0, wz0, bx + 1, STREET + 1, bz + 2, state(ModBlocks.VENDING_MACHINE));
            }
        }
    }

    // ------------------------------------------------------------------
    // Street furniture on the sidewalk ring
    // ------------------------------------------------------------------

    private void streetFurniture(ChunkPrimer p, int ox, int oz, int px, int pz) {
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        long color = hash2d(seed ^ 0x1A3F1L, px, pz);
        int[][] corners = {{10, 10}, {10, 21}, {21, 10}, {21, 21}};
        for (int[] c : corners) {
            int lx = px + c[0];
            int lz = pz + c[1];
            if (roadKind(lx, lz) != 0) {
                continue;
            }
            // Skip posts colliding with skyway piers/stairs on deck rows.
            if ((pz & 63) == 0 && c[1] == 10) {
                continue;
            }
            wf(p, ox, oz, lx, STREET + 1, lz, lx, STREET + 4, lz, concrete);
            ws(p, ox, oz, lx, STREET + 5, lz, neon(color + c[0] + c[1]));
        }
        int vz = pz + 16 + (int) Math.floorMod(color >>> 4, 4L);
        ws(p, ox, oz, px + 10, STREET + 1, vz, state(ModBlocks.VENDING_MACHINE));
        ws(p, ox, oz, px + 10, STREET + 1, vz + 1, state(ModBlocks.VENDING_MACHINE));
        if ((color & 3L) == 0L) {
            ws(p, ox, oz, px + 11, STREET + 1, vz, state(ModBlocks.SUPPLY_CRATE));
        }
        ws(p, ox, oz, px + 21, STREET + 1, pz + 16, concrete);
        ws(p, ox, oz, px + 21, STREET + 2, pz + 16, state(ModBlocks.NEON_SIGN_AMBER));
    }

    // ------------------------------------------------------------------
    // Spawn welcome island — exact (8,66,8) on a raised pedestrian plateau
    // ------------------------------------------------------------------

    private void welcomeIsland(ChunkPrimer p, int ox, int oz) {
        IBlockState walk = state(ModBlocks.SIDEWALK_TILE);
        IBlockState metro = state(ModBlocks.METRO_TILE);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        // Raised plateau 5..11 x 5..11 at Y=65: one smooth step above the street.
        wf(p, ox, oz, 5, STREET + 1, 5, 11, STREET + 1, 11, walk);
        wf(p, ox, oz, 5, STREET + 2, 5, 11, STREET + 8, 11, AIR);
        wf(p, ox, oz, 7, STREET + 1, 7, 9, STREET + 1, 9, metro);
        ws(p, ox, oz, 8, STREET + 1, 8, state(ModBlocks.NEON_PANEL_CYAN));
        // Corner bollard lamps on the inner sidewalk ring (never on the road square 0..9).
        int[][] posts = {{10, 10}, {10, 11}, {11, 10}, {11, 11}};
        for (int[] post : posts) {
            int lx = post[0];
            int lz = post[1];
            wf(p, ox, oz, lx, STREET + 1, lz, lx, STREET + 2, lz, concrete);
            ws(p, ox, oz, lx, STREET + 3, lz, neon(hash2d(seed ^ 0xE11L, lx, lz)));
        }
        // Welcome arch just south of the plateau; legs on the sidewalk ring, beam high
        // enough (bottom Y=69) that street traffic passes under with 4 blocks of headroom.
        wf(p, ox, oz, 6, STREET + 1, 11, 6, STREET + 4, 11, concrete);
        wf(p, ox, oz, 9, STREET + 1, 11, 9, STREET + 4, 11, concrete);
        wf(p, ox, oz, 6, STREET + 5, 11, 9, STREET + 5, 11, concrete);
        for (int x = 7; x <= 8; x++) {
            ws(p, ox, oz, x, STREET + 5, 11, neon(hash2d(seed ^ 0xA2C4L, x, 11)));
        }
        ws(p, ox, oz, 11, STREET + 1, 7, state(ModBlocks.VENDING_MACHINE));
        ws(p, ox, oz, 7, STREET + 1, 11, state(ModBlocks.VENDING_MACHINE));
        ws(p, ox, oz, 10, STREET + 1, 8, state(ModBlocks.SUPPLY_CRATE));
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
