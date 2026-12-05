package com.aaaa0ggmc.legacyroom.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Level 2 Smiler. The mask face occupies texture 8..20, 8..20 so smiler_glow.png
 * lines up exactly with the glowing eyes and jagged smile.
 */
public class ModelSmiler extends ModelBase {

    private final ModelRenderer floatRoot;
    private final ModelRenderer cloak;
    private final ModelRenderer cloakHem;
    private final ModelRenderer ribCage;
    private final ModelRenderer hood;
    private final ModelRenderer mask;
    private final ModelRenderer maskBrow;
    private final ModelRenderer armUpperL;
    private final ModelRenderer armLowerL;
    private final ModelRenderer armUpperR;
    private final ModelRenderer armLowerR;
    private final ModelRenderer tailL;
    private final ModelRenderer tailR;

    public ModelSmiler() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.floatRoot = new ModelRenderer(this);
        this.floatRoot.setRotationPoint(0.0F, 8.0F, 0.0F);

        this.cloak = new ModelRenderer(this, 0, 28);
        this.cloak.addBox(-4.0F, 0.0F, -2.0F, 8, 14, 4, 0.0F);
        this.cloak.setRotationPoint(0.0F, -6.0F, 0.0F);
        this.floatRoot.addChild(this.cloak);

        this.cloakHem = new ModelRenderer(this, 24, 40);
        this.cloakHem.addBox(-5.0F, 0.0F, -2.5F, 10, 4, 5, 0.0F);
        this.cloakHem.setRotationPoint(0.0F, 13.2F, 0.0F);
        this.cloak.addChild(this.cloakHem);

        this.ribCage = new ModelRenderer(this, 28, 28);
        this.ribCage.addBox(-3.0F, 0.0F, -1.5F, 6, 7, 3, 0.0F);
        this.ribCage.setRotationPoint(0.0F, 2.0F, 0.2F);
        this.cloak.addChild(this.ribCage);

        this.hood = new ModelRenderer(this, 32, 16);
        this.hood.addBox(-3.5F, -3.0F, -2.0F, 7, 4, 4, 0.0F);
        this.hood.setRotationPoint(0.0F, -0.4F, 0.6F);
        this.cloak.addChild(this.hood);

        // Front face UV is forced to 8..20, 8..20 (12x12) so the glow overlay matches.
        this.mask = new ModelRenderer(this);
        this.mask.setTextureOffset(8, 8);
        this.mask.addBox(-3.0F, -6.0F, -1.5F, 6, 6, 3, 0.0F);
        this.mask.setRotationPoint(0.0F, -1.5F, -0.4F);
        this.hood.addChild(this.mask);

        this.maskBrow = new ModelRenderer(this, 20, 8);
        this.maskBrow.addBox(-3.5F, -1.0F, -1.8F, 7, 2, 1, 0.0F);
        this.maskBrow.setRotationPoint(0.0F, -5.2F, -0.2F);
        this.mask.addChild(this.maskBrow);

        this.armUpperL = new ModelRenderer(this, 48, 28);
        this.armUpperL.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.armUpperL.setRotationPoint(4.2F, 1.0F, 0.0F);
        this.cloak.addChild(this.armUpperL);

        this.armLowerL = new ModelRenderer(this, 56, 28);
        this.armLowerL.addBox(-1.0F, 0.0F, -1.0F, 2, 9, 2, 0.0F);
        this.armLowerL.setRotationPoint(0.0F, 7.4F, 0.2F);
        this.armUpperL.addChild(this.armLowerL);

        this.armUpperR = new ModelRenderer(this, 48, 40);
        this.armUpperR.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.armUpperR.setRotationPoint(-4.2F, 1.0F, 0.0F);
        this.cloak.addChild(this.armUpperR);

        this.armLowerR = new ModelRenderer(this, 56, 40);
        this.armLowerR.addBox(-1.0F, 0.0F, -1.0F, 2, 9, 2, 0.0F);
        this.armLowerR.setRotationPoint(0.0F, 7.4F, 0.2F);
        this.armUpperR.addChild(this.armLowerR);

        this.tailL = new ModelRenderer(this, 0, 48);
        this.tailL.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2, 0.0F);
        this.tailL.setRotationPoint(-2.0F, 3.4F, 0.4F);
        this.cloakHem.addChild(this.tailL);

        this.tailR = new ModelRenderer(this, 8, 48);
        this.tailR.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.tailR.setRotationPoint(2.0F, 3.4F, 0.2F);
        this.cloakHem.addChild(this.tailR);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.floatRoot.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float breath = MathHelper.sin(ageInTicks * 0.12F) * 0.08F;
        float drift = MathHelper.cos(ageInTicks * 0.08F) * 0.05F;

        this.floatRoot.rotateAngleZ = drift;
        this.cloak.rotateAngleX = breath * 0.4F;
        this.cloakHem.rotateAngleX = 0.08F + breath;
        this.hood.rotateAngleY = netHeadYaw * 0.012F;
        this.mask.rotateAngleX = headPitch * 0.01F + breath * 0.3F;
        this.mask.rotateAngleZ = drift * 0.6F;

        this.armUpperL.rotateAngleZ = -0.18F + breath;
        this.armUpperL.rotateAngleX = 0.12F + MathHelper.sin(ageInTicks * 0.1F) * 0.08F;
        this.armLowerL.rotateAngleX = -0.35F + breath;
        this.armUpperR.rotateAngleZ = 0.18F - breath;
        this.armUpperR.rotateAngleX = 0.08F - MathHelper.sin(ageInTicks * 0.1F) * 0.08F;
        this.armLowerR.rotateAngleX = -0.42F - breath;

        this.tailL.rotateAngleZ = 0.25F + drift;
        this.tailR.rotateAngleZ = -0.3F - drift;
        this.tailL.rotateAngleX = 0.15F + breath;
        this.tailR.rotateAngleX = 0.2F - breath;
    }
}
