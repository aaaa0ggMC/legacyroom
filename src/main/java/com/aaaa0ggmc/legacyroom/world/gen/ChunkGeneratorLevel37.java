package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.BridgeStyle;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.CourtyardBridge;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.PlacedPattern;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.SolvedRegion;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolPattern;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 37 — The Poolrooms (Dramatic Multi-Level Terraced 3D Megastructure).
 * <p>
 * Renders 1-to-7 story stepped architectural relief (Y=24 sunken sunlit pool canyons up to Y=94+
 * bathhouse citadels), visible multi-level sky-bridges (porcelain colonnade arches, elevated turquoise
 * water aqueducts, and glazed skywalks), grand panoramic arched facade loggias, and luminous ceiling
 * skylight coffers + glowing aquatic tiles so every indoor hall feels airy and dreamlike.
 * Zero dangling table legs and zero bare bedrock floor.
 */
public class ChunkGeneratorLevel37 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel37(World world) {
        super(world, 0x373737L);
    }

    @Override
    protected boolean hasBedrockFloor() {
        return false; // No bare bedrock floor in Poolrooms
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState white = state(ModBlocks.POOL_TILE_WHITE);
        IBlockState cyan = state(ModBlocks.POOL_TILE_CYAN);
        IBlockState dark = state(ModBlocks.DARK_POOL_TILE);
        IBlockState pillar = state(ModBlocks.TILE_PILLAR);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);

        int rx = Math.floorDiv(chunkX, PoolMegastructureSolver.REGION_CHUNKS);
        int rz = Math.floorDiv(chunkZ, PoolMegastructureSolver.REGION_CHUNKS);
        int cellX = Math.floorMod(chunkX, PoolMegastructureSolver.REGION_CHUNKS); // 0..3
        int cellZ = Math.floorMod(chunkZ, PoolMegastructureSolver.REGION_CHUNKS); // 0..3
        int offX = cellX * 16;
        int offZ = cellZ * 16;

        SolvedRegion region = PoolMegastructureSolver.getRegion(seed, rx, rz);

        // Clean masonry base beneath bottom indoor story (only where story 0 is occupied)
        if (region.occupied[cellX][0][cellZ]) {
            fillBox(primer, 0, 10, 0, 15, 13, 15, dark);
            fillBox(primer, 0, 13, 0, 15, 13, 15, white);
        }

        // Pass 1: Stamp all placed 3D multi-cell & single-cell patterns overlapping this chunk
        for (PlacedPattern pp : region.placements) {
            if (cellX < pp.gx || cellX >= pp.gx + pp.pattern.gx
                    || cellZ < pp.gz || cellZ >= pp.gz + pp.pattern.gz) {
                continue;
            }
            pp.pattern.stampIntoChunk(primer, pp.originX, pp.originY, pp.originZ, offX, offZ, pp.instanceSeed);
        }

        // Pass 2: Arched portals between rooms, doorways onto sky-bridges, and grand panoramic sunlit
        //         arched colonnade loggias on every exterior wall facing lower terraces or open canyons!
        for (int gy = 0; gy < PoolMegastructureSolver.TOTAL_LAYERS; gy++) {
            if (!region.occupied[cellX][gy][cellZ] || region.isRooftop[cellX][gy][cellZ]) {
                continue;
            }
            int myOwner = region.ownerIndex[cellX][gy][cellZ];
            int floorY = PoolMegastructureSolver.BASE_Y + gy * PoolPattern.CELL_H;

            handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.NORTH, white, pillar);
            handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.SOUTH, white, pillar);
            handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.WEST, white, pillar);
            handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.EAST, white, pillar);

            // Pass 2b: Luminous frosted skylight ceiling coffers so even deep underground stories glow brightly!
            brightenIndoorCeiling(primer, floorY, white, glass);
        }

        // Pass 3: Render dramatic visible multi-level sky-bridges across open canyons & stepped valleys
        for (CourtyardBridge br : region.bridges) {
            if (br.gx == cellX && br.gz == cellZ) {
                buildSkyBridge(primer, PoolMegastructureSolver.BASE_Y + br.gy * PoolPattern.CELL_H,
                        br.alongX, br.style, br.spanPart, white, cyan, pillar, glass);
            }
        }

        // Pass 4: Rare threshold portal (~1 per 121 chunks) placed on this column's sunlit rooftop terrace
        if (isLandmarkChunk(seed, chunkX, chunkZ, 11, 372) && !(chunkX == 0 && chunkZ == 0)) {
            int gy = region.topStory[cellX][cellZ];
            if (region.occupied[cellX][gy][cellZ]) {
                int dy = PoolMegastructureSolver.BASE_Y + gy * PoolPattern.CELL_H + 2;
                fillBox(primer, 6, dy - 1, 6, 10, dy - 1, 10, white);
                fillBox(primer, 6, dy, 6, 10, dy + 3, 10, AIR);
                placeThreshold(primer, 8, dy, 8, ((chunkX + chunkZ) & 1) == 0 ? 2 : 1);
            }
        }

        // Pass 5: Safe sunlit mid-terrace arrival deck at chunk (0, 0) (player spawns dry at (8, 66, 8))
        if (chunkX == 0 && chunkZ == 0) {
            fillBox(primer, 5, 64, 5, 11, 65, 11, white);
            fillBox(primer, 5, 66, 5, 11, 71, 11, AIR);
            fillBox(primer, 2, 64, 6, 4, 65, 10, glass);
            set(primer, 5, 66, 5, state(ModBlocks.POOL_BUOY_RING));
            set(primer, 11, 66, 5, state(ModBlocks.POOL_UMBRELLA));
            set(primer, 5, 66, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.NORTH));
            set(primer, 11, 66, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.NORTH));
        }
    }

    private void handleWallFace(ChunkPrimer primer, SolvedRegion region, int rx, int rz,
                                int chunkX, int chunkZ, int cellX, int gy, int cellZ,
                                int myOwner, int floorY, EnumFacing dir,
                                IBlockState white, IBlockState pillar) {
        int nx = cellX + dir.getXOffset();
        int nz = cellZ + dir.getZOffset();
        boolean alongZ = (dir == EnumFacing.NORTH || dir == EnumFacing.SOUTH);
        int edge = (dir == EnumFacing.NORTH || dir == EnumFacing.WEST) ? 0 : 15;

        int baseCx = rx * PoolMegastructureSolver.REGION_CHUNKS;
        int baseCz = rz * PoolMegastructureSolver.REGION_CHUNKS;

        boolean crossRegion = (nx < 0 || nx >= 4 || nz < 0 || nz >= 4);
        if (!crossRegion && region.ownerIndex[nx][gy][nz] == myOwner) {
            return; // Same multi-cell pattern spans both cells — preserve internal architecture!
        }

        boolean neighborSolid = PoolMegastructureSolver.isStorySolid(seed, baseCx, baseCz, region.topStory, region.occupied, nx, gy, nz);
        if (!neighborSolid) {
            // Neighbor at story gy is open sky (lower terraced plaza or sunken sunlit canyon)!
            boolean bridgedHere;
            if (!crossRegion) {
                bridgedHere = hasBridgeAt(region, nx, gy, nz, !alongZ);
            } else {
                int nRx = rx + (nx < 0 ? -1 : (nx >= 4 ? 1 : 0));
                int nRz = rz + (nz < 0 ? -1 : (nz >= 4 ? 1 : 0));
                int nCx = Math.floorMod(nx, 4);
                int nCz = Math.floorMod(nz, 4);
                SolvedRegion neighborReg = PoolMegastructureSolver.getRegion(seed, nRx, nRz);
                bridgedHere = hasBridgeAt(neighborReg, nCx, gy, nCz, !alongZ);
            }
            if (bridgedHere) {
                if (alongZ) carveArchedDoorZ(primer, edge, floorY, white);
                else carveArchedDoorX(primer, edge, floorY, white);
            } else {
                // Grand panoramic sunlit colonnade loggia so real daylight pours deep into indoor pools!
                if (alongZ) carvePanoramicLoggiaZ(primer, edge, floorY, white, pillar);
                else carvePanoramicLoggiaX(primer, edge, floorY, white, pillar);
            }
            return;
        }

        // Neighbor is another occupied indoor hall or flush setback terrace at story gy
        if (PoolMegastructureSolver.isPortalOpen(seed, chunkX, chunkZ, gy, dir)) {
            if (alongZ) carveArchedDoorZ(primer, edge, floorY, white);
            else carveArchedDoorX(primer, edge, floorY, white);
        }
    }

    /**
     * Embeds crisp luminous architectural skylight coffers (SKYLIGHT_GLASS, light=15) into any indoor
     * story whose flat white ceiling lacks adequate skylighting, without touching double-height atriums.
     */
    private void brightenIndoorCeiling(ChunkPrimer primer, int floorY, IBlockState white, IBlockState glass) {
        int ceilY = floorY + 9;
        if (ceilY <= 1 || ceilY >= 254) return;
        int glassCount = 0;
        int solidCeilCount = 0;
        for (int x = 3; x <= 12; x++) {
            for (int z = 3; z <= 12; z++) {
                IBlockState s = primer.getBlockState(x, ceilY, z);
                if (s == glass) glassCount++;
                else if (s == white) solidCeilCount++;
            }
        }
        // Skip open double-height rooms (no ceiling slab at floorY+9) or already bright skylight domes
        if (solidCeilCount < 32 || glassCount >= 14) {
            return;
        }
        // Central 4x4 luminous architectural Barrisol skylight panel (only where air is directly below!)
        for (int x = 6; x <= 9; x++) {
            for (int z = 6; z <= 9; z++) {
                if (primer.getBlockState(x, ceilY, z) == white && primer.getBlockState(x, ceilY - 1, z) == AIR) {
                    set(primer, x, ceilY, z, glass);
                }
            }
        }
        // Four subtle luminous cove strips near corners so hallways & perimeter walkways stay evenly lit
        int[][] coves = {{2, 2}, {2, 12}, {12, 2}, {12, 12}};
        for (int[] c : coves) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    int x = c[0] + dx;
                    int z = c[1] + dz;
                    if (primer.getBlockState(x, ceilY, z) == white && primer.getBlockState(x, ceilY - 1, z) == AIR) {
                        set(primer, x, ceilY, z, glass);
                    }
                }
            }
        }
    }

    private static boolean hasBridgeAt(SolvedRegion region, int gx, int gy, int gz, boolean needAlongX) {
        for (CourtyardBridge br : region.bridges) {
            if (br.gx == gx && br.gy == gy && br.gz == gz && br.alongX == needAlongX) {
                return true;
            }
        }
        return false;
    }

    /** Clean 6-wide arched portal with flush dry white tile sill (zero cross-room water leaks). */
    private void carveArchedDoorZ(ChunkPrimer primer, int z, int floorY, IBlockState white) {
        fillBox(primer, 5, floorY, z, 10, floorY + 1, z, white);
        fillBox(primer, 5, floorY + 2, z, 10, floorY + 5, z, AIR);
        fillBox(primer, 6, floorY + 6, z, 9, floorY + 6, z, AIR);
    }

    private void carveArchedDoorX(ChunkPrimer primer, int x, int floorY, IBlockState white) {
        fillBox(primer, x, floorY, 5, x, floorY + 1, 10, white);
        fillBox(primer, x, floorY + 2, 5, x, floorY + 5, 10, AIR);
        fillBox(primer, x, floorY + 6, 6, x, floorY + 6, 9, AIR);
    }

    /**
     * Grand 12-wide sunlit triple-bay arched colonnade loggia facing open sky / lower terraces.
     * Lets direct shader sunbeams flood deep into indoor halls while keeping a waist-high parapet
     * (floorY..floorY+2) so pool water never spills off cliffs.
     */
    private void carvePanoramicLoggiaZ(ChunkPrimer primer, int z, int floorY, IBlockState white, IBlockState pillar) {
        fillBox(primer, 2, floorY, z, 13, floorY + 2, z, white);
        // Three sweeping sunlit arches separated by two slim fluted white columns at x=5 and x=10
        fillBox(primer, 2, floorY + 3, z, 13, floorY + 6, z, AIR);
        fillBox(primer, 3, floorY + 7, z, 4, floorY + 7, z, AIR);
        fillBox(primer, 6, floorY + 7, z, 9, floorY + 7, z, AIR);
        fillBox(primer, 11, floorY + 7, z, 12, floorY + 7, z, AIR);
        fillColumn(primer, 5, floorY + 3, floorY + 7, z, pillar);
        fillColumn(primer, 10, floorY + 3, floorY + 7, z, pillar);
    }

    private void carvePanoramicLoggiaX(ChunkPrimer primer, int x, int floorY, IBlockState white, IBlockState pillar) {
        fillBox(primer, x, floorY, 2, x, floorY + 2, 13, white);
        fillBox(primer, x, floorY + 3, 2, x, floorY + 6, 13, AIR);
        fillBox(primer, x, floorY + 7, 3, x, floorY + 7, 4, AIR);
        fillBox(primer, x, floorY + 7, 6, x, floorY + 7, 9, AIR);
        fillBox(primer, x, floorY + 7, 11, x, floorY + 7, 12, AIR);
        fillColumn(primer, x, floorY + 3, floorY + 7, 5, pillar);
        fillColumn(primer, x, floorY + 3, floorY + 7, 10, pillar);
    }

    /**
     * Dramatic elevated sky-bridge spanning open canyons & lower terraces (zero dangling table legs!).
     * Supports 1-cell (16-block) and sweeping 2-cell (32-block) spans across 3 architectural styles.
     */
    private void buildSkyBridge(ChunkPrimer primer, int floorY, boolean alongX, BridgeStyle style, int spanPart,
                                IBlockState white, IBlockState cyan, IBlockState pillar, IBlockState glass) {
        IBlockState rail = BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL,
                alongX ? EnumFacing.EAST : EnumFacing.NORTH);

        for (int t = 0; t < 16; t++) {
            // Compute parabolic arch depth at normalized position u in [0, 1] along full span
            double u;
            if (spanPart == 0) {
                u = (t + 0.5) / 16.0;
            } else if (spanPart == 1) {
                u = (t + 0.5) / 32.0;
            } else {
                u = (16 + t + 0.5) / 32.0;
            }
            double distFromCenter = Math.abs(u - 0.5) * 2.0; // 0 at midspan, 1 at abutments
            int archDrop = (int) Math.round(distFromCenter * distFromCenter * (spanPart == 0 ? 3.2 : 4.6));
            boolean isEndCap = (spanPart == 0 && (t == 0 || t == 15))
                    || (spanPart == 1 && t == 0)
                    || (spanPart == 2 && t == 15);

            if (style == BridgeStyle.AQUEDUCT_CANAL) {
                // Elevated glowing turquoise sky-aqueduct: 2-wide water channel + flanking dry walkways!
                for (int w = 5; w <= 10; w++) {
                    // Graceful arched structural beam underneath (narrower in middle, sculpted soffit)
                    int bottom = (w == 5 || w == 10) ? floorY - Math.max(0, archDrop - 1) : floorY - archDrop;
                    fillCol(primer, alongX, t, w, bottom, floorY, white);
                }
                // Parapet edges + dry walkways + central glowing cyan water channel
                setB(primer, alongX, t, 5, floorY + 1, white);
                setB(primer, alongX, t, 5, floorY + 2, white);
                setB(primer, alongX, t, 10, floorY + 1, white);
                setB(primer, alongX, t, 10, floorY + 2, white);
                setB(primer, alongX, t, 6, floorY + 1, white);
                setB(primer, alongX, t, 9, floorY + 1, white);
                // Keep abutments dry white curb so water never leaks into adjacent buildings!
                if (isEndCap) {
                    setB(primer, alongX, t, 7, floorY + 1, white);
                    setB(primer, alongX, t, 8, floorY + 1, white);
                } else {
                    setB(primer, alongX, t, 7, floorY, cyan);
                    setB(primer, alongX, t, 8, floorY, cyan);
                    setB(primer, alongX, t, 7, floorY + 1, WATER);
                    setB(primer, alongX, t, 8, floorY + 1, WATER);
                }
                for (int w = 6; w <= 9; w++) {
                    fillCol(primer, alongX, t, w, floorY + 2, floorY + 6, AIR);
                }
                // Iconic aqueduct colonnade rhythm every 5 blocks
                if (t % 5 == 2) {
                    fillCol(primer, alongX, t, 5, floorY + 3, floorY + 6, pillar);
                    fillCol(primer, alongX, t, 10, floorY + 3, floorY + 6, pillar);
                    for (int w = 5; w <= 10; w++) {
                        setB(primer, alongX, t, w, floorY + 7, white);
                    }
                }
            } else if (style == BridgeStyle.GLAZED_SKYWALK) {
                // Sleek glazed panoramic skywalk with skylight-glass curtain walls & luminous roof strip
                for (int w = 5; w <= 10; w++) {
                    fillCol(primer, alongX, t, w, floorY - archDrop, floorY + 1, white);
                    fillCol(primer, alongX, t, w, floorY + 2, floorY + 5, AIR);
                    setB(primer, alongX, t, w, floorY + 6, (w >= 7 && w <= 8) ? glass : white);
                }
                boolean frame = (t % 4 == 0 || t == 15);
                fillCol(primer, alongX, t, 5, floorY + 2, floorY + 5, frame ? pillar : glass);
                fillCol(primer, alongX, t, 10, floorY + 2, floorY + 5, frame ? pillar : glass);
            } else {
                // COLONNADE_ARCH: classic white porcelain footbridge with sculpted arch & open colonnade
                for (int w = 5; w <= 10; w++) {
                    int bottom = (w == 5 || w == 10) ? floorY - Math.max(0, archDrop - 1) : floorY - archDrop;
                    fillCol(primer, alongX, t, w, bottom, floorY + 1, white);
                    fillCol(primer, alongX, t, w, floorY + 2, floorY + 6, AIR);
                }
                // Luminous skylight strip running down center of bridge deck
                if (t % 4 == 2) {
                    setB(primer, alongX, t, 7, floorY + 1, glass);
                    setB(primer, alongX, t, 8, floorY + 1, glass);
                }
                // Handrails + crisp open arch pergola portal every 5 blocks
                if (t % 5 == 2) {
                    fillCol(primer, alongX, t, 5, floorY + 2, floorY + 6, pillar);
                    fillCol(primer, alongX, t, 10, floorY + 2, floorY + 6, pillar);
                    for (int w = 5; w <= 10; w++) {
                        setB(primer, alongX, t, w, floorY + 7, white);
                    }
                } else {
                    setB(primer, alongX, t, 5, floorY + 2, (t % 2 == 0) ? rail : white);
                    setB(primer, alongX, t, 10, floorY + 2, (t % 2 == 0) ? rail : white);
                }
            }
        }
    }

    private void setB(ChunkPrimer primer, boolean alongX, int t, int w, int y, IBlockState state) {
        if (alongX) set(primer, t, y, w, state);
        else set(primer, w, y, t, state);
    }

    private void fillCol(ChunkPrimer primer, boolean alongX, int t, int w, int y0, int y1, IBlockState state) {
        if (alongX) fillColumn(primer, t, y0, y1, w, state);
        else fillColumn(primer, w, y0, y1, t, state);
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
