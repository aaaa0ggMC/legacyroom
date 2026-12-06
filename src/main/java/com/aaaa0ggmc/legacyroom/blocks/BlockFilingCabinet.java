package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Directional 3D office filing cabinet. Right-click spills scraps, then turns into office wall.
 */
public class BlockFilingCabinet extends BlockDirectionalShaped {

    private static final AxisAlignedBB CAB_BOX = new AxisAlignedBB(0.0625D, 0.0D, 0.0625D, 0.9375D, 1.0D, 0.9375D);

    public BlockFilingCabinet(String name) {
        super(name, Material.IRON, SoundType.METAL, 2.5f, 0.0f, CAB_BOX);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        int count = 1 + world.rand.nextInt(2);
        for (int i = 0; i < count; i++) {
            drop(world, pos, sample(world));
        }
        Block replacement = ModBlocks.OFFICE_WALL != null ? ModBlocks.OFFICE_WALL : net.minecraft.init.Blocks.AIR;
        world.setBlockState(pos, replacement.getDefaultState(), 3);
        world.playSound(null, pos, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.45f, 0.7f);
        return true;
    }

    @Nullable
    private static ItemStack sample(World world) {
        int roll = world.rand.nextInt(4);
        Item item;
        switch (roll) {
            case 0:  item = ModItems.BLANK_KEY; break;
            case 1:  item = Items.PAPER; break;
            case 2:  item = ModItems.ALMOND_WATER; break;
            default: item = ModItems.BATTERY; break;
        }
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item);
    }

    private static void drop(World world, BlockPos pos, @Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        double x = pos.getX() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.3;
        double y = pos.getY() + 0.6;
        double z = pos.getZ() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.3;
        EntityItem entity = new EntityItem(world, x, y, z, stack);
        entity.setDefaultPickupDelay();
        world.spawnEntity(entity);
    }
}
