package com.aaaa0ggmc.legacyroom.init;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.items.LegacyItemFactory;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID)
public final class ModItems {

    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    public static Item ALMOND_WATER;
    public static Item LIQUID_PAIN;
    public static Item FLASHLIGHT;
    public static Item BATTERY;
    public static Item BLANK_KEY;
    public static Item FLUORESCENT_SHARD;
    public static Item REALITY_ANCHOR;
    public static Item LEVEL_COMPASS;
    public static Item MOTH_JELLY;
    public static Item NEON_CORE;
    public static Item POOL_SHARD;

    private ModItems() {
    }

    public static void ensureInitialized() {
        if (!ALL_ITEMS.isEmpty()) {
            return;
        }
        LegacyItemFactory.initAll();
    }

    public static <T extends Item> T track(T item) {
        ALL_ITEMS.add(item);
        return item;
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        ensureInitialized();
        for (Item item : ALL_ITEMS) {
            event.getRegistry().register(item);
        }
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void onRegisterModels(ModelRegistryEvent event) {
        ensureInitialized();
        for (Item item : ALL_ITEMS) {
            if (item.getRegistryName() != null) {
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(item.getRegistryName(), "inventory"));
            }
        }
    }
}
