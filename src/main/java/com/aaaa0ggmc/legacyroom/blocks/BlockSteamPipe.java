package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/**
 * Pressurized pipe. Randomly vents scalding steam and client-side cloud particles.
 */
public class BlockSteamPipe extends Block {

    private static final float STEAM_RANGE = 2.5f;
    private static final float STEAM_DAMAGE = 2.0f;

    public BlockSteamPipe(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(4.0f);
        setResistance(12.0f);
        setLightLevel(0.15f);
        setTickRandomly(true);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (world.isRemote || rand.nextFloat() > 0.06f) {
            return;
        }
        if (!world.isAnyPlayerWithinRangeAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16.0)) {
            return;
        }
        world.playSound(null, pos, ModSounds.STEAM_HISS, SoundCategory.BLOCKS, 0.55f, 0.85f + rand.nextFloat() * 0.3f);
        AxisAlignedBB box = new AxisAlignedBB(pos).grow(STEAM_RANGE);
        List<Entity> nearby = world.getEntitiesWithinAABB(Entity.class, box);
        for (Entity entity : nearby) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }
            if (entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isCreativeMode) {
                continue;
            }
            entity.attackEntityFrom(DamageSource.ON_FIRE, STEAM_DAMAGE);
            entity.setFire(2);
        }
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (rand.nextFloat() > 0.10f) {
            return;
        }
        double x = pos.getX() + 0.5 + (rand.nextDouble() - 0.5) * 0.6;
        double y = pos.getY() + 0.6 + rand.nextDouble() * 0.4;
        double z = pos.getZ() + 0.5 + (rand.nextDouble() - 0.5) * 0.6;
        world.spawnParticle(EnumParticleTypes.CLOUD, x, y, z, 0.0, 0.04, 0.0);
    }

    private static final AxisAlignedBB PIPE_BOX = new AxisAlignedBB(0.0D, 0.1875D, 0.1875D, 1.0D, 0.8125D, 0.8125D);

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, net.minecraft.world.IBlockAccess source, BlockPos pos) {
        return PIPE_BOX;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }
}
