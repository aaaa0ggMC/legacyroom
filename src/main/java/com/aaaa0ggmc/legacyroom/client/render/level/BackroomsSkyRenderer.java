package com.aaaa0ggmc.legacyroom.client.render.level;

import com.aaaa0ggmc.legacyroom.core.BackroomsRuntimeState;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.world.provider.WorldProviderBackroomsBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Custom sky / cloud renderer for every Backrooms level.
 * Pure Tessellator + GlStateManager geometry so OptiFine / Complementary Unbound
 * and Cleanroom + Actinium can still replace the world shader pipeline.
 */
@SideOnly(Side.CLIENT)
public class BackroomsSkyRenderer extends IRenderHandler {

    private static final float VOID_RADIUS = 100.0F;
    private static final int DOME_SLICES = 16;
    private static final int DOME_STACKS = 8;

    private final LevelId level;
    private final boolean clouds;

    public BackroomsSkyRenderer(LevelId level) {
        this(level, false);
    }

    private BackroomsSkyRenderer(LevelId level, boolean clouds) {
        this.level = level == null ? LevelId.LEVEL_0 : level;
        this.clouds = clouds;
    }

    /**
     * Installs per-level sky and cloud factories. Indoor levels get a no-op cloud
     * renderer so vanilla clouds never bleed through sealed ceilings.
     */
    public static void attachToWorldProviders() {
        WorldProviderBackroomsBase.skyRendererFactory = BackroomsSkyRenderer::new;
        WorldProviderBackroomsBase.cloudRendererFactory = id -> new BackroomsSkyRenderer(id, true);
    }

