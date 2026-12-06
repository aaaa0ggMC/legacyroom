package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Office cooler. Three charges of almond water, dispensed into an empty hand or a glass bottle.
 */
public class BlockWaterCooler extends Block {

    public static final PropertyInteger CHARGES = PropertyInteger.create("charges", 0, 3);

    public BlockWaterCooler(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(2.0f);
        setResistance(6.0f);
        setLightLevel(0.2f);
        setDefaultState(blockState.getBaseState().withProperty(CHARGES, 3));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        int charges = state.getValue(CHARGES);
        if (charges <= 0 || ModItems.ALMOND_WATER == null) {
            return true;
        }
        ItemStack held = player.getHeldItem(hand);
        boolean emptyHand = held.isEmpty();
        boolean bottle = held.getItem() == Items.GLASS_BOTTLE;
        if (!emptyHand && !bottle) {
            return true;
        }
        if (bottle) {
            held.shrink(1);
        }
        ItemStack water = new ItemStack(ModItems.ALMOND_WATER);
        if (!player.inventory.addItemStackToInventory(water)) {
            EntityItem drop = new EntityItem(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, water);
            drop.setDefaultPickupDelay();
            world.spawnEntity(drop);
        }
        world.setBlockState(pos, state.withProperty(CHARGES, charges - 1), 3);
        world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 0.7f, 1.0f);
        return true;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
                                            float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(CHARGES, 3);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(CHARGES, Math.max(0, Math.min(3, meta)));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(CHARGES);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, CHARGES);
    }

    private static final net.minecraft.util.math.AxisAlignedBB COOLER_BOX =
            new net.minecraft.util.math.AxisAlignedBB(0.125D, 0.0D, 0.125D, 0.875D, 1.0D, 0.875D);

    @Override
    public net.minecraft.util.math.AxisAlignedBB getBoundingBox(IBlockState state, net.minecraft.world.IBlockAccess source, BlockPos pos) {
        return COOLER_BOX;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getRenderLayer() {
        return net.minecraft.util.BlockRenderLayer.TRANSLUCENT;
    }
}
