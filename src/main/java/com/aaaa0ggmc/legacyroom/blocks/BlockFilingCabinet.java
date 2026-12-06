package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * One-shot office cabinet. Right-click spills a couple of scraps, then becomes a plain office wall.
 * No extra blockstate: the model JSON is a single normal variant.
 */
public class BlockFilingCabinet extends Block {

    public BlockFilingCabinet(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(2.5f);
        setResistance(7.5f);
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
            case 0:
                item = ModItems.BLANK_KEY;
                break;
            case 1:
                item = Items.PAPER;
                break;
            case 2:
                item = ModItems.ALMOND_WATER;
                break;
            default:
                item = ModItems.BATTERY;
                break;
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

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }
}
