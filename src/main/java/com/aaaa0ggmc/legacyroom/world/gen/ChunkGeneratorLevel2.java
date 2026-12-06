package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 2 — Pipe Dreams (17-story 3D maintenance tunnel labyrinth).
 * Stacks 17 claustrophobic stories from Y=14 to Y=183 (story 5 floor = Y=64) with
 * tight hot-pipe corridors, boiler chambers, dark Smiler ambushes, inter-story hatches,
 * and a full-height 170-block vertical steam shaft landmark.
 */
public class ChunkGeneratorLevel2 extends ChunkGeneratorBackroomsBase {

    private static final int BASE_Y = 14;
    private static final int STORY_H = 10;
    private static final int STORIES = 17; // Y=14..183; story 5 => floorY=64

    public ChunkGeneratorLevel2(World world) {
        super(world, 0x271E2L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState grate = state(ModBlocks.RUSTED_GRATE);
        IBlockState hotGrate = state(ModBlocks.HOT_GRATE);
        IBlockState pipe = state(ModBlocks.STEAM_PIPE);
        IBlockState valve = state(ModBlocks.VALVE_PIPE);
        IBlockState hazard = state(ModBlocks.HAZARD_DOOR);
        IBlockState lamp = state(ModBlocks.INDUSTRIAL_LAMP);
        IBlockState crate = state(ModBlocks.SUPPLY_CRATE);
        IBlockState ladder = state(ModBlocks.IRON_LADDER);
        IBlockState concrete = state(ModBlocks.INDUSTRIAL_CONCRETE);

        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;

        // Solid stone/brick envelope so corridors are carved cleanly through solid mass
        fillBox(primer, 0, 1, 0, 15, BASE_Y + STORIES * STORY_H + 3, 15, brick);

        boolean shaftChunk = isLandmarkChunk(seed, chunkX, chunkZ, 7, 303);

        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE_Y + story * STORY_H;
            long storySeed = seed ^ (story * 0x94D049BB133111EBL);
            int zone = macroZone(seed ^ ((story / 2) * 0x517CC1B7L), wx0 + 8, wz0 + 8, 72, 4);
            boolean boilerHall = (zone == 1);
            boolean darkBranch = (zone == 3);

            if (boilerHall) {
                // Wide boiler room with central furnace core
                fillBox(primer, 2, floorY + 1, 2, 13, floorY + 6, 13, AIR);
                for (int lx = 2; lx <= 13; lx++) {
                    for (int lz = 2; lz <= 13; lz++) {
                        boolean hot = ((lx + lz) % 5 == 0);
                        set(primer, lx, floorY, lz, hot ? hotGrate : grate);
                    }
                }
                // Central iron/pipe boiler column
                fillBox(primer, 6, floorY + 1, 6, 9, floorY + 6, 9, concrete);
                for (int y = floorY + 2; y <= floorY + 5; y += 2) {
                    set(primer, 5, y, 7, valve);
                    set(primer, 10, y, 8, pipe);
                    set(primer, 7, y, 5, pipe);
                    set(primer, 8, y, 10, valve);
                }
                // Guaranteed 4-way exits (ceiling in boilerHall is floorY+7, so lamps mount at floorY+6)
                carveCorridorNS(primer, floorY, grate, hotGrate, pipe, valve, lamp, false, true, storySeed);
                carveCorridorEW(primer, floorY, grate, hotGrate, pipe, valve, lamp, false, true, storySeed);
            } else {
                // Tight 3-wide intersecting maintenance corridors
                long ch = hash2d(storySeed ^ 0x222L, chunkX, chunkZ);
                boolean ns = ((ch & 3L) != 0L) || (story == 5 && chunkX == 0 && chunkZ == 0);
                boolean ew = ((ch & 12L) != 0L) || (story == 5 && chunkX == 0 && chunkZ == 0);
                if (!ns && !ew) {
                    ns = true;
                }
                if (ns) {
                    carveCorridorNS(primer, floorY, grate, hotGrate, pipe, valve, lamp, darkBranch, false, storySeed);
                }
                if (ew) {
                    carveCorridorEW(primer, floorY, grate, hotGrate, pipe, valve, lamp, darkBranch, false, storySeed);
                }
                // Maintenance alcove with hazard frame & supply crate
                if ((ch & 31L) == 5L) {
                    fillBox(primer, 11, floorY + 1, 11, 14, floorY + 4, 14, AIR);
                    fillBox(primer, 11, floorY, 11, 14, floorY, 14, concrete);
                    set(primer, 10, floorY + 1, 12, AIR);
                    set(primer, 10, floorY + 2, 12, AIR);
                    set(primer, 10, floorY + 3, 12, hazard);
                    set(primer, 13, floorY + 1, 13, crate);
                }
            }

            // Vertical ladder hatch connecting adjacent stories
            if (!shaftChunk && story < STORIES - 1 && (hash2d(storySeed ^ 0x7A7CL, chunkX, chunkZ) & 7L) == 2L) {
                fillBox(primer, 7, floorY + 1, 7, 8, floorY + STORY_H, 8, AIR);
                fillColumn(primer, 7, floorY + 1, floorY + STORY_H, 7, ladder);
            }

            // Rare threshold doors to Level 37 (mode 0) or Level 5 (mode 1)
            if ((story % 4 == 1) && isLandmarkChunk(seed, chunkX, chunkZ, 11, 309 + story)) {
                long dh = hash2d(storySeed ^ 0xD002L, chunkX, chunkZ);
                int mode = ((dh >>> 6) & 3L) == 0L ? 1 : 0;
                placeThreshold(primer, 8, floorY + 1, 8, mode);
            }
        }

        // Full-height 170-block vertical steam shaft landmark (Y=14..183)
        if (shaftChunk && !(chunkX == 0 && chunkZ == 0)) {
            buildFullHeightSteamShaft(primer, grate, pipe, valve, hazard, lamp, crate, ladder, concrete);
        }

        // Safe spawn pocket on story 5 (Y=64) in chunk (0,0)
        if (chunkX == 0 && chunkZ == 0) {
            int spawnY = BASE_Y + 5 * STORY_H; // 64
            fillBox(primer, 6, spawnY, 6, 10, spawnY, 10, grate);
            fillBox(primer, 6, spawnY + 1, 6, 10, spawnY + 4, 10, AIR);
        }
    }

