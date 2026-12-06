package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolLayoutGraph;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolLayoutGraph.PoolRegion;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolLayoutGraph.PoolVolume;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolLayoutGraph.SkyBridge;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolLayoutGraph.VolumeKind;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 37 — The Poolrooms (Staggered Multi-Size 3D Box-Garden Megastructure).
 * <p>
 * Rasterizes deterministic 64x64 {@link PoolRegion} layouts from {@link PoolLayoutGraph}:
 * unequal-sized architectural volumes (14..44 wide/deep, 10..28 tall, staggered across Y=46..106)
 * separated by real open-sky void chasms and linked by crisp white-porcelain sky-bridges and
 * stepped stair-viaducts. Every water basin is strictly level and enclosed inside white/cyan
 * porcelain walls, populated with 3D pool furniture and translucent skylight glazing.
 */
public class ChunkGeneratorLevel37 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel37(World world) {
        super(world, 0x373737L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        Palette p = new Palette(this);

        int rx = Math.floorDiv(chunkX, PoolLayoutGraph.REGION_CHUNKS);
        int rz = Math.floorDiv(chunkZ, PoolLayoutGraph.REGION_CHUNKS);
        int offX = Math.floorMod(chunkX, PoolLayoutGraph.REGION_CHUNKS) * 16; // 0, 16, 32, 48
        int offZ = Math.floorMod(chunkZ, PoolLayoutGraph.REGION_CHUNKS) * 16;

        PoolRegion region = PoolLayoutGraph.getRegion(seed, rx, rz);

        // Pass 1: Rasterize every architectural volume overlapping this chunk
        // Open sky void stays completely AIR between staggered buildings!
        for (PoolVolume v : region.volumes) {
            if (v.x1 < offX || v.x0 > offX + 15 || v.z1 < offZ || v.z0 > offZ + 15) {
                continue;
            }
            renderVolume(primer, v, offX, offZ, p);
        }

        // Pass 2: Rasterize sky-bridges & stepped stair-viaducts across the void
        // (and punch clean arched doorways where a bridge meets an enclosed volume wall!)
        for (SkyBridge b : region.bridges) {
            renderBridge(primer, b, offX, offZ, p);
        }

        // Pass 3: Rare landmark threshold door (~1 per 121 chunks) on a valid volume deck
        if (isLandmarkChunk(seed, chunkX, chunkZ, 11, 372) && !(chunkX == 0 && chunkZ == 0)) {
            int cxLocal = offX + 8;
            int czLocal = offZ + 8;
            for (PoolVolume v : region.volumes) {
                if (cxLocal >= v.x0 + 2 && cxLocal <= v.x1 - 2 && czLocal >= v.z0 + 2 && czLocal <= v.z1 - 2) {
                    int dy = v.baseY + 1;
                    fillBox(primer, 6, dy - 1, 6, 10, dy - 1, 10, p.white);
                    fillBox(primer, 6, dy, 6, 10, dy + 3, 10, AIR);
                    placeThreshold(primer, 8, dy, 8, (v.salt & 1L) == 0L ? 2 : 1);
                    break;
                }
            }
        }

        // Pass 4: Safe dry sunlit spawn landing at chunk (0, 0) (player spawns at (8, 66, 8))
        if (chunkX == 0 && chunkZ == 0) {
            fillBox(primer, 5, 63, 5, 11, 65, 11, p.white);
            fillBox(primer, 5, 66, 5, 11, 71, 11, AIR);
            set(primer, 5, 66, 5, p.buoy);
            set(primer, 11, 66, 5, p.umbrella);
            set(primer, 5, 66, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.NORTH));
            set(primer, 11, 66, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.NORTH));
        }
    }

    // ---------------------------------------------------------------------
    // Volume Rasterizer (Clipped cleanly to this 16x16 chunk slice)
    // ---------------------------------------------------------------------

    private void renderVolume(ChunkPrimer primer, PoolVolume v, int offX, int offZ, Palette p) {
        int gx0 = Math.max(v.x0, offX);
        int gx1 = Math.min(v.x1, offX + 15);
        int gz0 = Math.max(v.z0, offZ);
        int gz1 = Math.min(v.z1, offZ + 15);

        int y0 = v.baseY;
        int topY = v.topY();
        int w = v.width();
        int d = v.depth();
        boolean alongX = w >= d;

        // 1. Structural monolith slab under volume (y0 - 4 .. y0) + slender corner piers descending into sky void
        for (int gx = gx0; gx <= gx1; gx++) {
            int lx = gx - offX;
            boolean edgeX = (gx == v.x0 || gx == v.x1);
            boolean pierX = (gx == v.x0 + 1 || gx == v.x1 - 1);
            for (int gz = gz0; gz <= gz1; gz++) {
                int lz = gz - offZ;
                boolean edgeZ = (gz == v.z0 || gz == v.z1);
                boolean pierZ = (gz == v.z0 + 1 || gz == v.z1 - 1);

                // Clean 4-block thick floating porcelain plinth underside
                fillColumn(primer, lx, y0 - 4, y0, lz, p.white);

                // Slender architectural stilts descending 26 blocks into mist at the 4 corners
                if (pierX && pierZ) {
                    fillColumn(primer, lx, Math.max(4, y0 - 28), y0 - 5, lz, p.pillar);
                }

                if (v.openSky) {
                    // Open-sky terrace: clean low white parapet around outer edge, sky completely open above!
                    if (edgeX || edgeZ) {
                        set(primer, lx, y0 + 1, lz, p.white);
                    }
                } else {
                    // Enclosed Poolrooms hall: solid crisp white porcelain walls + ceiling slab at topY
                    if (edgeX || edgeZ) {
                        fillColumn(primer, lx, y0 + 1, topY, lz, p.white);
                        // Tall architectural translucent window bands on upper wall for dreamy daylight
                        if (!edgeX || !edgeZ) {
                            int span = edgeX ? (gz - v.z0) : (gx - v.x0);
                            if (span >= 3 && span <= (edgeX ? d : w) - 4 && (span % 4 != 0)) {
                                int winBot = y0 + Math.max(4, v.height / 2);
                                int winTop = topY - 2;
                                if (winTop >= winBot) {
                                    fillColumn(primer, lx, winBot, winTop, lz, p.glass);
                                }
                            }
                        }
                    } else {
                        fillColumn(primer, lx, y0 + 1, topY - 1, lz, AIR);
                        set(primer, lx, topY, lz, p.white);
                    }
                }
            }
        }

        // 2. Interior Basin & Architectural Pattern tailored to VolumeKind
        switch (v.kind) {
            case OLYMPIC_NATATORIUM:
                decorateOlympicNatatorium(primer, v, gx0, gx1, gz0, gz1, offX, offZ, alongX, p);
                break;
            case GRAND_CATHEDRAL:
                decorateGrandCathedral(primer, v, gx0, gx1, gz0, gz1, offX, offZ, p);
                break;
            case SUNLIT_TERRACE:
                decorateSunlitTerrace(primer, v, gx0, gx1, gz0, gz1, offX, offZ, p);
                break;
            case COLONNADE_PAVILION:
                decorateColonnadePavilion(primer, v, gx0, gx1, gz0, gz1, offX, offZ, p);
                break;
            case ROMAN_BATH_COURT:
                decorateRomanBathCourt(primer, v, gx0, gx1, gz0, gz1, offX, offZ, p);
                break;
            case DIVING_TOWER:
                decorateDivingTower(primer, v, gx0, gx1, gz0, gz1, offX, offZ, p);
                break;
        }

        // 3. Optional Setback Open-Sky Rooftop Sun Pool Deck on top of enclosed halls!
        if (!v.openSky && v.hasUpperDeck && w >= 16 && d >= 16) {
            decorateSetbackRoofDeck(primer, v, gx0, gx1, gz0, gz1, offX, offZ, p);
        }
    }

    /** Long Olympic swimming hall: sunken 2-deep lap pool, swim lane ropes, diving boards, ladders & skylights. */
    private void decorateOlympicNatatorium(ChunkPrimer primer, PoolVolume v,
                                           int gx0, int gx1, int gz0, int gz1, int offX, int offZ,
                                           boolean alongX, Palette p) {
        int y0 = v.baseY;
        int topY = v.topY();
        int px0 = v.x0 + 3, px1 = v.x1 - 3;
        int pz0 = v.z0 + 3, pz1 = v.z1 - 3;
        if (px1 - px0 < 4 || pz1 - pz0 < 4) return;

        int midX = (px0 + px1) / 2;
        int midZ = (pz0 + pz1) / 2;
        IBlockState rope = BlockDirectionalShaped.withFacing(ModBlocks.POOL_LANE_ROPE,
                alongX ? EnumFacing.EAST : EnumFacing.NORTH);

        for (int gx = gx0; gx <= gx1; gx++) {
            int lx = gx - offX;
            for (int gz = gz0; gz <= gz1; gz++) {
                int lz = gz - offZ;
                boolean inPool = gx >= px0 && gx <= px1 && gz >= pz0 && gz <= pz1;
                if (inPool) {
                    boolean laneStripe = alongX ? (Math.abs(gz - midZ) == 2) : (Math.abs(gx - midX) == 2);
                    set(primer, lx, y0 - 2, lz, laneStripe ? p.deep : p.cyan);
                    set(primer, lx, y0 - 1, lz, WATER);
                    set(primer, lx, y0, lz, WATER);
                    // Floating 3D lane divider rope down the exact center of the lap pool
                    if ((alongX && gz == midZ) || (!alongX && gx == midX)) {
                        set(primer, lx, y0 + 1, lz, rope);
                    }
                    if (gx == midX && gz == midZ) {
                        set(primer, lx, y0 - 2, lz, p.drain);
                    }
                }
                // Skylight ribbon along ceiling center
                if (!v.openSky && gx >= px0 + 1 && gx <= px1 - 1 && gz >= pz0 + 1 && gz <= pz1 - 1) {
                    if ((alongX && Math.abs(gz - midZ) <= 1) || (!alongX && Math.abs(gx - midX) <= 1)) {
                        set(primer, lx, topY, lz, p.glass);
                    }
                }
            }
        }

        // Ladders inside pool corners + cantilevered diving board + deck props (clipped safely!)
        putPoolLadder(primer, px0, y0 - 1, y0 + 1, pz0 + 1, offX, offZ, p);
        putPoolLadder(primer, px1, y0 - 1, y0 + 1, pz1 - 1, offX, offZ, p);
        if (alongX) {
            putLocal(primer, px0 - 1, y0 + 1, midZ - 1, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.EAST));
            putLocal(primer, px0 - 1, y0 + 1, pz0 + 1, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.EAST));
            putLocal(primer, midX, y0 + 1, v.z0 + 2, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
            putLocal(primer, midX, y0 + 1, v.z1 - 2, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.NORTH));
        } else {
            putLocal(primer, midX - 1, y0 + 1, pz0 - 1, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.SOUTH));
            putLocal(primer, px0 + 1, y0 + 1, pz0 - 1, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.SOUTH));
            putLocal(primer, v.x0 + 2, y0 + 1, midZ, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.EAST));
            putLocal(primer, v.x1 - 2, y0 + 1, midZ, offX, offZ,
                    BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.WEST));
        }
        putLocal(primer, v.x0 + 2, y0 + 1, v.z0 + 2, offX, offZ, p.buoy);
        putLocal(primer, v.x1 - 2, y0 + 1, v.z1 - 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.NORTH));
    }

    /** Soaring 20..28 tall Grand Poolrooms Cathedral with colonnade ring, giant skylight oculus & mirror basin. */
    private void decorateGrandCathedral(ChunkPrimer primer, PoolVolume v,
                                        int gx0, int gx1, int gz0, int gz1, int offX, int offZ, Palette p) {
        int y0 = v.baseY;
        int topY = v.topY();
        int px0 = v.x0 + 4, px1 = v.x1 - 4;
        int pz0 = v.z0 + 4, pz1 = v.z1 - 4;
        int cx = v.centerX();
        int cz = v.centerZ();

        for (int gx = gx0; gx <= gx1; gx++) {
            int lx = gx - offX;
            for (int gz = gz0; gz <= gz1; gz++) {
                int lz = gz - offZ;
                boolean inPool = gx >= px0 && gx <= px1 && gz >= pz0 && gz <= pz1;
                if (inPool) {
                    boolean island = Math.abs(gx - cx) <= 2 && Math.abs(gz - cz) <= 2;
                    boolean walkway = (Math.abs(gx - cx) <= 1 || Math.abs(gz - cz) <= 1);
                    if (island) {
                        set(primer, lx, y0 - 1, lz, p.mosaic);
                        set(primer, lx, y0, lz, p.white);
                    } else if (walkway && (v.salt & 2L) == 0L) {
                        set(primer, lx, y0 - 1, lz, p.white);
                        set(primer, lx, y0, lz, p.white);
                    } else {
                        set(primer, lx, y0 - 2, lz, ((gx + gz) & 3) == 0 ? p.mosaic : p.cyan);
                        set(primer, lx, y0 - 1, lz, WATER);
                        set(primer, lx, y0, lz, WATER);
                    }
                }
                // Monumental colonnade pillars spaced every 6 blocks along the pool rim
                boolean onColRingX = (gx == px0 - 1 || gx == px1 + 1) && gz >= pz0 - 1 && gz <= pz1 + 1 && ((gz - pz0) % 6 == 0);
                boolean onColRingZ = (gz == pz0 - 1 || gz == pz1 + 1) && gx >= px0 - 1 && gx <= px1 + 1 && ((gx - px0) % 6 == 0);
                if (onColRingX || onColRingZ) {
                    fillColumn(primer, lx, y0 + 1, topY - 1, lz, p.pillar);
                }
                // Huge translucent skylight oculus flooding the cathedral with natural daylight
                if (gx >= px0 + 2 && gx <= px1 - 2 && gz >= pz0 + 2 && gz <= pz1 - 2) {
                    set(primer, lx, topY, lz, p.glass);
                }
            }
        }
        // Rich poolside POIs along grand cathedral promenade & central island
        putPoolLadder(primer, px0, y0 - 1, y0 + 1, cz, offX, offZ, p);
        putPoolLadder(primer, px1, y0 - 1, y0 + 1, cz, offX, offZ, p);
        putLocal(primer, cx, y0 + 1, cz, offX, offZ, p.umbrella);
        putLocal(primer, v.x0 + 2, y0 + 1, cz - 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
        putLocal(primer, v.x0 + 2, y0 + 1, cz + 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
        putLocal(primer, v.x1 - 2, y0 + 1, cz, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.WEST));
        putLocal(primer, cx, y0 + 1, v.z0 + 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
        putLocal(primer, v.x0 + 2, y0 + 1, v.z0 + 2, offX, offZ, p.buoy);
        if ((v.salt & 4L) == 0L) {
            putLocal(primer, v.x1 - 2, y0 + 1, v.z1 - 2, offX, offZ, p.crate);
        }
    }

    /** Open-sky high-altitude sunlit pool terrace: serene turquoise pool, sun loungers, umbrellas & diving board. */
    private void decorateSunlitTerrace(ChunkPrimer primer, PoolVolume v,
                                       int gx0, int gx1, int gz0, int gz1, int offX, int offZ, Palette p) {
        int y0 = v.baseY;
        int px0 = v.x0 + 3, px1 = v.x1 - 3;
        int pz0 = v.z0 + 3, pz1 = v.z1 - 3;
        int cx = v.centerX();
        int cz = v.centerZ();

        for (int gx = gx0; gx <= gx1; gx++) {
            int lx = gx - offX;
            for (int gz = gz0; gz <= gz1; gz++) {
                int lz = gz - offZ;
                if (gx >= px0 && gx <= px1 && gz >= pz0 && gz <= pz1) {
                    set(primer, lx, y0 - 2, lz, ((gx + gz) & 1) == 0 ? p.cyan : p.mosaic);
                    set(primer, lx, y0 - 1, lz, WATER);
                    set(primer, lx, y0, lz, WATER);
                }
            }
        }
        putPoolLadder(primer, px0, y0 - 1, y0 + 1, cz, offX, offZ, p);
        putLocal(primer, cx, y0 + 1, pz0 - 1, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.SOUTH));
        putLocal(primer, px0 - 1, y0 + 1, cz - 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
        putLocal(primer, px0 - 1, y0 + 1, cz + 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
        putLocal(primer, px1 + 1, y0 + 1, cz, offX, offZ, p.umbrella);
        putLocal(primer, px1 + 1, y0 + 1, cz - 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.WEST));
        putLocal(primer, cx, y0 + 1, pz1 + 1, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.NORTH));
        putLocal(primer, v.x0 + 2, y0 + 1, v.z0 + 2, offX, offZ, p.buoy);
        putLocal(primer, v.x1 - 2, y0 + 1, v.z0 + 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.SOUTH));
    }

    /** Classical white Roman colonnade pergola courtyard over a shallow mirror pool. */
    private void decorateColonnadePavilion(ChunkPrimer primer, PoolVolume v,
                                           int gx0, int gx1, int gz0, int gz1, int offX, int offZ, Palette p) {
        int y0 = v.baseY;
        int topY = v.openSky ? y0 + 8 : v.topY();
        int px0 = v.x0 + 3, px1 = v.x1 - 3;
        int pz0 = v.z0 + 3, pz1 = v.z1 - 3;
        int cx = v.centerX();
        int cz = v.centerZ();

        for (int gx = gx0; gx <= gx1; gx++) {
            int lx = gx - offX;
            for (int gz = gz0; gz <= gz1; gz++) {
                int lz = gz - offZ;
                if (gx >= px0 && gx <= px1 && gz >= pz0 && gz <= pz1) {
                    set(primer, lx, y0 - 1, lz, p.mosaic);
                    set(primer, lx, y0, lz, WATER);
                }
                // Perimeter colonnade pillars & open-sky pergola header beams
                boolean rimX = (gx == px0 - 1 || gx == px1 + 1) && gz >= pz0 - 1 && gz <= pz1 + 1;
                boolean rimZ = (gz == pz0 - 1 || gz == pz1 + 1) && gx >= px0 - 1 && gx <= px1 + 1;
                if (rimX || rimZ) {
                    boolean pillar = (rimX && (gz == pz0 - 1 || gz == pz1 + 1 || (gz - pz0) % 5 == 0))
                            || (rimZ && (gx - px0) % 5 == 0);
                    if (pillar) {
                        fillColumn(primer, lx, y0 + 1, topY - 1, lz, p.pillar);
                    }
                    set(primer, lx, topY, lz, p.white);
                }
                if (!v.openSky && gx >= px0 + 1 && gx <= px1 - 1 && gz >= pz0 + 1 && gz <= pz1 - 1) {
                    set(primer, lx, topY, lz, p.glass);
                }
            }
        }
        putLocal(primer, cx, y0 + 1, v.z0 + 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
        putLocal(primer, cx, y0 + 1, v.z1 - 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.NORTH));
        putLocal(primer, v.x0 + 2, y0 + 1, cz, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.EAST));
        putLocal(primer, v.x1 - 2, y0 + 1, cz, offX, offZ, p.buoy);
    }

    /** Concentric stepped Roman bath hall descending cleanly into a calm central basin. */
    private void decorateRomanBathCourt(ChunkPrimer primer, PoolVolume v,
                                        int gx0, int gx1, int gz0, int gz1, int offX, int offZ, Palette p) {
        int y0 = v.baseY;
        int topY = v.topY();
        int px0 = v.x0 + 3, px1 = v.x1 - 3;
        int pz0 = v.z0 + 3, pz1 = v.z1 - 3;
        int ix0 = px0 + 2, ix1 = px1 - 2;
        int iz0 = pz0 + 2, iz1 = pz1 - 2;
        int cx = v.centerX();
        int cz = v.centerZ();

        for (int gx = gx0; gx <= gx1; gx++) {
            int lx = gx - offX;
            for (int gz = gz0; gz <= gz1; gz++) {
                int lz = gz - offZ;
                if (gx >= ix0 && gx <= ix1 && gz >= iz0 && gz <= iz1) {
                    set(primer, lx, y0 - 2, lz, p.mosaic);
                    set(primer, lx, y0 - 1, lz, WATER);
                    set(primer, lx, y0, lz, WATER);
                } else if (gx >= px0 && gx <= px1 && gz >= pz0 && gz <= pz1) {
                    set(primer, lx, y0 - 1, lz, p.cyan);
                    set(primer, lx, y0, lz, WATER);
                }
                if (gx >= ix0 && gx <= ix1 && gz >= iz0 && gz <= iz1) {
                    set(primer, lx, topY, lz, p.glass);
                }
            }
        }
        putLocal(primer, cx, y0 - 2, cz, offX, offZ, p.drain);
        putLocal(primer, px0 - 1, y0 + 1, cz, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.EAST));
        putLocal(primer, px1 + 1, y0 + 1, cz, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL, EnumFacing.WEST));
        putLocal(primer, v.x0 + 2, y0 + 1, v.z0 + 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.SOUTH));
        putLocal(primer, v.x1 - 2, y0 + 1, v.z1 - 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.NORTH));
    }

    /** Tall slender Diving Tower with 4-deep turquoise well, cantilevered diving board & climbable ladders. */
    private void decorateDivingTower(ChunkPrimer primer, PoolVolume v,
                                     int gx0, int gx1, int gz0, int gz1, int offX, int offZ, Palette p) {
        int y0 = v.baseY;
        int topY = v.topY();
        int px0 = v.x0 + 3, px1 = v.x1 - 3;
        int pz0 = v.z0 + 3, pz1 = v.z1 - 3;
        int cx = v.centerX();
        int cz = v.centerZ();

        for (int gx = gx0; gx <= gx1; gx++) {
            int lx = gx - offX;
            for (int gz = gz0; gz <= gz1; gz++) {
                int lz = gz - offZ;
                if (gx >= px0 && gx <= px1 && gz >= pz0 && gz <= pz1) {
                    set(primer, lx, y0 - 4, lz, p.deep);
                    fillColumn(primer, lx, y0 - 3, y0, lz, WATER);
                }
                if (!v.openSky && gx >= px0 + 1 && gx <= px1 - 1 && gz >= pz0 + 1 && gz <= pz1 - 1) {
                    set(primer, lx, topY, lz, p.glass);
                }
            }
        }
        putLocal(primer, cx, y0 - 4, cz, offX, offZ, p.drain);
        putLocal(primer, cx, y0 + 1, pz0 - 1, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.DIVING_BOARD, EnumFacing.SOUTH));
        putPoolLadder(primer, px0, y0 - 3, y0 + 1, cz, offX, offZ, p);
        putPoolLadder(primer, px1, y0 - 3, y0 + 1, cz, offX, offZ, p);
        putLocal(primer, v.x0 + 2, y0 + 1, v.z0 + 2, offX, offZ, p.buoy);
        putLocal(primer, v.x1 - 2, y0 + 1, v.z1 - 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_SHOWER, EnumFacing.NORTH));
    }

    /** Setback open-sky rooftop sun terrace perched atop an enclosed volume for multi-tier silhouettes! */
    private void decorateSetbackRoofDeck(ChunkPrimer primer, PoolVolume v,
                                         int gx0, int gx1, int gz0, int gz1, int offX, int offZ, Palette p) {
        int ry = v.topY();
        int rx0 = v.x0 + 2, rx1 = v.x1 - 2;
        int rz0 = v.z0 + 2, rz1 = v.z1 - 2;
        int cx = v.centerX();
        int cz = v.centerZ();
        for (int gx = Math.max(rx0, gx0); gx <= Math.min(rx1, gx1); gx++) {
            int lx = gx - offX;
            for (int gz = Math.max(rz0, gz0); gz <= Math.min(rz1, gz1); gz++) {
                int lz = gz - offZ;
                boolean edge = (gx == rx0 || gx == rx1 || gz == rz0 || gz == rz1);
                if (edge) {
                    set(primer, lx, ry + 1, lz, p.white);
                }
            }
        }
        putLocal(primer, rx0 + 2, ry + 1, cz, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.EAST));
        putLocal(primer, rx1 - 2, ry + 1, cz, offX, offZ, p.umbrella);
        putLocal(primer, cx, ry + 1, rz0 + 2, offX, offZ,
                BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.SOUTH));
        // Interior climbable stainless pool ladder hatch leading straight up onto this rooftop deck!
        putPoolLadder(primer, rx0 + 1, v.baseY + 1, ry + 1, rz0 + 1, offX, offZ, p);
        putLocal(primer, rx0 + 1, ry, rz0 + 1, offX, offZ, p.ladder);
    }

    // ---------------------------------------------------------------------
    // Sky-Bridge & Stepped Stair-Viaduct Rasterizer
    // ---------------------------------------------------------------------

    private void renderBridge(ChunkPrimer primer, SkyBridge b, int offX, int offZ, Palette p) {
        int minX = Math.min(b.x0, b.x1) - 2;
        int maxX = Math.max(b.x0, b.x1) + 2;
        int minZ = Math.min(b.z0, b.z1) - 2;
        int maxZ = Math.max(b.z0, b.z1) + 2;
        if (maxX < offX || minX > offX + 15 || maxZ < offZ || minZ > offZ + 15) {
            return;
        }

        int steps = b.alongX ? Math.abs(b.x1 - b.x0) : Math.abs(b.z1 - b.z0);
        int dir = b.alongX ? (b.x1 >= b.x0 ? 1 : -1) : (b.z1 >= b.z0 ? 1 : -1);
        int rawDy = b.y1 - b.y0;
        // Clamp bridge slope strictly to <= 1 block per horizontal step so every stair-bridge is 100% walkable
        int clampedDy = Math.max(-steps, Math.min(steps, rawDy));
        int endY = b.y0 + clampedDy;

        for (int i = 0; i <= steps; i++) {
            int gx = b.alongX ? b.x0 + i * dir : b.x0;
            int gz = b.alongX ? b.z0 : b.z0 + i * dir;
            int y = steps == 0 ? b.y0 : (b.y0 + (int) Math.round((double) clampedDy * i / steps));

            // 5-wide sky-bridge: offsets -2, +2 are low porcelain side curbs; -1..+1 are crisp walkable deck
            for (int w = -2; w <= 2; w++) {
                int bx = b.alongX ? gx : gx + w;
                int bz = b.alongX ? gz + w : gz;
                int lx = bx - offX;
                int lz = bz - offZ;
                if (lx < 0 || lx > 15 || lz < 0 || lz > 15) {
                    continue;
                }
                // Bridge deck + underside soffit
                set(primer, lx, y - 1, lz, p.white);
                set(primer, lx, y, lz, p.white);
                // Clear 5-block arched passage above bridge (automatically punches clean portals into enclosed walls!)
                boolean outer = Math.abs(w) == 2;
                int clearH = outer ? 4 : 5;
                fillColumn(primer, lx, y + 1, y + clearH, lz, AIR);
                if (outer) {
                    // Clean low porcelain parapet curb on bridge edges (only outside volume interiors)
                    if (i > 1 && i < steps - 1) {
                        set(primer, lx, y + 1, lz, p.white);
                    }
                }
            }
        }
        // If two volumes had a very short horizontal gap with a large height difference, attach a climbable
        // stainless pool ladder cleanly connecting endY <-> b.y1 so it is never a dead cliff!
        if (endY != b.y1) {
            int lo = Math.min(endY, b.y1);
            int hi = Math.max(endY, b.y1);
            putPoolLadder(primer, b.x1, lo + 1, hi, b.z1, offX, offZ, p);
        }
    }

    // ---------------------------------------------------------------------
    // Chunk-Clipped Helpers
    // ---------------------------------------------------------------------

    private void putLocal(ChunkPrimer primer, int gx, int y, int gz, int offX, int offZ, IBlockState state) {
        int lx = gx - offX;
        int lz = gz - offZ;
        if (lx >= 0 && lx <= 15 && lz >= 0 && lz <= 15 && y >= 1 && y <= 254) {
            set(primer, lx, y, lz, state);
        }
    }

    private void putPoolLadder(ChunkPrimer primer, int gx, int y0, int y1, int gz, int offX, int offZ, Palette p) {
        int lx = gx - offX;
        int lz = gz - offZ;
        if (lx >= 0 && lx <= 15 && lz >= 0 && lz <= 15) {
            fillColumn(primer, lx, Math.max(1, y0), Math.min(254, y1), lz, p.ladder);
        }
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }

    private static final class Palette {
        final IBlockState white;
        final IBlockState cyan;
        final IBlockState mosaic;
        final IBlockState deep;
        final IBlockState pillar;
        final IBlockState glass;
        final IBlockState ladder;
        final IBlockState drain;
        final IBlockState buoy;
        final IBlockState umbrella;
        final IBlockState crate;

        Palette(ChunkGeneratorBackroomsBase g) {
            this.white = g.state(ModBlocks.POOL_TILE_WHITE);
            this.cyan = g.state(ModBlocks.POOL_TILE_CYAN);
            this.mosaic = g.state(ModBlocks.POOL_TILE_MOSAIC);
            this.deep = g.state(ModBlocks.POOL_TILE_DEEP);
            this.pillar = g.state(ModBlocks.TILE_PILLAR);
            this.glass = g.state(ModBlocks.SKYLIGHT_GLASS);
            this.ladder = g.state(ModBlocks.POOL_LADDER);
            this.drain = g.state(ModBlocks.POOL_DRAIN);
            this.buoy = g.state(ModBlocks.POOL_BUOY_RING);
            this.umbrella = g.state(ModBlocks.POOL_UMBRELLA);
            this.crate = g.state(ModBlocks.SUPPLY_CRATE);
        }
    }
}
