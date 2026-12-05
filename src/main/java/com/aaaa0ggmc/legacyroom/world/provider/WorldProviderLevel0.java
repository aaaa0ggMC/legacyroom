package com.aaaa0ggmc.legacyroom.world.provider;

import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.world.gen.ChunkGeneratorLevel0;
import net.minecraft.world.gen.IChunkGenerator;

public class WorldProviderLevel0 extends WorldProviderBackroomsBase {
    @Override
    public LevelId getLevelId() {
        return LevelId.LEVEL_0;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorLevel0(this.world);
    }
}
