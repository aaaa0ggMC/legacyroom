package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLadder;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 4 — Abandoned Office: an endless rainy high-rise megastructure.
 *
 * World-coordinate driven architecture (no 16x16 stamping):
 * - 32x32 tower cells, occasionally merged into 64x32 / 32x64 / 64x64 volumes,
 *   with open rainy courtyard canyon cells between them.
 * - Staggered roofs aligned to the 7-block story grid so the top story never
 *   gets crushed by the roof slab.
 * - Six interior themes (lobby avenues, sky atrium, cubicle bullpen, glass
 *   conference suites, archive vault, bare abandoned shell) selected by a
 *   macro district + per-story hash, with 3-wide ring promenades and 4-wide
 *   cross avenues.
 * - Symmetric glass skybridges decided purely from the shared edge coordinate,
 *   built cooperatively by both neighbouring chunks (never a half bridge).
 * - Stair cores and broken elevator shafts climb unobstructed to a rooftop
 *   machine-room exit; roofs carry AC plants, gardens, skylights and light paths.
 *
 * Spawn (8, 65, 8) lives in a bright dry lobby; the spawn pad is carved in
 * chunk (0,0) ONLY.
 */
public class ChunkGeneratorLevel4 extends ChunkGeneratorBackroomsBase {

    private static final int STORY_H = 7;
    private static final int BASE_FLOOR = 15;
    /** Every roof satisfies roof ≡ BASE_FLOOR (mod STORY_H) for full headroom. */
    private static final int[] ROOFS = {106, 113, 120, 127, 134, 141, 148, 155};
    private static final int CORE = 4;

    public ChunkGeneratorLevel4(World world) {
        super(world, 0x0FF1CE4L);
    }

    /** Per-chunk block palette bundle (allocated once per chunk). */
    private static final class Pal {
        final IBlockState carpet = state(ModBlocks.OFFICE_CARPET);
        final IBlockState wall = state(ModBlocks.OFFICE_WALL);
        final IBlockState tile = state(ModBlocks.CEILING_TILE);
        final IBlockState light = state(ModBlocks.FLUORESCENT_LIGHT);
        final IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);
        final IBlockState floor = state(ModBlocks.CONCRETE_FLOOR);
        final IBlockState rain = state(ModBlocks.RAIN_WINDOW);
        final IBlockState part = state(ModBlocks.OFFICE_PARTITION);
        final IBlockState vent = state(ModBlocks.VENT_GRATE);
        final IBlockState pipe = state(ModBlocks.STEAM_PIPE);
        final IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        final IBlockState plant = state(ModBlocks.OFFICE_PLANT);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        long s = seed;
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        Pal p = new Pal();

        fillBox(primer, 0, 1, 0, 15, 14, 15, STONE);

        boolean spawnChunk = chunkX == 0 && chunkZ == 0;

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = wx0 + lx;
                int wz = wz0 + lz;
                int bx = wx >> 5;
                int bz = wz >> 5;
                boolean canyon = isCanyon(s, bx, bz);
                int lx32 = Math.floorMod(wx, 32);
                int lz32 = Math.floorMod(wz, 32);

                if (canyon) {
                    buildCanyonColumn(primer, lx, lz, wx, wz, p, s);
                    continue;
                }

                long anchor = anchorOf(s, wx, wz);
                int roofY = roofOfAnchor(s, anchor, wx, wz);
                boolean core = isCore(wx, wz) && !spawnChunk;
                boolean facade = isFacade(s, wx, wz, anchor, lx32, lz32);
                int avX = wx - unpackX(anchor) * 32;
                int avZ = wz - unpackZ(anchor) * 32;
                boolean ring = (lx32 >= 1 && lx32 <= 3) || (lx32 >= 28 && lx32 <= 30)
                        || (lz32 >= 1 && lz32 <= 3) || (lz32 >= 28 && lz32 <= 30);
                boolean avenue = isAvenueLocal(avX) || isAvenueLocal(avZ);
                boolean corridor = ring || avenue;

                boolean atriumCell = chance(s, bx, bz, 74, 0.35f) && roofY >= 127;
                boolean atriumRect = atriumCell && lx32 >= 18 && lx32 <= 27 && lz32 >= 4 && lz32 <= 13;
                boolean atriumInner = atriumRect && lx32 >= 20 && lx32 <= 25 && lz32 >= 6 && lz32 <= 11;
                int nStories = (roofY - BASE_FLOOR) / STORY_H;
                int atriumBase = Math.max(2, nStories - 5);

                int district = macroZone(s, wx, wz, 96, 6);

