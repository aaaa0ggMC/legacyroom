package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.entity.EntityPoolSeat;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/**
 * Reusable 4-way horizontal directional non-opaque 3D block with auto-rotated bounding boxes.
 * Base model faces NORTH (default); blockstate JSON rotates y = 0 (north), 90 (east), 180 (south), 270 (west).
 */
public class BlockDirectionalShaped extends BlockBase {

    public static final PropertyDirection FACING = BlockHorizontal.FACING;

    private final AxisAlignedBB boxNorth;
    private final AxisAlignedBB boxEast;
    private final AxisAlignedBB boxSouth;
    private final AxisAlignedBB boxWest;
    private final BlockRenderLayer renderLayer;
    private final boolean passable;

    public BlockDirectionalShaped(String name, Material material, SoundType sound, float hardness, float light,
                                  AxisAlignedBB northBounds) {
        this(name, material, sound, hardness, light, northBounds, BlockRenderLayer.CUTOUT, false);
    }

    public BlockDirectionalShaped(String name, Material material, SoundType sound, float hardness, float light,
                                  AxisAlignedBB northBounds, BlockRenderLayer layer, boolean passable) {
        super(name, material, sound, hardness, light);
        this.boxNorth = northBounds;
        this.boxEast = rotateCW(northBounds);
        this.boxSouth = rotateCW(this.boxEast);
        this.boxWest = rotateCW(this.boxSouth);
        this.renderLayer = layer;
        this.passable = passable;
        this.lightOpacity = 0;
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
    }

    public static AxisAlignedBB rotateCW(AxisAlignedBB b) {
        // Rotate 90 degrees clockwise around Y (0.5, 0.5): (x, z) -> (1 - z, x)
        return new AxisAlignedBB(1.0D - b.maxZ, b.minY, b.minX, 1.0D - b.minZ, b.maxY, b.maxX);
    }

    /** Worldgen helper to obtain a state facing the requested horizontal direction. */
    public static IBlockState withFacing(Block block, EnumFacing facing) {
        if (block == null) {
            return net.minecraft.init.Blocks.AIR.getDefaultState();
        }
        EnumFacing h = (facing != null && facing.getAxis().isHorizontal()) ? facing : EnumFacing.NORTH;
        if (block.getBlockState().getProperties().contains(FACING)) {
            return block.getDefaultState().withProperty(FACING, h);
        }
        return block.getDefaultState();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing,
                                            float hitX, float hitY, float hitZ, int meta,
                                            EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex();
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rot) {
        return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        switch (state.getValue(FACING)) {
            case EAST:  return boxEast;
            case SOUTH: return boxSouth;
            case WEST:  return boxWest;
            default:    return boxNorth;
        }
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return passable ? NULL_AABB : getBoundingBox(state, world, pos);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (this == ModBlocks.POOL_STEP_BENCH || this == ModBlocks.OFFICE_CHAIR) {
            float yaw = state.getValue(FACING).getHorizontalAngle();
            double yOff = (this == ModBlocks.OFFICE_CHAIR) ? 0.42D : 0.36D;
            return EntityPoolSeat.sit(world, pos, player, pos.getX() + 0.5D, pos.getY() + yOff, pos.getZ() + 0.5D, yaw, false);
        }
        return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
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
        return renderLayer;
    }
}
