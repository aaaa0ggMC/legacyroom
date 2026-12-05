package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;
import java.util.Random;

/**
 * Pool-floor drain. A faint downward pull, plus a few bubbles.
 */
public class BlockPoolDrain extends Block {

    private static final double PULL = 0.02D;

    public BlockPoolDrain(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(3.0f);
        setResistance(9.0f);
        setTickRandomly(true);
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (!world.isRemote && (entity.isInWater() || entity.posY >= pos.getY() + 0.85D)) {
            pull(entity);
        }
    }

    @Override
    public void onEntityWalk(World world, BlockPos pos, Entity entity) {
        if (!world.isRemote) {
            pull(entity);
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (world.isRemote) {
            return;
        }
        AxisAlignedBB box = new AxisAlignedBB(pos).grow(1.25D, 2.0D, 1.25D);
        List<Entity> nearby = world.getEntitiesWithinAABB(Entity.class, box);
        for (Entity entity : nearby) {
            if (entity.isInWater() || entity.posY >= pos.getY() + 1.0D) {
                pull(entity);
            }
        }
        if (world instanceof WorldServer && rand.nextFloat() < 0.7f) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.WATER_BUBBLE,
                    pos.getX() + 0.5D, pos.getY() + 0.4D, pos.getZ() + 0.5D,
                    3, 0.2D, 0.35D, 0.2D, 0.01D);
        }
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (rand.nextFloat() > 0.55f) {
            return;
        }
        double x = pos.getX() + 0.35 + rand.nextDouble() * 0.3;
        double y = pos.getY() + 0.15 + rand.nextDouble() * 0.6;
        double z = pos.getZ() + 0.35 + rand.nextDouble() * 0.3;
        world.spawnParticle(EnumParticleTypes.WATER_BUBBLE, x, y, z, 0.0, 0.04, 0.0);
    }

    private static void pull(Entity entity) {
        if (entity == null || entity.isSneaking()) {
            return;
        }
        entity.motionY -= PULL;
        entity.fallDistance = 0.0f;
    }
}
