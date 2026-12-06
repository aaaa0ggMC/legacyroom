package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.gameplay.BackroomsLoot;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/**
 * One-shot supply crate. Right-click or server-side break spills a small loot roll.
 */
public class BlockSupplyCrate extends Block {

    public BlockSupplyCrate(String name) {
        super(Material.WOOD);
        setSoundType(SoundType.WOOD);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(1.8f);
        setResistance(5.4f);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        // Remove first so breakBlock does not roll a second crate.
        world.setBlockToAir(pos);
        spill(world, pos);
        world.playSound(null, pos, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 0.8f, 0.9f);
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        if (!world.isRemote) {
            spill(world, pos);
        }
        super.breakBlock(world, pos, state);
    }

    private static void spill(World world, BlockPos pos) {
        List<ItemStack> loot = BackroomsLoot.rollCrateLoot(world.rand);
        for (ItemStack stack : loot) {
            if (stack.isEmpty()) {
                continue;
            }
            double x = pos.getX() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.4;
            double y = pos.getY() + 0.4;
            double z = pos.getZ() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.4;
            EntityItem drop = new EntityItem(world, x, y, z, stack);
            drop.setDefaultPickupDelay();
            world.spawnEntity(drop);
        }
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }
}
