package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 1 Hound: a low, arched crawler with a hanging veil of hair and four double-jointed limbs.
 */
public class ModelHound extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer spineArch;
    private final ModelRenderer ribFlank;
    private final ModelRenderer neck;
    private final ModelRenderer skull;
    private final ModelRenderer hairLeft;
    private final ModelRenderer hairCenter;
    private final ModelRenderer hairRight;
    private final ModelRenderer foreUpperL;
    private final ModelRenderer foreLowerL;
    private final ModelRenderer foreUpperR;
    private final ModelRenderer foreLowerR;
    private final ModelRenderer hindUpperL;
    private final ModelRenderer hindLowerL;
    private final ModelRenderer hindUpperR;
    private final ModelRenderer hindLowerR;

    public ModelHound() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.body = new ModelRenderer(this, 0, 18);
        this.body.addBox(-3.5F, -3.0F, -7.0F, 7, 5, 14, 0.0F);
        this.body.setRotationPoint(0.0F, 16.5F, 1.0F);

        this.spineArch = new ModelRenderer(this, 0, 38);
        this.spineArch.addBox(-1.5F, -2.0F, -6.0F, 3, 2, 12, 0.0F);
        this.spineArch.setRotationPoint(0.0F, -2.6F, 0.0F);
        this.body.addChild(this.spineArch);

        this.ribFlank = new ModelRenderer(this, 30, 38);
        this.ribFlank.addBox(-4.0F, -1.5F, -4.0F, 8, 3, 8, 0.0F);
        this.ribFlank.setRotationPoint(0.0F, 0.4F, 1.0F);
        this.body.addChild(this.ribFlank);

        this.neck = new ModelRenderer(this, 28, 0);
        this.neck.addBox(-2.0F, -2.0F, -4.0F, 4, 4, 4, 0.0F);
        this.neck.setRotationPoint(0.0F, -1.0F, -6.5F);
        this.body.addChild(this.neck);

        this.skull = new ModelRenderer(this, 0, 0);
        this.skull.addBox(-2.5F, -2.5F, -5.0F, 5, 4, 5, 0.0F);
        this.skull.setRotationPoint(0.0F, 0.2F, -3.2F);
        this.neck.addChild(this.skull);

        this.hairLeft = new ModelRenderer(this, 44, 0);
        this.hairLeft.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.hairLeft.setRotationPoint(-1.8F, 0.6F, -1.0F);
        this.skull.addChild(this.hairLeft);

        this.hairCenter = new ModelRenderer(this, 52, 0);
        this.hairCenter.addBox(-1.0F, 0.0F, -1.0F, 2, 10, 2, 0.0F);
        this.hairCenter.setRotationPoint(0.2F, 0.4F, -2.2F);
        this.skull.addChild(this.hairCenter);

        this.hairRight = new ModelRenderer(this, 44, 12);
        this.hairRight.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        this.hairRight.setRotationPoint(1.8F, 0.8F, -0.6F);
        this.skull.addChild(this.hairRight);

        this.foreUpperL = new ModelRenderer(this, 0, 52);
        this.foreUpperL.addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2, 0.0F);
        this.foreUpperL.setRotationPoint(2.6F, 0.6F, -5.0F);
        this.body.addChild(this.foreUpperL);

        this.foreLowerL = new ModelRenderer(this, 8, 52);
        this.foreLowerL.addBox(-0.8F, 0.0F, -0.8F, 2, 5, 2, 0.0F);
        this.foreLowerL.setRotationPoint(0.0F, 4.6F, 0.2F);
        this.foreUpperL.addChild(this.foreLowerL);

        this.foreUpperR = new ModelRenderer(this, 16, 52);
        this.foreUpperR.addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2, 0.0F);
        this.foreUpperR.setRotationPoint(-2.6F, 0.6F, -5.0F);
        this.body.addChild(this.foreUpperR);

        this.foreLowerR = new ModelRenderer(this, 24, 52);
        this.foreLowerR.addBox(-1.2F, 0.0F, -0.8F, 2, 5, 2, 0.0F);
        this.foreLowerR.setRotationPoint(0.0F, 4.6F, 0.2F);
        this.foreUpperR.addChild(this.foreLowerR);

        this.hindUpperL = new ModelRenderer(this, 32, 52);
        this.hindUpperL.addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2, 0.0F);
        this.hindUpperL.setRotationPoint(2.4F, 0.4F, 5.2F);
        this.body.addChild(this.hindUpperL);

        this.hindLowerL = new ModelRenderer(this, 40, 52);
        this.hindLowerL.addBox(-0.8F, 0.0F, -0.8F, 2, 5, 2, 0.0F);
        this.hindLowerL.setRotationPoint(0.0F, 4.5F, -0.2F);
        this.hindUpperL.addChild(this.hindLowerL);

        this.hindUpperR = new ModelRenderer(this, 48, 52);
        this.hindUpperR.addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2, 0.0F);
        this.hindUpperR.setRotationPoint(-2.4F, 0.4F, 5.2F);
        this.body.addChild(this.hindUpperR);

        this.hindLowerR = new ModelRenderer(this, 56, 52);
        this.hindLowerR.addBox(-1.2F, 0.0F, -0.8F, 2, 5, 2, 0.0F);
        this.hindLowerR.setRotationPoint(0.0F, 4.5F, -0.2F);
        this.hindUpperR.addChild(this.hindLowerR);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.body.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float crawl = MathHelper.cos(limbSwing * 1.35F) * 0.9F * limbSwingAmount;
        float opposite = MathHelper.cos(limbSwing * 1.35F + (float) Math.PI) * 0.9F * limbSwingAmount;

        this.body.rotateAngleX = 0.12F + MathHelper.sin(ageInTicks * 0.25F) * 0.03F;
        this.spineArch.rotateAngleX = -0.18F;
        this.neck.rotateAngleX = -0.25F + headPitch * 0.012F;
        this.skull.rotateAngleY = netHeadYaw * 0.012F;
        this.skull.rotateAngleX = headPitch * 0.01F;

        float hairSway = MathHelper.sin(ageInTicks * 0.18F) * 0.12F;
        this.hairLeft.rotateAngleX = 0.35F + hairSway;
        this.hairCenter.rotateAngleX = 0.55F + hairSway * 0.6F;
        this.hairRight.rotateAngleX = 0.28F - hairSway;

        this.foreUpperL.rotateAngleX = crawl;
        this.foreLowerL.rotateAngleX = Math.max(0.15F, -crawl * 0.7F);
        this.hindUpperR.rotateAngleX = crawl * 0.85F;
        this.hindLowerR.rotateAngleX = Math.max(0.1F, -crawl * 0.55F);

        this.foreUpperR.rotateAngleX = opposite;
        this.foreLowerR.rotateAngleX = Math.max(0.15F, -opposite * 0.7F);
        this.hindUpperL.rotateAngleX = opposite * 0.85F;
        this.hindLowerL.rotateAngleX = Math.max(0.1F, -opposite * 0.55F);
    }
}
