package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Generic building block. Optional low-chance bonus drop for scavenged materials.
 */
public class BlockBase extends Block {

    private final Item bonusDrop;
    private final float bonusChance;

    public BlockBase(String name, Material material, SoundType sound, float hardness, float light) {
        this(name, material, sound, hardness, light, null, 0.0f);
    }

    public BlockBase(String name, Material material, SoundType sound, float hardness, float light,
                     @Nullable Item bonusDrop, float bonusChance) {
        super(material);
        this.bonusDrop = bonusDrop;
        this.bonusChance = bonusChance;
        setSoundType(sound);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(hardness);
        setResistance(hardness * 3.0f);
        setLightLevel(light);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        super.getDrops(drops, world, pos, state, fortune);
        if (bonusDrop == null || bonusDrop == Items.AIR || bonusChance <= 0.0f) {
            return;
        }
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        if (rand.nextFloat() < bonusChance) {
            drops.add(new ItemStack(bonusDrop));
        }
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, BlockPos pos, IBlockState state,
                             @Nullable net.minecraft.tileentity.TileEntity te, ItemStack stack) {
        super.harvestBlock(world, player, pos, state, te, stack);
    }
}
