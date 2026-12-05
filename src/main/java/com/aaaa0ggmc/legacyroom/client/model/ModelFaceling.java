package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 4 Faceling: a stiff office worker in a grey suit, blank smooth head, necktie and pressed trousers.
 */
public class ModelFaceling extends ModelBase {

    private final ModelRenderer root;
    private final ModelRenderer pelvis;
    private final ModelRenderer torso;
    private final ModelRenderer jacket;
    private final ModelRenderer tie;
    private final ModelRenderer collar;
    private final ModelRenderer head;
    private final ModelRenderer armUpperL;
    private final ModelRenderer armLowerL;
    private final ModelRenderer armUpperR;
    private final ModelRenderer armLowerR;
    private final ModelRenderer legUpperL;
    private final ModelRenderer legLowerL;
    private final ModelRenderer legUpperR;
    private final ModelRenderer legLowerR;

    public ModelFaceling() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.root = new ModelRenderer(this);
        this.root.setRotationPoint(0.0F, 24.0F, 0.0F);

        this.pelvis = new ModelRenderer(this, 16, 32);
        this.pelvis.addBox(-3.5F, -3.0F, -2.0F, 7, 3, 4, 0.0F);
        this.pelvis.setRotationPoint(0.0F, -22.0F, 0.0F);
        this.root.addChild(this.pelvis);

        this.torso = new ModelRenderer(this, 16, 16);
        this.torso.addBox(-4.0F, -10.0F, -2.0F, 8, 10, 4, 0.0F);
        this.torso.setRotationPoint(0.0F, -2.6F, 0.0F);
        this.pelvis.addChild(this.torso);

        this.jacket = new ModelRenderer(this, 40, 16);
        this.jacket.addBox(-4.2F, -9.5F, -2.2F, 1, 9, 4, 0.0F);
        this.jacket.setRotationPoint(0.0F, -0.2F, 0.0F);
        ModelRenderer jacketR = new ModelRenderer(this, 50, 16);
        jacketR.addBox(3.2F, -9.5F, -2.2F, 1, 9, 4, 0.0F);
        this.jacket.addChild(jacketR);
        this.torso.addChild(this.jacket);

        this.tie = new ModelRenderer(this, 0, 32);
        this.tie.addBox(-1.0F, 0.0F, -0.6F, 2, 7, 1, 0.0F);
        this.tie.setRotationPoint(0.0F, -9.2F, -2.1F);
        this.torso.addChild(this.tie);

        this.collar = new ModelRenderer(this, 0, 16);
        this.collar.addBox(-2.0F, -2.0F, -1.5F, 4, 2, 3, 0.0F);
        this.collar.setRotationPoint(0.0F, -9.6F, 0.0F);
        this.torso.addChild(this.collar);

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-3.0F, -7.0F, -3.0F, 6, 7, 6, 0.0F);
        this.head.setRotationPoint(0.0F, -1.4F, 0.0F);
        this.collar.addChild(this.head);

        this.armUpperL = new ModelRenderer(this, 40, 0);
        this.armUpperL.addBox(-1.0F, 0.0F, -1.2F, 2, 6, 3, 0.0F);
        this.armUpperL.setRotationPoint(4.4F, -9.2F, 0.0F);
        this.torso.addChild(this.armUpperL);

        this.armLowerL = new ModelRenderer(this, 50, 0);
        this.armLowerL.addBox(-1.0F, 0.0F, -1.0F, 2, 6, 2, 0.0F);
        this.armLowerL.setRotationPoint(0.0F, 5.6F, 0.2F);
        this.armUpperL.addChild(this.armLowerL);

        this.armUpperR = new ModelRenderer(this, 40, 32);
        this.armUpperR.addBox(-1.0F, 0.0F, -1.2F, 2, 6, 3, 0.0F);
        this.armUpperR.setRotationPoint(-4.4F, -9.2F, 0.0F);
        this.torso.addChild(this.armUpperR);

        this.armLowerR = new ModelRenderer(this, 50, 32);
        this.armLowerR.addBox(-1.0F, 0.0F, -1.0F, 2, 6, 2, 0.0F);
        this.armLowerR.setRotationPoint(0.0F, 5.6F, 0.2F);
        this.armUpperR.addChild(this.armLowerR);

        this.legUpperL = new ModelRenderer(this, 0, 40);
        this.legUpperL.addBox(-1.5F, 0.0F, -1.5F, 3, 7, 3, 0.0F);
        this.legUpperL.setRotationPoint(1.8F, -0.4F, 0.0F);
        this.pelvis.addChild(this.legUpperL);

        this.legLowerL = new ModelRenderer(this, 12, 40);
        this.legLowerL.addBox(-1.4F, 0.0F, -1.4F, 3, 7, 3, 0.0F);
        this.legLowerL.setRotationPoint(0.0F, 6.6F, 0.0F);
        this.legUpperL.addChild(this.legLowerL);

        this.legUpperR = new ModelRenderer(this, 24, 40);
        this.legUpperR.addBox(-1.5F, 0.0F, -1.5F, 3, 7, 3, 0.0F);
        this.legUpperR.setRotationPoint(-1.8F, -0.4F, 0.0F);
        this.pelvis.addChild(this.legUpperR);

        this.legLowerR = new ModelRenderer(this, 36, 40);
        this.legLowerR.addBox(-1.6F, 0.0F, -1.4F, 3, 7, 3, 0.0F);
        this.legLowerR.setRotationPoint(0.0F, 6.6F, 0.0F);
        this.legUpperR.addChild(this.legLowerR);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float step = MathHelper.cos(limbSwing * 0.55F) * 0.45F * limbSwingAmount;

        this.torso.rotateAngleY = MathHelper.sin(limbSwing * 0.55F) * 0.04F * limbSwingAmount;
        this.torso.rotateAngleX = 0.04F;
        this.head.rotateAngleY = netHeadYaw * 0.017453292F;
        this.head.rotateAngleX = headPitch * 0.017453292F;
        this.tie.rotateAngleX = 0.06F + Math.abs(step) * 0.08F;

        this.armUpperL.rotateAngleX = step * 0.55F;
        this.armLowerL.rotateAngleX = -0.18F;
        this.armUpperR.rotateAngleX = -step * 0.55F;
        this.armLowerR.rotateAngleX = -0.18F;

        this.legUpperL.rotateAngleX = -step;
        this.legLowerL.rotateAngleX = Math.max(0.0F, step) * 0.55F;
        this.legUpperR.rotateAngleX = step;
        this.legLowerR.rotateAngleX = Math.max(0.0F, -step) * 0.55F;
    }
}
