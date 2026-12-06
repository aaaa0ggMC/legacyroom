package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * Level 5 — Terror Hotel, stacked as a true 15-storey 1930s hotel.
 * Boiler basement (stories 0..2), Victorian main house (3..10), abandoned attics (11..14).
 * Brass spiral stairs every ~4 chunks climb from Y=16 to Y=195. Story 4 sits on Y=64.
 */
public class ChunkGeneratorLevel5 extends ChunkGeneratorBackroomsBase {

    private static final int STORY_H = 12;
    private static final int STORIES = 15;
    private static final int BASE = 16;
    private static final int MAIN = 4;
    private static final int TOP_FLOOR = BASE + (STORIES - 1) * STORY_H;

    public ChunkGeneratorLevel5(World world) {
        super(world, 0x507E10L);
    }

    @Override
    protected void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer) {
        int wx0 = chunkX << 4;
        int wz0 = chunkZ << 4;
        boolean stairs = isStairChunk(chunkX, chunkZ);
        boolean beverly = isLandmarkChunk(seed, chunkX, chunkZ, 7, 505);
        int zone = macroZone(seed, wx0 + 8, wz0 + 8, 84, 4);
        for (int story = 0; story < STORIES; story++) {
            int floorY = BASE + story * STORY_H;
            if (beverly && story == MAIN) {
                beverlyRoom(primer, floorY);
            } else if (story <= 2) {
                boilerStory(primer, chunkX, chunkZ, story, floorY, stairs);
            } else if (story <= 10) {
                victorianStory(primer, chunkX, chunkZ, story, floorY, zone, stairs);
            } else {
                atticStory(primer, chunkX, chunkZ, story, floorY, stairs);
            }
            if (stairs) {
                spiralStair(primer, story, floorY);
            }
        }
        if (stairs) {
            stairCap(primer);
        }
        spawnPad(primer, chunkX, chunkZ);
    }

    /** Stories 0..2 — hot brick boiler wing, pipes, valves, a dark corridor. */
    private void boilerStory(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, boolean stairs) {
        IBlockState brick = state(ModBlocks.MAINTENANCE_BRICK);
        IBlockState pipe = state(ModBlocks.STEAM_PIPE);
        IBlockState valve = state(ModBlocks.VALVE_PIPE);
        IBlockState hot = state(ModBlocks.HOT_GRATE);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        int ceil = floorY + STORY_H - 1;
        fillBox(primer, 0, floorY, 0, 15, ceil, 15, brick);
        fillBox(primer, 1, floorY + 1, 1, 14, ceil - 1, 14, AIR);
        fillBox(primer, 0, floorY, 0, 15, floorY, 15, brick);
        boolean alongX = (hash2d(seed ^ (story * 17), chunkX, chunkZ) & 1L) == 0L;
        if (alongX) {
            fillBox(primer, 0, floorY + 1, 6, 15, floorY + 4, 9, AIR);
            for (int x = 1; x <= 14; x++) {
                set(primer, x, floorY + 3, 6, (x & 3) == 0 ? valve : pipe);
                set(primer, x, floorY + 2, 9, pipe);
                if ((x & 5) == 0) {
                    set(primer, x, floorY + 4, 7, pipe);
                }
            }
            carveArchZ(primer, 7, 0, floorY + 1, floorY + 3, 1, brick);
            carveArchZ(primer, 7, 15, floorY + 1, floorY + 3, 1, brick);
        } else {
            fillBox(primer, 6, floorY + 1, 0, 9, floorY + 4, 15, AIR);
            for (int z = 1; z <= 14; z++) {
                set(primer, 6, floorY + 3, z, (z & 3) == 0 ? valve : pipe);
                set(primer, 9, floorY + 2, z, pipe);
            }
            carveArchX(primer, 0, 7, floorY + 1, floorY + 3, 1, brick);
            carveArchX(primer, 15, 7, floorY + 1, floorY + 3, 1, brick);
        }
        long h = hash2d(seed ^ 0xB01L, chunkX + story, chunkZ);
        int gx = 2 + (int) Math.floorMod(h, 4L);
        int gz = 11 + (int) Math.floorMod(h >>> 4, 3L);
        if (!stairs || gx > 4 || gz < 11) {
            set(primer, gx, floorY, gz, hot);
            set(primer, gx, floorY + 1, gz, state(ModBlocks.SUPPLY_CRATE));
        }
        if ((h & 3L) == 0L) {
            fillColumn(primer, 12, floorY + 1, floorY + 4, 3, wood);
            set(primer, 12, floorY + 2, 4, valve);
        }
        set(primer, 8, floorY, 8, brick);
    }

    /** Stories 3..10 — carpet, wallpaper, suites, false doors, a gallery. */
    private void victorianStory(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, int zone, boolean stairs) {
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        int ceil = floorY + STORY_H - 1;
        fillBox(primer, 0, floorY, 0, 15, floorY, 15, carpet);
        fillBox(primer, 0, floorY + 1, 0, 15, ceil, 15, paper);
        fillBox(primer, 1, floorY + 1, 1, 14, ceil - 1, 14, AIR);
        fillBox(primer, 0, ceil, 0, 15, ceil, 15, wood);
        wainscot(primer, floorY, wood);
        if (chunkX == 0 && chunkZ == 0 && floorY == 64) {
            fillBox(primer, 6, 64, 6, 10, 64, 10, carpet);
            fillBox(primer, 6, 65, 6, 10, 68, 10, AIR);
        }
        long storySeed = seed ^ (story * 0x1930L);
        int wing = (int) Math.floorMod(hash2d(storySeed, chunkX, chunkZ), 4L);
        if (zone == 1 || wing == 1) {
            hallOfDoors(primer, chunkX, chunkZ, story, floorY, storySeed);
        } else if (zone == 3 || wing == 3) {
            galleryHall(primer, chunkX, chunkZ, story, floorY, storySeed);
        } else {
            guestWing(primer, chunkX, chunkZ, story, floorY, storySeed, stairs);
        }
        if (story % 4 == 2 && isLandmarkChunk(seed, chunkX, chunkZ, 11, 55 + story) && !stairs) {
            placeThreshold(primer, 14, floorY + 1, 8, (wing & 1) == 0 ? 1 : 0);
            set(primer, 14, floorY, 8, carpet);
        }
    }

    private void guestWing(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, long storySeed, boolean stairs) {
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState sconce = state(ModBlocks.HOTEL_SCONCE);
        IBlockState curtain = state(ModBlocks.VELVET_CURTAIN);
        boolean alongX = (hash2d(storySeed ^ 0x1930L, chunkX >> 1, chunkZ >> 1) & 1L) == 0L;
        if (alongX) {
            fillBox(primer, 0, floorY + 1, 6, 15, floorY + 6, 9, paper);
            fillBox(primer, 0, floorY + 2, 7, 15, floorY + 5, 8, AIR);
            fillBox(primer, 0, floorY, 7, 15, floorY, 8, state(ModBlocks.HOTEL_CARPET));
            carveArchZ(primer, 7, 0, floorY + 1, floorY + 4, 1, wood);
            carveArchZ(primer, 7, 15, floorY + 1, floorY + 4, 1, wood);
            for (int z = 1; z <= 5; z++) {
                set(primer, 2, floorY + 3, z, curtain);
                set(primer, 13, floorY + 3, 15 - z, curtain);
            }
            if (!stairs) {
                suite(primer, 1, 1, 5, 5, hash2d(storySeed, chunkX, chunkZ), floorY);
                suite(primer, 10, 1, 14, 5, hash2d(storySeed, chunkX + 3, chunkZ), floorY);
            }
            suite(primer, 1, 10, 5, 14, hash2d(storySeed, chunkX, chunkZ + 5), floorY);
            suite(primer, 10, 10, 14, 14, hash2d(storySeed, chunkX + 9, chunkZ + 2), floorY);
            set(primer, 4, floorY + 3, 7, sconce);
            set(primer, 11, floorY + 3, 8, sconce);
        } else {
            fillBox(primer, 6, floorY + 1, 0, 9, floorY + 6, 15, paper);
            fillBox(primer, 7, floorY + 2, 0, 8, floorY + 5, 15, AIR);
            carveArchX(primer, 0, 7, floorY + 1, floorY + 4, 1, wood);
            carveArchX(primer, 15, 7, floorY + 1, floorY + 4, 1, wood);
            suite(primer, 1, 1, 5, 6, hash2d(storySeed, chunkX, chunkZ + 1), floorY);
            suite(primer, 1, 9, 5, 14, hash2d(storySeed, chunkX + 1, chunkZ), floorY);
            if (!stairs) {
                suite(primer, 10, 1, 14, 6, hash2d(storySeed, chunkX, chunkZ + 8), floorY);
                suite(primer, 10, 9, 14, 14, hash2d(storySeed, chunkX + 4, chunkZ + 4), floorY);
            }
            set(primer, 7, floorY + 3, 3, sconce);
            set(primer, 8, floorY + 3, 12, sconce);
        }
        if (story == MAIN && (hash2d(storySeed, chunkX, chunkZ) & 7L) == 1L) {
            set(primer, 8, floorY + 1, 8, state(ModBlocks.GRAMOPHONE));
        }
    }

    private void suite(ChunkPrimer primer, int x0, int z0, int x1, int z1, long h, int floorY) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        fillBox(primer, x0, floorY + 1, z0, x1, floorY + 6, z1, paper);
        fillBox(primer, x0, floorY + 1, z0, x1, floorY + 1, z1, wood);
        int ix0 = Math.min(14, x0 + 1);
        int iz0 = Math.min(14, z0 + 1);
        int ix1 = Math.max(ix0, x1 - 1);
        int iz1 = Math.max(iz0, z1 - 1);
        fillBox(primer, ix0, floorY + 2, iz0, ix1, floorY + 5, iz1, AIR);
        int kind = (int) Math.floorMod(h, 4L);
        if (kind == 0) {
            set(primer, ix0, floorY + 2, iz0, state(ModBlocks.GRAMOPHONE));
            set(primer, ix1, floorY + 3, iz1, state(ModBlocks.VELVET_CURTAIN));
        } else if (kind == 1) {
            set(primer, ix0, floorY + 2, iz1, state(ModBlocks.SUPPLY_CRATE));
            set(primer, ix1, floorY + 3, iz0, state(ModBlocks.HOTEL_SCONCE));
        } else if (kind == 2) {
            set(primer, ix1, floorY + 3, iz0, state(ModBlocks.VELVET_CURTAIN));
            set(primer, ix1, floorY + 4, iz0, state(ModBlocks.VELVET_CURTAIN));
        } else {
            set(primer, ix0, floorY + 3, iz1, state(ModBlocks.HOTEL_SCONCE));
        }
        int doorX = x1 <= 8 ? x1 : x0;
        int doorZ = z1 <= 8 ? z1 : z0;
        if (z1 <= 6 || z0 >= 9) {
            carveArchZ(primer, Math.min(14, x0 + 2), doorZ, floorY + 2, floorY + 4, 0, wood);
        } else {
            carveArchX(primer, doorX, Math.min(14, z0 + 2), floorY + 2, floorY + 4, 0, wood);
        }
    }

    private void hallOfDoors(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, long storySeed) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        boolean alongX = (hash2d(storySeed, chunkX, chunkZ) & 1L) == 0L;
        if (alongX) {
            fillBox(primer, 0, floorY + 1, 6, 15, floorY + 6, 9, paper);
            fillBox(primer, 0, floorY + 2, 7, 15, floorY + 5, 8, AIR);
            for (int x = 1; x <= 14; x += 2) {
                long h = hash2d(storySeed ^ 0xD00L, (chunkX << 4) + x, story);
                boolean north = (h & 1L) == 0L;
                int zWall = north ? 6 : 9;
                int zRoom = north ? 4 : 11;
                set(primer, x, floorY + 2, zWall, AIR);
                set(primer, x, floorY + 3, zWall, AIR);
                int kind = (int) ((h >>> 4) & 7L);
                if (kind == 0) {
                    set(primer, x, floorY + 2, zRoom, state(ModBlocks.SUPPLY_CRATE));
                    set(primer, x, floorY + 2, zWall + (north ? -1 : 1), AIR);
                } else if (kind <= 2) {
                    set(primer, x, floorY + 2, zWall + (north ? -1 : 1), paper);
                } else if (kind == 3 && x == 7 && isLandmarkChunk(seed, chunkX, chunkZ, 11, 56 + story)) {
                    placeThreshold(primer, x, floorY + 2, zRoom, 1);
                } else {
                    fillColumn(primer, x, floorY + 2, floorY + 4, zRoom, wood);
                }
                set(primer, x, floorY + 4, zWall, wood);
            }
        } else {
            fillBox(primer, 6, floorY + 1, 0, 9, floorY + 6, 15, paper);
            fillBox(primer, 7, floorY + 2, 0, 8, floorY + 5, 15, AIR);
            for (int z = 1; z <= 14; z += 2) {
                long h = hash2d(storySeed ^ 0xD01L, story, (chunkZ << 4) + z);
                int xWall = (h & 1L) == 0L ? 6 : 9;
                set(primer, xWall, floorY + 2, z, AIR);
                set(primer, xWall, floorY + 3, z, AIR);
                int secret = xWall == 6 ? 3 : 12;
                if (((h >>> 3) & 7L) == 1L) {
                    set(primer, secret, floorY + 2, z, state(ModBlocks.SUPPLY_CRATE));
                    set(primer, xWall == 6 ? 5 : 10, floorY + 2, z, AIR);
                } else if (((h >>> 3) & 7L) == 2L && z == 7 && isLandmarkChunk(seed, chunkX, chunkZ, 11, 57 + story)) {
                    placeThreshold(primer, secret, floorY + 2, z, 0);
                } else {
                    set(primer, xWall == 6 ? 5 : 10, floorY + 2, z, paper);
                }
            }
        }
        set(primer, 8, floorY + 3, 8, state(ModBlocks.HOTEL_SCONCE));
    }

    private void galleryHall(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, long storySeed) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState rail = state(ModBlocks.BRASS_RAILING);
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        int voidTop = Math.min(floorY + STORY_H + 4, TOP_FLOOR + STORY_H - 2);
        fillBox(primer, 0, floorY + 1, 0, 15, voidTop, 15, paper);
        fillBox(primer, 2, floorY + 2, 2, 13, voidTop - 1, 13, AIR);
        fillBox(primer, 0, voidTop, 0, 15, voidTop, 15, wood);
        for (int i = 2; i <= 13; i++) {
            set(primer, i, floorY + 6, 2, carpet);
            set(primer, i, floorY + 6, 13, carpet);
            set(primer, 2, floorY + 6, i, carpet);
            set(primer, 13, floorY + 6, i, carpet);
            set(primer, i, floorY + 7, 2, rail);
            set(primer, i, floorY + 7, 13, rail);
            set(primer, 2, floorY + 7, i, rail);
            set(primer, 13, floorY + 7, i, rail);
            if ((i & 3) == 2) {
                fillColumn(primer, i, floorY + 1, voidTop - 1, 1, wood);
                set(primer, i, floorY + 3, 2, state(ModBlocks.HOTEL_SCONCE));
                set(primer, i, floorY + 3, 13, state(ModBlocks.VELVET_CURTAIN));
            }
        }
        carveArchZ(primer, 7, 0, floorY + 2, floorY + 4, 1, wood);
        carveArchZ(primer, 7, 15, floorY + 2, floorY + 4, 1, wood);
        carveArchX(primer, 0, 7, floorY + 2, floorY + 4, 1, wood);
        if ((hash2d(storySeed, chunkX, chunkZ) & 3L) == 1L) {
            set(primer, 8, floorY + 2, 8, state(ModBlocks.GRAMOPHONE));
        }
    }

    /**
     * The Beverly Room — a 22-block banquet hall (two stories) with a brass mezzanine,
     * a crystal-sconce ring, and a gramophone stage.
     */
    private void beverlyRoom(ChunkPrimer primer, int floorY) {
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState rail = state(ModBlocks.BRASS_RAILING);
        IBlockState curtain = state(ModBlocks.VELVET_CURTAIN);
        IBlockState sconce = state(ModBlocks.HOTEL_SCONCE);
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        int top = floorY + 22;
        fillBox(primer, 0, floorY, 0, 15, top, 15, paper);
        fillBox(primer, 1, floorY, 1, 14, floorY, 14, carpet);
        fillBox(primer, 2, floorY + 1, 2, 13, top - 1, 13, AIR);
        fillBox(primer, 0, top, 0, 15, top, 15, wood);
        for (int i = 1; i <= 14; i++) {
            set(primer, i, floorY + 1, 1, curtain);
            set(primer, i, floorY + 2, 1, curtain);
            set(primer, i, floorY + 3, 1, curtain);
            set(primer, i, floorY + 1, 14, curtain);
            set(primer, 1, floorY + 1, i, curtain);
            set(primer, 14, floorY + 1, i, curtain);
            if (i >= 2 && i <= 13) {
                set(primer, i, floorY + 11, 2, carpet);
                set(primer, i, floorY + 11, 13, carpet);
                set(primer, 2, floorY + 11, i, carpet);
                set(primer, 13, floorY + 11, i, carpet);
                set(primer, i, floorY + 12, 2, rail);
                set(primer, i, floorY + 12, 13, rail);
                set(primer, 2, floorY + 12, i, rail);
                set(primer, 13, floorY + 12, i, rail);
            }
            if ((i % 4) == 1) {
                fillColumn(primer, i, floorY + 1, top - 1, 1, wood);
                fillColumn(primer, i, floorY + 1, top - 1, 14, wood);
                set(primer, i, floorY + 3, 2, sconce);
            }
        }
        for (int x = 6; x <= 9; x++) {
            for (int z = 6; z <= 9; z++) {
                if (x == 6 || x == 9 || z == 6 || z == 9) {
                    set(primer, x, top - 2, z, rail);
                    set(primer, x, top - 3, z, sconce);
                }
            }
        }
        set(primer, 7, top - 2, 7, sconce);
        set(primer, 8, top - 2, 8, sconce);
        set(primer, 8, floorY + 1, 8, state(ModBlocks.GRAMOPHONE));
        fillBox(primer, 7, floorY, 9, 8, floorY, 10, wood);
        placeThreshold(primer, 14, floorY + 1, 8, 1);
        placeThreshold(primer, 1, floorY + 1, 8, 0);
        carveArchZ(primer, 8, 0, floorY + 1, floorY + 4, 1, wood);
        carveArchZ(primer, 8, 15, floorY + 1, floorY + 4, 1, wood);
        set(primer, 4, floorY + 1, 4, state(ModBlocks.SUPPLY_CRATE));
        set(primer, 11, floorY + 1, 4, state(ModBlocks.SUPPLY_CRATE));
    }

    /** Stories 11..14 — empty attics, few sconces, hanging velvet, hidden doors. */
    private void atticStory(ChunkPrimer primer, int chunkX, int chunkZ, int story, int floorY, boolean stairs) {
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState paper = state(ModBlocks.HOTEL_WALLPAPER);
        IBlockState curtain = state(ModBlocks.VELVET_CURTAIN);
        int ceil = floorY + STORY_H - 1;
        fillBox(primer, 0, floorY, 0, 15, floorY, 15, carpet);
        fillBox(primer, 0, floorY + 1, 0, 15, ceil, 15, paper);
        fillBox(primer, 1, floorY + 1, 1, 14, ceil - 1, 14, AIR);
        fillBox(primer, 0, ceil, 0, 15, ceil, 15, wood);
        long h = hash2d(seed ^ (story * 0xA77L), chunkX, chunkZ);
        int lights = story == 11 ? 3 : (story == 12 ? 2 : 1);
        for (int i = 0; i < lights; i++) {
            int lx = 3 + (int) Math.floorMod(h >>> (i * 5), 10L);
            int lz = 3 + (int) Math.floorMod(h >>> (i * 5 + 2), 10L);
            if (stairs && lx <= 4 && lz <= 4) {
                lx = 10;
            }
            set(primer, lx, floorY + 3, lz, state(ModBlocks.HOTEL_SCONCE));
        }
        for (int i = 2; i <= 13; i += 3) {
            if (((h >>> i) & 1L) == 0L) {
                set(primer, i, floorY + 2, 2, curtain);
                set(primer, i, floorY + 3, 2, curtain);
                set(primer, i, floorY + 4, 2, curtain);
            }
            if (((h >>> (i + 3)) & 1L) == 0L) {
                set(primer, 13, floorY + 2, i, curtain);
                set(primer, 13, floorY + 3, i, curtain);
            }
        }
        if (story == 13 && isLandmarkChunk(seed, chunkX, chunkZ, 11, 58) && !stairs) {
            int dx = 12;
            int dz = 4 + (int) Math.floorMod(h >>> 8, 6L);
            placeThreshold(primer, dx, floorY + 1, dz, (h & 1L) == 0L ? 1 : 0);
            set(primer, dx, floorY, dz, carpet);
            set(primer, dx - 1, floorY + 1, dz, AIR);
            set(primer, dx - 1, floorY + 2, dz, AIR);
        }
        if ((h & 7L) == 3L) {
            fillColumn(primer, 8, floorY + 1, floorY + 5, 8, wood);
            set(primer, 8, floorY + 2, 9, curtain);
        }
        carveArchZ(primer, 7, 0, floorY + 1, floorY + 3, 1, wood);
        carveArchX(primer, 15, 7, floorY + 1, floorY + 3, 1, wood);
    }

    /** Brass spiral: a 4x4 well at local (1..4, 1..4), one step per block, railing on the open side. */
    private void spiralStair(ChunkPrimer primer, int story, int floorY) {
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState rail = state(ModBlocks.BRASS_RAILING);
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        int top = Math.min(255, floorY + STORY_H);
        for (int y = floorY; y < top; y++) {
            for (int x = 1; x <= 4; x++) {
                for (int z = 1; z <= 4; z++) {
                    set(primer, x, y, z, AIR);
                }
            }
        }
        for (int step = 0; step < STORY_H; step++) {
            int[] p = spiralPos(step);
            int y = floorY + step;
            set(primer, p[0], y, p[1], carpet);
            set(primer, p[0], y + 1, p[1], AIR);
            set(primer, p[0], y + 2, p[1], AIR);
            int[] open = spiralOpen(step);
            if (inChunk(open[0], open[1])) {
                set(primer, open[0], y + 1, open[1], rail);
            }
        }
        set(primer, 1, floorY, 5, AIR);
        set(primer, 1, floorY + 1, 5, AIR);
        set(primer, 1, floorY + 2, 5, AIR);
        set(primer, 5, floorY, 1, wood);
        set(primer, 2, floorY + 3, 1, state(ModBlocks.HOTEL_SCONCE));
    }

    private void stairCap(ChunkPrimer primer) {
        IBlockState wood = state(ModBlocks.HOTEL_WOOD);
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        int y = TOP_FLOOR + STORY_H;
        if (y > 250) {
            return;
        }
        fillBox(primer, 1, y, 1, 4, y, 4, carpet);
        fillBox(primer, 1, y + 1, 1, 4, Math.min(255, y + 3), 4, AIR);
        fillBox(primer, 0, y, 0, 5, y + 2, 0, wood);
        fillBox(primer, 0, y, 5, 5, y + 2, 5, wood);
        fillBox(primer, 0, y, 1, 0, y + 2, 4, wood);
        fillBox(primer, 5, y, 1, 5, y + 2, 4, wood);
        set(primer, 1, y + 1, 5, AIR);
        set(primer, 1, y + 2, 5, AIR);
        set(primer, 2, y + 2, 2, state(ModBlocks.HOTEL_SCONCE));
    }

    private static int[] spiralPos(int step) {
        int s = Math.floorMod(step, 12);
        if (s == 0) return new int[]{1, 1};
        if (s == 1) return new int[]{2, 1};
        if (s == 2) return new int[]{3, 1};
        if (s == 3) return new int[]{4, 1};
        if (s == 4) return new int[]{4, 2};
        if (s == 5) return new int[]{4, 3};
        if (s == 6) return new int[]{4, 4};
        if (s == 7) return new int[]{3, 4};
        if (s == 8) return new int[]{2, 4};
        if (s == 9) return new int[]{1, 4};
        if (s == 10) return new int[]{1, 3};
        return new int[]{1, 2};
    }

    private static int[] spiralOpen(int step) {
        int s = Math.floorMod(step, 12);
        if (s <= 3) return new int[]{spiralPos(step)[0], 2};
        if (s <= 6) return new int[]{3, spiralPos(step)[1]};
        if (s <= 9) return new int[]{spiralPos(step)[0], 3};
        return new int[]{2, spiralPos(step)[1]};
    }

    private static boolean isStairChunk(int chunkX, int chunkZ) {
        int mx = Math.floorMod(chunkX, 4);
        int mz = Math.floorMod(chunkZ, 4);
        return mx == 1 && mz == 1;
    }

    private void wainscot(ChunkPrimer primer, int floorY, IBlockState wood) {
        for (int i = 0; i < 16; i++) {
            set(primer, i, floorY + 1, 0, wood);
            set(primer, i, floorY + 1, 15, wood);
            set(primer, 0, floorY + 1, i, wood);
            set(primer, 15, floorY + 1, i, wood);
        }
    }

    /** Story 4 floor is Y=64. Pad (6..10) is carpet with three blocks of air. */
    private void spawnPad(ChunkPrimer primer, int chunkX, int chunkZ) {
        if (chunkX != 0 || chunkZ != 0) {
            return;
        }
        int floorY = BASE + MAIN * STORY_H;
        IBlockState carpet = state(ModBlocks.HOTEL_CARPET);
        fillBox(primer, 6, floorY, 6, 10, floorY, 10, carpet);
        fillBox(primer, 6, floorY + 1, 6, 10, floorY + 3, 10, AIR);
        set(primer, 8, floorY, 8, carpet);
        set(primer, 8, floorY + 1, 8, AIR);
        set(primer, 8, floorY + 2, 8, AIR);
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    protected void decorate(int chunkX, int chunkZ, Random rand) {
    }
}
