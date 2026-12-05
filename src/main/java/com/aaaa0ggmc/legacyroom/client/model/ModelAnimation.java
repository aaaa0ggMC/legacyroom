package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 94 Animation: an asymmetric clay doll whose walk cycle is quantized into stop-motion steps.
 */
public class ModelAnimation extends ModelBase {

    private final ModelRenderer root;
    private final ModelRenderer torso;
    private final ModelRenderer hipBall;
    private final ModelRenderer neckBall;
    private final ModelRenderer head;
    private final ModelRenderer earLump;
    private final ModelRenderer shoulderL;
    private final ModelRenderer armUpperL;
    private final ModelRenderer elbowL;
    private final ModelRenderer armLowerL;
    private final ModelRenderer shoulderR;
    private final ModelRenderer armUpperR;
    private final ModelRenderer elbowR;
    private final ModelRenderer armLowerR;
    private final ModelRenderer kneeL;
    private final ModelRenderer legL;
    private final ModelRenderer kneeR;
    private final ModelRenderer legR;

    public ModelAnimation() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.root = new ModelRenderer(this);
        this.root.setRotationPoint(0.0F, 24.0F, 0.0F);

        this.torso = new ModelRenderer(this, 16, 18);
        this.torso.addBox(-3.5F, -10.0F, -2.5F, 7, 10, 5, 0.0F);
        this.torso.setRotationPoint(0.4F, -16.0F, 0.0F);
        this.root.addChild(this.torso);

        this.hipBall = new ModelRenderer(this, 40, 18);
        this.hipBall.addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4, 0.0F);
        this.hipBall.setRotationPoint(-0.4F, -1.0F, 0.0F);
        this.torso.addChild(this.hipBall);

        this.neckBall = new ModelRenderer(this, 0, 18);
        this.neckBall.addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
        this.neckBall.setRotationPoint(0.6F, -10.4F, 0.2F);
        this.torso.addChild(this.neckBall);

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 7, 0.0F);
        this.head.setRotationPoint(0.8F, -1.2F, 0.0F);
        this.neckBall.addChild(this.head);

        this.earLump = new ModelRenderer(this, 30, 0);
        this.earLump.addBox(0.0F, -2.0F, -1.0F, 2, 3, 2, 0.0F);
        this.earLump.setRotationPoint(3.6F, -4.0F, 0.0F);
        this.head.addChild(this.earLump);

        this.shoulderL = new ModelRenderer(this, 44, 0);
        this.shoulderL.addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
        this.shoulderL.setRotationPoint(3.8F, -8.2F, 0.0F);
        this.torso.addChild(this.shoulderL);

        this.armUpperL = new ModelRenderer(this, 48, 28);
        this.armUpperL.addBox(-1.0F, 0.0F, -1.0F, 2, 4, 2, 0.0F);
        this.armUpperL.setRotationPoint(0.2F, 1.2F, 0.0F);
        this.shoulderL.addChild(this.armUpperL);

        this.elbowL = new ModelRenderer(this, 56, 28);
        this.elbowL.addBox(-1.2F, 0.0F, -1.2F, 2, 2, 2, 0.0F);
        this.elbowL.setRotationPoint(0.0F, 3.6F, 0.0F);
        this.armUpperL.addChild(this.elbowL);

        this.armLowerL = new ModelRenderer(this, 48, 36);
        this.armLowerL.addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2, 0.0F);
        this.armLowerL.setRotationPoint(0.0F, 1.6F, 0.0F);
        this.elbowL.addChild(this.armLowerL);

        this.shoulderR = new ModelRenderer(this, 44, 8);
        this.shoulderR.addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
        this.shoulderR.setRotationPoint(-4.2F, -7.4F, 0.4F);
        this.torso.addChild(this.shoulderR);

        this.armUpperR = new ModelRenderer(this, 56, 36);
        this.armUpperR.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        this.armUpperR.setRotationPoint(0.0F, 1.2F, 0.0F);
        this.shoulderR.addChild(this.armUpperR);

        this.elbowR = new ModelRenderer(this, 40, 28);
        this.elbowR.addBox(-1.2F, 0.0F, -1.2F, 2, 2, 2, 0.0F);
        this.elbowR.setRotationPoint(0.0F, 6.6F, 0.0F);
        this.armUpperR.addChild(this.elbowR);

        this.armLowerR = new ModelRenderer(this, 40, 36);
        this.armLowerR.addBox(-1.0F, 0.0F, -1.0F, 2, 6, 2, 0.0F);
        this.armLowerR.setRotationPoint(0.1F, 1.6F, 0.2F);
        this.elbowR.addChild(this.armLowerR);

        this.kneeL = new ModelRenderer(this, 0, 40);
        this.kneeL.addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
        this.kneeL.setRotationPoint(1.8F, 1.2F, 0.0F);
        this.hipBall.addChild(this.kneeL);

        this.legL = new ModelRenderer(this, 12, 40);
        this.legL.addBox(-1.2F, 0.0F, -1.2F, 3, 8, 3, 0.0F);
        this.legL.setRotationPoint(-0.2F, 1.2F, 0.0F);
        this.kneeL.addChild(this.legL);

        this.kneeR = new ModelRenderer(this, 24, 40);
        this.kneeR.addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
        this.kneeR.setRotationPoint(-2.2F, 1.4F, 0.2F);
        this.hipBall.addChild(this.kneeR);

        this.legR = new ModelRenderer(this, 36, 40);
        this.legR.addBox(-1.6F, 0.0F, -1.2F, 3, 7, 3, 0.0F);
        this.legR.setRotationPoint(0.0F, 1.2F, 0.0F);
        this.kneeR.addChild(this.legR);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float stepped = (float) Math.floor(limbSwing * 2.0F) / 2.0F;
        float pose = MathHelper.cos(stepped) * 0.7F * limbSwingAmount;
        float hold = (float) Math.floor(ageInTicks * 0.15F);

        this.torso.rotateAngleZ = ((hold % 3.0F) - 1.0F) * 0.04F;
        this.neckBall.rotateAngleZ = 0.18F;
        this.head.rotateAngleY = netHeadYaw * 0.017453292F + 0.22F;
        this.head.rotateAngleX = headPitch * 0.017453292F - 0.08F;
        this.head.rotateAngleZ = 0.28F;

        this.shoulderL.rotateAngleZ = -0.2F;
        this.armUpperL.rotateAngleX = pose * 0.6F;
        this.elbowL.rotateAngleX = -0.4F;
        this.armLowerL.rotateAngleZ = 0.15F;

        this.shoulderR.rotateAngleZ = 0.35F;
        this.armUpperR.rotateAngleX = -pose * 0.85F;
        this.elbowR.rotateAngleX = -0.7F;
        this.armLowerR.rotateAngleX = -0.35F;

        this.kneeL.rotateAngleX = -pose;
        this.legL.rotateAngleX = Math.max(0.0F, pose) * 0.8F;
        this.kneeR.rotateAngleX = pose * 0.8F;
        this.legR.rotateAngleX = Math.max(0.0F, -pose) * 0.9F;
    }
}
