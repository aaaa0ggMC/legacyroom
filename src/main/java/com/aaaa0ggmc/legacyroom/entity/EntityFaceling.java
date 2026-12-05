package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Level 4 signature: a blank-faced office worker. Neutral until struck, then it answers in silence.
 */
public class EntityFaceling extends EntityBackroomsMob {

    public EntityFaceling(World worldIn) {
        super(worldIn);
        this.setSize(0.6f, 1.95f);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.0D, false));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.55D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0f, 0.15f));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(24.0D, 0.25D, 4.0D, 16.0D);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEFINED;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && source.getTrueSource() instanceof EntityLivingBase && this.getAttackTarget() == null) {
            this.setRevengeTarget((EntityLivingBase) source.getTrueSource());
        }
        return hurt;
    }

    @Override
    protected Item getDropItem() {
        return this.rand.nextFloat() < 0.18f ? ModItems.BLANK_KEY : ModItems.ALMOND_WATER;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (this.rand.nextFloat() < 0.12f + lootingModifier * 0.04f && ModItems.BLANK_KEY != null) {
            this.dropItem(ModItems.BLANK_KEY, 1);
        } else if (ModItems.ALMOND_WATER != null) {
            this.dropItem(ModItems.ALMOND_WATER, 1);
        }
    }
}
