package com.aaaa0ggmc.legacyroom.world.provider;

import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.world.gen.ChunkGeneratorLevel94;
import net.minecraft.world.gen.IChunkGenerator;

public class WorldProviderLevel94 extends WorldProviderBackroomsBase {
    @Override
    public LevelId getLevelId() {
        return LevelId.LEVEL_94;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorLevel94(this.world);
    }
}
