package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 37 Hydro Wraith: a legless water-robe with wide sleeves, a trailing tail and a floating ripple halo.
 */
public class ModelHydroWraith extends ModelBase {

    private final ModelRenderer floatRoot;
    private final ModelRenderer robe;
    private final ModelRenderer robeMid;
    private final ModelRenderer tail;
    private final ModelRenderer tailTip;
    private final ModelRenderer sleeveUpperL;
    private final ModelRenderer sleeveLowerL;
    private final ModelRenderer sleeveUpperR;
    private final ModelRenderer sleeveLowerR;
    private final ModelRenderer collar;
    private final ModelRenderer head;
    private final ModelRenderer halo;
    private final ModelRenderer haloInner;

    public ModelHydroWraith() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.floatRoot = new ModelRenderer(this);
        this.floatRoot.setRotationPoint(0.0F, 6.0F, 0.0F);

        this.robe = new ModelRenderer(this, 0, 20);
        this.robe.addBox(-3.0F, 0.0F, -2.0F, 6, 12, 4, 0.0F);
        this.robe.setRotationPoint(0.0F, -4.0F, 0.0F);
        this.floatRoot.addChild(this.robe);

        this.robeMid = new ModelRenderer(this, 20, 24);
        this.robeMid.addBox(-3.5F, 0.0F, -2.2F, 7, 6, 4, 0.0F);
        this.robeMid.setRotationPoint(0.0F, 4.0F, 0.0F);
        this.robe.addChild(this.robeMid);

        this.tail = new ModelRenderer(this, 0, 40);
        this.tail.addBox(-2.0F, 0.0F, -1.5F, 4, 8, 3, 0.0F);
        this.tail.setRotationPoint(0.0F, 11.2F, 0.4F);
        this.robe.addChild(this.tail);

        this.tailTip = new ModelRenderer(this, 16, 40);
        this.tailTip.addBox(-1.2F, 0.0F, -1.0F, 3, 6, 2, 0.0F);
        this.tailTip.setRotationPoint(-0.2F, 7.4F, 0.2F);
        this.tail.addChild(this.tailTip);

        this.sleeveUpperL = new ModelRenderer(this, 42, 16);
        this.sleeveUpperL.addBox(0.0F, -1.0F, -1.5F, 6, 3, 3, 0.0F);
        this.sleeveUpperL.setRotationPoint(2.6F, 1.0F, 0.0F);
        this.robe.addChild(this.sleeveUpperL);

        this.sleeveLowerL = new ModelRenderer(this, 42, 24);
        this.sleeveLowerL.addBox(-1.2F, 0.0F, -2.0F, 4, 8, 4, 0.0F);
        this.sleeveLowerL.setRotationPoint(4.6F, 0.4F, 0.0F);
        this.sleeveUpperL.addChild(this.sleeveLowerL);

        this.sleeveUpperR = new ModelRenderer(this, 42, 36);
        this.sleeveUpperR.addBox(-6.0F, -1.0F, -1.5F, 6, 3, 3, 0.0F);
        this.sleeveUpperR.setRotationPoint(-2.6F, 1.0F, 0.0F);
        this.robe.addChild(this.sleeveUpperR);

        this.sleeveLowerR = new ModelRenderer(this, 42, 44);
        this.sleeveLowerR.addBox(-2.8F, 0.0F, -2.0F, 4, 8, 4, 0.0F);
        this.sleeveLowerR.setRotationPoint(-4.6F, 0.4F, 0.0F);
        this.sleeveUpperR.addChild(this.sleeveLowerR);

        this.collar = new ModelRenderer(this, 24, 16);
        this.collar.addBox(-2.5F, -2.0F, -2.0F, 5, 3, 4, 0.0F);
        this.collar.setRotationPoint(0.0F, 0.2F, 0.0F);
        this.robe.addChild(this.collar);

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-2.5F, -5.0F, -2.5F, 5, 5, 5, 0.0F);
        this.head.setRotationPoint(0.0F, -1.6F, 0.0F);
        this.collar.addChild(this.head);

        this.halo = new ModelRenderer(this, 20, 0);
        this.halo.addBox(-4.0F, -1.0F, -4.0F, 8, 1, 8, 0.0F);
        this.halo.setRotationPoint(0.0F, -6.2F, 0.0F);
        this.head.addChild(this.halo);

        this.haloInner = new ModelRenderer(this, 20, 10);
        this.haloInner.addBox(-2.5F, -0.5F, -2.5F, 5, 1, 5, 0.0F);
        this.haloInner.setRotationPoint(0.0F, -0.6F, 0.0F);
        this.halo.addChild(this.haloInner);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.floatRoot.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float wave = MathHelper.sin(ageInTicks * 0.16F);
        float wave2 = MathHelper.cos(ageInTicks * 0.13F);

        this.floatRoot.rotateAngleZ = wave * 0.04F;
        this.robe.rotateAngleX = wave * 0.06F;
        this.robeMid.rotateAngleZ = wave2 * 0.05F;
        this.tail.rotateAngleX = 0.18F + wave * 0.18F;
        this.tail.rotateAngleZ = wave2 * 0.12F;
        this.tailTip.rotateAngleX = 0.25F + wave2 * 0.2F;
        this.tailTip.rotateAngleZ = -wave * 0.1F;

        this.sleeveUpperL.rotateAngleZ = -0.35F + wave * 0.08F;
        this.sleeveLowerL.rotateAngleZ = -0.2F + wave2 * 0.12F;
        this.sleeveLowerL.rotateAngleX = wave * 0.1F;
        this.sleeveUpperR.rotateAngleZ = 0.35F - wave * 0.08F;
        this.sleeveLowerR.rotateAngleZ = 0.2F - wave2 * 0.12F;
        this.sleeveLowerR.rotateAngleX = -wave * 0.1F;

        this.head.rotateAngleY = netHeadYaw * 0.017453292F;
        this.head.rotateAngleX = headPitch * 0.017453292F + wave * 0.04F;
        this.halo.rotateAngleY = ageInTicks * 0.03F;
        this.halo.rotateAngleX = 0.15F + wave2 * 0.05F;
        this.haloInner.rotateAngleY = -ageInTicks * 0.05F;
    }
}
