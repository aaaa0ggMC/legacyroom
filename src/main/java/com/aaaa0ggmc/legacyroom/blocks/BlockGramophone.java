package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Hotel gramophone. Right-click toggles the level-5 record at this block and a few note particles.
 * Playing state is the vanilla record channel, not a blockstate property.
 */
public class BlockGramophone extends Block {

    public BlockGramophone(String name) {
        super(Material.WOOD);
        setSoundType(SoundType.WOOD);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(1.5f);
        setResistance(4.5f);
        setTickRandomly(true);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        if (ModSounds.AMBIENT_LEVEL_5 == null) {
            world.playSound(null, pos, SoundEvents.BLOCK_NOTE_HARP, SoundCategory.RECORDS, 0.35f, 0.5f);
            return true;
        }
        boolean playing = !isPlaying(world, pos);
        setPlaying(world, pos, playing);
        if (!playing) {
            world.playSound(null, pos, SoundEvents.BLOCK_NOTE_HARP, SoundCategory.RECORDS, 0.35f, 0.5f);
        }
        return true;
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (!isPlaying(world, pos) || rand.nextFloat() > 0.4f) {
            return;
        }
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.05;
        double z = pos.getZ() + 0.5;
        world.spawnParticle(EnumParticleTypes.NOTE, x, y, z, rand.nextDouble(), 0.0, 0.0);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        if (!world.isRemote) {
            setPlaying(world, pos, false);
        }
        super.breakBlock(world, pos, state);
    }

    private static boolean isPlaying(World world, BlockPos pos) {
        return RECORDING.contains(pos.toLong());
    }

    private static void setPlaying(World world, BlockPos pos, boolean playing) {
        if (playing) {
            RECORDING.add(pos.toLong());
            world.playRecord(pos, ModSounds.AMBIENT_LEVEL_5);
        } else {
            RECORDING.remove(pos.toLong());
            world.playRecord(pos, null);
        }
    }

    private static final net.minecraft.util.math.AxisAlignedBB GRAM_BOX =
            new net.minecraft.util.math.AxisAlignedBB(0.125D, 0.0D, 0.125D, 0.875D, 0.9375D, 0.875D);

    @Override
    public net.minecraft.util.math.AxisAlignedBB getBoundingBox(IBlockState state, net.minecraft.world.IBlockAccess source, BlockPos pos) {
        return GRAM_BOX;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    private static final java.util.Set<Long> RECORDING = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<Long, Boolean>());
}
