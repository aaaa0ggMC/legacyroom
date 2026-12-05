package com.aaaa0ggmc.legacyroom.gameplay;

import com.aaaa0ggmc.legacyroom.LegacyRoomConfig;
import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.core.BackroomsTeleporter;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.Random;

@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID)
public final class NoclipHandler {

    private static final Random RAND = new Random();

    private NoclipHandler() {
    }

    @SubscribeEvent
    public static void onSuffocation(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();
        if (player.world.isRemote || player.dimension != 0) {
            return;
        }
        if (event.getSource() != DamageSource.IN_WALL) {
            return;
        }
        if (BackroomsTeleporter.isOnNoclipCooldown(player)) {
            return;
        }
        if (RAND.nextDouble() >= LegacyRoomConfig.gameplay.suffocationNoclipChance) {
            return;
        }
        event.setCanceled(true);
        BackroomsTeleporter.setNoclipCooldown(player, LegacyRoomConfig.gameplay.noclipCooldownTicks);
        player.world.playSound(null, player.posX, player.posY, player.posZ,
                ModSounds.NOCLIP_WHOOSH, SoundCategory.PLAYERS, 0.9f, 0.75f);
        BackroomsTeleporter.sendToLevel(player, LevelId.LEVEL_0);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!LegacyRoomConfig.gameplay.respawnInOverworld) {
            return;
        }
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        if (player.world.isRemote || !LevelId.isBackrooms(player.dimension)) {
            return;
        }
        BackroomsTeleporter.returnToOverworld(player);
    }
}
