package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import com.aaaa0ggmc.legacyroom.items.ItemFlashlight;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Level 2 signature: a floating grin that recoils and freezes when a flashlight beam finds it.
 */
public class EntitySmiler extends EntityBackroomsMob {

    private int recoilTicks;

    public EntitySmiler(World worldIn) {
        super(worldIn);
        this.setSize(0.75f, 2.0f);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.1D, false));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.8D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 16.0f));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.setBaseStats(32.0D, 0.32D, 5.5D, 24.0D);
    }

    public int getRecoilTicks() {
        return recoilTicks;
    }

    public boolean isRecoiling() {
        return recoilTicks > 0;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.recoilTicks > 0) {
            this.recoilTicks--;
            this.motionX *= 0.55D;
            this.motionZ *= 0.55D;
            this.getNavigator().clearPath();
            this.setAttackTarget(null);
        } else if (!this.onGround && this.motionY < 0.04D) {
            this.motionY += 0.02D;
        }

        if (this.world.isRemote || this.ticksExisted % 4 != 0) {
            return;
        }
        EntityPlayer watcher = this.world.getClosestPlayerToEntity(this, 14.0D);
        if (watcher != null && ItemFlashlight.isPlayerShiningFlashlight(watcher) && isAimedAt(watcher)) {
            recoilFrom(watcher);
        }
    }

    private boolean isAimedAt(EntityPlayer player) {
        Vec3d look = player.getLookVec();
        Vec3d to = new Vec3d(this.posX - player.posX, (this.posY + this.height * 0.6D) - (player.posY + player.getEyeHeight()), this.posZ - player.posZ);
        double len = to.length();
        if (len < 0.01D || len > 14.0D) {
            return len < 2.5D;
        }
        to = to.scale(1.0D / len);
        return look.dotProduct(to) > 0.72D;
    }

    private void recoilFrom(EntityPlayer player) {
        double dx = this.posX - player.posX;
        double dz = this.posZ - player.posZ;
        double dist = MathHelper.sqrt(dx * dx + dz * dz);
        if (dist < 0.2D) {
            dist = 0.2D;
        }
        this.motionX = dx / dist * 0.55D;
        this.motionZ = dz / dist * 0.55D;
        this.motionY = 0.18D;
        this.velocityChanged = true;
        this.recoilTicks = 28;
        this.getNavigator().clearPath();
        this.setAttackTarget(null);
        this.playSound(this.getHurtSound(net.minecraft.util.DamageSource.GENERIC), 0.7f, 1.4f);
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean attackEntityAsMob(net.minecraft.entity.Entity entityIn) {
        return !this.isRecoiling() && super.attackEntityAsMob(entityIn);
    }

    @Override
    protected Item getDropItem() {
        return this.rand.nextBoolean() ? ModItems.FLUORESCENT_SHARD : ModItems.LIQUID_PAIN;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (this.rand.nextFloat() < 0.55f && ModItems.FLUORESCENT_SHARD != null) {
            this.dropItem(ModItems.FLUORESCENT_SHARD, 1 + this.rand.nextInt(1 + lootingModifier));
        }
        if (this.rand.nextFloat() < 0.35f && ModItems.LIQUID_PAIN != null) {
            this.dropItem(ModItems.LIQUID_PAIN, 1);
        }
    }
}
