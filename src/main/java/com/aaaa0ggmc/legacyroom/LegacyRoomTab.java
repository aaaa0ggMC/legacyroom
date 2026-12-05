package com.aaaa0ggmc.legacyroom;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class LegacyRoomTab extends CreativeTabs {
    public static final LegacyRoomTab INSTANCE = new LegacyRoomTab();

    private LegacyRoomTab() {
        super(LegacyRoomMod.MODID);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ItemStack createIcon() {
        return ModItems.ALMOND_WATER != null ? new ItemStack(ModItems.ALMOND_WATER) : new ItemStack(Items.GLASS_BOTTLE);
    }
}
