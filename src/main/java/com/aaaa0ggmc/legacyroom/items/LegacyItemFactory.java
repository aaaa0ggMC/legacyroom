package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.item.Item;

/**
 * Factory for all LegacyRoom items. Populated by WP1 with custom behavior items.
 */
public final class LegacyItemFactory {

    private LegacyItemFactory() {
    }

    public static void initAll() {
        ModItems.ALMOND_WATER = simple("almond_water", 16);
        ModItems.LIQUID_PAIN = simple("liquid_pain", 16);
        ModItems.FLASHLIGHT = simple("flashlight", 1);
        ModItems.BATTERY = simple("battery", 16);
        ModItems.BLANK_KEY = simple("blank_key", 16);
        ModItems.FLUORESCENT_SHARD = simple("fluorescent_shard", 64);
        ModItems.REALITY_ANCHOR = simple("reality_anchor", 1);
        ModItems.LEVEL_COMPASS = simple("level_compass", 1);
        ModItems.MOTH_JELLY = simple("moth_jelly", 16);
        ModItems.NEON_CORE = simple("neon_core", 16);
        ModItems.POOL_SHARD = simple("pool_shard", 64);
    }

    private static Item simple(String name, int stack) {
        Item i = new Item();
        i.setRegistryName(LegacyRoomMod.MODID, name);
        i.setTranslationKey(LegacyRoomMod.MODID + "." + name);
        i.setCreativeTab(LegacyRoomTab.INSTANCE);
        i.setMaxStackSize(stack);
        return ModItems.track(i);
    }
}
