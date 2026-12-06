package com.aaaa0ggmc.legacyroom.world.gen;

import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.init.ModDimensions;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Shared deterministic chunk scaffolding for Backrooms levels.
 * Coordinates passed to ChunkPrimer are always bounds-checked.
 */
public abstract class ChunkGeneratorBackroomsBase implements IChunkGenerator {

    protected static final int HEIGHT = 256;
    protected static final IBlockState AIR = Blocks.AIR.getDefaultState();
    protected static final IBlockState BEDROCK = Blocks.BEDROCK.getDefaultState();
    protected static final IBlockState WATER = Blocks.WATER.getDefaultState();
    protected static final IBlockState STONE = Blocks.STONE.getDefaultState();

    protected final World world;
    protected final LevelId level;
    protected final long seed;
    protected final long salt;
    protected final Biome biome;

    protected ChunkGeneratorBackroomsBase(World world, long salt) {
        this.world = world;
        this.salt = salt;
        this.seed = world.getSeed() ^ salt;
        LevelId resolvedLevel = LevelId.fromDimensionId(world.provider.getDimension());
        this.level = resolvedLevel != null ? resolvedLevel : LevelId.LEVEL_0;
        Biome resolved = ModDimensions.getBiomeFor(this.level);
        this.biome = resolved != null ? resolved : Biomes.PLAINS;
    }

    protected ChunkGeneratorBackroomsBase(World world, LevelId level) {
        this.world = world;
        this.level = level != null ? level : LevelId.LEVEL_0;
        this.salt = this.level.ordinal() * 0x9E3779B97F4A7C15L;
        this.seed = world.getSeed() ^ this.salt;
        Biome resolved = ModDimensions.getBiomeFor(this.level);
        this.biome = resolved != null ? resolved : Biomes.PLAINS;
    }

    protected abstract void buildTerrain(int chunkX, int chunkZ, ChunkPrimer primer);

    protected void decorate(int chunkX, int chunkZ, java.util.Random rand) {
    }

    protected Biome getBiome() {
        return biome;
    }

    protected boolean hasBedrockFloor() {
        return true;
    }

