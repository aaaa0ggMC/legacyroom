package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 0 Bacteria: a too-tall, too-thin humanoid with a kinked spine, a lopsided head ring,
 * barbed shoulders and double-jointed limbs that twitch out of phase while walking.
 */
public class ModelBacteria extends ModelBase {

    private final ModelRenderer root;
    private final ModelRenderer torsoLower;
    private final ModelRenderer torsoUpper;
    private final ModelRenderer shoulderSpikeL;
    private final ModelRenderer shoulderSpikeR;
    private final ModelRenderer neck;
    private final ModelRenderer head;
    private final ModelRenderer headRing;
    private final ModelRenderer armUpperL;
    private final ModelRenderer armLowerL;
    private final ModelRenderer armUpperR;
    private final ModelRenderer armLowerR;
    private final ModelRenderer legUpperL;
    private final ModelRenderer legLowerL;
    private final ModelRenderer legUpperR;
    private final ModelRenderer legLowerR;

    public ModelBacteria() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.root = new ModelRenderer(this);
        this.root.setRotationPoint(0.0F, 24.0F, 0.0F);

        this.torsoLower = new ModelRenderer(this, 0, 20);
        this.torsoLower.addBox(-2.0F, -10.0F, -1.5F, 4, 10, 3, 0.0F);
        this.torsoLower.setRotationPoint(0.4F, -22.0F, 0.2F);
        this.root.addChild(this.torsoLower);

        this.torsoUpper = new ModelRenderer(this, 0, 8);
        this.torsoUpper.addBox(-2.5F, -9.0F, -2.0F, 5, 9, 4, 0.0F);
        this.torsoUpper.setRotationPoint(-0.6F, -9.5F, 0.4F);
        this.torsoLower.addChild(this.torsoUpper);

        this.shoulderSpikeL = new ModelRenderer(this, 40, 0);
        this.shoulderSpikeL.addBox(0.0F, -1.0F, -0.5F, 5, 2, 1, 0.0F);
        this.shoulderSpikeL.setRotationPoint(2.2F, -7.5F, 0.0F);
        this.shoulderSpikeL.rotateAngleZ = -0.55F;
        this.torsoUpper.addChild(this.shoulderSpikeL);

        this.shoulderSpikeR = new ModelRenderer(this, 40, 4);
        this.shoulderSpikeR.addBox(-5.0F, -1.0F, -0.5F, 5, 2, 1, 0.0F);
        this.shoulderSpikeR.setRotationPoint(-2.2F, -6.8F, 0.4F);
        this.shoulderSpikeR.rotateAngleZ = 0.7F;
        this.torsoUpper.addChild(this.shoulderSpikeR);

        this.neck = new ModelRenderer(this, 20, 0);
        this.neck.addBox(-1.0F, -3.0F, -1.0F, 2, 3, 2, 0.0F);
        this.neck.setRotationPoint(0.3F, -8.6F, 0.2F);
        this.torsoUpper.addChild(this.neck);

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-2.5F, -5.0F, -2.5F, 5, 5, 4, 0.0F);
        this.head.setRotationPoint(0.8F, -2.4F, 0.2F);
        this.neck.addChild(this.head);

        this.headRing = new ModelRenderer(this, 28, 0);
        this.headRing.addBox(-4.0F, -1.0F, -3.5F, 8, 2, 6, 0.0F);
        this.headRing.setRotationPoint(0.4F, -2.2F, 0.0F);
        this.headRing.rotateAngleZ = 0.35F;
        this.head.addChild(this.headRing);

        this.armUpperL = new ModelRenderer(this, 48, 8);
        this.armUpperL.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.armUpperL.setRotationPoint(2.4F, -7.2F, 0.2F);
        this.torsoUpper.addChild(this.armUpperL);

        this.armLowerL = new ModelRenderer(this, 56, 8);
        this.armLowerL.addBox(-0.8F, 0.0F, -0.8F, 2, 9, 2, 0.0F);
        this.armLowerL.setRotationPoint(0.2F, 7.6F, 0.1F);
        this.armUpperL.addChild(this.armLowerL);

        this.armUpperR = new ModelRenderer(this, 48, 18);
        this.armUpperR.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        this.armUpperR.setRotationPoint(-2.6F, -6.4F, -0.2F);
        this.torsoUpper.addChild(this.armUpperR);

        this.armLowerR = new ModelRenderer(this, 56, 18);
        this.armLowerR.addBox(-1.0F, 0.0F, -1.0F, 2, 10, 2, 0.0F);
        this.armLowerR.setRotationPoint(0.1F, 6.6F, 0.4F);
        this.armUpperR.addChild(this.armLowerR);

        this.legUpperL = new ModelRenderer(this, 16, 34);
        this.legUpperL.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.legUpperL.setRotationPoint(1.4F, -1.0F, 0.2F);
        this.torsoLower.addChild(this.legUpperL);

        this.legLowerL = new ModelRenderer(this, 24, 34);
        this.legLowerL.addBox(-0.8F, 0.0F, -0.8F, 2, 9, 2, 0.0F);
        this.legLowerL.setRotationPoint(0.1F, 7.5F, 0.2F);
        this.legUpperL.addChild(this.legLowerL);

        this.legUpperR = new ModelRenderer(this, 32, 34);
        this.legUpperR.addBox(-1.0F, 0.0F, -1.0F, 2, 9, 2, 0.0F);
        this.legUpperR.setRotationPoint(-1.6F, -1.2F, -0.1F);
        this.torsoLower.addChild(this.legUpperR);

        this.legLowerR = new ModelRenderer(this, 40, 34);
        this.legLowerR.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.legLowerR.setRotationPoint(0.2F, 8.4F, 0.3F);
        this.legUpperR.addChild(this.legLowerR);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float twitch = MathHelper.sin(ageInTicks * 1.7F) * 0.08F;
        float hitch = MathHelper.cos(ageInTicks * 0.63F) * 0.05F;
        float swing = MathHelper.cos(limbSwing * 0.7F) * 0.7F * limbSwingAmount;

        this.torsoLower.rotateAngleX = 0.08F + hitch;
        this.torsoLower.rotateAngleZ = twitch * 0.6F;
        this.torsoUpper.rotateAngleX = -0.12F + MathHelper.sin(ageInTicks * 0.4F) * 0.04F;
        this.torsoUpper.rotateAngleZ = -twitch;

        this.head.rotateAngleY = netHeadYaw * 0.017453292F + twitch;
        this.head.rotateAngleX = headPitch * 0.017453292F + hitch;
        this.headRing.rotateAngleZ = 0.35F + MathHelper.sin(ageInTicks * 0.31F) * 0.12F;

        this.armUpperL.rotateAngleX = swing * 0.8F + twitch;
        this.armLowerL.rotateAngleX = -0.55F - swing * 0.35F + hitch;
        this.armLowerL.rotateAngleZ = 0.18F + twitch;
        this.armUpperR.rotateAngleX = -swing * 1.1F - twitch;
        this.armLowerR.rotateAngleX = -0.8F + swing * 0.25F;
        this.armLowerR.rotateAngleZ = -0.25F - hitch;

        this.legUpperL.rotateAngleX = -swing;
        this.legLowerL.rotateAngleX = Math.max(0.0F, swing) * 0.8F + 0.12F;
        this.legUpperR.rotateAngleX = swing * 0.85F + hitch;
        this.legLowerR.rotateAngleX = Math.max(0.0F, -swing) * 0.7F + 0.18F;
    }
}
