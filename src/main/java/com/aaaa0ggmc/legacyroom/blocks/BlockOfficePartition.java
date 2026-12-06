package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Auto-connecting 4-way office cubicle partition panel.
 * Automatically joins adjacent partitions and solid walls into seamless L-corners, T-junctions,
 * and enclosed U-shaped workstations with zero Z-fighting coplanar overlap.
 */
public class BlockOfficePartition extends BlockBase {

    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");

    private static final AxisAlignedBB POST_BOX = new AxisAlignedBB(0.4375D, 0.0D, 0.4375D, 0.5625D, 1.0D, 0.5625D);
    private static final AxisAlignedBB NORTH_BOX = new AxisAlignedBB(0.4375D, 0.0D, 0.0D, 0.5625D, 1.0D, 0.4375D);
    private static final AxisAlignedBB SOUTH_BOX = new AxisAlignedBB(0.4375D, 0.0D, 0.5625D, 0.5625D, 1.0D, 1.0D);
    private static final AxisAlignedBB WEST_BOX = new AxisAlignedBB(0.0D, 0.0D, 0.4375D, 0.4375D, 1.0D, 0.5625D);
    private static final AxisAlignedBB EAST_BOX = new AxisAlignedBB(0.5625D, 0.0D, 0.4375D, 1.0D, 1.0D, 0.5625D);

    public BlockOfficePartition(String name) {
        super(name, Material.WOOD, SoundType.WOOD, 1.8f, 0.0f);
        this.lightOpacity = 0;
        setDefaultState(blockState.getBaseState()
                .withProperty(NORTH, false)
                .withProperty(EAST, false)
                .withProperty(SOUTH, false)
                .withProperty(WEST, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return 0;
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state
                .withProperty(NORTH, canConnectTo(world, pos.north()))
                .withProperty(EAST, canConnectTo(world, pos.east()))
                .withProperty(SOUTH, canConnectTo(world, pos.south()))
                .withProperty(WEST, canConnectTo(world, pos.west()));
    }

    private boolean canConnectTo(IBlockAccess world, BlockPos pos) {
        IBlockState s = world.getBlockState(pos);
        return s.getBlock() instanceof BlockOfficePartition || s.isOpaqueCube();
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        IBlockState actual = getActualState(state, source, pos);
        double minX = actual.getValue(WEST) ? 0.0D : 0.4375D;
        double maxX = actual.getValue(EAST) ? 1.0D : 0.5625D;
        double minZ = actual.getValue(NORTH) ? 0.0D : 0.4375D;
        double maxZ = actual.getValue(SOUTH) ? 1.0D : 0.5625D;
        return new AxisAlignedBB(minX, 0.0D, minZ, maxX, 1.0D, maxZ);
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox,
                                      List<AxisAlignedBB> collidingBoxes, @Nullable Entity entity, boolean isActualState) {
        IBlockState actual = isActualState ? state : getActualState(state, world, pos);
        addCollisionBoxToList(pos, entityBox, collidingBoxes, POST_BOX);
        if (actual.getValue(NORTH)) {
            addCollisionBoxToList(pos, entityBox, collidingBoxes, NORTH_BOX);
        }
        if (actual.getValue(SOUTH)) {
            addCollisionBoxToList(pos, entityBox, collidingBoxes, SOUTH_BOX);
        }
        if (actual.getValue(WEST)) {
            addCollisionBoxToList(pos, entityBox, collidingBoxes, WEST_BOX);
        }
        if (actual.getValue(EAST)) {
            addCollisionBoxToList(pos, entityBox, collidingBoxes, EAST_BOX);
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

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }
}