    @Override
    public Chunk generateChunk(int x, int z) {
        long t0 = com.aaaa0ggmc.legacyroom.core.ProfilerBridge.begin();
        ChunkPrimer primer = new ChunkPrimer();
        buildTerrain(x, z, primer);
        if (hasBedrockFloor()) {
            fillBedrock(primer);
        }
        Chunk chunk = new Chunk(world, primer, x, z);
        byte[] biomes = chunk.getBiomeArray();
        Biome b = getBiome();
        byte id = (byte) Biome.getIdForBiome(b != null ? b : Biomes.PLAINS);
        for (int i = 0; i < biomes.length; i++) {
            biomes[i] = id;
        }
        chunk.generateSkylightMap();
        com.aaaa0ggmc.legacyroom.core.ProfilerBridge.end("legacyroom:chunkgen_" + level.getKey(), t0);
        return chunk;
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    public boolean generateStructures(Chunk chunkIn, int x, int z) {
        return false;
    }

    @Override
    public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {
        Biome b = world.getBiome(pos);
        return b.getSpawnableList(creatureType);
    }

    @Override
    @Nullable
    public BlockPos getNearestStructurePos(World worldIn, String structureName, BlockPos position, boolean findUnexplored) {
        return null;
    }

    @Override
    public void recreateStructures(Chunk chunkIn, int x, int z) {
    }

    @Override
    public boolean isInsideStructure(World worldIn, String structureName, BlockPos pos) {
        return false;
    }

    protected void fillBedrock(ChunkPrimer primer) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                set(primer, lx, 0, lz, BEDROCK);
            }
        }
    }

    protected static IBlockState state(Block block) {
        return block != null ? block.getDefaultState() : STONE;
    }

    protected static boolean inChunk(int x, int z) {
        return x >= 0 && x < 16 && z >= 0 && z < 16;
    }

    protected void set(ChunkPrimer primer, int x, int y, int z, IBlockState state) {
        if (state == null || x < 0 || z < 0 || x > 15 || z > 15 || y < 0 || y > 255) {
            return;
        }
        primer.setBlockState(x, y, z, state);
    }

    protected void set(ChunkPrimer primer, int x, int y, int z, Block block) {
        if (block == null) {
            return;
        }
        set(primer, x, y, z, block.getDefaultState());
    }

    protected void fillBox(ChunkPrimer primer, int x0, int y0, int z0, int x1, int y1, int z1, IBlockState state) {
        if (state == null) {
            return;
        }
        int minX = Math.max(0, Math.min(x0, x1));
        int maxX = Math.min(15, Math.max(x0, x1));
        int minY = Math.max(1, Math.min(y0, y1));
        int maxY = Math.min(255, Math.max(y0, y1));
        int minZ = Math.max(0, Math.min(z0, z1));
        int maxZ = Math.min(15, Math.max(z0, z1));
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    primer.setBlockState(x, y, z, state);
                }
            }
        }
    }

    protected void fillColumn(ChunkPrimer primer, int x, int y0, int y1, int z, IBlockState state) {
        if (state == null || x < 0 || z < 0 || x > 15 || z > 15) {
            return;
        }
        int minY = Math.max(1, Math.min(y0, y1));
        int maxY = Math.min(255, Math.max(y0, y1));
        for (int y = minY; y <= maxY; y++) {
            primer.setBlockState(x, y, z, state);
        }
    }

    protected IBlockState door(int mode) {
        Block door = ModBlocks.THRESHOLD_DOOR;
        if (door == null) {
            return STONE;
        }
        int clamped = mode < 0 ? 0 : (mode > 2 ? 2 : mode);
        return door.getStateFromMeta(clamped);
    }

    protected void placeThreshold(ChunkPrimer primer, int x, int y, int z, int mode) {
        if (!inChunk(x, z) || y < 2 || y > 250) {
            return;
        }
        IBlockState doorState = door(mode);
        set(primer, x, y, z, doorState);
        set(primer, x, y + 1, z, doorState);
        if (ModBlocks.EXIT_SIGN != null) {
            set(primer, x, y + 2, z, ModBlocks.EXIT_SIGN.getDefaultState());
        }
    }

    protected static long hash2d(long seed, int x, int z) {
        long h = seed;
        h ^= (long) x * 0x9E3779B97F4A7C15L;
        h ^= (long) z * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return h;
    }

    protected static int hashInt(long seed, int x, int z) {
        return (int) (hash2d(seed, x, z) & 0x7FFFFFFFL);
    }

    protected static float hashUnit(long seed, int x, int z) {
        return (hash2d(seed, x, z) & 0xFFFFFFL) / (float) 0x1000000L;
    }

    protected static boolean chance(long seed, int x, int z, int salt, float probability) {
        float u = (hash2d(seed ^ (salt * 0x9E3779B97F4A7C15L), x, z) & 0xFFFFFFL) / (float) 0x1000000L;
        return u < probability;
    }

    /**
     * Smooth 2D value noise in [0, 1] at arbitrary world scale for non-repetitive organic variation.
     */
    protected static double valueNoise2d(long seed, double x, double z) {
        int ix = (int) Math.floor(x);
        int iz = (int) Math.floor(z);
        double fx = x - ix;
        double fz = z - iz;
        double ux = fx * fx * (3.0 - 2.0 * fx);
        double uz = fz * fz * (3.0 - 2.0 * fz);
        double a = hashUnit(seed, ix, iz);
        double b = hashUnit(seed, ix + 1, iz);
        double c = hashUnit(seed, ix, iz + 1);
        double d = hashUnit(seed, ix + 1, iz + 1);
        double ab = a + (b - a) * ux;
        double cd = c + (d - c) * ux;
        return ab + (cd - ab) * uz;
    }

    /**
     * 2-octave fractal Brownian motion in [0, 1].
     */
    protected static double fbm2d(long seed, double x, double z) {
        return valueNoise2d(seed, x, z) * 0.65 + valueNoise2d(seed ^ 0x517CC1B727220A95L, x * 2.07, z * 2.07) * 0.35;
    }

    /**
     * Organic Voronoi-like macro-zone selector (spans zoneSize blocks, e.g. 64-128) so levels shift
     * organically between distinct architectural themes instead of repeating chunk-by-chunk.
     */
    protected static int macroZone(long seed, int worldX, int worldZ, int zoneSize, int zoneCount) {
        int cellX = Math.floorDiv(worldX, zoneSize);
        int cellZ = Math.floorDiv(worldZ, zoneSize);
        double bestDist = Double.MAX_VALUE;
        int bestZone = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;
                long h = hash2d(seed ^ 0x243F6A8885A308D3L, cx, cz);
                double px = (cx + 0.15 + 0.70 * ((h & 0xFFFFL) / 65536.0)) * zoneSize;
                double pz = (cz + 0.15 + 0.70 * (((h >>> 16) & 0xFFFFL) / 65536.0)) * zoneSize;
                double ddx = worldX - px;
                double ddz = worldZ - pz;
                double dist = ddx * ddx + ddz * ddz;
                if (dist < bestDist) {
                    bestDist = dist;
                    bestZone = (int) Math.floorMod(h >>> 32, (long) zoneCount);
                }
            }
        }
        return bestZone;
    }

    /**
     * Returns true if a rare canonical landmark should be anchored at this macro cell (cx, cz).
     */
    protected static boolean isLandmarkChunk(long seed, int chunkX, int chunkZ, int spacingChunks, int salt) {
        int gx = Math.floorDiv(chunkX, spacingChunks);
        int gz = Math.floorDiv(chunkZ, spacingChunks);
        long h = hash2d(seed ^ (salt * 0x9E3779B97F4A7C15L), gx, gz);
        int targetX = gx * spacingChunks + (int) Math.floorMod(h, (long) spacingChunks);
        int targetZ = gz * spacingChunks + (int) Math.floorMod(h >>> 16, (long) spacingChunks);
        return chunkX == targetX && chunkZ == targetZ;
    }

    /**
     * Carves an open 2-block-wide or 3-block-wide doorway/arch through walls at chunk borders
     * deterministically based on world coordinates so adjacent chunks always connect seamlessly.
     */
    protected void carveArchX(ChunkPrimer primer, int x, int zCenter, int yBottom, int yTop, int halfWidth, IBlockState trim) {
        for (int dz = -halfWidth; dz <= halfWidth; dz++) {
            int z = zCenter + dz;
            if (!inChunk(x, z)) continue;
            int archDrop = (Math.abs(dz) == halfWidth && yTop - yBottom >= 3) ? 1 : 0;
            for (int y = yBottom; y <= yTop - archDrop; y++) {
                set(primer, x, y, z, AIR);
            }
            if (archDrop > 0 && trim != null) {
                set(primer, x, yTop, z, trim);
            }
        }
    }

    protected void carveArchZ(ChunkPrimer primer, int xCenter, int z, int yBottom, int yTop, int halfWidth, IBlockState trim) {
        for (int dx = -halfWidth; dx <= halfWidth; dx++) {
            int x = xCenter + dx;
            if (!inChunk(x, z)) continue;
            int archDrop = (Math.abs(dx) == halfWidth && yTop - yBottom >= 3) ? 1 : 0;
            for (int y = yBottom; y <= yTop - archDrop; y++) {
                set(primer, x, y, z, AIR);
            }
            if (archDrop > 0 && trim != null) {
                set(primer, x, yTop, z, trim);
            }
        }
    }
}
