package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Buzzing fluorescent panel. Lit by default, occasionally flickers off for a few ticks.
 */
public class BlockFluorescentLight extends Block {

    public static final PropertyBool LIT = PropertyBool.create("lit");

    public BlockFluorescentLight(String name) {
        super(Material.GLASS);
        setSoundType(SoundType.GLASS);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(1.0f);
        setResistance(3.0f);
        setLightLevel(1.0f);
        setTickRandomly(true);
        setDefaultState(blockState.getBaseState().withProperty(LIT, Boolean.TRUE));
    }

    @Override
    public int getLightValue(IBlockState state) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (world.isRemote) {
            return;
        }
        boolean lit = state.getValue(LIT);
        if (lit && rand.nextFloat() < 0.08f) {
            world.setBlockState(pos, state.withProperty(LIT, Boolean.FALSE), 3);
            world.scheduleUpdate(pos, this, 4 + rand.nextInt(12));
        } else if (!lit) {
            world.setBlockState(pos, state.withProperty(LIT, Boolean.TRUE), 3);
        }
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        super.getDrops(drops, world, pos, state, fortune);
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        if (rand.nextFloat() < 0.35f && ModItems.FLUORESCENT_SHARD != null) {
            drops.add(new ItemStack(ModItems.FLUORESCENT_SHARD));
        }
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY,
                                            float hitZ, int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(LIT, Boolean.TRUE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(LIT, (meta & 1) == 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(LIT) ? 0 : 1;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LIT);
    }
}
