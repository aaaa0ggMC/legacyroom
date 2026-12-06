package com.aaaa0ggmc.legacyroom.world;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.core.BackroomsRuntimeState;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModBlocks;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.List;
import java.util.UUID;

/**
 * Slow environmental pulses for poolrooms healing/pressure and Level 1 blackout hostility.
 */
@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID)
public final class LevelEventHandler {

    private static final UUID BLACKOUT_SPEED = UUID.fromString("6f0c1a22-91b4-4c55-9a10-1e6ac7000001");
    private static final AttributeModifier BLACKOUT_BOOST =
            new AttributeModifier(BLACKOUT_SPEED, "legacyroom.level1_blackout", 0.35D, 2).setSaved(false);

    private LevelEventHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player == null || event.player.world == null) {
            return;
        }
        if (event.player.world.isRemote) {
            return;
        }
        if ((event.player.ticksExisted % 20) != 0) {
            return;
        }
        long t0 = com.aaaa0ggmc.legacyroom.core.ProfilerBridge.begin();
        try {
            EntityPlayer player = event.player;
            LevelId level = LevelId.fromDimensionId(player.dimension);
            if (level == LevelId.LEVEL_37) {
                tickPoolrooms(player);
            } else if (level == LevelId.LEVEL_1) {
                tickBlackout(player);
            }
        } finally {
            com.aaaa0ggmc.legacyroom.core.ProfilerBridge.end("legacyroom:level_tick", t0);
        }
    }

    private static void tickPoolrooms(EntityPlayer player) {
        if (player.capabilities != null && player.capabilities.isCreativeMode) {
            return;
        }
        World world = player.world;
        BlockPos feet = new BlockPos(player.posX, player.posY, player.posZ);
        boolean inWater = player.isInWater() || world.getBlockState(feet).getMaterial().isLiquid();
        if (!inWater) {
            return;
        }
        int depth = waterDepth(world, feet);
        if (depth >= 4) {
            player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 50, 0, true, false));
            return;
        }
        if ((player.ticksExisted % 40) == 0 && player.getHealth() < player.getMaxHealth()) {
            player.heal(1.0F);
        }
    }

    private static int waterDepth(World world, BlockPos feet) {
        int depth = 0;
        BlockPos cursor = feet;
        for (int i = 0; i < 12; i++) {
            if (!world.getBlockState(cursor).getMaterial().isLiquid()) {
                break;
            }
            depth++;
            cursor = cursor.down();
        }
        boolean deepTile = world.getBlockState(cursor).getBlock() == ModBlocks.POOL_TILE_DEEP;
        return deepTile ? Math.max(depth, 4) : depth;
    }

    private static void tickBlackout(EntityPlayer player) {
        World world = player.world;
        boolean blackout = BackroomsRuntimeState.isLevel1Blackout(world);
        if (blackout && player.ticksExisted % 40 == 0) {
            player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 45, 0, true, false));
        }
        AxisAlignedBB box = player.getEntityBoundingBox().grow(18.0D, 6.0D, 18.0D);
        List<EntityMob> mobs = world.getEntitiesWithinAABB(EntityMob.class, box);
        for (EntityMob mob : mobs) {
            applyBlackoutSpeed(mob, blackout);
        }
    }

    private static void applyBlackoutSpeed(EntityLivingBase mob, boolean blackout) {
        IAttributeInstance speed = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        if (blackout) {
            if (speed.getModifier(BLACKOUT_SPEED) == null) {
                speed.applyModifier(BLACKOUT_BOOST);
            }
        } else if (speed.getModifier(BLACKOUT_SPEED) != null) {
            speed.removeModifier(BLACKOUT_BOOST);
        }
    }
}
