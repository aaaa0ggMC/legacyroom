package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver;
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
 * Level 37 — The Poolrooms (Data-Driven Multi-Story Stacked 3D Pattern Megastructure).
 * <p>
 * Renders 5 densely stacked indoor Poolrooms stories (Y=14..63) crowned by staggered open-sky
 * sunlit rooftop terraces (Y=54 setbacks & Y=64 main terraces) from dynamically loaded JSON
 * patterns ({@code assets/legacyroom/pool_patterns/*.json}). Adjacent patterns dock flush via
 * matched arched water/walkway portals, while occasional 1-cell vertical light-wells let real
 * daylight shafts pierce deep underground and are spanned by crisp porcelain sky-bridges.
 * No bare bedrock floor and no dangling stilts/table legs.
 */
public class ChunkGeneratorLevel37 extends ChunkGeneratorBackroomsBase {

    public ChunkGeneratorLevel37(World world) {
        super(world, 0x373737L);
    }

    @Override
    protected boolean hasBedrockFloor() {
        return false; // No ugly bare bedrock layer in Poolrooms!
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState white = state(ModBlocks.POOL_TILE_WHITE);
        IBlockState dark = state(ModBlocks.DARK_POOL_TILE);
        IBlockState glass = state(ModBlocks.SKYLIGHT_GLASS);

        int rx = Math.floorDiv(chunkX, PoolMegastructureSolver.REGION_CHUNKS);
        int rz = Math.floorDiv(chunkZ, PoolMegastructureSolver.REGION_CHUNKS);
        int cellX = Math.floorMod(chunkX, PoolMegastructureSolver.REGION_CHUNKS); // 0..3
        int cellZ = Math.floorMod(chunkZ, PoolMegastructureSolver.REGION_CHUNKS); // 0..3
        int offX = cellX * 16;
        int offZ = cellZ * 16;

        SolvedRegion region = PoolMegastructureSolver.getRegion(seed, rx, rz);

        // Clean masonry foundation beneath bottom indoor story (only where story 0 is occupied!)
        if (region.occupied[cellX][0][cellZ]) {
            fillBox(primer, 0, 10, 0, 15, 13, 15, dark);
            fillBox(primer, 0, 13, 0, 15, 13, 15, white);
        }

        // Pass 1: Stamp all placed multi-cell & single-cell 3D patterns overlapping this chunk
        for (PlacedPattern pp : region.placements) {
            if (cellX < pp.gx || cellX >= pp.gx + pp.pattern.gx
                    || cellZ < pp.gz || cellZ >= pp.gz + pp.pattern.gz) {
                continue;
            }
            pp.pattern.stampIntoChunk(primer, pp.originX, pp.originY, pp.originZ, offX, offZ, pp.instanceSeed);
        }

        // Pass 2: Punch guaranteed flush arched portals between touching distinct indoor/rooftop patterns
        //         (including seamlessly across 64x64 region borders and rooftop stair pavilions!),
        //         bridge doorways onto sky-bridges, and sunlit arched balcony overlooks facing light-wells.
        for (int gy = 0; gy < PoolMegastructureSolver.TOTAL_LAYERS; gy++) {
            if (!region.occupied[cellX][gy][cellZ] || region.isRooftop[cellX][gy][cellZ]) {
                continue;
            }
            int myOwner = region.ownerIndex[cellX][gy][cellZ];
            int floorY = PoolMegastructureSolver.BASE_Y + gy * PoolPattern.CELL_H;

            handleWallPortal(primer, region, seed, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.NORTH, white);
            handleWallPortal(primer, region, seed, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.SOUTH, white);
            handleWallPortal(primer, region, seed, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.WEST, white);
            handleWallPortal(primer, region, seed, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.EAST, white);
        }

        // Pass 3: Render crisp arched porcelain sky-bridges spanning open vertical light-wells
        for (CourtyardBridge br : region.bridges) {
            if (br.gx == cellX && br.gz == cellZ) {
                buildLightWellBridge(primer, PoolMegastructureSolver.BASE_Y + br.gy * PoolPattern.CELL_H, br.alongX, white);
            }
        }

        // Pass 4: Rare threshold portal (~1 per 121 chunks) on story 3 or sunlit rooftop
        if (isLandmarkChunk(seed, chunkX, chunkZ, 11, 372) && !(chunkX == 0 && chunkZ == 0)) {
            int gy = region.occupied[cellX][5][cellZ] ? 5 : 3;
            if (region.occupied[cellX][gy][cellZ]) {
                int dy = PoolMegastructureSolver.BASE_Y + gy * PoolPattern.CELL_H + 2;
                fillBox(primer, 6, dy - 1, 6, 10, dy - 1, 10, white);
                fillBox(primer, 6, dy, 6, 10, dy + 3, 10, AIR);
                placeThreshold(primer, 8, dy, 8, ((chunkX + chunkZ) & 1) == 0 ? 2 : 1);
            }
        }

        // Pass 5: Safe sunlit rooftop spawn arrival deck at chunk (0, 0) (player spawns dry at (8, 66, 8))
        if (chunkX == 0 && chunkZ == 0) {
            fillBox(primer, 5, 64, 5, 11, 65, 11, white);
            fillBox(primer, 5, 66, 5, 11, 71, 11, AIR);
            // Translucent glass skylight peeking down into Story 4 indoor halls right beside spawn!
            fillBox(primer, 2, 64, 6, 4, 65, 10, glass);
            set(primer, 5, 66, 5, state(ModBlocks.POOL_BUOY_RING));
            set(primer, 11, 66, 5, state(ModBlocks.POOL_UMBRELLA));
            set(primer, 5, 66, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_LOUNGER, EnumFacing.NORTH));
            set(primer, 11, 66, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.NORTH));
        }
    }

    private void handleWallPortal(ChunkPrimer primer, SolvedRegion region, long seed,
                                  int chunkX, int chunkZ, int cellX, int gy, int cellZ,
                                  int myOwner, int floorY, EnumFacing dir, IBlockState white) {
        int nx = cellX + dir.getXOffset();
        int nz = cellZ + dir.getZOffset();
        boolean alongZ = (dir == EnumFacing.NORTH || dir == EnumFacing.SOUTH);
        int edge = (dir == EnumFacing.NORTH || dir == EnumFacing.WEST) ? 0 : 15;

        boolean crossRegion = (nx < 0 || nx >= 4 || nz < 0 || nz >= 4);
        if (!crossRegion) {
            if (region.ownerIndex[nx][gy][nz] == myOwner) {
                return; // Same multi-cell pattern spans both cells — preserve internal architecture!
            }
            if (!region.occupied[nx][gy][nz]) {
                // Neighbor is an open vertical light-well: open doorway if bridged along this axis,
                // otherwise carve a sunlit arched balcony overlook with waist-high tile parapet!
                boolean bridgedHere = hasBridgeAt(region, nx, gy, nz, !alongZ);
                if (bridgedHere) {
                    if (alongZ) carveArchedDoorZ(primer, edge, floorY, white);
                    else carveArchedDoorX(primer, edge, floorY, white);
                } else {
                    if (alongZ) carveArchedBalconyZ(primer, edge, floorY, white);
                    else carveArchedBalconyX(primer, edge, floorY, white);
                }
                return;
            }
        }
        // Neighbor is a distinct occupied room or setback terrace (intra- or cross-region)
        if (PoolMegastructureSolver.isPortalOpen(seed, chunkX, chunkZ, gy, dir)) {
            if (alongZ) carveArchedDoorZ(primer, edge, floorY, white);
            else carveArchedDoorX(primer, edge, floorY, white);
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

    /** Clean 6-wide arched portal with flush tile curb sill (prevents cross-room water leaks!). */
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

    /** Sunlit arched balcony window overlooking an unbridged vertical light-well (safe waist-high parapet). */
    private void carveArchedBalconyZ(ChunkPrimer primer, int z, int floorY, IBlockState white) {
        fillBox(primer, 5, floorY, z, 10, floorY + 2, z, white);
        fillBox(primer, 5, floorY + 3, z, 10, floorY + 5, z, AIR);
        fillBox(primer, 6, floorY + 6, z, 9, floorY + 6, z, AIR);
    }

    private void carveArchedBalconyX(ChunkPrimer primer, int x, int floorY, IBlockState white) {
        fillBox(primer, x, floorY, 5, x, floorY + 2, 10, white);
        fillBox(primer, x, floorY + 3, 5, x, floorY + 5, 10, AIR);
        fillBox(primer, x, floorY + 6, 6, x, floorY + 6, 9, AIR);
    }

    /** Graceful arched porcelain sky-bridge spanning a 1-cell open vertical light-well (zero dangling legs!). */
    private void buildLightWellBridge(ChunkPrimer primer, int floorY, boolean alongX, IBlockState white) {
        IBlockState rail = BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL,
                alongX ? EnumFacing.EAST : EnumFacing.NORTH);
        if (alongX) {
            for (int x = 0; x < 16; x++) {
                // Subtle sculptural arch soffit thickening near bridge abutments (x=0..2, 13..15)
                int drop = (x <= 1 || x >= 14) ? 2 : ((x <= 3 || x >= 12) ? 1 : 0);
                fillBox(primer, x, floorY - drop, 6, x, floorY + 1, 9, white);
                fillBox(primer, x, floorY + 2, 6, x, floorY + 5, 9, AIR);
                set(primer, x, floorY + 2, 5, (x % 3 == 1) ? rail : white);
                set(primer, x, floorY + 2, 10, (x % 3 == 1) ? rail : white);
                set(primer, x, floorY + 1, 5, white);
                set(primer, x, floorY + 1, 10, white);
            }
        } else {
            for (int z = 0; z < 16; z++) {
                int drop = (z <= 1 || z >= 14) ? 2 : ((z <= 3 || z >= 12) ? 1 : 0);
                fillBox(primer, 6, floorY - drop, z, 9, floorY + 1, z, white);
                fillBox(primer, 6, floorY + 2, z, 9, floorY + 5, z, AIR);
                set(primer, 5, floorY + 2, z, (z % 3 == 1) ? rail : white);
                set(primer, 10, floorY + 2, z, (z % 3 == 1) ? rail : white);
                set(primer, 5, floorY + 1, z, white);
                set(primer, 10, floorY + 1, z, white);
            }
        }
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
