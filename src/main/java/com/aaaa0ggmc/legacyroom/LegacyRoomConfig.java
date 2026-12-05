package com.aaaa0ggmc.legacyroom;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = LegacyRoomMod.MODID, name = LegacyRoomMod.MODID)
public final class LegacyRoomConfig {

    @Config.Comment("Dimension IDs for the 8 Backrooms levels. Change only if conflicting with another mod.")
    public static final Dimensions dimensions = new Dimensions();

    @Config.Comment("Gameplay and no-clip settings.")
    public static final Gameplay gameplay = new Gameplay();

    @Config.Comment("Client-side atmosphere and shader-friendly rendering settings.")
    public static final ClientRender clientRender = new ClientRender();

    public static final class Dimensions {
        @Config.RequiresMcRestart
        public int level0Lobby = 1700;

        @Config.RequiresMcRestart
        public int level1Habitable = 1701;

        @Config.RequiresMcRestart
        public int level2Pipes = 1702;

        @Config.RequiresMcRestart
        public int level37Poolrooms = 1703;

        @Config.RequiresMcRestart
        public int level4Office = 1704;

        @Config.RequiresMcRestart
        public int level5Hotel = 1705;

        @Config.RequiresMcRestart
        public int level94Motion = 1706;

        @Config.RequiresMcRestart
        public int level11NeonCity = 1707;
    }

    public static final class Gameplay {
        @Config.Comment("Chance (0.0 - 1.0) to no-clip into Level 0 when taking wall suffocation damage in the Overworld.")
        @Config.RangeDouble(min = 0.0, max = 1.0)
        public double suffocationNoclipChance = 0.14;

        @Config.Comment("Cooldown in ticks between automatic suffocation no-clip triggers.")
        @Config.RangeInt(min = 20, max = 72000)
        public int noclipCooldownTicks = 600;

        @Config.Comment("Generate rare glitch seams underground in the Overworld.")
        public boolean generateOverworldSeams = true;

        @Config.Comment("Ticks between Level 1 blackout cycles.")
        @Config.RangeInt(min = 600, max = 72000)
        public int level1BlackoutPeriodTicks = 3600;

        @Config.Comment("Duration in ticks of each Level 1 blackout.")
        @Config.RangeInt(min = 100, max = 6000)
        public int level1BlackoutDurationTicks = 400;

        @Config.Comment("Respawn players back in the Overworld if they die inside any Backrooms level.")
        public boolean respawnInOverworld = true;
    }

    public static final class ClientRender {
        @Config.Comment("Enable subtle screen-space atmosphere overlay (VHS scanlines, vignette, mist). Safe to disable if using heavy shaders.")
        public boolean enableAtmosphereOverlay = true;

        @Config.Comment("Overall opacity multiplier for the screen-space atmosphere overlay.")
        @Config.RangeDouble(min = 0.0, max = 1.5)
        public double overlayIntensity = 0.75;

        @Config.Comment("Enable custom fog color and density per Backrooms level.")
        public boolean enableLevelFog = true;

        @Config.Comment("Enable looping ambient soundscapes in Backrooms levels.")
        public boolean enableAmbientAudio = true;

        @Config.Comment("Ambient soundscape volume multiplier.")
        @Config.RangeDouble(min = 0.0, max = 1.0)
        public double ambientVolume = 0.55;
    }

    @Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID)
    public static final class SyncHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (LegacyRoomMod.MODID.equals(event.getModID())) {
                ConfigManager.sync(LegacyRoomMod.MODID, Config.Type.INSTANCE);
            }
        }
    }
}
