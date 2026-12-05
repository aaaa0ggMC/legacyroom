package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

/**
 * Level 0 signature: a tall, twitching hallway stalker that screeches and sprints once it locks onto a wanderer.
 */
public class EntityBacteria extends EntityBackroomsMob {

    private int sprintTicks;

    public EntityBacteria(World worldIn) {
        super(worldIn);
        this.setSize(0.65f, 2.6f);
        this.stepHeight = 1.0f;
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.15D, false));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.85D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 10.0f));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(36.0D, 0.30D, 5.0D, 28.0D);
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        EntityLivingBase previous = this.getAttackTarget();
        super.setAttackTarget(entitylivingbaseIn);
        if (!this.world.isRemote && entitylivingbaseIn != null && entitylivingbaseIn != previous) {
            this.playSound(ModSounds.ENTITY_SCREECH, 1.05f, 0.72f + this.rand.nextFloat() * 0.18f);
            this.sprintTicks = 36;
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.sprintTicks > 0) {
            this.sprintTicks--;
            this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.48D);
        } else {
            this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.30D);
        }
    }

    @Override
    protected Item getDropItem() {
        return ModItems.FLUORESCENT_SHARD;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        int count = 1 + this.rand.nextInt(2 + lootingModifier);
        if (ModItems.FLUORESCENT_SHARD != null) {
            this.dropItem(ModItems.FLUORESCENT_SHARD, count);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getAttackTarget() != null ? ModSounds.ENTITY_STALK : SoundEvents.ENTITY_SLIME_SQUISH;
    }
}
