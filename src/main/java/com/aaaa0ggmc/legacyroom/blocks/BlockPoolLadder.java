package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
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

import javax.annotation.Nullable;

/**
 * Wall-hugging, directional, waterloggable 3D metal ladder (stainless pool ladder & industrial iron ladder).
 * <p>
 * - Hugs the attached wall flush (base NORTH facing mounts against the SOUTH +Z wall).
 * - Automatically snaps to an adjacent solid wall (or inherits from the ladder segment directly below/above)
 *   so ladders placed by any world generator or player always sit flush against walls.
 * - Automatically transitions between DRY, SURFACE (top water plane aligned at y=14.22/16), and SUBMERGED
 *   (deep underwater with no artificial horizontal seam) when adjacent to water.
 * - Actively assists climbing on forward/horizontal input even while emerging from water.
 */
public class BlockPoolLadder extends BlockCrossDeco {

    public enum WaterMode implements IStringSerializable {
        DRY("dry"),
        SURFACE("surface"),
        SUBMERGED("submerged");

        private final String name;

        WaterMode(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        public static WaterMode byOrdinal(int ord) {
            WaterMode[] vals = values();
            return (ord >= 0 && ord < vals.length) ? vals[ord] : DRY;
        }
    }

    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyEnum<WaterMode> WATER = PropertyEnum.create("water", WaterMode.class);

    // Base NORTH facing = ladder hugs SOUTH (+Z) wall; rotated CW for EAST/SOUTH/WEST
    private static final AxisAlignedBB BOX_NORTH = new AxisAlignedBB(0.125D, 0.0D, 0.75D, 0.875D, 1.0D, 1.0D);
    private static final AxisAlignedBB BOX_EAST  = BlockDirectionalShaped.rotateCW(BOX_NORTH);
    private static final AxisAlignedBB BOX_SOUTH = BlockDirectionalShaped.rotateCW(BOX_EAST);
    private static final AxisAlignedBB BOX_WEST  = BlockDirectionalShaped.rotateCW(BOX_SOUTH);

    public BlockPoolLadder(String name) {
        super(name, Material.IRON, SoundType.METAL, 3.0f, 0.0f, true);
        setDefaultState(blockState.getBaseState()
                .withProperty(FACING, EnumFacing.NORTH)
                .withProperty(WATER, WaterMode.DRY));
    }

    public static IBlockState withState(Block block, EnumFacing facing, boolean waterlogged) {
        return withState(block, facing, waterlogged ? WaterMode.SURFACE : WaterMode.DRY);
    }

