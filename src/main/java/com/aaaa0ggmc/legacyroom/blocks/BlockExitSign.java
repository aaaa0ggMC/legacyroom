package com.aaaa0ggmc.legacyroom.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.AxisAlignedBB;

/**
 * Directional glowing 3D hanging exit sign.
 */
public class BlockExitSign extends BlockDirectionalShaped {

    private static final AxisAlignedBB SIGN_BOX = new AxisAlignedBB(0.125D, 0.375D, 0.375D, 0.875D, 1.0D, 0.625D);

    public BlockExitSign(String name) {
        super(name, Material.GLASS, SoundType.GLASS, 2.0f, 0.85f, SIGN_BOX);
    }
}
