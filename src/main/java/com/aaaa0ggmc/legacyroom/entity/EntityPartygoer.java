package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

/**
 * Level 11 signature: a yellow leather mascot whose hug leaves weakness and nausea behind.
 */
public class EntityPartygoer extends EntityBackroomsMob {

    public EntityPartygoer(World worldIn) {
        super(worldIn);
        this.setSize(0.7f, 2.05f);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.05D, false));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.75D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 14.0f));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(40.0D, 0.29D, 5.0D, 26.0D);
    }

    @Override
    public boolean attackEntityAsMob(net.minecraft.entity.Entity entityIn) {
        boolean hit = super.attackEntityAsMob(entityIn);
        if (hit && entityIn instanceof EntityPlayer) {
            ((EntityPlayer) entityIn).addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 80, 0));
            ((EntityPlayer) entityIn).addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 80, 0));
        }
        return hit;
    }

    @Override
    protected Item getDropItem() {
        return this.rand.nextBoolean() ? ModItems.NEON_CORE : ModItems.ALMOND_WATER;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (this.rand.nextFloat() < 0.5f && ModItems.NEON_CORE != null) {
            this.dropItem(ModItems.NEON_CORE, 1);
        }
        if (this.rand.nextFloat() < 0.45f && ModItems.ALMOND_WATER != null) {
            this.dropItem(ModItems.ALMOND_WATER, 1);
        }
    }
}
