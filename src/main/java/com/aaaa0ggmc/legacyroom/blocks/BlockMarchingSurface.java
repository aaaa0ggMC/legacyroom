package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.world.gen.layout.MarchingField;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * Full 3D 8-corner Marching Surface block.
 * <p>
 * During chunk mesh compilation (both Forge vanilla renderer and Cleanroom/Actinium),
 * {@link #getExtendedState(IBlockState, IBlockAccess, BlockPos)} evaluates the 8 corners of the
 * block's 3D lattice cell into {@link #CORNER_BITS} (0..255). {@code MarchingBakedModel} then
 * selects the exact 4-bit mask per face so every face, 90° wall corner, 4-sided pillar, step,
 * and wall-to-baseboard transition connects seamlessly in all directions.
 * <p>
 * Regular blockstate {@link #MASK} (0..15) allows Forge's ModelBakery to automatically load and
 * stitch all 16 mask models (+ 4 intact micro-variants under {@code mask=0}); in-world blocks
 * always store clean {@code meta = 0}.
 */
public class BlockMarchingSurface extends BlockBase {

    public enum FaceMode {
        ALL_6,
        WALL_4,
        FLOOR_AND_SIDES,
        CEILING_ONLY;

        public boolean appliesTo(EnumFacing side) {
            switch (this) {
                case ALL_6:
                    return true;
                case WALL_4:
                    return side != EnumFacing.UP && side != EnumFacing.DOWN;
                case FLOOR_AND_SIDES:
                    return side != EnumFacing.DOWN;
                case CEILING_ONLY:
                    return side == EnumFacing.DOWN;
                default:
                    return false;
            }
        }
    }

    public static final PropertyInteger MASK = PropertyInteger.create("mask", 0, 15);

    public static final IUnlistedProperty<Integer> CORNER_BITS = new IUnlistedProperty<Integer>() {
        @Override
        public String getName() {
            return "corner_bits";
        }

        @Override
        public boolean isValid(Integer value) {
            return value != null && value >= 0 && value <= 255;
        }

        @Override
        public Class<Integer> getType() {
            return Integer.class;
        }

        @Override
        public String valueToString(Integer value) {
            return String.valueOf(value);
        }
    };

    private final long salt;
    private final double threshold;
    private final double macroScale;
    private final double detailScale;
    private final double yScale;
    private final FaceMode faceMode;

    public BlockMarchingSurface(String name, Material material, SoundType sound, float hardness, float light,
                                long salt, double threshold, double macroScale, double detailScale, double yScale,
                                FaceMode faceMode) {
        super(name, material, sound, hardness, light);
        this.salt = salt;
        this.threshold = threshold;
        this.macroScale = macroScale;
        this.detailScale = detailScale;
        this.yScale = yScale;
        this.faceMode = faceMode;
        setDefaultState(blockState.getBaseState().withProperty(MASK, 0));
    }

    public FaceMode getFaceMode() {
        return faceMode;
    }

    /** Evaluates this surface's 8-bit 3D corner mask at world coordinates (wx, wy, wz). */
    public int sampleCornerBits(int wx, int wy, int wz) {
        return MarchingField.cubeCornerBits(salt, wx, wy, wz, threshold, macroScale, detailScale, yScale);
    }

    /** True when the top face of (wx, wy, wz) is fully inside a puddle/stain core (mask == 15). */
    public boolean isTopCore(int wx, int wy, int wz) {
        return MarchingField.faceMask(sampleCornerBits(wx, wy, wz), EnumFacing.UP) == 15;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new ExtendedBlockState(this, new IProperty[]{MASK}, new IUnlistedProperty[]{CORNER_BITS});
    }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (state instanceof IExtendedBlockState && pos != null) {
            int bits = sampleCornerBits(pos.getX(), pos.getY(), pos.getZ());
            return ((IExtendedBlockState) state).withProperty(CORNER_BITS, bits);
        }
        return state;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(MASK, meta & 15);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(MASK) & 15;
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }
}
