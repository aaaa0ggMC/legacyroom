package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.core.BackroomsTeleporter;
import com.aaaa0ggmc.legacyroom.core.LevelId;
import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemRealityAnchor extends Item {

    public ItemRealityAnchor() {
        setMaxStackSize(1);
        setMaxDamage(8);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.BOW;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItemDamage() >= stack.getMaxDamage()) {
            return new ActionResult<ItemStack>(EnumActionResult.FAIL, stack);
        }
        player.setActiveHand(hand);
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase entity, int timeLeft) {
        if (world.isRemote || !(entity instanceof EntityPlayerMP)) {
            return;
        }
        int charge = getMaxItemUseDuration(stack) - timeLeft;
        if (charge < 45) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) entity;
        if (!LevelId.isBackrooms(player.dimension)) {
            return;
        }
        if (!player.capabilities.isCreativeMode) {
            stack.damageItem(1, player);
        }
        world.playSound(null, player.posX, player.posY, player.posZ,
                ModSounds.NOCLIP_WHOOSH, SoundCategory.PLAYERS, 0.9f, 1.25f);
        BackroomsTeleporter.returnToOverworld(player);
    }
}