                for (int story = 0; story < nStories; story++) {
                    int floorY = BASE_FLOOR + story * STORY_H;
                    int ceil = floorY + STORY_H - 1;
                    int rx = Math.floorDiv(wx, 24);
                    int rz = Math.floorDiv(wz, 24);
                    long th = hash2d(s ^ (story * 0x9E3779B9L), rx, rz);
                    int theme = (int) Math.floorMod(th + district, 6L);
                    if (spawnChunk && story == 7) {
                        theme = 0;
                    }

                    // Atrium structural override
                    if (atriumRect && story >= atriumBase) {
                        buildAtriumStory(primer, lx, lz, floorY, story, atriumBase, nStories,
                                atriumInner, lx32, lz32, p);
                        continue;
                    }

                    boolean bare = theme == 5;
                    if (!core) {
                        set(primer, lx, floorY, lz, bare ? p.floor : p.carpet);
                    }

                    if (core) {
                        // stair core columns are carved by stairCore()
                    } else if (facade) {
                        buildFacade(primer, lx, lz, wx, wz, floorY, ceil, story, avenue, anchor, s, p);
                    } else {
                        set(primer, lx, ceil, lz, bare ? p.concrete : p.tile);
                        placeCeilingLight(primer, lx, lz, wx, wz, ceil, theme, spawnChunk, story, p, s);
                        if (bare && (wx & 7) == 3 && (wz & 7) == 3) {
                            set(primer, lx, ceil, lz, p.pipe);
                        }
                        if (theme == 4 && (wx & 7) == 5 && (wz & 7) == 5) {
                            set(primer, lx, ceil, lz, p.vent);
                        }
                        if (!corridor) {
                            furnish(primer, lx, lz, wx, wz, floorY, story, theme, p, s);
                        }
                    }

                    // Wall clocks hug a solid floor-grounded backing wall on a single dedicated ring row
                    // (lz32==1 -> backing lz32==2) so neighbouring columns never overwrite it or create a pinch.
                    if (ring && !facade && lz32 == 1 && theme == 0 && lz + 1 <= 15
                            && Math.floorMod(hash2d(s ^ (story * 0xC13L), wx, wz), 19L) == 0L) {
                        set(primer, lx, floorY + 1, lz + 1, p.wall);
                        set(primer, lx, floorY + 2, lz + 1, p.wall);
                        set(primer, lx, floorY + 3, lz + 1, p.wall);
                        set(primer, lx, floorY + 2, lz,
                                BlockDirectionalShaped.withFacing(ModBlocks.WALL_CLOCK, EnumFacing.NORTH));
                    }
                }

