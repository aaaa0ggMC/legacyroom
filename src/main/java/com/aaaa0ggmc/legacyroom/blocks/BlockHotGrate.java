package com.aaaa0ggmc.legacyroom.blocks;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Heated iron grate. Burns anything that walks it unless they sneak or resist fire.
 */
public class BlockHotGrate extends Block {

    public BlockHotGrate(String name) {
        super(Material.IRON);
        setSoundType(SoundType.METAL);
        setRegistryName(LegacyRoomMod.MODID, name);
        setTranslationKey(LegacyRoomMod.MODID + "." + name);
        setCreativeTab(LegacyRoomTab.INSTANCE);
        setHardness(4.0f);
        setResistance(12.0f);
        setLightLevel(0.45f);
        setTickRandomly(true);
    }

    @Override
    public void onEntityWalk(World world, BlockPos pos, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityLivingBase)) {
            return;
        }
        if (entity.isSneaking()) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) entity;
        PotionEffect fireResist = living.getActivePotionEffect(MobEffects.FIRE_RESISTANCE);
        if (fireResist != null) {
            return;
        }
        entity.attackEntityFrom(DamageSource.HOT_FLOOR, 1.0f);
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (rand.nextFloat() > 0.4f) {
            return;
        }
        double x = pos.getX() + 0.2 + rand.nextDouble() * 0.6;
        double y = pos.getY() + 1.02;
        double z = pos.getZ() + 0.2 + rand.nextDouble() * 0.6;
        world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y, z, 0.0, 0.02, 0.0);
        if (rand.nextFloat() < 0.45f) {
            world.spawnParticle(EnumParticleTypes.FLAME, x, y, z, 0.0, 0.01, 0.0);
        }
    }
}
