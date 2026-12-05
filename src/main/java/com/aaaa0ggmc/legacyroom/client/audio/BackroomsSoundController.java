package com.aaaa0ggmc.legacyroom.client.audio;

import com.aaaa0ggmc.legacyroom.LegacyRoomConfig;
import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Loops a non-attenuated ambient bed that follows the player and crossfades when the level changes.
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID, value = Side.CLIENT)
public final class BackroomsSoundController {

    private static LevelAmbientSound current;
    private static LevelId currentLevel;

    private BackroomsSoundController() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            stopCurrent();
            return;
        }
        if (!LegacyRoomConfig.clientRender.enableAmbientAudio) {
            stopCurrent();
            return;
        }
        LevelId level = LevelId.fromDimensionId(mc.player.dimension);
        if (level == null) {
            stopCurrent();
            return;
        }
        if (current != null && currentLevel == level && !current.isDonePlaying()) {
            return;
        }
        stopCurrent();
        SoundEvent sound = soundFor(level);
        if (sound == null) {
            return;
        }
        currentLevel = level;
        current = new LevelAmbientSound(mc.player, sound, (float) LegacyRoomConfig.clientRender.ambientVolume);
        mc.getSoundHandler().playSound(current);
    }

    private static void stopCurrent() {
        if (current != null) {
            current.requestStop();
            current = null;
        }
        currentLevel = null;
    }

    private static SoundEvent soundFor(LevelId level) {
        switch (level) {
            case LEVEL_0: return ModSounds.AMBIENT_LEVEL_0;
            case LEVEL_1: return ModSounds.AMBIENT_LEVEL_1;
            case LEVEL_2: return ModSounds.AMBIENT_LEVEL_2;
            case LEVEL_37: return ModSounds.AMBIENT_LEVEL_37;
            case LEVEL_4: return ModSounds.AMBIENT_LEVEL_4;
            case LEVEL_5: return ModSounds.AMBIENT_LEVEL_5;
            case LEVEL_94: return ModSounds.AMBIENT_LEVEL_94;
            case LEVEL_11: return ModSounds.AMBIENT_LEVEL_11;
            default: return null;
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class LevelAmbientSound extends MovingSound {

        private final EntityPlayer player;
        private boolean stopping;

        public LevelAmbientSound(EntityPlayer player, SoundEvent sound, float volume) {
            super(sound, SoundCategory.AMBIENT);
            this.player = player;
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = volume;
            this.pitch = 1.0F;
            this.attenuationType = ISound.AttenuationType.NONE;
            this.xPosF = (float) player.posX;
            this.yPosF = (float) player.posY;
            this.zPosF = (float) player.posZ;
        }

        public void requestStop() {
            this.stopping = true;
        }

        @Override
        public void update() {
            if (player == null || player.isDead || stopping) {
                this.donePlaying = true;
                return;
            }
            LevelId level = LevelId.fromDimensionId(player.dimension);
            if (level == null || !LegacyRoomConfig.clientRender.enableAmbientAudio) {
                this.donePlaying = true;
                return;
            }
            this.xPosF = (float) player.posX;
            this.yPosF = (float) player.posY;
            this.zPosF = (float) player.posZ;
            float target = (float) LegacyRoomConfig.clientRender.ambientVolume;
            if (this.volume < target) {
                this.volume = Math.min(target, this.volume + 0.02F);
            } else if (this.volume > target) {
                this.volume = Math.max(target, this.volume - 0.02F);
            }
        }
    }
}
