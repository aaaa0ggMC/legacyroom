package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.blocks.BlockDirectionalShaped;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger.LoungerPart;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.world.gen.layout.BackroomsNoiseField;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.BridgeStyle;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.ColumnProfile;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.CourtyardBridge;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.PlacedPattern;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolMegastructureSolver.SolvedRegion;
import com.aaaa0ggmc.legacyroom.world.gen.pool.PoolPattern;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 37 — The Poolrooms (Floating Megastructure Island Archipelago).
 * <p>
 * Renders monumental multi-story stacked Poolrooms islands (~16-28 chunks each) floating in open
 * misty void with real sky separation (~32-38% open void channels). Every island features a soaring
 * Belvedere Citadel Peak (Y=74..94+), a deep Sunken Sunlit Valley courtyard (Y=24..34), sculpted
 * stepped floating-island underbellies (ZERO dangling table legs, ZERO bare bedrock), sweeping
 * 16/32/48-block inter-island & valley sky-bridges, panoramic arched facade loggias, and bright
 * luminous underwater tiles + frosted ceiling skylight coffers.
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
        int botStory = region.bottomStory[cellX][cellZ];
        int topStory = region.topStory[cellX][cellZ];

        // Sculpted floating-island masonry keel beneath the island's bottom story (ZERO dangling legs!)
        if (topStory >= 0 && botStory >= 0 && region.occupied[cellX][botStory][cellZ]) {
            int keelTop = PoolMegastructureSolver.BASE_Y + botStory * PoolPattern.CELL_H - 1;
            fillBox(primer, 0, keelTop, 0, 15, keelTop, 15, white);
            fillBox(primer, 0, keelTop - 1, 0, 15, keelTop - 1, 15, dark);
            // Tapered architectural cornice step underneath outer rim chunks for sleek floating citadel profile
            int inset = botStory > 0 ? 1 : 0;
            fillBox(primer, inset, keelTop - 2, inset, 15 - inset, keelTop - 2, 15 - inset, dark);
            if (botStory > 0) {
                fillBox(primer, 2, keelTop - 3, 2, 13, keelTop - 3, 13, white);
            }
        }

        // Pass 1: Stamp all placed 3D multi-cell & single-cell patterns overlapping this chunk
        if (topStory >= 0) {
            for (PlacedPattern pp : region.placements) {
                if (cellX < pp.gx || cellX >= pp.gx + pp.pattern.gx
                        || cellZ < pp.gz || cellZ >= pp.gz + pp.pattern.gz) {
                    continue;
                }
                pp.pattern.stampIntoChunk(primer, pp.originX, pp.originY, pp.originZ, offX, offZ, pp.instanceSeed);
            }
            // Pass 1b: Guarantee >= 3-block sky-bridge headroom over rooftop pavilions by shaving
            //          any pavilion crown that would otherwise pinch under a crossing bridge arch.
            shaveRoofForBridge(primer, region, cellX, cellZ, topStory);

            // Pass 2: Arched portals between rooms, doorways onto sky-bridges, and grand panoramic sunlit
            //         arched colonnade loggias on every exterior wall overlooking open void or lower terraces!
            for (int gy = Math.max(0, botStory); gy < PoolMegastructureSolver.TOTAL_LAYERS; gy++) {
                if (!region.occupied[cellX][gy][cellZ] || region.isRooftop[cellX][gy][cellZ]) {
                    continue;
                }
                int myOwner = region.ownerIndex[cellX][gy][cellZ];
                int floorY = PoolMegastructureSolver.BASE_Y + gy * PoolPattern.CELL_H;

                handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.NORTH, white, pillar);
                handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.SOUTH, white, pillar);
                handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.WEST, white, pillar);
                handleWallFace(primer, region, rx, rz, chunkX, chunkZ, cellX, gy, cellZ, myOwner, floorY, EnumFacing.EAST, white, pillar);

                // Pass 2b: Luminous frosted skylight ceiling coffers so even deep underground stories glow brightly
                brightenIndoorCeiling(primer, floorY, white, glass);
            }

            // Pass 2c: Architectural perimeter balustrades (glass railings, stainless handrails, or colonnade
            //          horizon frames) along every exposed rooftop cliff or stepped terrace drop-off!
            if (region.occupied[cellX][topStory][cellZ] && region.isRooftop[cellX][topStory][cellZ]) {
                int roofFloorY = PoolMegastructureSolver.BASE_Y + topStory * PoolPattern.CELL_H;
                dressRooftopRim(primer, region, rx, rz, chunkX, chunkZ, cellX, topStory, cellZ, roofFloorY, white, pillar, glass);
            }
        }

        // Pass 3: Render sweeping 16/32/48-block sky-bridges spanning open void channels & sunken valleys
        for (CourtyardBridge br : region.bridges) {
            if (br.gx == cellX && br.gz == cellZ) {
                buildSkyBridge(primer, PoolMegastructureSolver.BASE_Y + br.gy * PoolPattern.CELL_H,
                        br.alongX, br.style, br.spanLen, br.spanIndex, white, cyan, pillar, glass);
            }
        }

        // Pass 4: Rare threshold portal (~1 per 121 chunks) placed on an island's sunlit rooftop terrace
        if (topStory >= 0 && isLandmarkChunk(seed, chunkX, chunkZ, 11, 372) && !(chunkX == 0 && chunkZ == 0)) {
            if (region.occupied[cellX][topStory][cellZ]) {
                int dy = PoolMegastructureSolver.BASE_Y + topStory * PoolPattern.CELL_H + 2;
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
            // 2-block rideable/reclining poolside lounger right beside spawn!
            set(primer, 5, 66, 11, BlockPoolLounger.withState(ModBlocks.POOL_LOUNGER, EnumFacing.NORTH, LoungerPart.HEAD));
            set(primer, 5, 66, 10, BlockPoolLounger.withState(ModBlocks.POOL_LOUNGER, EnumFacing.NORTH, LoungerPart.FOOT));
            set(primer, 11, 66, 11, BlockDirectionalShaped.withFacing(ModBlocks.POOL_STEP_BENCH, EnumFacing.NORTH));
        }

        // Pass 6 (WP-4B): Post-carve structural cleanup. shaveRoofForBridge / carveArchedDoor /
        // carvePanoramicLoggia / dressRooftopRim / buildSkyBridge can shave the lower half of a
        // rooftop pillar or glass arch, leaving the upper part floating in midair. Remove every
        // hanging tile_pillar remnant and dangling skylight_glass shard so the TerrainAuditor
        // invariants hold on the FINAL stamped chunk. Grounded architecture (loggia columns on the
        // floorY+2 parapet, rim piers on the solid deck, bridge columns on the bridge floor) is
        // never touched, and nothing is ever re-filled into carved bridge-clearance bands.
        cleanupFloatingStructure(primer);
    }

    /**
     * WP-4B chunk-level safety net, run after every stamp / carve / dress / bridge pass:
     * <ul>
     *   <li>Any {@code tile_pillar} resting on water is extended down through the water to solid ground.</li>
     *   <li>Any hanging {@code tile_pillar} (air below with a pillar above, or lacking opposing solid
     *       supports on BOTH sides of at least one axis) is converted to a white lintel when it reads
     *       as a horizontal beam, otherwise removed. Carved clearance is never re-filled.</li>
     *   <li>Any {@code skylight_glass} over air with &lt;= 1 horizontal solid/glass neighbor is removed
     *       iteratively so cascading tips clean up too.</li>
     * </ul>
     */
    private void cleanupFloatingStructure(ChunkPrimer primer) {
        IBlockState white = state(ModBlocks.POOL_TILE_WHITE);
        IBlockState pillar = state(ModBlocks.TILE_PILLAR);
        Block pillarBlk = ModBlocks.TILE_PILLAR;
        Block glassBlk = ModBlocks.SKYLIGHT_GLASS;

        // (a) Pillars resting on water must run solidly down to the pool floor.
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int wy = 2; wy <= 254; wy++) {
                    if (primer.getBlockState(lx, wy, lz).getBlock() != pillarBlk) {
                        continue;
                    }
                    int yy = wy - 1;
                    while (yy >= 1 && primer.getBlockState(lx, yy, lz).getMaterial() == Material.WATER) {
                        set(primer, lx, yy, lz, pillar);
                        yy--;
                    }
                }
            }
        }

        // (b) Hanging pillar remnants left by roof shaving / door & loggia carving. Iterate so a
        //     removed lower segment exposes the next one above it (cascading column cleanup).
        for (int iter = 0; iter < 6; iter++) {
            boolean changed = false;
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    for (int wy = 2; wy <= 254; wy++) {
                        if (primer.getBlockState(lx, wy, lz).getBlock() != pillarBlk) {
                            continue;
                        }
                        if (primer.getBlockState(lx, wy - 1, lz).getMaterial() != Material.AIR) {
                            continue; // grounded (floor / step / water already handled above)
                        }
                        boolean sameAbove = wy < 254 && primer.getBlockState(lx, wy + 1, lz).getBlock() == pillarBlk;
                        boolean archX = chunkSolidOrOutside(primer, lx - 1, wy, lz) && chunkSolidOrOutside(primer, lx + 1, wy, lz);
                        boolean archZ = chunkSolidOrOutside(primer, lx, wy, lz - 1) && chunkSolidOrOutside(primer, lx, wy, lz + 1);
                        if (!sameAbove && (archX || archZ)) {
                            continue; // legitimately supported arch ring voxel
                        }
                        // Horizontal beam remnant (solid/glass on both opposing sides) -> white lintel;
                        // vertical hanging stub -> remove. Never re-fill carved clearance below.
                        boolean beamX = chunkSolidish(primer, lx - 1, wy, lz) && chunkSolidish(primer, lx + 1, wy, lz);
                        boolean beamZ = chunkSolidish(primer, lx, wy, lz - 1) && chunkSolidish(primer, lx, wy, lz + 1);
                        if (!sameAbove && (beamX || beamZ)) {
                            set(primer, lx, wy, lz, white);
                        } else {
                            set(primer, lx, wy, lz, AIR);
                        }
                        changed = true;
                    }
                }
            }
            if (!changed) {
                break;
            }
        }

        // (c) Dangling glass shards (stray dome / arch tips after carving).
        for (int iter = 0; iter < 3; iter++) {
            boolean changed = false;
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    for (int wy = 2; wy <= 254; wy++) {
                        if (primer.getBlockState(lx, wy, lz).getBlock() != glassBlk) {
                            continue;
                        }
                        if (primer.getBlockState(lx, wy - 1, lz).getMaterial() != Material.AIR) {
                            continue;
                        }
                        int nb = 0;
                        if (chunkGlassSupport(primer, lx - 1, wy, lz)) nb++;
                        if (chunkGlassSupport(primer, lx + 1, wy, lz)) nb++;
                        if (chunkGlassSupport(primer, lx, wy, lz - 1)) nb++;
                        if (chunkGlassSupport(primer, lx, wy, lz + 1)) nb++;
                        if (nb <= 1) {
                            set(primer, lx, wy, lz, AIR);
                            changed = true;
                        }
                    }
                }
            }
            if (!changed) {
                break;
            }
        }
    }

    /** Solid opaque support; out-of-chunk neighbors are treated leniently as potentially solid. */
    private static boolean chunkSolidOrOutside(ChunkPrimer primer, int lx, int wy, int lz) {
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || wy < 1 || wy > 254) {
            return true;
        }
        IBlockState s = primer.getBlockState(lx, wy, lz);
        return s.getMaterial().isSolid() && s.isOpaqueCube();
    }

    /** Beam material: opaque solid cube or glass (out-of-chunk treated as potentially solid). */
    private static boolean chunkSolidish(ChunkPrimer primer, int lx, int wy, int lz) {
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || wy < 1 || wy > 254) {
            return true;
        }
        IBlockState s = primer.getBlockState(lx, wy, lz);
        return s.getMaterial().isSolid() && (s.isOpaqueCube() || s.getBlock() == ModBlocks.SKYLIGHT_GLASS);
    }

    /** Horizontal glass support: in-chunk non-air / non-water; out-of-chunk counts as support. */
    private static boolean chunkGlassSupport(ChunkPrimer primer, int lx, int wy, int lz) {
        if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || wy < 1 || wy > 254) {
            return true;
        }
        Material m = primer.getBlockState(lx, wy, lz).getMaterial();
        return m != Material.AIR && m != Material.WATER;
    }

    /**
     * Dresses exposed rooftop cliff edges and terrace drop-offs with sleek resort balustrades
     * (translucent glass railings, parallel stainless handrails, or sculpted colonnade horizon frames)
     * without blocking sky-bridge landings or overwriting existing rooftop architecture.
     */
    private void dressRooftopRim(ChunkPrimer primer, SolvedRegion region, int rx, int rz,
                                 int chunkX, int chunkZ, int cellX, int topStory, int cellZ,
                                 int floorY, IBlockState white, IBlockState pillar, IBlockState glass) {
        int deckY = floorY + 1;
        if (deckY < 2 || deckY + 6 > 254) return;
        long h = BackroomsNoiseField.hash2(seed ^ 0x80F7B1L, chunkX, chunkZ);
        int style = (int) Math.floorMod(h, 3L); // 0=glass balustrade, 1=stainless handrail parapet, 2=colonnade frame
        ColumnProfile myCp = PoolMegastructureSolver.columnProfile(seed, chunkX, chunkZ);
        if (myCp.isPeak) {
            style = ((h & 1L) == 0L) ? 0 : 2; // Citadel peaks favor panoramic glass railings & horizon frames!
        }

        EnumFacing[] dirs = {EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST};
        for (EnumFacing dir : dirs) {
            int nx = cellX + dir.getXOffset();
            int nz = cellZ + dir.getZOffset();
            ColumnProfile nCp = PoolMegastructureSolver.columnProfile(seed, chunkX + dir.getXOffset(), chunkZ + dir.getZOffset());
            // Only dress exposed edges overlooking open void or a lower terrace!
            if (!nCp.isVoid() && nCp.topStory >= topStory) {
                continue;
            }
            boolean alongZ = (dir == EnumFacing.NORTH || dir == EnumFacing.SOUTH);
            boolean bridgedHere;
            if (nx >= 0 && nx < 4 && nz >= 0 && nz < 4) {
                bridgedHere = hasBridgeAt(region, nx, topStory, nz, !alongZ);
            } else {
                int nRx = rx + (nx < 0 ? -1 : (nx >= 4 ? 1 : 0));
                int nRz = rz + (nz < 0 ? -1 : (nz >= 4 ? 1 : 0));
                SolvedRegion nReg = PoolMegastructureSolver.getRegion(seed, nRx, nRz);
                bridgedHere = hasBridgeAt(nReg, Math.floorMod(nx, 4), topStory, Math.floorMod(nz, 4), !alongZ);
            }

            int edge = (dir == EnumFacing.NORTH || dir == EnumFacing.WEST) ? 0 : 15;
            // Handrail facing parallel to the rim edge (NORTH runs along Z, EAST runs along X)
            IBlockState rail = BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL,
                    alongZ ? EnumFacing.EAST : EnumFacing.NORTH);

            for (int t = 0; t < 16; t++) {
                // Leave clean 6-wide walk-on entrance when a sky-bridge connects to this rooftop edge
                if (bridgedHere && t >= 5 && t <= 10) {
                    continue;
                }
                int lx = alongZ ? t : edge;
                int lz = alongZ ? edge : t;
                IBlockState floor = primer.getBlockState(lx, deckY, lz);
                if (!floor.getMaterial().isSolid() || !floor.isOpaqueCube()) {
                    continue; // Never place railings over water or openings
                }
                if (primer.getBlockState(lx, deckY + 1, lz) != AIR) {
                    continue; // Preserve existing rooftop arches/columns/props
                }

                if (style == 0) {
                    // Style 0: Sleek Resort Glass Balustrade with corner piers & mid bollards
                    if (t == 0 || t == 15) {
                        set(primer, lx, deckY + 1, lz, pillar);
                        set(primer, lx, deckY + 2, lz, white);
                    } else if (t == 5 || t == 10) {
                        set(primer, lx, deckY + 1, lz, pillar);
                    } else {
                        set(primer, lx, deckY + 1, lz, glass);
                    }
                } else if (style == 1) {
                    // Style 1: Parallel Stainless Handrails alternating with crisp white plinths
                    if (t == 0 || t == 15) {
                        set(primer, lx, deckY + 1, lz, pillar);
                        set(primer, lx, deckY + 2, lz, white);
                    } else if (t == 4 || t == 8 || t == 12) {
                        set(primer, lx, deckY + 1, lz, white);
                    } else {
                        set(primer, lx, deckY + 1, lz, rail);
                    }
                } else {
                    // Style 2: Mediterranean Colonnade Horizon Frame (twin fluted columns + sky lintel + handrails)
                    if (t == 3 || t == 12) {
                        fillColumn(primer, lx, deckY + 1, deckY + 4, lz, pillar);
                    } else if (t == 0 || t == 15) {
                        set(primer, lx, deckY + 1, lz, white);
                    } else {
                        set(primer, lx, deckY + 1, lz, rail);
                    }
                }
            }
            // Add slender white horizon lintel beam atop twin columns for Style 2 (when unbridged)
            if (style == 2 && !bridgedHere) {
                boolean leftOk = primer.getBlockState(alongZ ? 3 : edge, deckY + 4, alongZ ? edge : 3) == pillar;
                boolean rightOk = primer.getBlockState(alongZ ? 12 : edge, deckY + 4, alongZ ? edge : 12) == pillar;
                if (leftOk && rightOk) {
                    for (int t = 3; t <= 12; t++) {
                        int lx = alongZ ? t : edge;
                        int lz = alongZ ? edge : t;
                        if (primer.getBlockState(lx, deckY + 5, lz) == AIR) {
                            set(primer, lx, deckY + 5, lz, (t == 7 || t == 8) ? glass : white);
                        }
                    }
                }
            }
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

        boolean neighborSolid = PoolMegastructureSolver.isStorySolid(seed, baseCx, baseCz, region.occupied, nx, gy, nz);
        if (!neighborSolid) {
            // Neighbor at story gy is open void OR open sky over a lower terrace/valley!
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
                // Grand panoramic sunlit colonnade loggia overlooking the misty void or sunken valley!
                if (alongZ) carvePanoramicLoggiaZ(primer, edge, floorY, white, pillar);
                else carvePanoramicLoggiaX(primer, edge, floorY, white, pillar);
            }
            return;
        }

        if (PoolMegastructureSolver.isPortalOpen(seed, chunkX, chunkZ, gy, dir)) {
            if (alongZ) carveArchedDoorZ(primer, edge, floorY, white);
            else carveArchedDoorX(primer, edge, floorY, white);
        }
    }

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
        if (solidCeilCount < 32 || glassCount >= 14) {
            return;
        }
        for (int x = 6; x <= 9; x++) {
            for (int z = 6; z <= 9; z++) {
                if (primer.getBlockState(x, ceilY, z) == white && primer.getBlockState(x, ceilY - 1, z) == AIR) {
                    set(primer, x, ceilY, z, glass);
                }
            }
        }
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

    /**
     * Carves bridge clearance into the rooftop pavilion baked into this chunk: any pavilion voxel
     * strictly above the walkable deck that would leave fewer than 3 clear air blocks under a
     * crossing sky-bridge arch is removed. Floors, pool water and the deck itself are never touched.
     */
    private void shaveRoofForBridge(ChunkPrimer primer, SolvedRegion region, int cellX, int cellZ, int topStory) {
        if (!region.occupied[cellX][topStory][cellZ] || !region.isRooftop[cellX][topStory][cellZ]) {
            return;
        }
        int deckY = PoolMegastructureSolver.BASE_Y + topStory * PoolPattern.CELL_H + 1;
        for (CourtyardBridge br : region.bridges) {
            if (br.gx != cellX || br.gz != cellZ || br.gy != topStory + 1) {
                continue; // only a bridge one story above can pinch this terrace
            }
            int bridgeFloorY = PoolMegastructureSolver.BASE_Y + br.gy * PoolPattern.CELL_H;
            double maxArch = br.spanLen == 1 ? 3.2 : (br.spanLen == 2 ? 4.8 : 6.2);
            double totalBlocks = Math.max(1, br.spanLen) * 16.0;
            for (int t = 0; t < 16; t++) {
                double u = (br.spanIndex * 16 + t + 0.5) / totalBlocks;
                double d = Math.abs(u - 0.5) * 2.0;
                int drop = (int) Math.round(d * d * maxArch);
                int undersideY = bridgeFloorY - drop;
                // Crown must stay <= underside - 4 so 3 full air blocks remain beneath the arch
                int carveFrom = Math.max(undersideY - 3, deckY + 1);
                int carveTo = undersideY - 1; // only the pavilion crown band, never the bridge itself
                if (carveFrom > carveTo) {
                    continue;
                }
                for (int w = 5; w <= 10; w++) {
                    int lx = br.alongX ? t : w;
                    int lz = br.alongX ? w : t;
                    for (int wy = carveFrom; wy <= carveTo; wy++) {
                        if (wy >= 1 && wy <= 254 && primer.getBlockState(lx, wy, lz) != AIR) {
                            set(primer, lx, wy, lz, AIR);
                        }
                    }
                }
            }
        }
    }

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

    private void carvePanoramicLoggiaZ(ChunkPrimer primer, int z, int floorY, IBlockState white, IBlockState pillar) {
        fillBox(primer, 2, floorY, z, 13, floorY + 2, z, white);
        fillBox(primer, 2, floorY + 3, z, 13, floorY + 6, z, AIR);
        // Continuous sky lintel beam (with frosted glass center) instead of jagged leftover teeth
        // that used to leave 1-block pinches between the arch crown and the story ceiling.
        fillBox(primer, 2, floorY + 7, z, 13, floorY + 7, z, white);
        fillBox(primer, 7, floorY + 7, z, 8, floorY + 7, z, state(ModBlocks.SKYLIGHT_GLASS));
        fillColumn(primer, 5, floorY + 3, floorY + 6, z, pillar);
        fillColumn(primer, 10, floorY + 3, floorY + 6, z, pillar);
    }

    private void carvePanoramicLoggiaX(ChunkPrimer primer, int x, int floorY, IBlockState white, IBlockState pillar) {
        fillBox(primer, x, floorY, 2, x, floorY + 2, 13, white);
        fillBox(primer, x, floorY + 3, 2, x, floorY + 6, 13, AIR);
        fillBox(primer, x, floorY + 7, 2, x, floorY + 7, 13, white);
        fillBox(primer, x, floorY + 7, 7, x, floorY + 7, 8, state(ModBlocks.SKYLIGHT_GLASS));
        fillColumn(primer, x, floorY + 3, floorY + 6, 5, pillar);
        fillColumn(primer, x, floorY + 3, floorY + 6, 10, pillar);
    }

    /**
     * Sweeping monumental arched sky-bridge spanning 16, 32, or 48 blocks of open void or sunken valley
     * (ZERO dangling table legs!).
     */
    private void buildSkyBridge(ChunkPrimer primer, int floorY, boolean alongX, BridgeStyle style,
                                int spanLen, int spanIndex,
                                IBlockState white, IBlockState cyan, IBlockState pillar, IBlockState glass) {
        IBlockState rail = BlockDirectionalShaped.withFacing(ModBlocks.POOL_HANDRAIL,
                alongX ? EnumFacing.EAST : EnumFacing.NORTH);
        double totalBlocks = Math.max(1, spanLen) * 16.0;
        double maxArch = spanLen == 1 ? 3.2 : (spanLen == 2 ? 4.8 : 6.2);

        for (int t = 0; t < 16; t++) {
            double u = (spanIndex * 16 + t + 0.5) / totalBlocks;
            double distFromCenter = Math.abs(u - 0.5) * 2.0; // 0 at midspan, 1 at abutments
            int archDrop = (int) Math.round(distFromCenter * distFromCenter * maxArch);
            boolean isEndCap = (spanIndex == 0 && t == 0) || (spanIndex == spanLen - 1 && t == 15);

            if (style == BridgeStyle.AQUEDUCT_CANAL) {
                for (int w = 5; w <= 10; w++) {
                    int bottom = (w == 5 || w == 10) ? floorY - Math.max(0, archDrop - 1) : floorY - archDrop;
                    fillCol(primer, alongX, t, w, bottom, floorY, white);
                }
                setB(primer, alongX, t, 5, floorY + 1, white);
                setB(primer, alongX, t, 5, floorY + 2, white);
                setB(primer, alongX, t, 10, floorY + 1, white);
                setB(primer, alongX, t, 10, floorY + 2, white);
                setB(primer, alongX, t, 6, floorY + 1, white);
                setB(primer, alongX, t, 9, floorY + 1, white);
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
                if (t % 5 == 2) {
                    fillCol(primer, alongX, t, 5, floorY + 3, floorY + 6, pillar);
                    fillCol(primer, alongX, t, 10, floorY + 3, floorY + 6, pillar);
                    for (int w = 5; w <= 10; w++) {
                        setB(primer, alongX, t, w, floorY + 7, white);
                    }
                }
            } else if (style == BridgeStyle.GLAZED_SKYWALK) {
                for (int w = 5; w <= 10; w++) {
                    fillCol(primer, alongX, t, w, floorY - archDrop, floorY + 1, white);
                    fillCol(primer, alongX, t, w, floorY + 2, floorY + 5, AIR);
                    setB(primer, alongX, t, w, floorY + 6, (w >= 7 && w <= 8) ? glass : white);
                }
                boolean frame = (t % 4 == 0 || t == 15);
                fillCol(primer, alongX, t, 5, floorY + 2, floorY + 5, frame ? pillar : glass);
                fillCol(primer, alongX, t, 10, floorY + 2, floorY + 5, frame ? pillar : glass);
            } else {
                for (int w = 5; w <= 10; w++) {
                    int bottom = (w == 5 || w == 10) ? floorY - Math.max(0, archDrop - 1) : floorY - archDrop;
                    fillCol(primer, alongX, t, w, bottom, floorY + 1, white);
                    fillCol(primer, alongX, t, w, floorY + 2, floorY + 6, AIR);
                }
                if (t % 4 == 2) {
                    setB(primer, alongX, t, 7, floorY + 1, glass);
                    setB(primer, alongX, t, 8, floorY + 1, glass);
                }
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
