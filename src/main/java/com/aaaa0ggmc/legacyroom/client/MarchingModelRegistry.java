package com.aaaa0ggmc.legacyroom.client;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.blocks.BlockMarchingSurface;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Wraps every {@link BlockMarchingSurface} in {@link MarchingBakedModel} during {@link ModelBakeEvent}
 * so all 6 faces of every 3D block resolve seamlessly from its 8 shared lattice corners.
 */
@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID, value = Side.CLIENT)
public final class MarchingModelRegistry {

    private MarchingModelRegistry() {
    }

    @SubscribeEvent
    public static void onModelBake(ModelBakeEvent event) {
        int wrappedCount = 0;
        for (Block block : ModBlocks.ALL_BLOCKS) {
            if (!(block instanceof BlockMarchingSurface)) {
                continue;
            }
            ResourceLocation reg = block.getRegistryName();
            if (reg == null) {
                continue;
            }
            BlockMarchingSurface surface = (BlockMarchingSurface) block;
            IBakedModel[] masks = new IBakedModel[16];
            IBakedModel base = event.getModelRegistry().getObject(new ModelResourceLocation(reg, "mask=0"));
            if (base == null) {
                continue;
            }
            masks[0] = base;
            for (int m = 1; m < 16; m++) {
                IBakedModel sub = event.getModelRegistry().getObject(new ModelResourceLocation(reg, "mask=" + m));
                masks[m] = sub != null ? sub : base;
            }
            MarchingBakedModel wrapped = new MarchingBakedModel(masks, surface.getFaceMode());
            for (int m = 0; m < 16; m++) {
                event.getModelRegistry().putObject(new ModelResourceLocation(reg, "mask=" + m), wrapped);
            }
            wrappedCount++;
        }
        LegacyRoomMod.LOGGER.info("LegacyRoom wrapped {} 3D MarchingSurface models", wrappedCount);
    }
}
