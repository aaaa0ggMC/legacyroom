package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.core.BackroomsRuntimeState;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * Level 94 signature: a stop-motion doll that is a lawn ornament by day and a sprinting hunter by night.
 */
public class EntityAnimation extends EntityBackroomsMob {

    public EntityAnimation(World worldIn) {
        super(worldIn);
        this.setSize(0.65f, 1.85f);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, false));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.7D));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(34.0D, 0.33D, 6.0D, 28.0D);
    }

    public boolean isFrozenSculpture() {
        return BackroomsRuntimeState.getLevel94NightFactor(this.world) < 0.35f;
    }

    @Override
    public void onLivingUpdate() {
        if (this.isFrozenSculpture()) {
            this.motionX = 0.0D;
            this.motionY = Math.min(this.motionY, 0.0D);
            this.motionZ = 0.0D;
            this.getNavigator().clearPath();
            this.setAttackTarget(null);
            this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0D);
            this.rotationYawHead = this.rotationYaw;
        } else {
            this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.48D);
        }
        super.onLivingUpdate();
        if (this.isFrozenSculpture()) {
            this.motionX = 0.0D;
            this.motionZ = 0.0D;
            this.limbSwingAmount = 0.0f;
        }
    }

    @Override
    public void onUpdate() {
        if (this.isFrozenSculpture()) {
            this.setAttackTarget(null);
        }
        super.onUpdate();
    }

    @Override
    protected Item getDropItem() {
        return this.rand.nextBoolean() ? ModItems.ALMOND_WATER : ModItems.FLUORESCENT_SHARD;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (this.rand.nextBoolean() && ModItems.ALMOND_WATER != null) {
            this.dropItem(ModItems.ALMOND_WATER, 1);
        } else if (ModItems.FLUORESCENT_SHARD != null) {
            this.dropItem(ModItems.FLUORESCENT_SHARD, 1 + this.rand.nextInt(2));
        }
    }
}
