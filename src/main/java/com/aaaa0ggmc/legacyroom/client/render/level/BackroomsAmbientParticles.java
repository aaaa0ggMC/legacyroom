package com.aaaa0ggmc.legacyroom.client.render.level;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.core.BackroomsRuntimeState;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/**
 * Sparse, level-specific ambient particles. Spawned on the client only, a few every 3 ticks.
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID, value = Side.CLIENT)
public final class BackroomsAmbientParticles {

    private static final Random RNG = new Random();
    private static int tick;

    private BackroomsAmbientParticles() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isGamePaused() || mc.world == null || mc.player == null) {
            return;
        }
        tick++;
        if ((tick % 3) != 0) {
            return;
        }
        LevelId level = LevelId.fromDimensionId(mc.player.dimension);
        if (level == null) {
            return;
        }
        spawn(mc.world, mc.player, level);
    }

    private static void spawn(World world, EntityPlayer player, LevelId level) {
        double px = player.posX;
        double py = player.posY + player.getEyeHeight();
        double pz = player.posZ;
        switch (level) {
            case LEVEL_0:
                burst(world, px, py, pz, EnumParticleTypes.SUSPENDED_DEPTH, 3, 12.0D, 2.5D, 0.0D);
                break;
            case LEVEL_1:
                burst(world, px, py + 2.2D, pz, EnumParticleTypes.DRIP_WATER, 2, 10.0D, 0.4D, 0.0D);
                break;
            case LEVEL_2:
                burst(world, px, py, pz, EnumParticleTypes.SMOKE_NORMAL, 2, 12.0D, 2.0D, 0.01D);
                burst(world, px, py + 1.0D, pz, EnumParticleTypes.CLOUD, 1, 12.0D, 1.5D, 0.004D);
                if (RNG.nextInt(4) == 0) {
                    burst(world, px, py, pz, EnumParticleTypes.FLAME, 1, 11.0D, 1.2D, 0.0D);
                }
                break;
            case LEVEL_37:
                burst(world, px, py, pz, EnumParticleTypes.WATER_SPLASH, 2, 10.0D, 1.6D, 0.01D);
                burst(world, px, py + 0.4D, pz, EnumParticleTypes.END_ROD, 1, 9.0D, 2.0D, 0.002D);
                break;
            case LEVEL_4:
                burst(world, px, py + 1.5D, pz, EnumParticleTypes.WATER_DROP, 3, 12.0D, 1.0D, 0.0D);
                break;
            case LEVEL_5:
                burst(world, px, py, pz, EnumParticleTypes.TOWN_AURA, 2, 8.0D, 1.8D, 0.0D);
                burst(world, px, py, pz, EnumParticleTypes.SPELL_MOB_AMBIENT, 1, 7.0D, 1.5D, 0.0D);
                break;
            case LEVEL_94:
                float night = BackroomsRuntimeState.getLevel94NightFactor(world);
                if (night < 0.55F) {
                    burst(world, px, py + 2.0D, pz, EnumParticleTypes.CLOUD, 2, 12.0D, 2.4D, 0.003D);
                }
                if (night > 0.25F) {
                    burst(world, px, py, pz, EnumParticleTypes.PORTAL, 2, 10.0D, 2.0D, 0.02D);
                }
                break;
            case LEVEL_11:
                burst(world, px, py + 1.0D, pz, EnumParticleTypes.PORTAL, 2, 12.0D, 2.5D, 0.03D);
                burst(world, px, py + 1.6D, pz, EnumParticleTypes.END_ROD, 1, 11.0D, 2.2D, 0.004D);
                break;
            default:
                break;
        }
    }

    private static void burst(World world, double px, double py, double pz,
                              EnumParticleTypes type, int count, double radius, double ySpread, double speed) {
        for (int i = 0; i < count; i++) {
            double ox = (RNG.nextDouble() - 0.5D) * 2.0D * radius;
            double oy = (RNG.nextDouble() - 0.5D) * 2.0D * ySpread;
            double oz = (RNG.nextDouble() - 0.5D) * 2.0D * radius;
            double vx = (RNG.nextDouble() - 0.5D) * speed;
            double vy = RNG.nextDouble() * speed;
            double vz = (RNG.nextDouble() - 0.5D) * speed;
            world.spawnParticle(type, px + ox, py + oy, pz + oz, vx, vy, vz);
        }
    }
}
