package com.aaaa0ggmc.legacyroom.client.render.level;

import com.aaaa0ggmc.legacyroom.LegacyRoomConfig;
import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.core.BackroomsRuntimeState;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Fog and a very light screen-space atmosphere layer. All drawing is untextured
 * Tessellator geometry with GL state restored so HUD text and shader overlays stay intact.
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID, value = Side.CLIENT)
public final class BackroomsRenderHandler {

    private BackroomsRenderHandler() {
    }

    @SubscribeEvent
    public static void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (!LegacyRoomConfig.clientRender.enableLevelFog || event.getEntity() == null) {
            return;
        }
        LevelId level = LevelId.fromDimensionId(event.getEntity().dimension);
        if (level == null) {
            return;
        }
        float[] rgb = resolveFog(level, event.getEntity().world, (float) event.getRenderPartialTicks());
        event.setRed(rgb[0]);
        event.setGreen(rgb[1]);
        event.setBlue(rgb[2]);
    }

    @SubscribeEvent
    public static void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (!LegacyRoomConfig.clientRender.enableLevelFog || event.getEntity() == null) {
            return;
        }
        LevelId level = LevelId.fromDimensionId(event.getEntity().dimension);
        if (level == null) {
            return;
        }
        float density = level.getFogDensity();
        if (level == LevelId.LEVEL_1) {
            float blackout = BackroomsRuntimeState.getLevel1BlackoutStrength(event.getEntity().world);
            density = lerp(density, Math.min(0.16F, density * 3.4F), blackout);
        } else if (level == LevelId.LEVEL_2) {
            density = Math.max(density, 0.068F);
        } else if (level == LevelId.LEVEL_94) {
            float night = BackroomsRuntimeState.getLevel94NightFactor(event.getEntity().world);
            density = lerp(density, Math.max(density, 0.055F), night);
        }
        GlStateManager.setFog(GlStateManager.FogMode.EXP2);
        event.setDensity(density);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        if (!LegacyRoomConfig.clientRender.enableAtmosphereOverlay) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.gameSettings.hideGUI) {
            return;
        }
        LevelId level = LevelId.fromDimensionId(mc.player.dimension);
        if (level == null) {
            return;
        }
        float intensity = (float) LegacyRoomConfig.clientRender.overlayIntensity;
        if (intensity <= 0.001F) {
            return;
        }
        drawAtmosphere(mc, level, intensity, event.getPartialTicks());
    }

    private static void drawAtmosphere(Minecraft mc, LevelId level, float intensity, float partialTicks) {
        int width = mc.displayWidth;
        int height = mc.displayHeight;
        if (width <= 0 || height <= 0) {
            return;
        }
        float time = mc.world.getTotalWorldTime() + partialTicks;

        GlStateManager.pushMatrix();
        boolean blend = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_BLEND);
        boolean alpha = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_ALPHA_TEST);
        boolean depth = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
        boolean mask = org.lwjgl.opengl.GL11.glGetBoolean(org.lwjgl.opengl.GL11.GL_DEPTH_WRITEMASK);
        boolean cull = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_CULL_FACE);
        boolean lighting = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_LIGHTING);
        boolean texture = isTextureEnabled();
        try {
            GlStateManager.matrixMode(5889);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0D, width, height, 0.0D, -1.0D, 1.0D);
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();

            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.disableCull();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            switch (level) {
                case LEVEL_0:
                    vignette(width, height, 0.95F, 0.82F, 0.28F, 0.10F * intensity);
                    scanlines(width, height, time, 0.035F * intensity);
                    break;
                case LEVEL_1:
                    float blackout = BackroomsRuntimeState.getLevel1BlackoutStrength(mc.world);
                    vignette(width, height, 0.02F, 0.02F, 0.03F, (0.08F + 0.42F * blackout) * intensity);
                    break;
                case LEVEL_2:
                    vignette(width, height, 0.55F, 0.08F, 0.04F, 0.16F * intensity);
                    break;
                case LEVEL_37:
                    vignette(width, height, 0.90F, 0.98F, 0.98F, 0.10F * intensity);
                    break;
                case LEVEL_4:
                    vignette(width, height, 0.72F, 0.76F, 0.80F, 0.07F * intensity);
                    break;
                case LEVEL_5:
                    vignette(width, height, 0.45F, 0.22F, 0.10F, 0.14F * intensity);
                    break;
                case LEVEL_94:
                    float night = BackroomsRuntimeState.getLevel94NightFactor(mc.world);
                    if (night > 0.02F) {
                        vignette(width, height, 0.22F, 0.08F, 0.32F, 0.18F * night * intensity);
                    }
                    break;
                case LEVEL_11:
                    neonRim(width, height, time, 0.10F * intensity);
                    break;
                default:
                    break;
            }
        } finally {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            GlStateManager.depthMask(mask);
            setFlag(depth, GlStateManager::enableDepth, GlStateManager::disableDepth);
            setFlag(cull, GlStateManager::enableCull, GlStateManager::disableCull);
            setFlag(alpha, GlStateManager::enableAlpha, GlStateManager::disableAlpha);
            setFlag(lighting, GlStateManager::enableLighting, GlStateManager::disableLighting);
            setFlag(texture, GlStateManager::enableTexture2D, GlStateManager::disableTexture2D);
            setFlag(blend, GlStateManager::enableBlend, GlStateManager::disableBlend);
            GlStateManager.popMatrix();
        }
    }

    private static float[] resolveFog(LevelId level, net.minecraft.world.World world, float partialTicks) {
        float r = level.getFogR();
        float g = level.getFogG();
        float b = level.getFogB();
        switch (level) {
            case LEVEL_0:
                float pulse = 0.5F + 0.5F * (float) Math.sin((world.getTotalWorldTime() + partialTicks) * ((float) Math.PI * 2.0F * 60.0F / 20.0F));
                float lift = 0.018F * pulse;
                r = clamp01(r + lift);
                g = clamp01(g + lift * 0.9F);
                b = clamp01(b + lift * 0.2F);
                break;
            case LEVEL_1:
                float blackout = BackroomsRuntimeState.getLevel1BlackoutStrength(world);
                r = lerp(r, 0.035F, blackout);
                g = lerp(g, 0.038F, blackout);
                b = lerp(b, 0.046F, blackout);
                break;
            case LEVEL_2:
                r = 0.42F;
                g = 0.12F;
                b = 0.07F;
                break;
            case LEVEL_37:
                r = 0.65F;
                g = 0.87F;
                b = 0.88F;
                break;
            case LEVEL_4:
                r = 0.72F;
                g = 0.74F;
                b = 0.76F;
                break;
            case LEVEL_5:
                r = 0.48F;
                g = 0.22F;
                b = 0.10F;
                break;
            case LEVEL_94:
                float night = BackroomsRuntimeState.getLevel94NightFactor(world);
                r = lerp(0.62F, 0.07F, night);
                g = lerp(0.78F, 0.03F, night);
                b = lerp(0.98F, 0.12F, night);
                break;
            case LEVEL_11:
                r = 0.10F;
                g = 0.05F;
                b = 0.20F;
                break;
            default:
                break;
        }
        return new float[]{r, g, b};
    }

    private static void vignette(int width, int height, float r, float g, float b, float alpha) {
        if (alpha <= 0.001F) {
            return;
        }
        float bandX = width * 0.16F;
        float bandY = height * 0.18F;
        rect(0.0F, 0.0F, bandX, height, r, g, b, alpha, 0.0F);
        rect(width - bandX, 0.0F, width, height, r, g, b, 0.0F, alpha);
        rect(0.0F, 0.0F, width, bandY, r, g, b, alpha * 0.65F, 0.0F);
        rect(0.0F, height - bandY, width, height, r, g, b, 0.0F, alpha * 0.75F);
    }

    private static void scanlines(int width, int height, float time, float alpha) {
        if (alpha <= 0.001F) {
            return;
        }
        int gap = Math.max(3, height / 90);
        float drift = (time * 0.35F) % gap;
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
        for (float y = -gap + drift; y < height; y += gap) {
            float a = alpha * (0.65F + 0.35F * (0.5F + 0.5F * (float) Math.sin(y * 0.17F + time * 0.4F)));
            buf.pos(0.0D, y, 0.0D).color(0.95F, 0.90F, 0.55F, a).endVertex();
            buf.pos(width, y, 0.0D).color(0.95F, 0.90F, 0.55F, a).endVertex();
            buf.pos(width, y + 1.0F, 0.0D).color(0.95F, 0.90F, 0.55F, a * 0.4F).endVertex();
            buf.pos(0.0D, y + 1.0F, 0.0D).color(0.95F, 0.90F, 0.55F, a * 0.4F).endVertex();
        }
        tess.draw();
    }

    private static void neonRim(int width, int height, float time, float alpha) {
        if (alpha <= 0.001F) {
            return;
        }
        float breathe = 0.5F + 0.5F * (float) Math.sin(time * 0.05F);
        float band = width * 0.08F;
        rect(0.0F, 0.0F, band, height, 0.15F, 0.85F, 0.95F, alpha * (0.7F + 0.3F * breathe), 0.0F);
        rect(width - band, 0.0F, width, height, 0.95F, 0.15F, 0.55F, 0.0F, alpha * (0.55F + 0.45F * (1.0F - breathe)));
    }

    /**
     * Solid or edge-fading quad. Wide strips fade horizontally (leftA at x0, rightA at x1).
     * Tall strips fade vertically so a top vignette dies toward the horizon and a bottom
     * vignette dies toward the center.
     */
    private static void rect(float x0, float y0, float x1, float y1,
                             float r, float g, float b, float leftA, float rightA) {
        boolean tall = (y1 - y0) > (x1 - x0) + 1.0F;
        float topA = leftA;
        float botA = rightA;
        if (tall) {
            boolean upper = y0 <= 1.0F;
            topA = upper ? leftA : 0.0F;
            botA = upper ? 0.0F : leftA;
        }
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
        if (!tall && leftA != rightA) {
            buf.pos(x0, y0, 0.0D).color(r, g, b, leftA).endVertex();
            buf.pos(x1, y0, 0.0D).color(r, g, b, rightA).endVertex();
            buf.pos(x1, y1, 0.0D).color(r, g, b, rightA).endVertex();
            buf.pos(x0, y1, 0.0D).color(r, g, b, leftA).endVertex();
        } else {
            buf.pos(x0, y0, 0.0D).color(r, g, b, topA).endVertex();
            buf.pos(x1, y0, 0.0D).color(r, g, b, topA).endVertex();
            buf.pos(x1, y1, 0.0D).color(r, g, b, botA).endVertex();
            buf.pos(x0, y1, 0.0D).color(r, g, b, botA).endVertex();
        }
        tess.draw();
    }

    private static boolean isTextureEnabled() {
        return org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
    }

    private static void setFlag(boolean enabled, Runnable enable, Runnable disable) {
        if (enabled) {
            enable.run();
        } else {
            disable.run();
        }
    }

    private static float lerp(float a, float b, float t) {
        if (t <= 0.0F) {
            return a;
        }
        if (t >= 1.0F) {
            return b;
        }
        return a + (b - a) * t;
    }

    private static float clamp01(float v) {
        if (v < 0.0F) {
            return 0.0F;
        }
        if (v > 1.0F) {
            return 1.0F;
        }
        return v;
    }

    @SuppressWarnings("unused")
    private static EntityPlayer playerOrNull() {
        return Minecraft.getMinecraft().player;
    }
}
