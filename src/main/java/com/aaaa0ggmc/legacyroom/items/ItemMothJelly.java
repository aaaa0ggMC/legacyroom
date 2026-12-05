package com.aaaa0ggmc.legacyroom.items;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemMothJelly extends ItemFood {

    public ItemMothJelly() {
        super(5, 0.6f, false);
        setMaxStackSize(16);
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase entity) {
        ItemStack result = super.onItemUseFinish(stack, world, entity);
        if (!world.isRemote && entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 300, 0, false, true));
            player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 200, 0, false, true));
        }
        return result;
    }
}
