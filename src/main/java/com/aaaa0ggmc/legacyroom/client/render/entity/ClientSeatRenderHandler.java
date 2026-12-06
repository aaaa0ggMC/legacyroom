package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.entity.EntityPoolSeat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Pure Forge event-based reclining pose renderer when a player lounges on a 2-block Pool Lounger.
 * Zero rendering Mixins (complies with AGENTS.md Rule #10, works on Forge + Cleanroom + Shaders).
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID, value = Side.CLIENT)
public final class ClientSeatRenderHandler {

    private static boolean pushedRecline = false;

    private ClientSeatRenderHandler() {
    }

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        pushedRecline = false;
        EntityPlayer player = event.getEntityPlayer();
        Entity riding = player.getRidingEntity();
        if (!(riding instanceof EntityPoolSeat)) {
            return;
        }
        EntityPoolSeat seat = (EntityPoolSeat) riding;
        if (!seat.isReclining()) {
            return;
        }
        float yaw = seat.getSeatYaw();
        GlStateManager.pushMatrix();
        pushedRecline = true;
        // Translate to player's rendered root, rotate along lounger yaw, tilt back -72 deg onto the cushion
        GlStateManager.translate(event.getX(), event.getY() + 0.32D, event.getZ());
        GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-72.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0.0D, -0.58D, 0.14D);
        GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-event.getX(), -event.getY(), -event.getZ());
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        if (pushedRecline) {
            GlStateManager.popMatrix();
            pushedRecline = false;
        }
    }
}
