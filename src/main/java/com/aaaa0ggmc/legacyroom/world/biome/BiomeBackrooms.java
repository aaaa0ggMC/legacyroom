package com.aaaa0ggmc.legacyroom.world.biome;

import net.minecraft.world.biome.Biome;

/**
 * Empty Backrooms biome. Vanilla creature lists are cleared and weather is locked off.
 * Sky / grass / water tints are per-level so client fog and foliage stay on-theme.
 */
public class BiomeBackrooms extends Biome {

    private final int skyColor;

    public BiomeBackrooms(String registryName, float temperature, float rainfall,
                          float baseHeight, float heightVariation,
                          int waterColor, int skyColor, int grassColor) {
        super(new BiomeProperties(registryName)
                .setTemperature(temperature)
                .setRainfall(rainfall)
                .setBaseHeight(baseHeight)
                .setHeightVariation(heightVariation)
                .setWaterColor(waterColor)
                .setRainDisabled());
        this.skyColor = skyColor;
        this.topBlock = net.minecraft.init.Blocks.STONE.getDefaultState();
        this.fillerBlock = net.minecraft.init.Blocks.STONE.getDefaultState();
        this.decorator.treesPerChunk = -999;
        this.decorator.flowersPerChunk = -999;
        this.decorator.grassPerChunk = -999;
        this.decorator.deadBushPerChunk = -999;
        this.decorator.mushroomsPerChunk = -999;
        this.decorator.reedsPerChunk = -999;
        this.decorator.cactiPerChunk = -999;
        this.decorator.sandPatchesPerChunk = -999;
        this.decorator.clayPerChunk = -999;
        this.decorator.bigMushroomsPerChunk = -999;
        this.decorator.generateFalls = false;
        this.spawnableMonsterList.clear();
        this.spawnableCreatureList.clear();
        this.spawnableWaterCreatureList.clear();
        this.spawnableCaveCreatureList.clear();
        this.setRegistryName("legacyroom", registryName);
    }

    public int getSkyTint() {
        return skyColor;
    }

    @Override
    public boolean canRain() {
        return false;
    }

    @Override
    public boolean getEnableSnow() {
        return false;
    }

    @Override
    public int getSkyColorByTemp(float currentTemperature) {
        return skyColor;
    }

    @Override
    public int getGrassColorAtPos(net.minecraft.util.math.BlockPos pos) {
        return getModdedBiomeGrassColor(0x8FBF6A);
    }

    @Override
    public int getFoliageColorAtPos(net.minecraft.util.math.BlockPos pos) {
        return getModdedBiomeFoliageColor(0x6FA34A);
    }
}
