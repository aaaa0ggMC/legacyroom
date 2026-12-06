package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger;
import com.aaaa0ggmc.legacyroom.blocks.BlockPoolLounger.LoungerPart;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Custom ItemBlock for the 2-block {@link BlockPoolLounger}: places HEAD at clicked pos and FOOT
 * at {@code pos.offset(facing)} only when both blocks are replaceable and backed by solid floor
 * (prevents floating half-loungers over water or cliffs).
 */
public class ItemPoolLounger extends ItemBlock {

    public ItemPoolLounger(Block block) {
        super(block);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing side, float hitX, float hitY, float hitZ) {
        if (side != EnumFacing.UP) {
            return EnumActionResult.FAIL;
        }
        IBlockState clicked = world.getBlockState(pos);
        BlockPos headPos = clicked.getBlock().isReplaceable(world, pos) ? pos : pos.offset(side);
        EnumFacing facing = player.getHorizontalFacing();
        BlockPos footPos = headPos.offset(facing);

        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(headPos, side, stack) || !player.canPlayerEdit(footPos, side, stack)) {
            return EnumActionResult.FAIL;
        }
        boolean headFree = world.getBlockState(headPos).getBlock().isReplaceable(world, headPos);
        boolean footFree = world.getBlockState(footPos).getBlock().isReplaceable(world, footPos);
        boolean headSupported = world.getBlockState(headPos.down()).isSideSolid(world, headPos.down(), EnumFacing.UP);
        boolean footSupported = world.getBlockState(footPos.down()).isSideSolid(world, footPos.down(), EnumFacing.UP);
        if (!headFree || !footFree || !headSupported || !footSupported) {
            return EnumActionResult.FAIL;
        }

        if (!world.isRemote) {
            IBlockState headState = BlockPoolLounger.withState(this.block, facing, LoungerPart.HEAD);
            IBlockState footState = BlockPoolLounger.withState(this.block, facing, LoungerPart.FOOT);
            world.setBlockState(headPos, headState, 10);
            world.setBlockState(footPos, footState, 10);
            world.notifyNeighborsRespectDebug(headPos, this.block, false);
            world.notifyNeighborsRespectDebug(footPos, this.block, false);
            SoundType sound = headState.getBlock().getSoundType(headState, world, headPos, player);
            world.playSound(null, headPos, sound.getPlaceSound(), SoundCategory.BLOCKS,
                    (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        return EnumActionResult.SUCCESS;
    }
}