                if (!core) {
                    buildRoofColumn(primer, lx, lz, wx, wz, roofY, facade, atriumInner, lx32, lz32, p);
                }
            }
        }

        if (!spawnChunk) {
            stairCore(primer, chunkX, chunkZ, p, s);
        }
        elevatorShaft(primer, chunkX, chunkZ, p, s);
        roofFurniture(primer, chunkX, chunkZ, p, s);
        skyBridge(primer, chunkX, chunkZ, p, s);
        if (spawnChunk) {
            spawnPad(primer, p);
        }
    }

    // ------------------------------------------------------------------
    // Macro structure: tower cells, canyons, anchors, roofs, facades
    // ------------------------------------------------------------------

    /** A 32x32 cell becomes an open rainy courtyard canyon unless it hosts a core. */
    private static boolean isCanyon(long s, int bx, int bz) {
        if ((bx & 1) == 0 && (bz & 1) == 0) {
            return false; // stair / elevator anchor cells are always towers
        }
        if (bx == 0 && bz == 0) {
            return false; // spawn tower
        }
        return chance(s, bx, bz, 73, 0.18f);
    }

    /** Pack two cell coords into one long anchor key. */
    private static long pack(int bx, int bz) {
        return ((long) bx << 32) ^ (bz & 0xFFFFFFFFL);
    }

    private static int unpackX(long a) {
        return (int) (a >> 32);
    }

    private static int unpackZ(long a) {
        return (int) a;
    }

    /**
     * Anchor cell of the tower volume containing (wx,wz). 64x64 super-cells decide
     * whether to merge 32x32 cells into 64x32 / 32x64 / 64x64 volumes.
     */
    private static long anchorOf(long s, int wx, int wz) {
        int bx = wx >> 5;
        int bz = wz >> 5;
        int sx = wx >> 6;
        int sz = wz >> 6;
        int mode = (int) Math.floorMod(hash2d(s ^ 0x5A17L, sx, sz), 4L);
        if (mode == 1) {
            return pack(bx & ~1, bz);
        }
        if (mode == 2) {
            return pack(bx, bz & ~1);
        }
        if (mode == 3) {
            return pack(bx & ~1, bz & ~1);
        }
        return pack(bx, bz);
    }

    /** Roof height of a tower volume, aligned to the story grid. */
    private static int roofOfAnchor(long s, long anchor, int wx, int wz) {
        long h = hash2d(s ^ 0x4F001L, unpackX(anchor), unpackZ(anchor));
        int idx = (int) Math.floorMod(h, (long) ROOFS.length);
        return ROOFS[idx];
    }

    /** Avenue mask: 4-wide cross avenues at volume-local 14..17 (and 46..49 for merged volumes). */
    private static boolean isAvenueLocal(int rel) {
        int m = Math.floorMod(rel, 32);
        return m >= 14 && m <= 17;
    }

    /** True if this column sits on the outer skin of its tower volume. */
    private static boolean isFacade(long s, int wx, int wz, long anchor, int lx32, int lz32) {
        int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] o : d) {
            int nx = wx + o[0];
            int nz = wz + o[1];
            if (isCanyon(s, nx >> 5, nz >> 5) || anchorOf(s, nx, nz) != anchor) {
                return true;
            }
        }
        return false;
    }

    /** Open rainy courtyard: sunken plaza at street level with ruins, plants and lamps. */
    private void buildCanyonColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, Pal p, long s) {
        set(primer, lx, BASE_FLOOR, lz, p.floor);
        int lx32 = Math.floorMod(wx, 32);
        int lz32 = Math.floorMod(wz, 32);
        boolean street = (lx32 >= 14 && lx32 <= 17) || (lz32 >= 14 && lz32 <= 17);
        long h = hash2d(s ^ 0xCA40L, wx, wz);
        if (!street) {
            int roll = (int) Math.floorMod(h, 23L);
            if (roll == 0) {
                set(primer, lx, BASE_FLOOR + 1, lz, p.plant);
            } else if (roll == 1) {
                set(primer, lx, BASE_FLOOR + 1, lz, p.crate);
                if ((h & 4L) == 0L) {
                    set(primer, lx, BASE_FLOOR + 2, lz, p.crate);
                }
            } else if (roll == 2 || roll == 3) {
                set(primer, lx, BASE_FLOOR + 1, lz, p.wall);
                if (roll == 3) {
                    set(primer, lx, BASE_FLOOR + 2, lz, p.wall);
                }
            } else if (roll == 4) {
                set(primer, lx, BASE_FLOOR + 1, lz, p.pipe);
            }
        } else if (lx32 == 14 && lz32 == 5) {
            // street lamp: solid post with a fluorescent head
            fillColumn(primer, lx, BASE_FLOOR + 1, BASE_FLOOR + 3, lz, p.concrete);
            set(primer, lx, BASE_FLOOR + 4, lz, p.light);
        }
    }

    /** Glass curtain-wall facade with concrete spandrels, corner piers and avenue portals. */
    private void buildFacade(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int ceil,
                             int story, boolean avenue, long anchor, long s, Pal p) {
        int avX = wx - unpackX(anchor) * 32;
        int avZ = wz - unpackZ(anchor) * 32;
        boolean corner = (avX == 0 || Math.floorMod(avX, 32) == 31)
                && (avZ == 0 || Math.floorMod(avZ, 32) == 31);
        set(primer, lx, floorY, lz, p.concrete);
        if (corner) {
            fillColumn(primer, lx, floorY + 1, ceil, lz, p.concrete);
            return;
        }
        boolean portal = avenue;
        boolean open = true;
        if (portal) {
            // canyon-facing portals open only at street level; tower-to-tower stay open
            boolean canyonSide = false;
            if (isAvenueLocal(avZ)) {
                canyonSide = (anchorOf(s, wx - 1, wz) != anchor && isCanyon(s, (wx - 1) >> 5, wz >> 5))
                        || (anchorOf(s, wx + 1, wz) != anchor && isCanyon(s, (wx + 1) >> 5, wz >> 5));
            }
            if (isAvenueLocal(avX)) {
                canyonSide = canyonSide
                        || (anchorOf(s, wx, wz - 1) != anchor && isCanyon(s, wx >> 5, (wz - 1) >> 5))
                        || (anchorOf(s, wx, wz + 1) != anchor && isCanyon(s, wx >> 5, (wz + 1) >> 5));
            }
            open = canyonSide ? story == 0 : true;
        }
        for (int y = floorY + 1; y <= ceil; y++) {
            int rel = y - floorY;
            if (portal && rel >= 1 && rel <= 3) {
                set(primer, lx, y, lz, open ? AIR : p.rain);
            } else if (rel >= 1 && rel <= 4) {
                set(primer, lx, y, lz, p.rain);
            } else if (rel == 5) {
                set(primer, lx, y, lz, p.wall);
            } else {
                set(primer, lx, y, lz, p.concrete);
            }
        }
    }

    /** Multi-story sky atrium: open void with a ring viewing gallery and glass balustrade. */
    private void buildAtriumStory(ChunkPrimer primer, int lx, int lz, int floorY, int story, int atriumBase,
                                  int nStories, boolean inner, int lx32, int lz32, Pal p) {
        int ceil = floorY + STORY_H - 1;
        if (inner) {
            if (story == atriumBase) {
                set(primer, lx, floorY, lz, p.carpet);
                long h = hash2d(seed ^ 0xA711L, lx32, lz32);
                int roll = (int) Math.floorMod(h, 11L);
                if (roll == 0) {
                    set(primer, lx, floorY + 1, lz, p.plant);
                } else if (roll == 1) {
                    set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.WATER_COOLER, EnumFacing.SOUTH));
                } else if (roll == 2) {
                    set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, EnumFacing.SOUTH));
                    set(primer, lx, floorY + 2, lz, BlockDirectionalShaped.withFacing(ModBlocks.CRT_MONITOR, EnumFacing.SOUTH));
                }
            }
            // upper stories: full-height void (no slab, no ceiling)
            return;
        }
        // ring gallery
        set(primer, lx, floorY, lz, p.carpet);
        set(primer, lx, ceil, lz, p.tile);
        if ((lx32 & 3) == 1 && (lz32 & 3) == 1) {
            set(primer, lx, ceil, lz, p.light);
        }
        boolean edge = lx32 == 20 || lx32 == 25 || lz32 == 6 || lz32 == 11;
        if (edge && story > atriumBase) {
            set(primer, lx, floorY + 1, lz, p.part);
        }
        if (story == atriumBase && (lx32 == 18 || lx32 == 27) && (lz32 & 3) == 0) {
            set(primer, lx, floorY + 1, lz, p.plant);
        }
    }

    /** Roof slab, parapet, corner piers and atrium skylight. */
    private void buildRoofColumn(ChunkPrimer primer, int lx, int lz, int wx, int wz, int roofY, boolean facade,
                                 boolean atriumInner, int lx32, int lz32, Pal p) {
        if (atriumInner) {
            set(primer, lx, roofY, lz, p.rain); // glass skylight over the void
            return;
        }
        set(primer, lx, roofY, lz, p.floor);
        boolean corner = (lx32 == 0 || lx32 == 31) && (lz32 == 0 || lz32 == 31);
        if (corner) {
            fillColumn(primer, lx, roofY + 1, roofY + 2, lz, p.concrete);
        } else if (facade) {
            set(primer, lx, roofY + 1, lz, p.wall);
        }
        // embedded roof path lights along the avenues
        if ((lx32 == 15 || lx32 == 16) && (wz & 7) == 0) {
            set(primer, lx, roofY, lz, p.light);
        } else if ((lz32 == 15 || lz32 == 16) && (wx & 7) == 0) {
            set(primer, lx, roofY, lz, p.light);
        }
    }

    private void placeCeilingLight(ChunkPrimer primer, int lx, int lz, int wx, int wz, int ceil, int theme,
                                   boolean spawnChunk, int story, Pal p, long s) {
        if (spawnChunk && story == 7) {
            if ((wx & 3) == 1 && (wz & 3) == 1) {
                set(primer, lx, ceil, lz, p.light);
            }
            return;
        }
        if (theme == 4) {
            if ((wx & 7) == 1 && (wz & 7) == 1) {
                set(primer, lx, ceil, lz, p.light);
            }
        } else if (theme == 5) {
            if ((wx & 7) == 3 && (wz & 7) == 5 && chance(s, wx >> 3, wz >> 3, 75, 0.5f)) {
                set(primer, lx, ceil, lz, p.light);
            }
        } else {
            if ((wx & 3) == 1 && (wz & 3) == 1) {
                set(primer, lx, ceil, lz, p.light);
            }
        }
    }

    // ------------------------------------------------------------------
    // Interior themes (world-coordinate driven, wide aisles, no dead grid)
    // ------------------------------------------------------------------

    private void furnish(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, int theme,
                         Pal p, long s) {
        if (theme == 0) {
            furnishLobby(primer, lx, lz, wx, wz, floorY, story, p, s);
        } else if (theme == 1) {
            furnishBullpen(primer, lx, lz, wx, wz, floorY, story, p, s);
        } else if (theme == 2) {
            furnishConference(primer, lx, lz, wx, wz, floorY, story, p, s);
        } else if (theme == 3) {
            furnishArchive(primer, lx, lz, wx, wz, floorY, story, p, s);
        } else if (theme == 4) {
            furnishCopyVault(primer, lx, lz, wx, wz, floorY, story, p, s);
        } else if (theme == 5) {
            furnishBare(primer, lx, lz, wx, wz, floorY, story, p, s);
        }
    }

    /** Executive lobby: sparse reception clusters, plants and coolers beside wide avenues. */
    private void furnishLobby(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, Pal p, long s) {
        int cx = Math.floorDiv(wx, 9);
        int cz = Math.floorDiv(wz, 9);
        int bx = Math.floorMod(wx, 9);
        int bz = Math.floorMod(wz, 9);
        long h = hash2d(s ^ (story * 0x10BB7L), cx, cz);
        if (bx == 4 && bz == 4) {
            int roll = (int) Math.floorMod(h, 5L);
            if (roll == 0) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, EnumFacing.SOUTH));
                set(primer, lx, floorY + 2, lz, BlockDirectionalShaped.withFacing(ModBlocks.CRT_MONITOR, EnumFacing.SOUTH));
            } else if (roll == 1) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.WATER_COOLER, EnumFacing.SOUTH));
            } else {
                set(primer, lx, floorY + 1, lz, p.plant);
            }
        } else if ((bx == 1 || bx == 7) && (bz == 1 || bz == 7) && (h & 3L) == 0L) {
            set(primer, lx, floorY + 1, lz, p.plant);
        } else if (bx == 4 && bz == 6 && (h & 7L) == 2L) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_CHAIR, EnumFacing.NORTH));
        }
    }

    /** Varied cubicle bullpen: 2-wide aisles, mixed bay sizes and orientations. */
    private void furnishBullpen(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, Pal p, long s) {
        long zoneH = hash2d(s ^ 0xBA7L, wx >> 4, wz >> 4);
        int bay = (zoneH & 1L) == 0L ? 6 : 8;
        int bx = Math.floorMod(wx, bay);
        int bz = Math.floorMod(wz, bay);
        int cellX = Math.floorDiv(wx, bay);
        int cellZ = Math.floorDiv(wz, bay);
        long h = hash2d(s ^ (story * 0x9E37L), cellX, cellZ);
        // 2-wide cross aisles stay clear
        if (bx <= 1 || bz <= 1) {
            if (bx == 1 && bz == 1 && (h & 15L) == 3L) {
                set(primer, lx, floorY + 1, lz, p.plant);
            }
            return;
        }
        boolean flip = (h & 1L) == 0L;
        int back = flip ? 2 : bay - 1;
        int deskRow = flip ? 3 : bay - 2;
        int chairRow = flip ? 4 : bay - 3;
        EnumFacing toChair = flip ? EnumFacing.SOUTH : EnumFacing.NORTH;
        EnumFacing toDesk = toChair.getOpposite();
        boolean side = bx == 2 || bx == bay - 1;
        boolean isPart = (bz == back && bx >= 2 && bx <= bay - 1) || (side && bz >= 2 && bz <= bay - 1);
        if (isPart && (h & 7L) != 0L) {
            set(primer, lx, floorY + 1, lz, p.part);
            set(primer, lx, floorY + 2, lz, p.part);
        } else if (bx == (bay >> 1) && bz == deskRow) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, toChair));
            if ((h & 3L) != 0L) {
                set(primer, lx, floorY + 2, lz, BlockDirectionalShaped.withFacing(ModBlocks.CRT_MONITOR, toChair));
            }
        } else if (bx == (bay >> 1) - 1 && bz == deskRow) {
            if ((h & 1L) == 0L) {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, toChair));
            } else {
                set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.FILING_CABINET, toChair));
            }
        } else if (bx == (bay >> 1) && bz == chairRow && (h & 7L) != 7L) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_CHAIR, toDesk));
        } else if (bx == (bay >> 1) + 1 && bz == deskRow && (h & 3L) == 1L) {
            set(primer, lx, floorY + 1, lz, p.plant);
        }
    }

    /** Glass conference suites: long table,环绕 chairs, copier nook. */
    private void furnishConference(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, Pal p, long s) {
        int cx = Math.floorDiv(wx, 10);
        int cz = Math.floorDiv(wz, 10);
        int bx = Math.floorMod(wx, 10);
        int bz = Math.floorMod(wz, 10);
        long h = hash2d(s ^ (story * 0xC0FFEEL), cx, cz);
        // glass room shell with a 2-wide doorway on the south side
        boolean shell = (bx == 1 || bx == 8) && bz >= 1 && bz <= 8;
        boolean topBottom = (bz == 1 || bz == 8) && bx >= 1 && bx <= 8;
        boolean door = bz == 8 && (bx == 4 || bx == 5);
        if ((shell || topBottom) && !door) {
            set(primer, lx, floorY + 1, lz, p.wall);
            set(primer, lx, floorY + 2, lz, p.rain);
            set(primer, lx, floorY + 3, lz, p.rain);
            set(primer, lx, floorY + 4, lz, p.rain);
            return;
        }
        if (bx >= 3 && bx <= 6 && bz == 4) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_DESK, EnumFacing.SOUTH));
            if (bx == 4 && (h & 1L) == 0L) {
                set(primer, lx, floorY + 2, lz, BlockDirectionalShaped.withFacing(ModBlocks.CRT_MONITOR, EnumFacing.SOUTH));
            }
        } else if (bx >= 3 && bx <= 6 && (bz == 3 || bz == 5) && (h & 3L) != 3L) {
            EnumFacing f = bz == 3 ? EnumFacing.SOUTH : EnumFacing.NORTH;
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.OFFICE_CHAIR, f));
        } else if (bx == 2 && bz == 2 && (h & 3L) == 0L) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.COPY_MACHINE, EnumFacing.SOUTH));
        } else if (bx == 7 && bz == 2 && (h & 3L) == 1L) {
            set(primer, lx, floorY + 1, lz, p.plant);
        }
    }

    /** Archive vault: tall filing-cabinet rows with 3-wide aisles. */
    private void furnishArchive(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, Pal p, long s) {
        int bz = Math.floorMod(wz, 5);
        long h = hash2d(s ^ (story * 0xA2C11L), wx >> 2, wz >> 2);
        if (bz == 0) {
            int height = 2 + (int) Math.floorMod(h, 2L);
            for (int k = 1; k <= height; k++) {
                set(primer, lx, floorY + k, lz, BlockDirectionalShaped.withFacing(ModBlocks.FILING_CABINET, EnumFacing.SOUTH));
            }
        } else if (bz == 2 && (wx & 7) == 3 && (h & 7L) == 0L) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.COPY_MACHINE, EnumFacing.SOUTH));
        }
    }

    /** Dim copy / service vault: copier arrays and cabinets, low light. */
    private void furnishCopyVault(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, Pal p, long s) {
        int bx = Math.floorMod(wx, 7);
        int bz = Math.floorMod(wz, 7);
        long h = hash2d(s ^ (story * 0xC091L), wx >> 3, wz >> 3);
        if (bx == 2 && bz == 2) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.COPY_MACHINE, EnumFacing.SOUTH));
        } else if (bx == 4 && bz == 2 && (h & 1L) == 0L) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.FILING_CABINET, EnumFacing.SOUTH));
            set(primer, lx, floorY + 2, lz, BlockDirectionalShaped.withFacing(ModBlocks.FILING_CABINET, EnumFacing.SOUTH));
        } else if (bx == 2 && bz == 5 && (h & 3L) == 1L) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.WATER_COOLER, EnumFacing.SOUTH));
        } else if (bx == 5 && bz == 5 && (h & 7L) == 2L) {
            set(primer, lx, floorY + 1, lz, p.crate);
        }
    }

    /** Abandoned bare shell: crate piles and scattered debris on exposed concrete. */
    private void furnishBare(ChunkPrimer primer, int lx, int lz, int wx, int wz, int floorY, int story, Pal p, long s) {
        long h = hash2d(s ^ (story * 0xBA2EL), wx, wz);
        int roll = (int) Math.floorMod(h, 29L);
        if (roll == 0) {
            set(primer, lx, floorY + 1, lz, p.crate);
            if ((h & 4L) == 0L) {
                set(primer, lx, floorY + 2, lz, p.crate);
            }
        } else if (roll == 1) {
            set(primer, lx, floorY + 1, lz, p.crate);
        } else if (roll == 2 && (h & 8L) == 0L) {
            set(primer, lx, floorY + 1, lz, BlockDirectionalShaped.withFacing(ModBlocks.FILING_CABINET, EnumFacing.SOUTH));
        }
    }

    // ------------------------------------------------------------------
    // Vertical cores
    // ------------------------------------------------------------------

    private static boolean isStairChunk(int chunkX, int chunkZ) {
        if (chunkX == 0 && chunkZ == 0) {
            return false; // keep spawn lobby open; spawn tower stair lives in (0, 1)
        }
        if (chunkX == 0 && chunkZ == 1) {
            return true;
        }
        return Math.floorMod(chunkX, CORE) == 0 && Math.floorMod(chunkZ, CORE) == 0;
    }

    private static boolean isCore(int wx, int wz) {
        if (!isStairChunk(wx >> 4, wz >> 4)) {
            return false;
        }
        int lx = wx & 15;
        int lz = wz & 15;
        return lx >= 4 && lx <= 11 && lz >= 5 && lz <= 10;
    }

    /**
     * Spacious switchback stairwell every 4 chunks (plus spawn tower chunk (0,1)).
     * Solid stair mass (no 1-block gaps), 6 blocks of headroom, west + east doorways
     * per story, and an open rooftop penthouse exit. Never sealed at the top.
     */
    private void stairCore(ChunkPrimer primer, int chunkX, int chunkZ, Pal p, long s) {
        if (!isStairChunk(chunkX, chunkZ)) {
            return;
        }
        int wx = chunkX * 16 + 8;
        int wz = chunkZ * 16 + 8;
        int roofY = roofOfAnchor(s, anchorOf(s, wx, wz), wx, wz);

        // Clear shaft & shell
        fillBox(primer, 4, BASE_FLOOR, 5, 11, roofY + 4, 10, AIR);
        fillBox(primer, 4, BASE_FLOOR, 5, 11, BASE_FLOOR, 10, p.concrete);
        fillBox(primer, 4, BASE_FLOOR, 5, 4, roofY + 3, 10, p.wall);
        fillBox(primer, 11, BASE_FLOOR, 5, 11, roofY + 3, 10, p.wall);
        fillBox(primer, 5, BASE_FLOOR, 5, 10, roofY + 3, 5, p.wall);
        fillBox(primer, 5, BASE_FLOOR, 10, 10, roofY + 3, 10, p.wall);

        int nStories = (roofY - BASE_FLOOR) / STORY_H;
        for (int story = 0; story < nStories; story++) {
            int floorY = BASE_FLOOR + story * STORY_H;
            // entry landing (west)
            fillBox(primer, 5, floorY, 6, 6, floorY, 9, p.concrete);
            // west + east doorways with clear approach
            fillBox(primer, 4, floorY + 1, 7, 4, floorY + 3, 8, AIR);
            fillBox(primer, 3, floorY, 7, 3, floorY, 8, p.carpet);
            fillBox(primer, 3, floorY + 1, 7, 3, floorY + 3, 8, AIR);
            fillBox(primer, 11, floorY + 1, 7, 11, floorY + 3, 8, AIR);
            fillBox(primer, 12, floorY, 7, 12, floorY, 8, p.carpet);
            fillBox(primer, 12, floorY + 1, 7, 12, floorY + 3, 8, AIR);

            // Flight 1 (north lane z6..7) rising east, solid mass below each step
            for (int step = 0; step < 4; step++) {
                int sy = floorY + 1 + step;
                fillColumn(primer, 6 + step, floorY + 1, sy, 6, p.concrete);
                fillColumn(primer, 6 + step, floorY + 1, sy, 7, p.concrete);
            }
            // mid landing (east)
            fillBox(primer, 10, floorY + 4, 6, 10, floorY + 4, 9, p.concrete);
            // Flight 2 (south lane z8..9) rising west, solid mass
            for (int step = 0; step < 3; step++) {
                int sy = floorY + 5 + step;
                fillColumn(primer, 9 - step, floorY + 1, sy, 8, p.concrete);
                fillColumn(primer, 9 - step, floorY + 1, sy, 9, p.concrete);
            }
            set(primer, 8, floorY + 4, 5, p.light);
        }

        // Carve 3-block walking clearance above every step & landing AFTER all
        // stories' masses are placed, so the next flight never refills the void.
        for (int story = 0; story < nStories; story++) {
            int floorY = BASE_FLOOR + story * STORY_H;
            for (int step = 0; step < 4; step++) {
                int sy = floorY + 1 + step;
                fillBox(primer, 6 + step, sy + 1, 6, 6 + step, sy + 3, 7, AIR);
            }
            fillBox(primer, 10, floorY + 5, 6, 10, floorY + 7, 9, AIR);
            for (int step = 0; step < 3; step++) {
                int sy = floorY + 5 + step;
                fillBox(primer, 9 - step, sy + 1, 8, 9 - step, sy + 3, 9, AIR);
            }
            // entry landing headroom (above the landing slab, never erasing steps)
            fillBox(primer, 5, floorY + 2, 6, 6, floorY + 4, 9, AIR);
        }

        // rooftop penthouse landing + open exit onto the rainy roof
        fillBox(primer, 5, roofY, 6, 6, roofY, 9, p.concrete);
        fillBox(primer, 4, roofY + 4, 5, 11, roofY + 4, 10, p.concrete);
        set(primer, 7, roofY + 4, 7, p.light);
        set(primer, 8, roofY + 4, 8, p.light);
        fillBox(primer, 4, roofY + 1, 7, 4, roofY + 3, 8, AIR);
        fillBox(primer, 3, roofY + 1, 7, 3, roofY + 3, 8, AIR);
    }

    /**
     * Broken elevator shaft with a wall-hugging service ladder climbing unobstructed
     * to a rooftop machine-room exit. Safety ledges + wrecked car debris mid-shaft.
     * The top is NEVER sealed: ladder passes the roof slab into an open doorway.
     */
    private void elevatorShaft(ChunkPrimer primer, int chunkX, int chunkZ, Pal p, long s) {
        if (Math.floorMod(chunkX, CORE) != 1 || Math.floorMod(chunkZ, CORE) != 0) {
            return;
        }
        int wx = chunkX * 16 + 12;
        int wz = chunkZ * 16 + 3;
        int roofY = roofOfAnchor(s, anchorOf(s, wx, wz), wx, wz);

        // shell walls (perimeter) full height, interior cleared
        fillBox(primer, 11, BASE_FLOOR + 1, 2, 14, roofY + 3, 5, p.wall);
        fillBox(primer, 12, BASE_FLOOR + 1, 3, 13, roofY + 3, 4, AIR);
        fillBox(primer, 11, BASE_FLOOR, 2, 14, BASE_FLOOR, 5, p.concrete);

        // continuous wall-hugging ladder on the north wall (faces SOUTH toward -Z wall)
        IBlockState ladderState = BlockPoolLadder.withState(ModBlocks.IRON_LADDER, EnumFacing.SOUTH, false);
        fillColumn(primer, 12, BASE_FLOOR + 1, roofY + 1, 3, ladderState);

        int nStories = (roofY - BASE_FLOOR) / STORY_H;
        for (int story = 0; story < nStories; story++) {
            int floorY = BASE_FLOOR + story * STORY_H;
            // doorway south wall + clear approach into the office
            fillBox(primer, 12, floorY + 1, 5, 13, floorY + 3, 5, AIR);
            fillBox(primer, 12, floorY, 6, 13, floorY, 6, p.carpet);
            fillBox(primer, 12, floorY + 1, 6, 13, floorY + 3, 6, AIR);
            // safety ledge + wrecked car debris on alternating stories
            if ((story & 3) == 2) {
                set(primer, 13, floorY, 3, p.concrete);
                set(primer, 13, floorY, 4, p.concrete);
                set(primer, 13, floorY + 1, 4, p.crate);
            }
            if ((story & 3) == 0) {
                set(primer, 13, floorY + 4, 3, p.light);
            }
        }

        // rooftop machine room: open exit doorway, roof slab with lights, no ladder cap
        fillBox(primer, 12, roofY + 1, 5, 13, roofY + 3, 5, AIR);
        set(primer, 13, roofY, 3, p.concrete);
        set(primer, 13, roofY, 4, p.concrete);
        fillBox(primer, 11, roofY + 4, 2, 14, roofY + 4, 5, p.concrete);
        set(primer, 12, roofY + 4, 3, p.light);
        set(primer, 13, roofY + 4, 4, p.light);
        // clear approach onto the roof outside the machine room
        fillBox(primer, 12, roofY + 1, 6, 13, roofY + 3, 6, AIR);
    }

    // ------------------------------------------------------------------
    // Rooftop scenery
    // ------------------------------------------------------------------

    private void roofFurniture(ChunkPrimer primer, int chunkX, int chunkZ, Pal p, long s) {
        int wx = chunkX * 16 + 8;
        int wz = chunkZ * 16 + 8;
        int bx = wx >> 5;
        int bz = wz >> 5;
        if (isCanyon(s, bx, bz) || isCore(wx, wz)) {
            return;
        }
        int roofY = roofOfAnchor(s, anchorOf(s, wx, wz), wx, wz);
        // AC machine room
        if (chance(s, chunkX, chunkZ, 47, 0.5f)) {
            int x0 = 3 + (hashInt(s, chunkX, chunkZ) % 4);
            int z0 = 3 + (hashInt(s ^ 3L, chunkZ, chunkX) % 4);
            fillBox(primer, x0, roofY + 1, z0, x0 + 3, roofY + 3, z0 + 2, p.concrete);
            set(primer, x0 + 1, roofY + 4, z0 + 1, p.vent);
            set(primer, x0 + 2, roofY + 2, z0, p.pipe);
            set(primer, x0 + 2, roofY + 3, z0, p.pipe);
        }
        // rooftop water tank on legs
        if (chance(s, chunkX, chunkZ, 49, 0.3f)) {
            int x0 = 11;
            int z0 = 11;
            fillColumn(primer, x0, roofY + 1, roofY + 2, z0, p.concrete);
            fillColumn(primer, x0 + 2, roofY + 1, roofY + 2, z0, p.concrete);
            fillColumn(primer, x0, roofY + 1, roofY + 2, z0 + 2, p.concrete);
            fillColumn(primer, x0 + 2, roofY + 1, roofY + 2, z0 + 2, p.concrete);
            fillBox(primer, x0, roofY + 3, z0, x0 + 2, roofY + 4, z0 + 2, p.wall);
            set(primer, x0 + 1, roofY + 5, z0 + 1, p.vent);
        }
        // rainy roof garden cluster
        if (chance(s, chunkX, chunkZ, 52, 0.4f)) {
            int gx = 4 + (hashInt(s ^ 7L, chunkX, chunkZ) % 3);
            int gz = 12;
            for (int dx = 0; dx < 3; dx++) {
                if ((hash2d(s, chunkX * 3 + dx, chunkZ) & 1L) == 0L) {
                    set(primer, gx + dx, roofY + 1, gz, p.plant);
                }
            }
        }
        // supply crates
        if (chance(s, chunkX, chunkZ, 48, 0.3f)) {
            set(primer, 13, roofY + 1, 4, p.crate);
            if ((hash2d(s, chunkX, chunkZ) & 1L) == 0L) {
                set(primer, 14, roofY + 1, 4, p.crate);
            }
        }
    }

    // ------------------------------------------------------------------
    // Symmetric cross-chunk glass skybridges
    // ------------------------------------------------------------------

    /** Shared-cell bridge decision (identical from every chunk touching the span). */
    private static boolean bridgeActive(long s, int cbx, int cbz, int salt) {
        return chance(s, cbx, cbz, salt, 0.45f);
    }

    private void skyBridge(ChunkPrimer primer, int chunkX, int chunkZ, Pal p, long s) {
        int wx0 = chunkX * 16;
        int wz0 = chunkZ * 16;
        // East-west 2-wide enclosed glass skybridges spanning wz = cbz*32 + 14..17
        int cbz0 = Math.floorDiv(wz0 - 17, 32);
        int cbz1 = Math.floorDiv(wz0 + 15, 32);
        for (int cbz = cbz0; cbz <= cbz1; cbz++) {
            int zMin = cbz * 32 + 14;
            int zMax = cbz * 32 + 17;
            if (zMax < wz0 || zMin > wz0 + 15) {
                continue;
            }
            int cbx0 = Math.floorDiv(wx0 - 32, 32);
            int cbx1 = Math.floorDiv(wx0 + 47, 32);
            for (int cbx = cbx0; cbx <= cbx1; cbx++) {
                buildBridgeX(primer, cbx, cbz, wx0, wz0, p, s);
            }
        }
        // North-south 2-wide enclosed glass skybridges spanning wx = cbx*32 + 14..17
        int cbx0 = Math.floorDiv(wx0 - 17, 32);
        int cbx1 = Math.floorDiv(wx0 + 15, 32);
        for (int cbx = cbx0; cbx <= cbx1; cbx++) {
            int xMin = cbx * 32 + 14;
            int xMax = cbx * 32 + 17;
            if (xMax < wx0 || xMin > wx0 + 15) {
                continue;
            }
            int nsZ0 = Math.floorDiv(wz0 - 32, 32);
            int nsZ1 = Math.floorDiv(wz0 + 47, 32);
            for (int cbz = nsZ0; cbz <= nsZ1; cbz++) {
                buildBridgeZ(primer, cbx, cbz, wx0, wz0, p, s);
            }
        }
    }

    private void buildBridgeX(ChunkPrimer primer, int cbx, int cbz, int wx0, int wz0, Pal p, long s) {
        if (!isCanyon(s, cbx, cbz) || isCanyon(s, cbx - 1, cbz) || isCanyon(s, cbx + 1, cbz)) {
            return;
        }
        if (!bridgeActive(s, cbx, cbz, 50)) {
            return;
        }
        int ax = cbx * 32 - 1;
        int bx = cbx * 32 + 32;
        int refZ = cbz * 32 + 15;
        long anchorA = anchorOf(s, ax, refZ);
        long anchorB = anchorOf(s, bx, refZ);
        if (!isAvenueLocal(refZ - unpackZ(anchorA) * 32) || !isAvenueLocal(refZ - unpackZ(anchorB) * 32)) {
            return;
        }
        int roofA = roofOfAnchor(s, anchorA, ax, refZ);
        int roofB = roofOfAnchor(s, anchorB, bx, refZ);
        int y = Math.min(roofA, roofB) - STORY_H;
        int spanStart = cbx * 32 - 1;
        int spanEnd = cbx * 32 + 32;
        for (int wx = spanStart; wx <= spanEnd; wx++) {
            int lx = wx - wx0;
            if (lx < 0 || lx > 15) {
                continue;
            }
            boolean end = wx == spanStart || wx == spanEnd;
            for (int dz = 0; dz < 4; dz++) {
                int wz = cbz * 32 + 14 + dz;
                int lz = wz - wz0;
                if (lz < 0 || lz > 15) {
                    continue;
                }
                boolean sideWall = (dz == 0 || dz == 3);
                if (sideWall) {
                    if (!end) {
                        set(primer, lx, y, lz, p.concrete);
                        set(primer, lx, y + 1, lz, p.rain);
                        set(primer, lx, y + 2, lz, p.rain);
                        set(primer, lx, y + 3, lz, p.rain);
                        set(primer, lx, y + 4, lz, p.concrete);
                    }
                } else {
                    set(primer, lx, y, lz, p.floor);
                    set(primer, lx, y + 1, lz, AIR);
                    set(primer, lx, y + 2, lz, AIR);
                    set(primer, lx, y + 3, lz, AIR);
                    if (!end) {
                        set(primer, lx, y + 4, lz, ((wx & 3) == 0 && dz == 1) ? p.light : p.concrete);
                    }
                }
            }
        }
    }

    private void buildBridgeZ(ChunkPrimer primer, int cbx, int cbz, int wx0, int wz0, Pal p, long s) {
        if (!isCanyon(s, cbx, cbz) || isCanyon(s, cbx, cbz - 1) || isCanyon(s, cbx, cbz + 1)) {
            return;
        }
        if (!bridgeActive(s, cbx, cbz, 51)) {
            return;
        }
        int az = cbz * 32 - 1;
        int bz = cbz * 32 + 32;
        int refX = cbx * 32 + 15;
        long anchorA = anchorOf(s, refX, az);
        long anchorB = anchorOf(s, refX, bz);
        if (!isAvenueLocal(refX - unpackX(anchorA) * 32) || !isAvenueLocal(refX - unpackX(anchorB) * 32)) {
            return;
        }
        int roofA = roofOfAnchor(s, anchorA, refX, az);
        int roofB = roofOfAnchor(s, anchorB, refX, bz);
        int y = Math.min(roofA, roofB) - STORY_H;
        int spanStart = cbz * 32 - 1;
        int spanEnd = cbz * 32 + 32;
        for (int wz = spanStart; wz <= spanEnd; wz++) {
            int lz = wz - wz0;
            if (lz < 0 || lz > 15) {
                continue;
            }
            boolean end = wz == spanStart || wz == spanEnd;
            for (int dx = 0; dx < 4; dx++) {
                int wx = cbx * 32 + 14 + dx;
                int lx = wx - wx0;
                if (lx < 0 || lx > 15) {
                    continue;
                }
                boolean sideWall = (dx == 0 || dx == 3);
                if (sideWall) {
                    if (!end) {
                        set(primer, lx, y, lz, p.concrete);
                        set(primer, lx, y + 1, lz, p.rain);
                        set(primer, lx, y + 2, lz, p.rain);
                        set(primer, lx, y + 3, lz, p.rain);
                        set(primer, lx, y + 4, lz, p.concrete);
                    }
                } else {
                    set(primer, lx, y, lz, p.floor);
                    set(primer, lx, y + 1, lz, AIR);
                    set(primer, lx, y + 2, lz, AIR);
                    set(primer, lx, y + 3, lz, AIR);
                    if (!end) {
                        set(primer, lx, y + 4, lz, ((wz & 3) == 0 && dx == 1) ? p.light : p.concrete);
                    }
                }
            }
        }
    }

    /** Dry bright lobby pad at the teleporter, carved in chunk (0,0) ONLY. */
    private void spawnPad(ChunkPrimer primer, Pal p) {
        fillBox(primer, 6, 64, 6, 10, 64, 10, p.carpet);
        fillBox(primer, 6, 65, 6, 10, 67, 10, AIR);
        set(primer, 8, 65, 8, AIR);
        set(primer, 8, 66, 8, AIR);
        set(primer, 8, 67, 8, AIR);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
