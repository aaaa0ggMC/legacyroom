package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Directional 3D office water cooler with translucent blue water jug and 3 almond water charges.
 */
public class BlockWaterCooler extends Block {

    public static final PropertyInteger CHARGES = PropertyInteger.create("charges", 0, 3);
    public static final PropertyDirection FACING = BlockHorizontal.FACING;

    private static final AxisAlignedBB COOLER_BOX = new AxisAlignedBB(0.125D, 0.0D, 0.125D, 0.875D, 1.0D, 0.875D);

    public BlockWaterCooler(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(2.0f);
        setResistance(6.0f);
        setLightLevel(0.2f);
        this.lightOpacity = 0;
        setDefaultState(blockState.getBaseState().withProperty(CHARGES, 3).withProperty(FACING, EnumFacing.NORTH));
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
        return getDefaultState()
                .withProperty(CHARGES, 3)
                .withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(CHARGES, meta & 3)
                .withProperty(FACING, EnumFacing.byHorizontalIndex((meta >>> 2) & 3));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(CHARGES) & 3) | ((state.getValue(FACING).getHorizontalIndex() & 3) << 2);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, CHARGES, FACING);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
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
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.TRANSLUCENT;
    }
}
