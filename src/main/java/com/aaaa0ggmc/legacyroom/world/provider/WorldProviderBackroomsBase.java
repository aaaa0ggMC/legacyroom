package com.aaaa0ggmc.legacyroom.world.provider;

import com.aaaa0ggmc.legacyroom.LegacyRoomConfig;
import com.aaaa0ggmc.legacyroom.core.BackroomsRuntimeState;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModDimensions;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeProviderSingle;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.function.Function;

/**
 * Shared Backrooms dimension provider. Subclasses only supply the level and chunk generator.
 * Sky / cloud renderers are optional client hooks so a later client package can install them
 * without this class referencing client-only types at class-init time.
 */
public abstract class WorldProviderBackroomsBase extends WorldProvider {

    public static Function<LevelId, IRenderHandler> skyRendererFactory;
    public static Function<LevelId, IRenderHandler> cloudRendererFactory;

    private IRenderHandler cachedSky;
    private IRenderHandler cachedCloud;
    private boolean skyResolved;
    private boolean cloudResolved;

    public abstract LevelId getLevelId();

    @Override
    public abstract IChunkGenerator createChunkGenerator();

    @Override
    public DimensionType getDimensionType() {
        DimensionType type = ModDimensions.getDimensionType(getLevelId());
        if (type != null) {
            return type;
        }
        return DimensionType.OVERWORLD;
    }

    @Override
    protected void init() {
        this.biomeProvider = new BiomeProviderSingle(ModDimensions.getBiomeFor(getLevelId()));
        this.hasSkyLight = getLevelId().hasSky();
        this.nether = !getLevelId().hasSky();
    }

    @Override
    public boolean canRespawnHere() {
        return !LegacyRoomConfig.gameplay.respawnInOverworld;
    }

    @Override
    public boolean isSurfaceWorld() {
        return getLevelId().hasSky();
    }

    @Override
    public boolean canCoordinateBeSpawn(int x, int z) {
        return true;
    }

    @Override
    public double getHorizon() {
        return getLevelId().hasSky() ? 63.0D : 0.0D;
    }

    @Override
    public float getCloudHeight() {
        return getLevelId().hasSky() ? 128.0F : 8.0F;
    }

    @Override
    public Vec3d getFogColor(float celestialAngle, float partialTicks) {
        LevelId level = getLevelId();
        float r = level.getFogR();
        float g = level.getFogG();
        float b = level.getFogB();
        if (level == LevelId.LEVEL_1) {
            float strength = BackroomsRuntimeState.getLevel1BlackoutStrength(this.world);
            r = lerp(r, 0.04f, strength);
            g = lerp(g, 0.04f, strength);
            b = lerp(b, 0.05f, strength);
        } else if (level == LevelId.LEVEL_94) {
            float night = BackroomsRuntimeState.getLevel94NightFactor(this.world);
            r = lerp(r, 0.08f, night);
            g = lerp(g, 0.04f, night);
            b = lerp(b, 0.14f, night);
        }
        return new Vec3d(r, g, b);
    }

    @Override
    public float calculateCelestialAngle(long worldTime, float partialTicks) {
        LevelId level = getLevelId();
        if (level == LevelId.LEVEL_94) {
            return super.calculateCelestialAngle(worldTime, partialTicks);
        }
        if (level == LevelId.LEVEL_37) {
            return 0.0f;
        }
        if (level == LevelId.LEVEL_11) {
            return 0.5f;
        }
        return 0.5f;
    }

    @Override
    protected void generateLightBrightnessTable() {
        float floor = clamp01(getLevelId().getAmbientFloor());
        for (int i = 0; i <= 15; i++) {
            float f = 1.0F - (float) i / 15.0F;
            float vanilla = (1.0F - f) / (f * 3.0F + 1.0F) * 1.0F + 0.0F;
            this.lightBrightnessTable[i] = floor + (1.0F - floor) * vanilla;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getSkyRenderer() {
        if (!skyResolved) {
            skyResolved = true;
            Function<LevelId, IRenderHandler> factory = skyRendererFactory;
            if (factory != null) {
                cachedSky = factory.apply(getLevelId());
            }
        }
        return cachedSky;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getCloudRenderer() {
        if (!cloudResolved) {
            cloudResolved = true;
            Function<LevelId, IRenderHandler> factory = cloudRendererFactory;
            if (factory != null) {
                cachedCloud = factory.apply(getLevelId());
            }
        }
        return cachedCloud;
    }

    private static float lerp(float a, float b, float t) {
        if (t <= 0.0f) {
            return a;
        }
        if (t >= 1.0f) {
            return b;
        }
        return a + (b - a) * t;
    }

    private static float clamp01(float v) {
        if (v < 0.0f) {
            return 0.0f;
        }
        if (v > 0.85f) {
            return 0.85f;
        }
        return v;
    }
}
