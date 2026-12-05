package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.core.BackroomsRuntimeState;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * Level 1 signature: a low crawling hound that leaps, and runs harder when the habitable zone blacks out.
 */
public class EntityHound extends EntityBackroomsMob {

    public EntityHound(World worldIn) {
        super(worldIn);
        this.setSize(0.85f, 1.15f);
        this.stepHeight = 1.0f;
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAILeapAtTarget(this, 0.48f));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.25D, true));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.9D));
        this.tasks.addTask(6, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(28.0D, 0.34D, 4.5D, 32.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        boolean blackout = BackroomsRuntimeState.isLevel1Blackout(this.world);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(blackout ? 0.46D : 0.34D);
        if (blackout && this.getAttackTarget() != null && this.ticksExisted % 28 == 0) {
            this.playSound(this.getAmbientSound(), 0.85f, 0.55f);
        }
    }

    @Override
    public boolean attackEntityAsMob(net.minecraft.entity.Entity entityIn) {
        boolean hit = super.attackEntityAsMob(entityIn);
        if (hit && BackroomsRuntimeState.isLevel1Blackout(this.world)) {
            entityIn.motionX *= 1.15D;
            entityIn.motionZ *= 1.15D;
        }
        return hit;
    }

    @Override
    protected Item getDropItem() {
        return this.rand.nextBoolean() && ModItems.BATTERY != null ? ModItems.BATTERY : Items.BONE;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (this.rand.nextFloat() < 0.45f + lootingModifier * 0.08f && ModItems.BATTERY != null) {
            this.dropItem(ModItems.BATTERY, 1);
        }
        this.dropItem(Items.BONE, 1 + this.rand.nextInt(2 + lootingModifier));
    }
}