    private void carveCorridorNS(ChunkPrimer primer, int floorY, IBlockState grate, IBlockState hotGrate,
                                 IBlockState pipe, IBlockState valve, IBlockState lamp, boolean dark,
                                 boolean boilerHall, long s) {
        fillBox(primer, 7, floorY + 1, 0, 9, floorY + 4, 15, AIR);
        for (int lz = 0; lz < 16; lz++) {
            boolean hot = ((lz & 7) == 3);
            set(primer, 7, floorY, lz, grate);
            set(primer, 8, floorY, lz, hot ? hotGrate : grate);
            set(primer, 9, floorY, lz, grate);
            // Wall pipes
            set(primer, 6, floorY + 2, lz, (lz % 6 == 0) ? valve : pipe);
            set(primer, 6, floorY + 3, lz, pipe);
            set(primer, 10, floorY + 2, lz, pipe);
            set(primer, 10, floorY + 3, lz, (lz % 5 == 0) ? valve : pipe);
            if (!dark && lz % 8 == 4) {
                boolean insideBoiler = boilerHall && lz >= 2 && lz <= 13;
                // Always attach lamp flush under solid ceiling: floorY+6 inside boilerHall (ceil at +7), floorY+4 in tunnel (ceil at +5)
                set(primer, 8, insideBoiler ? floorY + 6 : floorY + 4, lz, lamp);
            }
        }
    }

    private void carveCorridorEW(ChunkPrimer primer, int floorY, IBlockState grate, IBlockState hotGrate,
                                 IBlockState pipe, IBlockState valve, IBlockState lamp, boolean dark,
                                 boolean boilerHall, long s) {
        fillBox(primer, 0, floorY + 1, 7, 15, floorY + 4, 9, AIR);
        for (int lx = 0; lx < 16; lx++) {
            boolean hot = ((lx & 7) == 5);
            set(primer, lx, floorY, 7, grate);
            set(primer, lx, floorY, 8, hot ? hotGrate : grate);
            set(primer, lx, floorY, 9, grate);
            set(primer, lx, floorY + 2, 6, (lx % 6 == 0) ? valve : pipe);
            set(primer, lx, floorY + 3, 6, pipe);
            set(primer, lx, floorY + 2, 10, pipe);
            set(primer, lx, floorY + 3, 10, (lx % 5 == 0) ? valve : pipe);
            if (!dark && lx % 8 == 4) {
                boolean insideBoiler = boilerHall && lx >= 2 && lx <= 13;
                set(primer, lx, insideBoiler ? floorY + 6 : floorY + 4, 8, lamp);
            }
        }
    }

    private void buildFullHeightSteamShaft(ChunkPrimer primer, IBlockState grate, IBlockState pipe,
                                           IBlockState valve, IBlockState hazard, IBlockState lamp,
                                           IBlockState crate, IBlockState ladder, IBlockState concrete) {
        int topY = BASE_Y + (STORIES - 1) * STORY_H + 6;
        fillBox(primer, 3, BASE_Y + 1, 3, 12, topY, 12, AIR);
        fillBox(primer, 3, BASE_Y, 3, 12, BASE_Y, 12, concrete);

        // Central vertical steam column spanning the full 170 blocks
        for (int y = BASE_Y + 1; y <= topY; y++) {
            set(primer, 7, y, 7, (y % 6 == 0) ? valve : pipe);
            set(primer, 8, y, 8, pipe);
            set(primer, 7, y, 8, concrete);
            set(primer, 8, y, 7, concrete);
            // Continuous climbing ladder up the shaft edge
            set(primer, 4, y, 7, ladder);
        }

        // Spiral catwalk landings every story + doors into each story's corridors
        for (int story = 0; story < STORIES; story++) {
            int y = BASE_Y + story * STORY_H;
            fillBox(primer, 3, y, 3, 12, y, 4, grate);
            fillBox(primer, 3, y, 11, 12, y, 12, grate);
            fillBox(primer, 3, y, 3, 4, y, 12, grate);
            fillBox(primer, 11, y, 3, 12, y, 12, grate);
            // Entry cutouts to surrounding corridors
            fillBox(primer, 7, y + 1, 0, 9, y + 3, 3, AIR);
            fillBox(primer, 7, y + 1, 12, 9, y + 3, 15, AIR);
            // Mount lamp flush underneath the next story's grate catwalk (zero mid-air floating lamp)
            if (story < STORIES - 1) {
                set(primer, 3, y + STORY_H - 1, 3, lamp);
            }
            if (story == 5) {
                // Cool maintenance refuge shelf on main story
                set(primer, 11, y + 1, 4, crate);
                set(primer, 12, y + 3, 7, hazard);
                placeThreshold(primer, 11, y + 1, 11, 0); // Level 37
            }
        }
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
