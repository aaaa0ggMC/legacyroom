package com.aaaa0ggmc.legacyroom.gameplay;

import com.aaaa0ggmc.legacyroom.init.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Supply-crate loot roller. Yields 2-4 stacks of backrooms supplies.
 */
public final class BackroomsLoot {

    private BackroomsLoot() {
    }

    public static List<ItemStack> rollCrateLoot(Random rand) {
        List<ItemStack> loot = new ArrayList<ItemStack>();
        int rolls = 2 + rand.nextInt(3);
        for (int i = 0; i < rolls; i++) {
            loot.add(rollOne(rand));
        }
        return loot;
    }

    private static ItemStack rollOne(Random rand) {
        int roll = rand.nextInt(100);
        if (roll < 28) {
            return stack(ModItems.ALMOND_WATER, 1 + rand.nextInt(2));
        }
        if (roll < 48) {
            return stack(ModItems.BATTERY, 1 + rand.nextInt(3));
        }
        if (roll < 64) {
            return stack(ModItems.FLUORESCENT_SHARD, 1 + rand.nextInt(4));
        }
        if (roll < 74) {
            return stack(ModItems.BLANK_KEY, 1);
        }
        if (roll < 82) {
            return stack(ModItems.FLASHLIGHT, 1);
        }
        if (roll < 88) {
            return new ItemStack(Items.IRON_INGOT, 1 + rand.nextInt(2));
        }
        if (roll < 94) {
            return new ItemStack(Items.PAPER, 1 + rand.nextInt(3));
        }
        if (roll < 98) {
            return new ItemStack(Items.GLASS_BOTTLE, 1 + rand.nextInt(2));
        }
        return stack(ModItems.LIQUID_PAIN, 1);
    }

    private static ItemStack stack(Item item, int count) {
        if (item == null) {
            return new ItemStack(Items.PAPER, 1);
        }
        return new ItemStack(item, count);
    }
}
