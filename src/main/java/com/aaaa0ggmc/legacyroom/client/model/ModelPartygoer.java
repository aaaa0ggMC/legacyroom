package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 11 Partygoer. Face UV 8..16, 8..16 matches the red smile.
 * The balloon uses texture 48..64, 0..32 and lags behind the walk cycle.
 */
public class ModelPartygoer extends ModelBase {

    private final ModelRenderer root;
    private final ModelRenderer torso;
    private final ModelRenderer belly;
    private final ModelRenderer neck;
    private final ModelRenderer head;
    private final ModelRenderer smilePlate;
    private final ModelRenderer armUpperL;
    private final ModelRenderer armLowerL;
    private final ModelRenderer armUpperR;
    private final ModelRenderer armLowerR;
    private final ModelRenderer string;
    private final ModelRenderer balloon;
    private final ModelRenderer balloonKnot;
    private final ModelRenderer legL;
    private final ModelRenderer legR;

    public ModelPartygoer() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.root = new ModelRenderer(this);
        this.root.setRotationPoint(0.0F, 24.0F, 0.0F);

        this.torso = new ModelRenderer(this, 16, 20);
        this.torso.addBox(-4.5F, -11.0F, -3.0F, 9, 11, 6, 0.0F);
        this.torso.setRotationPoint(0.0F, -10.0F, 0.0F);
        this.root.addChild(this.torso);

        this.belly = new ModelRenderer(this, 16, 38);
        this.belly.addBox(-3.5F, -3.0F, -1.5F, 7, 5, 2, 0.0F);
        this.belly.setRotationPoint(0.0F, -4.0F, -2.6F);
        this.torso.addChild(this.belly);

        this.neck = new ModelRenderer(this, 0, 20);
        this.neck.addBox(-1.5F, -2.0F, -1.5F, 3, 2, 3, 0.0F);
        this.neck.setRotationPoint(0.0F, -10.6F, 0.0F);
        this.torso.addChild(this.neck);

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
        this.head.setRotationPoint(0.0F, -1.4F, 0.0F);
        this.neck.addChild(this.head);

        // Front smile plate is 8x8 starting at UV 8,8 so the red face lands dead-center.
        this.smilePlate = new ModelRenderer(this);
        this.smilePlate.setTextureOffset(8, 8);
        this.smilePlate.addBox(-2.0F, -2.0F, -0.2F, 4, 4, 1, 0.0F);
        this.smilePlate.setRotationPoint(0.0F, -3.6F, -4.0F);
        this.head.addChild(this.smilePlate);

        this.armUpperL = new ModelRenderer(this, 40, 20);
        this.armUpperL.addBox(-1.5F, 0.0F, -1.5F, 3, 5, 3, 0.0F);
        this.armUpperL.setRotationPoint(4.8F, -9.4F, 0.0F);
        this.torso.addChild(this.armUpperL);

        this.armLowerL = new ModelRenderer(this, 52, 20);
        this.armLowerL.addBox(-1.4F, 0.0F, -1.4F, 3, 5, 3, 0.0F);
        this.armLowerL.setRotationPoint(0.0F, 4.6F, 0.0F);
        this.armUpperL.addChild(this.armLowerL);

        this.armUpperR = new ModelRenderer(this, 40, 32);
        this.armUpperR.addBox(-1.5F, 0.0F, -1.5F, 3, 5, 3, 0.0F);
        this.armUpperR.setRotationPoint(-4.8F, -9.4F, 0.0F);
        this.torso.addChild(this.armUpperR);

        this.armLowerR = new ModelRenderer(this, 52, 32);
        this.armLowerR.addBox(-1.6F, 0.0F, -1.4F, 3, 5, 3, 0.0F);
        this.armLowerR.setRotationPoint(0.0F, 4.6F, 0.0F);
        this.armUpperR.addChild(this.armLowerR);

        this.string = new ModelRenderer(this, 46, 0);
        this.string.addBox(-0.5F, -8.0F, -0.5F, 1, 8, 1, 0.0F);
        this.string.setRotationPoint(0.2F, 0.2F, 0.0F);
        this.armLowerR.addChild(this.string);

        // Balloon body uses the dedicated 16x16-tall region at 48..64, 0..32.
        this.balloon = new ModelRenderer(this);
        this.balloon.setTextureOffset(48, 0);
        this.balloon.addBox(-3.0F, -6.0F, -3.0F, 6, 6, 6, 0.0F);
        this.balloon.setRotationPoint(0.0F, -7.6F, 0.0F);
        this.string.addChild(this.balloon);

        this.balloonKnot = new ModelRenderer(this, 48, 12);
        this.balloonKnot.addBox(-1.0F, 0.0F, -1.0F, 2, 2, 2, 0.0F);
        this.balloonKnot.setRotationPoint(0.0F, -0.2F, 0.0F);
        this.balloon.addChild(this.balloonKnot);

        this.legL = new ModelRenderer(this, 0, 40);
        this.legL.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, 0.0F);
        this.legL.setRotationPoint(2.2F, -10.2F, 0.0F);
        this.root.addChild(this.legL);

        this.legR = new ModelRenderer(this, 16, 48);
        this.legR.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, 0.0F);
        this.legR.setRotationPoint(-2.2F, -10.2F, 0.0F);
        this.root.addChild(this.legR);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float step = MathHelper.cos(limbSwing * 0.7F) * 0.6F * limbSwingAmount;
        float lag = MathHelper.cos(limbSwing * 0.7F - 0.8F) * 0.35F * limbSwingAmount;
        float bob = MathHelper.sin(ageInTicks * 0.12F) * 0.08F;

        this.torso.rotateAngleX = 0.04F;
        this.head.rotateAngleY = netHeadYaw * 0.017453292F;
        this.head.rotateAngleX = headPitch * 0.017453292F;
        this.head.rotateAngleZ = bob * 0.4F;

        this.armUpperL.rotateAngleX = step * 0.45F;
        this.armLowerL.rotateAngleX = -0.25F;
        this.armUpperR.rotateAngleX = -0.35F - step * 0.2F;
        this.armUpperR.rotateAngleZ = 0.35F;
        this.armLowerR.rotateAngleX = -0.55F;

        // Balloon trails the gait instead of snapping with the arm.
        this.string.rotateAngleZ = -0.15F + lag + bob;
        this.string.rotateAngleX = 0.1F - lag * 0.4F;
        this.balloon.rotateAngleZ = -lag * 0.6F;
        this.balloon.rotateAngleX = bob;

        this.legL.rotateAngleX = -step;
        this.legR.rotateAngleX = step;
    }
}