    public static IBlockState withState(Block block, EnumFacing facing, WaterMode water) {
        if (block instanceof BlockPoolLadder) {
            EnumFacing h = (facing != null && facing.getAxis().isHorizontal()) ? facing : EnumFacing.NORTH;
            WaterMode w = water != null ? water : WaterMode.DRY;
            return block.getDefaultState()
                    .withProperty(FACING, h)
                    .withProperty(WATER, w);
        }
        return block != null ? block.getDefaultState() : net.minecraft.init.Blocks.AIR.getDefaultState();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, WATER);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(WATER, WaterMode.byOrdinal((meta >>> 2) & 3));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(FACING).getHorizontalIndex() & 3) | ((state.getValue(WATER).ordinal() & 3) << 2);
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing clickedFace,
                                            float hitX, float hitY, float hitZ, int meta,
                                            EntityLivingBase placer, EnumHand hand) {
        EnumFacing facing;
        if (clickedFace.getAxis().isHorizontal()) {
            facing = clickedFace;
        } else {
            EnumFacing preferred = placer.getHorizontalFacing().getOpposite();
            facing = resolveWallFacing(world, pos, preferred);
        }
        WaterMode water = computeWaterMode(world, pos, WaterMode.DRY);
        return getDefaultState().withProperty(FACING, facing).withProperty(WATER, water);
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        EnumFacing facing = resolveWallFacing(world, pos, state.getValue(FACING));
        WaterMode water = computeWaterMode(world, pos, state.getValue(WATER));
        if (facing != state.getValue(FACING) || water != state.getValue(WATER)) {
            return state.withProperty(FACING, facing).withProperty(WATER, water);
        }
        return state;
    }

    private static EnumFacing resolveWallFacing(IBlockAccess world, BlockPos pos, EnumFacing preferred) {
        if (world == null || pos == null) {
            return preferred;
        }
        if (isWall(world, pos.offset(preferred.getOpposite()))) {
            return preferred;
        }
        EnumFacing direct = findDirectWall(world, pos);
        if (direct != null) {
            return direct;
        }
        // Inherit wall direction from ladder segment immediately below (e.g., pool rim exit rail) or above
        BlockPos down = pos.down();
        if (world.getBlockState(down).getBlock() instanceof BlockPoolLadder) {
            EnumFacing belowWall = findDirectWall(world, down);
            if (belowWall != null) {
                return belowWall;
            }
            return world.getBlockState(down).getValue(FACING);
        }
        BlockPos up = pos.up();
        if (world.getBlockState(up).getBlock() instanceof BlockPoolLadder) {
            EnumFacing aboveWall = findDirectWall(world, up);
            if (aboveWall != null) {
                return aboveWall;
            }
            return world.getBlockState(up).getValue(FACING);
        }
        return preferred;
    }

    @Nullable
    private static EnumFacing findDirectWall(IBlockAccess world, BlockPos pos) {
        if (isWall(world, pos.south())) return EnumFacing.NORTH;
        if (isWall(world, pos.west()))  return EnumFacing.EAST;
        if (isWall(world, pos.north())) return EnumFacing.SOUTH;
        if (isWall(world, pos.east()))  return EnumFacing.WEST;
        return null;
    }

    private static boolean isWall(IBlockAccess world, BlockPos pos) {
        IBlockState s = world.getBlockState(pos);
        return s.getMaterial().isSolid() && s.isOpaqueCube();
    }

    private static WaterMode computeWaterMode(IBlockAccess world, BlockPos pos, WaterMode stored) {
        if (world == null || pos == null) {
            return stored;
        }
        boolean wetHere = stored != WaterMode.DRY || hasAdjacentWater(world, pos);
        if (!wetHere) {
            return WaterMode.DRY;
        }
        IBlockState above = world.getBlockState(pos.up());
        if (above.getMaterial() == Material.WATER) {
            return WaterMode.SUBMERGED;
        }
        if (above.getBlock() instanceof BlockPoolLadder) {
            boolean aboveWet = above.getValue(WATER) != WaterMode.DRY || hasAdjacentWater(world, pos.up());
            if (aboveWet) {
                return WaterMode.SUBMERGED;
            }
        }
        return WaterMode.SURFACE;
    }

    private static boolean hasAdjacentWater(IBlockAccess world, BlockPos pos) {
        for (EnumFacing dir : EnumFacing.HORIZONTALS) {
            if (world.getBlockState(pos.offset(dir)).getMaterial() == Material.WATER) {
                return true;
            }
        }
        return world.getBlockState(pos.up()).getMaterial() == Material.WATER;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        EnumFacing facing = resolveWallFacing(source, pos, state.getValue(FACING));
        switch (facing) {
            case EAST:  return BOX_EAST;
            case SOUTH: return BOX_SOUTH;
            case WEST:  return BOX_WEST;
            default:    return BOX_NORTH;
        }
    }

    @Override
    public boolean isLadder(IBlockState state, IBlockAccess world, BlockPos pos, EntityLivingBase entity) {
        return true;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        // TRANSLUCENT allows both crisp metallic rungs and seamless waterlogged pool fill in a single pass
        return BlockRenderLayer.TRANSLUCENT;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (!(entity instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) entity;
        living.fallDistance = 0.0F;
        if (living.isSneaking()) {
            if (living.motionY < 0.0D) {
                living.motionY = 0.0D;
            }
            return;
        }
        boolean pushing = living.moveForward > 0.05F || living.collidedHorizontally;
        boolean ladderAbove = world.getBlockState(pos.up()).getBlock() instanceof BlockPoolLadder;
        if (pushing && living.rotationPitch < 48.0F) {
            if (living.motionY < 0.24D) {
                living.motionY = 0.24D;
            }
            if (!living.onGround && ladderAbove) {
                living.motionX *= 0.72D;
                living.motionZ *= 0.72D;
            }
        } else if (living.motionY < -0.15D) {
            living.motionY = -0.15D;
        }
    }
}
