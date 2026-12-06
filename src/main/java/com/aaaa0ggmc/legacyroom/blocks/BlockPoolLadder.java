package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/**
 * Wall-hugging, directional, shader-native waterloggable 3D metal ladder.
 * <p>
 * - Hugs the attached wall flush (base NORTH facing mounts against the SOUTH +Z wall).
 * - Automatically snaps to an adjacent solid wall across all dimensions.
 * - Shader-native MC 1.12.2 waterlogging: declares {@link BlockLiquid#LEVEL} (always 0) and
 *   returns {@link Material#WATER} when {@code WATERLOGGED} is true, so adjacent {@code minecraft:water}
 *   hides its side walls cleanly ({@code BlockLiquid.shouldSideBeRendered}) and keeps flat height
 *   ({@code BlockFluidRenderer.getFluidHeight}) with ZERO fake plastic water plate and full shader
 *   compatibility on both OptiFine and Actinium/Iris.
 */
public class BlockPoolLadder extends BlockCrossDeco {

    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool WATERLOGGED = PropertyBool.create("waterlogged");
    public static final PropertyInteger LEVEL = BlockLiquid.LEVEL;

    // Base NORTH facing = ladder hugs SOUTH (+Z) wall; rotated CW for EAST/SOUTH/WEST
    private static final AxisAlignedBB BOX_NORTH = new AxisAlignedBB(0.125D, 0.0D, 0.75D, 0.875D, 1.0D, 1.0D);
    private static final AxisAlignedBB BOX_EAST  = BlockDirectionalShaped.rotateCW(BOX_NORTH);
    private static final AxisAlignedBB BOX_SOUTH = BlockDirectionalShaped.rotateCW(BOX_EAST);
    private static final AxisAlignedBB BOX_WEST  = BlockDirectionalShaped.rotateCW(BOX_SOUTH);

    public BlockPoolLadder(String name) {
        super(name, Material.IRON, SoundType.METAL, 3.0f, 0.0f, true);
        setDefaultState(blockState.getBaseState()
                .withProperty(FACING, EnumFacing.NORTH)
                .withProperty(WATERLOGGED, false)
                .withProperty(LEVEL, 0));
    }

    public static IBlockState withState(Block block, EnumFacing facing, boolean waterlogged) {
        if (block instanceof BlockPoolLadder) {
            EnumFacing h = (facing != null && facing.getAxis().isHorizontal()) ? facing : EnumFacing.NORTH;
            return block.getDefaultState()
                    .withProperty(FACING, h)
                    .withProperty(WATERLOGGED, waterlogged)
                    .withProperty(LEVEL, 0);
        }
        return block != null ? block.getDefaultState() : net.minecraft.init.Blocks.AIR.getDefaultState();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, WATERLOGGED, LEVEL);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(WATERLOGGED, (meta & 4) != 0)
                .withProperty(LEVEL, 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(FACING).getHorizontalIndex() & 3) | (state.getValue(WATERLOGGED) ? 4 : 0);
    }

    @Override
    @SuppressWarnings("deprecation")
    public Material getMaterial(IBlockState state) {
        return state.getValue(WATERLOGGED) ? Material.WATER : Material.IRON;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        // Prevent empty bucket from scooping a waterlogged ladder block into air
        ItemStack held = player.getHeldItem(hand);
        if (!held.isEmpty() && held.getItem() == Items.BUCKET && state.getValue(WATERLOGGED)) {
            return true;
        }
        return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        super.neighborChanged(state, world, pos, blockIn, fromPos);
        if (!world.isRemote) {
            boolean wet = hasAdjacentWater(world, pos);
            if (wet != state.getValue(WATERLOGGED)) {
                world.setBlockState(pos, state.withProperty(WATERLOGGED, wet), 2);
            }
        }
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
        boolean wet = hasAdjacentWater(world, pos);
        return getDefaultState()
                .withProperty(FACING, facing)
                .withProperty(WATERLOGGED, wet)
                .withProperty(LEVEL, 0);
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        EnumFacing facing = resolveWallFacing(world, pos, state.getValue(FACING));
        boolean wet = state.getValue(WATERLOGGED) || hasAdjacentWater(world, pos);
        if (facing != state.getValue(FACING) || wet != state.getValue(WATERLOGGED)) {
            return state.withProperty(FACING, facing).withProperty(WATERLOGGED, wet);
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

    private static boolean hasAdjacentWater(IBlockAccess world, BlockPos pos) {
        for (EnumFacing dir : EnumFacing.HORIZONTALS) {
            IBlockState nb = world.getBlockState(pos.offset(dir));
            if (nb.getMaterial() == Material.WATER && !(nb.getBlock() instanceof BlockPoolLadder)) {
                return true;
            }
        }
        IBlockState up = world.getBlockState(pos.up());
        return up.getMaterial() == Material.WATER && !(up.getBlock() instanceof BlockPoolLadder);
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
        // CUTOUT gives crisp shader shadows & metallic speculars with zero fake translucent water sheets!
        return BlockRenderLayer.CUTOUT;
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
