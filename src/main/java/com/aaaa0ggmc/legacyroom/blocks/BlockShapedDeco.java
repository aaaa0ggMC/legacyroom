package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Non-full-cube block with a custom multi-element 3D JSON model and fitted bounding box.
 */
public class BlockShapedDeco extends BlockBase {

    private final AxisAlignedBB bounds;
    private final BlockRenderLayer renderLayer;

    public BlockShapedDeco(String name, Material mat, SoundType sound, float hardness, float light,
                           AxisAlignedBB bounds, BlockRenderLayer renderLayer) {
        super(name, mat, sound, hardness, light);
        this.bounds = bounds != null ? bounds : FULL_BLOCK_AABB;
        this.renderLayer = renderLayer != null ? renderLayer : BlockRenderLayer.CUTOUT;
        setLightOpacity(0);
    }

    public BlockShapedDeco(String name, Material mat, SoundType sound, float hardness, float light, AxisAlignedBB bounds) {
        this(name, mat, sound, hardness, light, bounds, BlockRenderLayer.CUTOUT);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return bounds;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return renderLayer;
    }
}
