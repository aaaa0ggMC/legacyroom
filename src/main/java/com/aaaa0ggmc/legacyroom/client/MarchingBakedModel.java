package com.aaaa0ggmc.legacyroom.client;

import com.aaaa0ggmc.legacyroom.blocks.BlockMarchingSurface;
import com.aaaa0ggmc.legacyroom.world.gen.layout.MarchingField;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Lightweight zero-allocation IBakedModel wrapper that selects the per-face 4-bit Marching Squares
 * quad from the block's 8-bit 3D {@link BlockMarchingSurface#CORNER_BITS} extended state.
 * Compatible with vanilla Forge, OptiFine, and Cleanroom/Actinium VintageBlockRenderer.
 */
@SideOnly(Side.CLIENT)
public class MarchingBakedModel implements IBakedModel {

    private final IBakedModel[] masks;
    private final BlockMarchingSurface.FaceMode faceMode;

    public MarchingBakedModel(IBakedModel[] masks, BlockMarchingSurface.FaceMode faceMode) {
        this.masks = masks;
        this.faceMode = faceMode;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        if (side == null || !(state instanceof IExtendedBlockState) || !faceMode.appliesTo(side)) {
            return masks[0].getQuads(state, side, rand);
        }
        Integer bits = ((IExtendedBlockState) state).getValue(BlockMarchingSurface.CORNER_BITS);
        if (bits == null || bits == 0) {
            return masks[0].getQuads(state, side, rand);
        }
        int faceMask = MarchingField.faceMask(bits, side);
        IBakedModel target = masks[faceMask];
        return (target != null ? target : masks[0]).getQuads(state, side, rand);
    }

    @Override
    public boolean isAmbientOcclusion() {
        return masks[0].isAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return masks[0].isGui3d();
    }

    @Override
    public boolean isBuiltInRenderer() {
        return masks[0].isBuiltInRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return masks[0].getParticleTexture();
    }

    @Override
    @SuppressWarnings("deprecation")
    public ItemCameraTransforms getItemCameraTransforms() {
        return masks[0].getItemCameraTransforms();
    }

    @Override
    public ItemOverrideList getOverrides() {
        return masks[0].getOverrides();
    }
}
