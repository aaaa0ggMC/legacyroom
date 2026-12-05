package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

/**
 * Level 5 signature: a hotel moth that hovers at lamp height and dusts its prey with poison and weakness.
 */
public class EntityDeathmoth extends EntityBackroomsMob {

    public EntityDeathmoth(World worldIn) {
        super(worldIn);
        this.setSize(0.95f, 1.1f);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.15D, false));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.8D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 12.0f));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(26.0D, 0.30D, 3.5D, 22.0D);
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.onGround || this.getAttackTarget() != null) {
            this.motionY += 0.045D;
            if (this.motionY > 0.18D) {
                this.motionY = 0.18D;
            }
            this.fallDistance = 0.0f;
        }
        if (this.posY > 4.5D && this.getAttackTarget() == null && this.motionY > 0.0D) {
            this.motionY *= 0.4D;
        }
    }

    @Override
    public boolean attackEntityAsMob(net.minecraft.entity.Entity entityIn) {
        boolean hit = super.attackEntityAsMob(entityIn);
        if (hit && entityIn instanceof EntityLivingBase) {
            ((EntityLivingBase) entityIn).addPotionEffect(new PotionEffect(MobEffects.POISON, 80, 0));
            ((EntityLivingBase) entityIn).addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 60, 0));
        }
        return hit;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.MOTH_JELLY;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (ModItems.MOTH_JELLY != null) {
            this.dropItem(ModItems.MOTH_JELLY, 1 + this.rand.nextInt(1 + lootingModifier));
        }
    }
}
