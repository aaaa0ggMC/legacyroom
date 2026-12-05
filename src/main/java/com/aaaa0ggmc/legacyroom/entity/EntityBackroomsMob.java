package com.aaaa0ggmc.legacyroom.entity;

import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

/**
 * Shared Backrooms mob defaults: no burning in the fluorescent "sun", and the same stalk/hurt audio bed.
 */
public abstract class EntityBackroomsMob extends EntityMob {

    public EntityBackroomsMob(World worldIn) {
        super(worldIn);
        this.experienceValue = 8;
    }

    protected void setBaseStats(double health, double speed, double attack, double followRange) {
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(health);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(speed);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(attack);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(followRange);
        this.setHealth(this.getMaxHealth());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_STALK;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return ModSounds.ENTITY_SCREECH;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ENTITY_SCREECH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.65f;
    }

    @Override
    public boolean getCanSpawnHere() {
        return this.posY > 0.0D && super.getCanSpawnHere();
    }
}
