package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/**
 * Non-opaque cutout decoration. Optional missing collision box for cables, rails and toy fences.
 */
public class BlockCrossDeco extends Block {

    protected final boolean noCollision;

    public BlockCrossDeco(String name, Material material, SoundType sound, float hardness, float light, boolean noCollision) {
        super(material);
        this.noCollision = noCollision;
        setSoundType(sound);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(hardness);
        setResistance(hardness * 3.0f);
        setLightLevel(light);
    }

    public BlockCrossDeco(String name, Material material, SoundType sound, float hardness, float light) {
        this(name, material, sound, hardness, light, false);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return noCollision ? NULL_AABB : super.getCollisionBoundingBox(state, world, pos);
    }
}
