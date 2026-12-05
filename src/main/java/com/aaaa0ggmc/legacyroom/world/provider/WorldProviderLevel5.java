package com.aaaa0ggmc.legacyroom.world.provider;

import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.world.gen.ChunkGeneratorLevel5;
import net.minecraft.world.gen.IChunkGenerator;

public class WorldProviderLevel5 extends WorldProviderBackroomsBase {
    @Override
    public LevelId getLevelId() {
        return LevelId.LEVEL_5;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorLevel5(this.world);
    }
}
