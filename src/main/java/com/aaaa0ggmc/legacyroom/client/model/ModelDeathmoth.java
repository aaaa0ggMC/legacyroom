package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 5 Deathmoth: fuzzy thorax and abdomen, twin antennae, four large eye-spot wings and six thin legs.
 * Wings beat at MathHelper.cos(ageInTicks * 1.4f).
 */
public class ModelDeathmoth extends ModelBase {

    private final ModelRenderer root;
    private final ModelRenderer thorax;
    private final ModelRenderer abdomen;
    private final ModelRenderer head;
    private final ModelRenderer antennaL;
    private final ModelRenderer antennaR;
    private final ModelRenderer wingFrontL;
    private final ModelRenderer wingFrontR;
    private final ModelRenderer wingRearL;
    private final ModelRenderer wingRearR;
    private final ModelRenderer legL1;
    private final ModelRenderer legL2;
    private final ModelRenderer legL3;
    private final ModelRenderer legR1;
    private final ModelRenderer legR2;
    private final ModelRenderer legR3;

    public ModelDeathmoth() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.root = new ModelRenderer(this);
        this.root.setRotationPoint(0.0F, 16.0F, 0.0F);

        this.thorax = new ModelRenderer(this, 0, 18);
        this.thorax.addBox(-2.5F, -2.0F, -3.0F, 5, 4, 6, 0.0F);
        this.thorax.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.root.addChild(this.thorax);

        this.abdomen = new ModelRenderer(this, 22, 18);
        this.abdomen.addBox(-2.0F, -1.5F, 0.0F, 4, 3, 7, 0.0F);
        this.abdomen.setRotationPoint(0.0F, 0.2F, 2.6F);
        this.thorax.addChild(this.abdomen);

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-2.0F, -2.0F, -3.0F, 4, 4, 3, 0.0F);
        this.head.setRotationPoint(0.0F, -0.2F, -2.8F);
        this.thorax.addChild(this.head);

        this.antennaL = new ModelRenderer(this, 16, 0);
        this.antennaL.addBox(0.0F, -4.0F, -0.5F, 1, 4, 1, 0.0F);
        this.antennaL.setRotationPoint(1.0F, -1.6F, -2.2F);
        this.head.addChild(this.antennaL);

        this.antennaR = new ModelRenderer(this, 20, 0);
        this.antennaR.addBox(-1.0F, -4.0F, -0.5F, 1, 4, 1, 0.0F);
        this.antennaR.setRotationPoint(-1.0F, -1.6F, -2.2F);
        this.head.addChild(this.antennaR);

        this.wingFrontL = new ModelRenderer(this, 0, 32);
        this.wingFrontL.addBox(0.0F, 0.0F, -4.0F, 12, 1, 8, 0.0F);
        this.wingFrontL.setRotationPoint(1.6F, -1.6F, -1.0F);
        this.thorax.addChild(this.wingFrontL);

        this.wingFrontR = new ModelRenderer(this, 0, 42);
        this.wingFrontR.addBox(-12.0F, 0.0F, -4.0F, 12, 1, 8, 0.0F);
        this.wingFrontR.setRotationPoint(-1.6F, -1.6F, -1.0F);
        this.thorax.addChild(this.wingFrontR);

        this.wingRearL = new ModelRenderer(this, 32, 32);
        this.wingRearL.addBox(0.0F, 0.0F, -2.0F, 9, 1, 6, 0.0F);
        this.wingRearL.setRotationPoint(1.4F, -1.2F, 2.0F);
        this.thorax.addChild(this.wingRearL);

        this.wingRearR = new ModelRenderer(this, 32, 40);
        this.wingRearR.addBox(-9.0F, 0.0F, -2.0F, 9, 1, 6, 0.0F);
        this.wingRearR.setRotationPoint(-1.4F, -1.2F, 2.0F);
        this.thorax.addChild(this.wingRearR);

        this.legL1 = new ModelRenderer(this, 48, 0);
        this.legL1.addBox(0.0F, 0.0F, -0.5F, 1, 6, 1, 0.0F);
        this.legL1.setRotationPoint(1.8F, 1.4F, -1.6F);
        this.thorax.addChild(this.legL1);

        this.legL2 = new ModelRenderer(this, 52, 0);
        this.legL2.addBox(0.0F, 0.0F, -0.5F, 1, 6, 1, 0.0F);
        this.legL2.setRotationPoint(2.0F, 1.4F, 0.2F);
        this.thorax.addChild(this.legL2);

        this.legL3 = new ModelRenderer(this, 56, 0);
        this.legL3.addBox(0.0F, 0.0F, -0.5F, 1, 5, 1, 0.0F);
        this.legL3.setRotationPoint(1.6F, 1.4F, 1.8F);
        this.thorax.addChild(this.legL3);

        this.legR1 = new ModelRenderer(this, 48, 8);
        this.legR1.addBox(-1.0F, 0.0F, -0.5F, 1, 6, 1, 0.0F);
        this.legR1.setRotationPoint(-1.8F, 1.4F, -1.6F);
        this.thorax.addChild(this.legR1);

        this.legR2 = new ModelRenderer(this, 52, 8);
        this.legR2.addBox(-1.0F, 0.0F, -0.5F, 1, 6, 1, 0.0F);
        this.legR2.setRotationPoint(-2.0F, 1.4F, 0.2F);
        this.thorax.addChild(this.legR2);

        this.legR3 = new ModelRenderer(this, 56, 8);
        this.legR3.addBox(-1.0F, 0.0F, -0.5F, 1, 5, 1, 0.0F);
        this.legR3.setRotationPoint(-1.6F, 1.4F, 1.8F);
        this.thorax.addChild(this.legR3);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float beat = MathHelper.cos(ageInTicks * 1.4F);
        float flutter = Math.abs(beat);

        this.thorax.rotateAngleX = MathHelper.sin(ageInTicks * 0.3F) * 0.06F;
        this.abdomen.rotateAngleX = 0.12F + MathHelper.sin(ageInTicks * 0.4F) * 0.08F;
        this.head.rotateAngleY = netHeadYaw * 0.01F;
        this.head.rotateAngleX = headPitch * 0.01F;
        this.antennaL.rotateAngleZ = -0.4F + beat * 0.15F;
        this.antennaR.rotateAngleZ = 0.4F - beat * 0.15F;
        this.antennaL.rotateAngleX = -0.3F;
        this.antennaR.rotateAngleX = -0.3F;

        this.wingFrontL.rotateAngleZ = -0.25F - flutter * 1.15F;
        this.wingFrontR.rotateAngleZ = 0.25F + flutter * 1.15F;
        this.wingRearL.rotateAngleZ = -0.15F - flutter * 0.85F;
        this.wingRearR.rotateAngleZ = 0.15F + flutter * 0.85F;
        this.wingFrontL.rotateAngleY = 0.15F;
        this.wingFrontR.rotateAngleY = -0.15F;

        float kick = MathHelper.cos(limbSwing * 0.8F) * 0.25F * limbSwingAmount;
        this.legL1.rotateAngleZ = -0.6F;
        this.legL2.rotateAngleZ = -0.45F + kick;
        this.legL3.rotateAngleZ = -0.35F;
        this.legR1.rotateAngleZ = 0.6F;
        this.legR2.rotateAngleZ = 0.45F - kick;
        this.legR3.rotateAngleZ = 0.35F;
        this.legL1.rotateAngleX = 0.3F + kick;
        this.legR1.rotateAngleX = 0.3F - kick;
    }
}