    @Override
    public void render(float partialTicks, WorldClient world, Minecraft mc) {
        if (world == null || mc == null) {
            return;
        }
        if (clouds) {
            // Intentionally empty: prevents the vanilla cloud pass from drawing indoors
            // and keeps outdoor levels free of overworld cloud sheets.
            return;
        }

        GlStateManager.pushMatrix();
        boolean blend = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_BLEND);
        boolean alpha = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_ALPHA_TEST);
        boolean depth = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
        boolean mask = org.lwjgl.opengl.GL11.glGetBoolean(org.lwjgl.opengl.GL11.GL_DEPTH_WRITEMASK);
        boolean cull = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_CULL_FACE);
        boolean fog = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_FOG);
        boolean lighting = org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_LIGHTING);
        boolean texture = isTextureEnabled();
        try {
            GlStateManager.disableTexture2D();
            GlStateManager.disableFog();
            GlStateManager.disableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO);
            GlStateManager.depthMask(false);
            GlStateManager.disableDepth();
            GlStateManager.disableCull();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            switch (level) {
                case LEVEL_37:
                    renderPoolroomsSky(world, partialTicks);
                    break;
                case LEVEL_4:
                    renderOfficeOvercastSky(world, partialTicks);
                    break;
                case LEVEL_94:
                    renderMotionSky(world, partialTicks);
                    break;
                case LEVEL_11:
                    renderNeonCitySky(world, partialTicks);
                    break;
                case LEVEL_0:
                case LEVEL_1:
                case LEVEL_2:
                case LEVEL_5:
                default:
                    renderSealedVoid(world, partialTicks);
                    break;
            }
        } finally {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.depthMask(mask);
            setFlag(depth, GlStateManager::enableDepth, GlStateManager::disableDepth);
            setFlag(cull, GlStateManager::enableCull, GlStateManager::disableCull);
            setFlag(alpha, GlStateManager::enableAlpha, GlStateManager::disableAlpha);
            setFlag(fog, GlStateManager::enableFog, GlStateManager::disableFog);
            setFlag(lighting, GlStateManager::enableLighting, GlStateManager::disableLighting);
            setFlag(texture, GlStateManager::enableTexture2D, GlStateManager::disableTexture2D);
            setFlag(blend, GlStateManager::enableBlend, GlStateManager::disableBlend);
            GlStateManager.popMatrix();
        }
    }

    private void renderSealedVoid(WorldClient world, float partialTicks) {
        float[] rgb = fogRgb(world, partialTicks);
        drawHemisphere(rgb[0], rgb[1], rgb[2], 1.0F, rgb[0], rgb[1], rgb[2], 1.0F);
    }

    private void renderOfficeOvercastSky(WorldClient world, float partialTicks) {
        float pulse = 0.5F + 0.5F * (float) Math.sin((world.getTotalWorldTime() + partialTicks) * 0.008F);
        float topR = lerp(0.42F, 0.48F, pulse);
        float topG = lerp(0.46F, 0.52F, pulse);
        float topB = lerp(0.50F, 0.56F, pulse);
        drawHemisphere(topR, topG, topB, 1.0F, 0.64F, 0.68F, 0.72F, 1.0F);
    }

    private void renderPoolroomsSky(WorldClient world, float partialTicks) {
        float pulse = 0.5F + 0.5F * (float) Math.sin((world.getTotalWorldTime() + partialTicks) * 0.012F);
        float topR = lerp(0.62F, 0.68F, pulse);
        float topG = lerp(0.84F, 0.89F, pulse);
        float topB = lerp(0.86F, 0.90F, pulse);
        drawHemisphere(topR, topG, topB, 1.0F, 0.910F, 0.984F, 0.984F, 1.0F);
    }

    private void renderMotionSky(WorldClient world, float partialTicks) {
        float night = BackroomsRuntimeState.getLevel94NightFactor(world);
        float time = world.getTotalWorldTime() + partialTicks;
        float dayR = 0.486F;
        float dayG = 0.784F;
        float dayB = 1.0F;
        float dayHr = 0.851F;
        float dayHg = 0.941F;
        float dayHb = 1.0F;
        float nightR = 0.063F;
        float nightG = 0.031F;
        float nightB = 0.125F;
        float topR = lerp(dayR, nightR, night);
        float topG = lerp(dayG, nightG, night);
        float topB = lerp(dayB, nightB, night);
        float horR = lerp(dayHr, 0.10F, night);
        float horG = lerp(dayHg, 0.04F, night);
        float horB = lerp(dayHb, 0.16F, night);
        drawHemisphere(topR, topG, topB, 1.0F, horR, horG, horB, 1.0F);

        if (night < 0.92F) {
            float sunA = (1.0F - night) * 0.92F;
            GlStateManager.pushMatrix();
            GlStateManager.rotate(-18.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-28.0F, 1.0F, 0.0F, 0.0F);
            drawDisc(0.0F, 0.0F, -VOID_RADIUS * 0.72F, 11.5F, 1.0F, 0.97F, 0.90F, sunA, 28);
            GlStateManager.popMatrix();
            drawCastleSilhouette(0.22F * (1.0F - night));
        }
        if (night > 0.04F) {
            float ringA = 0.18F + 0.42F * night;
            float wobble = (float) Math.sin(time * 0.02F) * 1.6F;
            GlStateManager.pushMatrix();
            GlStateManager.rotate(wobble, 0.0F, 0.0F, 1.0F);
            drawRing(0.0F, VOID_RADIUS * 0.62F, -18.0F, 16.0F, 20.5F, 0.86F, 0.84F, 0.90F, ringA, 40);
            GlStateManager.popMatrix();
        }
    }

    private void renderNeonCitySky(WorldClient world, float partialTicks) {
        float time = world.getTotalWorldTime() + partialTicks;
        float breathe = 0.5F + 0.5F * (float) Math.sin(time * 0.035F);
        float horR = lerp(0.55F, 0.12F, breathe);
        float horG = lerp(0.08F, 0.62F, breathe);
        float horB = lerp(0.42F, 0.78F, breathe);
        drawHemisphere(0.043F, 0.031F, 0.102F, 1.0F, horR, horG, horB, 1.0F);
        drawSkyline(time);
        drawNeonStars(time);
    }

    private float[] fogRgb(WorldClient world, float partialTicks) {
        float r = level.getFogR();
        float g = level.getFogG();
        float b = level.getFogB();
        if (level == LevelId.LEVEL_0) {
            float pulse = 0.5F + 0.5F * (float) Math.sin((world.getTotalWorldTime() + partialTicks) * ((float) Math.PI * 2.0F * 60.0F / 20.0F));
            float lift = 0.015F * pulse;
            r = clamp01(r + lift);
            g = clamp01(g + lift * 0.85F);
            b = clamp01(b + lift * 0.25F);
        } else if (level == LevelId.LEVEL_1) {
            float strength = BackroomsRuntimeState.getLevel1BlackoutStrength(world);
            r = lerp(r, 0.035F, strength);
            g = lerp(g, 0.038F, strength);
            b = lerp(b, 0.045F, strength);
        }
        return new float[]{r, g, b};
    }

    private void drawHemisphere(float topR, float topG, float topB, float topA,
                                float horR, float horG, float horB, float horA) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
        for (int stack = 0; stack < DOME_STACKS; stack++) {
            float v0 = stack / (float) DOME_STACKS;
            float v1 = (stack + 1) / (float) DOME_STACKS;
            float p0 = (float) (Math.PI * 0.5D * v0);
            float p1 = (float) (Math.PI * 0.5D * v1);
            float y0 = (float) Math.cos(p0) * VOID_RADIUS;
            float y1 = (float) Math.cos(p1) * VOID_RADIUS;
            float r0 = (float) Math.sin(p0) * VOID_RADIUS;
            float r1 = (float) Math.sin(p1) * VOID_RADIUS;
            float cr0 = lerp(topR, horR, v0);
            float cg0 = lerp(topG, horG, v0);
            float cb0 = lerp(topB, horB, v0);
            float ca0 = lerp(topA, horA, v0);
            float cr1 = lerp(topR, horR, v1);
            float cg1 = lerp(topG, horG, v1);
            float cb1 = lerp(topB, horB, v1);
            float ca1 = lerp(topA, horA, v1);
            for (int slice = 0; slice < DOME_SLICES; slice++) {
                float u0 = slice / (float) DOME_SLICES;
                float u1 = (slice + 1) / (float) DOME_SLICES;
                float a0 = (float) (Math.PI * 2.0D * u0);
                float a1 = (float) (Math.PI * 2.0D * u1);
                float x00 = (float) Math.cos(a0) * r0;
                float z00 = (float) Math.sin(a0) * r0;
                float x10 = (float) Math.cos(a1) * r0;
                float z10 = (float) Math.sin(a1) * r0;
                float x01 = (float) Math.cos(a0) * r1;
                float z01 = (float) Math.sin(a0) * r1;
                float x11 = (float) Math.cos(a1) * r1;
                float z11 = (float) Math.sin(a1) * r1;
                vertex(buf, x00, y0, z00, cr0, cg0, cb0, ca0);
                vertex(buf, x10, y0, z10, cr0, cg0, cb0, ca0);
                vertex(buf, x11, y1, z11, cr1, cg1, cb1, ca1);
                vertex(buf, x01, y1, z01, cr1, cg1, cb1, ca1);
            }
        }
        tess.draw();
    }

    private void drawCastleSilhouette(float alpha) {
        if (alpha <= 0.01F) {
            return;
        }
        float y = 28.0F;
        float z = -VOID_RADIUS * 0.86F;
        quad(-18.0F, y, z, -14.0F, y + 16.0F, z - 0.4F, 0.96F, 0.97F, 1.0F, alpha);
        quad(-13.2F, y, z, -9.4F, y + 22.0F, z - 0.4F, 0.96F, 0.97F, 1.0F, alpha);
        quad(-8.6F, y, z, 8.6F, y + 12.0F, z - 0.4F, 0.96F, 0.97F, 1.0F, alpha);
        quad(9.4F, y, z, 13.2F, y + 20.0F, z - 0.4F, 0.96F, 0.97F, 1.0F, alpha);
        quad(14.0F, y, z, 18.0F, y + 15.0F, z - 0.4F, 0.96F, 0.97F, 1.0F, alpha);
        quad(-4.2F, y + 12.0F, z, 4.2F, y + 26.0F, z - 0.4F, 0.98F, 0.99F, 1.0F, alpha);
        tri(-4.2F, y + 26.0F, 0.0F, y + 34.0F, 4.2F, y + 26.0F, z - 0.5F, 1.0F, 1.0F, 1.0F, alpha * 0.9F);
        tri(-13.2F, y + 22.0F, -11.3F, y + 27.0F, -9.4F, y + 22.0F, z - 0.5F, 1.0F, 1.0F, 1.0F, alpha * 0.85F);
        tri(9.4F, y + 20.0F, 11.3F, y + 25.0F, 13.2F, y + 20.0F, z - 0.5F, 1.0F, 1.0F, 1.0F, alpha * 0.85F);
    }

    private void drawSkyline(float time) {
        float z = -VOID_RADIUS * 0.9F;
        float base = -6.0F;
        int buildings = 28;
        for (int i = 0; i < buildings; i++) {
            float n = hash(i * 17 + 3);
            float n2 = hash(i * 31 + 9);
            float x0 = -46.0F + i * (92.0F / buildings);
            float width = 1.6F + n * 1.8F;
            float height = 8.0F + n2 * 22.0F;
            float shade = 0.015F + n * 0.03F;
            quad(x0, base, z, x0 + width, base + height, z - 0.3F, shade, shade * 0.7F, shade + 0.02F, 0.92F);
            if (n > 0.62F) {
                float win = 0.35F + 0.65F * (0.5F + 0.5F * (float) Math.sin(time * 0.08F + i));
                float wr = n > 0.82F ? 0.95F : 0.15F;
                float wg = n > 0.82F ? 0.15F : 0.85F;
                float wb = n > 0.82F ? 0.55F : 0.95F;
                quad(x0 + width * 0.35F, base + height * 0.72F, z - 0.35F,
                        x0 + width * 0.65F, base + height * 0.82F, z - 0.55F,
                        wr, wg, wb, 0.35F * win);
            }
        }
    }

    private void drawNeonStars(float time) {
        int stars = 36;
        for (int i = 0; i < stars; i++) {
            float a = hash(i * 13 + 1) * ((float) Math.PI * 2.0F);
            float elev = 0.15F + hash(i * 19 + 7) * 0.75F;
            float radius = VOID_RADIUS * (0.55F + hash(i * 23 + 4) * 0.35F);
            float y = (float) Math.sin(elev * Math.PI * 0.5D) * radius * 0.85F;
            float ring = (float) Math.cos(elev * Math.PI * 0.5D) * radius;
            float x = (float) Math.cos(a) * ring;
            float z = (float) Math.sin(a) * ring;
            float twinkle = 0.25F + 0.75F * (0.5F + 0.5F * (float) Math.sin(time * (0.12F + hash(i) * 0.2F) + i));
            if (twinkle < 0.38F) {
                continue;
            }
            boolean magenta = hash(i * 7 + 2) > 0.5F;
            float r = magenta ? 0.95F : 0.25F;
            float g = magenta ? 0.18F : 0.90F;
            float b = magenta ? 0.62F : 1.0F;
            float size = 0.35F + hash(i * 11) * 0.45F;
            drawDisc(x, y, z, size, r, g, b, 0.55F * twinkle, 6);
        }
    }

    private static void drawDisc(float cx, float cy, float cz, float radius,
                                 float r, float g, float b, float a, int segments) {
        if (a <= 0.01F) {
            return;
        }
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(6, DefaultVertexFormats.POSITION_COLOR);
        vertex(buf, cx, cy, cz, r, g, b, a);
        int segs = Math.max(6, segments);
        for (int i = 0; i <= segs; i++) {
            double ang = Math.PI * 2.0D * i / segs;
            float x = cx + (float) Math.cos(ang) * radius;
            float y = cy + (float) Math.sin(ang) * radius;
            vertex(buf, x, y, cz, r, g, b, a * 0.15F);
        }
        tess.draw();
    }

    private static void drawRing(float cx, float cy, float cz, float inner, float outer,
                                 float r, float g, float b, float a, int segments) {
        if (a <= 0.01F) {
            return;
        }
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
        int segs = Math.max(8, segments);
        for (int i = 0; i < segs; i++) {
            double a0 = Math.PI * 2.0D * i / segs;
            double a1 = Math.PI * 2.0D * (i + 1) / segs;
            float c0 = (float) Math.cos(a0);
            float s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1);
            float s1 = (float) Math.sin(a1);
            vertex(buf, cx + c0 * inner, cy + s0 * inner, cz, r, g, b, a * 0.35F);
            vertex(buf, cx + c1 * inner, cy + s1 * inner, cz, r, g, b, a * 0.35F);
            vertex(buf, cx + c1 * outer, cy + s1 * outer, cz, r, g, b, a);
            vertex(buf, cx + c0 * outer, cy + s0 * outer, cz, r, g, b, a);
        }
        tess.draw();
    }

    private static void quad(float x0, float y0, float z0, float x1, float y1, float z1,
                             float r, float g, float b, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_COLOR);
        float zNear = Math.max(z0, z1);
        float zFar = Math.min(z0, z1);
        vertex(buf, x0, y0, zNear, r, g, b, a);
        vertex(buf, x1, y0, zNear, r, g, b, a);
        vertex(buf, x1, y1, zFar, r, g, b, a);
        vertex(buf, x0, y1, zFar, r, g, b, a);
        tess.draw();
    }

    private static void tri(float x0, float y0, float x1, float y1, float x2, float y2, float z,
                            float r, float g, float b, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(4, DefaultVertexFormats.POSITION_COLOR);
        vertex(buf, x0, y0, z, r, g, b, a);
        vertex(buf, x1, y1, z, r, g, b, a);
        vertex(buf, x2, y2, z, r, g, b, a);
        tess.draw();
    }

    private static void vertex(BufferBuilder buf, float x, float y, float z, float r, float g, float b, float a) {
        buf.pos(x, y, z).color(r, g, b, a).endVertex();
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

    private static float hash(int n) {
        int x = n * 1103515245 + 12345;
        return ((x >>> 8) & 0xFFFF) / 65535.0F;
    }
}
