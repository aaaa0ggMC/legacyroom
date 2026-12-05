package com.aaaa0ggmc.legacyroom.items;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.LegacyRoomTab;
import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.item.Item;

/**
 * Factory for all LegacyRoom items.
 */
public final class LegacyItemFactory {

    private LegacyItemFactory() {
    }

    public static void initAll() {
        ModItems.ALMOND_WATER = item("almond_water", new ItemAlmondWater());
        ModItems.LIQUID_PAIN = item("liquid_pain", new ItemLiquidPain());
        ModItems.FLASHLIGHT = item("flashlight", new ItemFlashlight());
        ModItems.BATTERY = item("battery", new ItemBattery());
        ModItems.BLANK_KEY = item("blank_key", new ItemBlankKey());
        ModItems.FLUORESCENT_SHARD = material("fluorescent_shard", 64);
        ModItems.REALITY_ANCHOR = item("reality_anchor", new ItemRealityAnchor());
        ModItems.LEVEL_COMPASS = item("level_compass", new ItemLevelCompass());
        ModItems.MOTH_JELLY = item("moth_jelly", new ItemMothJelly());
        ModItems.NEON_CORE = material("neon_core", 16);
        ModItems.POOL_SHARD = material("pool_shard", 64);
    }

    private static Item material(String name, int stack) {
        return item(name, new Item().setMaxStackSize(stack));
    }

    private static Item item(String name, Item item) {
        item.setRegistryName(LegacyRoomMod.MODID, name);
        item.setTranslationKey(LegacyRoomMod.MODID + "." + name);
        item.setCreativeTab(LegacyRoomTab.INSTANCE);
        return ModItems.track(item);
    }
}
