package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;

/**
 * Stainless pool ladder. Climbable, no collision box, so deep wells stay swimmable.
 */
public class BlockPoolLadder extends BlockCrossDeco {

    public BlockPoolLadder(String name) {
        super(name, Material.IRON, SoundType.METAL, 3.0f, 0.0f, true);
    }

    @Override
    public boolean isLadder(IBlockState state, IBlockAccess world, BlockPos pos, EntityLivingBase entity) {
        return true;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }
}
