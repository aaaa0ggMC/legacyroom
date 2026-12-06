package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;

/**
 * Glowing exit plaque. No text, just light.
 */
public class BlockExitSign extends Block {

    public BlockExitSign(String name) {
        super(Material.GLASS);
        setSoundType(SoundType.GLASS);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(2.0f);
        setResistance(6.0f);
        setLightLevel(0.85f);
    }

    private static final net.minecraft.util.math.AxisAlignedBB SIGN_BOX =
            new net.minecraft.util.math.AxisAlignedBB(0.125D, 0.375D, 0.375D, 0.875D, 1.0D, 0.625D);

    @Override
    public net.minecraft.util.math.AxisAlignedBB getBoundingBox(IBlockState state, net.minecraft.world.IBlockAccess source, net.minecraft.util.math.BlockPos pos) {
        return SIGN_BOX;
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
        return net.minecraft.util.BlockRenderLayer.CUTOUT;
    }
}
