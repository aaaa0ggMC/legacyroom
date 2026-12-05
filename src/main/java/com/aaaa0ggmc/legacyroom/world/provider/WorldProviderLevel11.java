package com.aaaa0ggmc.legacyroom.world.provider;

import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.world.gen.ChunkGeneratorLevel11;
import net.minecraft.world.gen.IChunkGenerator;

public class WorldProviderLevel11 extends WorldProviderBackroomsBase {
    @Override
    public LevelId getLevelId() {
        return LevelId.LEVEL_11;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorLevel11(this.world);
    }
}
