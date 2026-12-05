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

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }
}
