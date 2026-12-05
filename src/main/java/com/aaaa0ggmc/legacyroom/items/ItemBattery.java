package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemBattery extends Item {

    public ItemBattery() {
        setMaxStackSize(16);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack battery = player.getHeldItem(hand);
        if (world.isRemote) {
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, battery);
        }
        ItemStack target = findDamagedFlashlight(player);
        if (target.isEmpty()) {
            return new ActionResult<ItemStack>(EnumActionResult.FAIL, battery);
        }
        int repaired = Math.max(0, target.getItemDamage() - 120);
        target.setItemDamage(repaired);
        if (!player.capabilities.isCreativeMode) {
            battery.shrink(1);
        }
        world.playSound(null, player.posX, player.posY, player.posZ,
                ModSounds.FLASHLIGHT_CLICK, SoundCategory.PLAYERS, 0.5f, 1.4f);
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, battery);
    }

    private static ItemStack findDamagedFlashlight(EntityPlayer player) {
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() instanceof ItemFlashlight && stack.isItemDamaged()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
