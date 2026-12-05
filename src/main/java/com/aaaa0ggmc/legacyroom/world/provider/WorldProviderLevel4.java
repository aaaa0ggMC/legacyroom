package com.aaaa0ggmc.legacyroom.world.provider;

import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.world.gen.ChunkGeneratorLevel4;
import net.minecraft.world.gen.IChunkGenerator;

public class WorldProviderLevel4 extends WorldProviderBackroomsBase {
    @Override
    public LevelId getLevelId() {
        return LevelId.LEVEL_4;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorLevel4(this.world);
    }
}
