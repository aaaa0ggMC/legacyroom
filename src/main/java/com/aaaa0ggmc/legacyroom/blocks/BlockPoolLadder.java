package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Climbable 3D metal ladder (used for both stainless pool ladders and industrial iron ladders).
 * Actively assists climbing on forward/jump input even when standing freestanding in a shaft,
 * fixing the vanilla 1.12.2 quirk where NULL_AABB ladders fail to trigger collidedHorizontally.
 */
public class BlockPoolLadder extends BlockCrossDeco {

    private static final AxisAlignedBB LADDER_BOX = new AxisAlignedBB(0.125D, 0.0D, 0.125D, 0.875D, 1.0D, 0.875D);

    public BlockPoolLadder(String name) {
        super(name, Material.IRON, SoundType.METAL, 3.0f, 0.0f, true);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return LADDER_BOX;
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

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (!(entity instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) entity;
        living.fallDistance = 0.0F;
        if (living.isSneaking()) {
            if (living.motionY < 0.0D) {
                living.motionY = 0.0D;
            }
            return;
        }
        // Vanilla EntityLivingBase.travel subtracts 0.08 after move()/doBlockCollisions(),
        // so setting motionY = 0.24D yields a crisp net upward velocity (~0.157 blocks/tick).
        boolean pushing = living.moveForward > 0.05F || living.collidedHorizontally;
        boolean ladderAbove = world.getBlockState(pos.up()).getBlock() instanceof BlockPoolLadder;
        if (pushing && living.rotationPitch < 48.0F) {
            if (living.motionY < 0.24D) {
                living.motionY = 0.24D;
            }
            if (!living.onGround && ladderAbove) {
                living.motionX *= 0.72D;
                living.motionZ *= 0.72D;
            }
        } else if (living.motionY < -0.15D) {
            living.motionY = -0.15D;
        }
    }
}
