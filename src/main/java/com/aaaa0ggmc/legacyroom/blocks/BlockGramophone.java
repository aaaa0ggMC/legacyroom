package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Directional 3D vintage hotel gramophone.
 */
public class BlockGramophone extends BlockDirectionalShaped {

    private static final AxisAlignedBB GRAM_BOX = new AxisAlignedBB(0.125D, 0.0D, 0.125D, 0.875D, 0.9375D, 0.875D);
    private static final Set<Long> RECORDING = Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());

    public BlockGramophone(String name) {
        super(name, Material.WOOD, SoundType.WOOD, 1.5f, 0.0f, GRAM_BOX);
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
        boolean playing = !isPlaying(pos);
        setPlaying(world, pos, playing);
        if (!playing) {
            world.playSound(null, pos, SoundEvents.BLOCK_NOTE_HARP, SoundCategory.RECORDS, 0.35f, 0.5f);
        }
        return true;
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (!isPlaying(pos) || rand.nextFloat() > 0.4f) {
            return;
        }
        world.spawnParticle(EnumParticleTypes.NOTE,
                pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, rand.nextDouble(), 0.0, 0.0);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        if (!world.isRemote) {
            setPlaying(world, pos, false);
        }
        super.breakBlock(world, pos, state);
    }

    private static boolean isPlaying(BlockPos pos) {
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
}
