package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.init.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemFlashlight extends Item {

    private static final String TAG_LIT = "lit";

    public ItemFlashlight() {
        setMaxStackSize(1);
        setMaxDamage(300);
    }

    public static boolean isLit(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTagCompound() && stack.getTagCompound().getBoolean(TAG_LIT);
    }

    public static void setLit(ItemStack stack, boolean lit) {
        if (stack.isEmpty()) {
            return;
        }
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.getTagCompound().setBoolean(TAG_LIT, lit);
    }

    /**
     * True when the player is holding a lit, non-depleted flashlight in either hand.
     * Entity AI can query this without depending on NBT layout details.
     */
    public static boolean isPlayerShiningFlashlight(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        return isShining(player.getHeldItemMainhand()) || isShining(player.getHeldItemOffhand());
    }

    private static boolean isShining(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof ItemFlashlight
                && isLit(stack)
                && stack.getItemDamage() < stack.getMaxDamage();
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.NONE;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        boolean next = !isLit(stack);
        if (next && stack.getItemDamage() >= stack.getMaxDamage()) {
            next = false;
        }
        setLit(stack, next);
        world.playSound(null, player.posX, player.posY, player.posZ,
                ModSounds.FLASHLIGHT_CLICK, SoundCategory.PLAYERS, 0.6f, next ? 1.15f : 0.85f);
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        if (world.isRemote || !(entity instanceof EntityPlayer) || !isLit(stack)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        boolean held = player.getHeldItemMainhand() == stack || player.getHeldItemOffhand() == stack;
        if (!held) {
            return;
        }
        if (stack.getItemDamage() >= stack.getMaxDamage()) {
            setLit(stack, false);
            return;
        }
        if (world.getTotalWorldTime() % 20L == 0L) {
            player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 240, 0, false, false));
        }
        if (world.getTotalWorldTime() % 40L == 0L && !player.capabilities.isCreativeMode) {
            stack.damageItem(1, player);
            if (stack.getItemDamage() >= stack.getMaxDamage()) {
                setLit(stack, false);
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}
