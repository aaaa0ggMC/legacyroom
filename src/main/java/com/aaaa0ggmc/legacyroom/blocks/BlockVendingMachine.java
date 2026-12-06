package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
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

/**
 * Glowing vending machine. Iron nuggets or gold nuggets always vend almond water.
 * An empty hand has a 25% chance, throttled to once per 200 ticks.
 */
public class BlockVendingMachine extends Block {

    private static final int FREE_COOLDOWN = 200;

    public BlockVendingMachine(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(4.0f);
        setResistance(12.0f);
        setLightLevel(0.65f);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote || ModItems.ALMOND_WATER == null) {
            return true;
        }
        ItemStack held = player.getHeldItem(hand);
        boolean paid = isPayment(held);
        if (paid) {
            held.shrink(1);
            vend(world, pos, player);
            world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.BLOCKS, 0.5f, 1.4f);
            return true;
        }
        if (!held.isEmpty()) {
            world.playSound(null, pos, SoundEvents.BLOCK_METAL_PRESSPLATE_CLICK_OFF, SoundCategory.BLOCKS, 0.35f, 0.6f);
            return true;
        }
        if (player.getCooldownTracker().hasCooldown(Item.getItemFromBlock(this))) {
            world.playSound(null, pos, SoundEvents.BLOCK_METAL_PRESSPLATE_CLICK_OFF, SoundCategory.BLOCKS, 0.3f, 0.5f);
            return true;
        }
        player.getCooldownTracker().setCooldown(Item.getItemFromBlock(this), FREE_COOLDOWN);
        if (world.rand.nextFloat() < 0.25f) {
            vend(world, pos, player);
            world.playSound(null, pos, SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.BLOCKS, 0.5f, 1.1f);
        } else {
            world.playSound(null, pos, SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.BLOCKS, 0.4f, 0.8f);
        }
        return true;
    }

    private static boolean isPayment(ItemStack held) {
        if (held.isEmpty()) {
            return false;
        }
        Item item = held.getItem();
        return item == Items.IRON_NUGGET || item == Items.GOLD_NUGGET || item == Items.IRON_INGOT;
    }

    private static void vend(World world, BlockPos pos, EntityPlayer player) {
        ItemStack water = new ItemStack(ModItems.ALMOND_WATER);
        if (!player.inventory.addItemStackToInventory(water)) {
            EntityItem drop = new EntityItem(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, water);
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
