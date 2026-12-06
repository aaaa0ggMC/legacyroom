package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.entity.EntityPoolSeat;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/**
 * Two-block resort poolside sun-lounger (HEAD reclined backrest + FOOT extended leg rest).
 * <p>
 * - {@code FACING} points from HEAD toward FOOT (the direction the lounging player faces).
 * - Right-clicking either half lets the player actually lie back and relax on the lounger!
 * - Breaking either half cleanly removes the paired block and drops exactly 1 lounger item.
 */
public class BlockPoolLounger extends BlockBase {

    public enum LoungerPart implements IStringSerializable {
        FOOT("foot"),
        HEAD("head");

        private final String name;

        LoungerPart(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyEnum<LoungerPart> PART = PropertyEnum.create("part", LoungerPart.class);

    private static final AxisAlignedBB BOX_FOOT = new AxisAlignedBB(0.0625D, 0.0D, 0.0625D, 0.9375D, 0.4375D, 0.9375D);
    private static final AxisAlignedBB BOX_HEAD = new AxisAlignedBB(0.0625D, 0.0D, 0.0625D, 0.9375D, 0.6875D, 0.9375D);

    public BlockPoolLounger(String name) {
        super(name, Material.WOOD, SoundType.WOOD, 1.5f, 0.0f);
        this.lightOpacity = 0;
        setDefaultState(blockState.getBaseState()
                .withProperty(FACING, EnumFacing.NORTH)
                .withProperty(PART, LoungerPart.HEAD));
    }

    public static IBlockState withState(Block block, EnumFacing facing, LoungerPart part) {
        if (block instanceof BlockPoolLounger) {
            EnumFacing h = (facing != null && facing.getAxis().isHorizontal()) ? facing : EnumFacing.NORTH;
            return block.getDefaultState()
                    .withProperty(FACING, h)
                    .withProperty(PART, part != null ? part : LoungerPart.HEAD);
        }
        return block != null ? block.getDefaultState() : Blocks.AIR.getDefaultState();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, PART);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(PART, (meta & 4) != 0 ? LoungerPart.HEAD : LoungerPart.FOOT);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(FACING).getHorizontalIndex() & 3)
                | (state.getValue(PART) == LoungerPart.HEAD ? 4 : 0);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    @SuppressWarnings("deprecation")
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return state.getValue(PART) == LoungerPart.HEAD ? BOX_HEAD : BOX_FOOT;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing clickedFace, float hitX, float hitY, float hitZ) {
        EnumFacing facing = state.getValue(FACING);
        BlockPos headPos = state.getValue(PART) == LoungerPart.HEAD ? pos : pos.offset(facing.getOpposite());
        // Seat anchor centered cleanly on the reclined cushion toward the head half
        double seatX = headPos.getX() + 0.5D + facing.getXOffset() * 0.28D;
        double seatY = headPos.getY() + 0.42D;
        double seatZ = headPos.getZ() + 0.5D + facing.getZOffset() * 0.28D;
        return EntityPoolSeat.sit(world, headPos, player, seatX, seatY, seatZ, facing.getHorizontalAngle(), true);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        EnumFacing facing = state.getValue(FACING);
        if (state.getValue(PART) == LoungerPart.HEAD) {
            BlockPos footPos = pos.offset(facing);
            if (world.getBlockState(footPos).getBlock() != this) {
                world.setBlockToAir(pos);
            }
        } else {
            BlockPos headPos = pos.offset(facing.getOpposite());
            if (world.getBlockState(headPos).getBlock() != this) {
                if (!world.isRemote) {
                    this.dropBlockAsItem(world, pos, state, 0);
                }
                world.setBlockToAir(pos);
            }
        }
    }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (player.capabilities.isCreativeMode && state.getValue(PART) == LoungerPart.HEAD) {
            BlockPos footPos = pos.offset(state.getValue(FACING));
            if (world.getBlockState(footPos).getBlock() == this) {
                world.setBlockToAir(footPos);
            }
        }
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        // Drop item from FOOT half only so breaking the 2-block lounger drops exactly 1 item
        return state.getValue(PART) == LoungerPart.HEAD ? net.minecraft.init.Items.AIR : Item.getItemFromBlock(this);
    }
}
