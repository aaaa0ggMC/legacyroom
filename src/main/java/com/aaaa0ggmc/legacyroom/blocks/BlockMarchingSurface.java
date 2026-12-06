package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;

/**
 * Architectural surface block with a 4-bit (0..15) Marching Squares variant mask.
 * <p>
 * {@code mask == 0} is the intact surface (which may itself carry multiple subtle micro-variants in its blockstate
 * JSON to eliminate tiling repetition); {@code mask == 1..15} encode the 4 corner states (NW/NE/SW/SE for floors &
 * ceilings, or TL/TR/BL/BR for walls) so adjacent blocks evaluated on shared integer grid vertices seamlessly join
 * into continuous organic puddles, water stains, ceiling leaks, and multi-block peeled wallpaper patches.
 * <p>
 * Drops and placement always use {@code mask == 0} so creative inventory and player drops stay uncluttered.
 */
public class BlockMarchingSurface extends BlockBase {

    public static final PropertyInteger MASK = PropertyInteger.create("mask", 0, 15);

    public BlockMarchingSurface(String name, Material material, SoundType sound, float hardness, float light) {
        super(name, material, sound, hardness, light);
        setDefaultState(blockState.getBaseState().withProperty(MASK, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, MASK);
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

    /** Convenience helper for worldgen to obtain the state for a 4-bit Marching Squares mask (0..15). */
    public static IBlockState withMask(Block block, int mask) {
        if (block instanceof BlockMarchingSurface) {
            return block.getDefaultState().withProperty(MASK, mask & 15);
        }
        return block.getDefaultState();
    }
}
