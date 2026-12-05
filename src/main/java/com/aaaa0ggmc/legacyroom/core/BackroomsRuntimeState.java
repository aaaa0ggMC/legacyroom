package com.aaaa0ggmc.legacyroom.core;

import com.aaaa0ggmc.legacyroom.LegacyRoomConfig;
import net.minecraft.world.World;

/**
 * Shared deterministic runtime environment state (e.g., Level 1 blackout cycle).
 * Deterministic from world total time so client and server stay synchronized without extra packets.
 */
public final class BackroomsRuntimeState {

    private BackroomsRuntimeState() {
    }

    public static boolean isLevel1Blackout(World world) {
        if (world == null) {
            return false;
        }
        int period = Math.max(600, LegacyRoomConfig.gameplay.level1BlackoutPeriodTicks);
        int duration = Math.max(100, Math.min(period - 200, LegacyRoomConfig.gameplay.level1BlackoutDurationTicks));
        long phase = Math.floorMod(world.getTotalWorldTime(), (long) period);
        return phase >= (period - duration);
    }

    /**
     * Smooth 0..1 blackout intensity for client fog / overlay interpolation.
     */
    public static float getLevel1BlackoutStrength(World world) {
        if (world == null) {
            return 0.0f;
        }
        int period = Math.max(600, LegacyRoomConfig.gameplay.level1BlackoutPeriodTicks);
        int duration = Math.max(100, Math.min(period - 200, LegacyRoomConfig.gameplay.level1BlackoutDurationTicks));
        long phase = Math.floorMod(world.getTotalWorldTime(), (long) period);
        long start = period - duration;
        if (phase < start) {
            return 0.0f;
        }
        long elapsed = phase - start;
        long remaining = period - phase;
        float fade = 40.0f;
        if (elapsed < fade) {
            return elapsed / fade;
        }
        if (remaining < fade) {
            return remaining / fade;
        }
        return 1.0f;
    }

    /**
     * Level 94 has a stark surreal day/night split. Returns 0.0 in bright pastel day, 1.0 in eerie night.
     */
    public static float getLevel94NightFactor(World world) {
        if (world == null) {
            return 0.0f;
        }
        long tod = world.getWorldTime() % 24000L;
        if (tod < 11500L) {
            return 0.0f;
        }
        if (tod < 13000L) {
            return (tod - 11500L) / 1500.0f;
        }
        if (tod < 22500L) {
            return 1.0f;
        }
        return 1.0f - (tod - 22500L) / 1500.0f;
    }
}
