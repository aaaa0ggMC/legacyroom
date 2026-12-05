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

    @Override
    public Chunk generateChunk(int x, int z) {
        ChunkPrimer primer = new ChunkPrimer();
        buildTerrain(x, z, primer);
        fillBedrock(primer);
        Chunk chunk = new Chunk(world, primer, x, z);
        byte[] biomes = chunk.getBiomeArray();
        Biome b = getBiome();
        byte id = (byte) Biome.getIdForBiome(b != null ? b : Biomes.PLAINS);
        for (int i = 0; i < biomes.length; i++) {
            biomes[i] = id;
        }
        chunk.generateSkylightMap();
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
}
