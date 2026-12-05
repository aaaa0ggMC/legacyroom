package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Level 37 signature: a silent pool spirit that only hunts swimmers, or anyone who strikes it first.
 */
public class EntityHydroWraith extends EntityBackroomsMob {

    private boolean provoked;

    public EntityHydroWraith(World worldIn) {
        super(worldIn);
        this.setSize(0.7f, 2.1f);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.05D, false));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 12.0f));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, 10, true, false, this::shouldHunt));
    }

    private boolean shouldHunt(EntityLivingBase target) {
        return this.provoked || (target != null && target.isInWater() && this.getDistance(target) <= 7.0D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(30.0D, 0.28D, 4.0D, 18.0D);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.getTrueSource() instanceof EntityPlayer) {
            this.provoked = true;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onLivingUpdate() {
        if (!this.world.isRemote && this.getAttackTarget() == null) {
            this.motionX *= 0.82D;
            this.motionZ *= 0.82D;
            if (this.isInWater()) {
                this.motionY = Math.sin(this.ticksExisted * 0.08D) * 0.02D;
            } else if (this.motionY < 0.0D) {
                this.motionY *= 0.6D;
            }
        } else if (this.isInWater()) {
            this.motionY += 0.015D;
        }
        super.onLivingUpdate();
        if (!this.world.isRemote && !this.provoked) {
            EntityLivingBase target = this.getAttackTarget();
            if (target != null && (!target.isInWater() || this.getDistance(target) > 7.5D)) {
                this.setAttackTarget(null);
            }
        }
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (this.isInWater()) {
            this.moveRelative(strafe, vertical, forward, 0.04f);
            this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.85D;
            this.motionY *= 0.85D;
            this.motionZ *= 0.85D;
        } else {
            super.travel(strafe, vertical, forward);
        }
    }

    @Override
    protected Item getDropItem() {
        return this.rand.nextBoolean() ? ModItems.POOL_SHARD : ModItems.ALMOND_WATER;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (this.rand.nextFloat() < 0.6f && ModItems.POOL_SHARD != null) {
            this.dropItem(ModItems.POOL_SHARD, 1 + this.rand.nextInt(2 + lootingModifier));
        }
        if (this.rand.nextFloat() < 0.4f && ModItems.ALMOND_WATER != null) {
            this.dropItem(ModItems.ALMOND_WATER, 1);
        }
    }
}
