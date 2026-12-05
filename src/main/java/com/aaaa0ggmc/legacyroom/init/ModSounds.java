package com.aaaa0ggmc.legacyroom.init;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = LegacyRoomMod.MODID)
public final class ModSounds {

    private static final List<SoundEvent> ALL = new ArrayList<>();

    public static final SoundEvent AMBIENT_LEVEL_0 = create("ambient.level_0");
    public static final SoundEvent AMBIENT_LEVEL_1 = create("ambient.level_1");
    public static final SoundEvent AMBIENT_LEVEL_2 = create("ambient.level_2");
    public static final SoundEvent AMBIENT_LEVEL_37 = create("ambient.level_37");
    public static final SoundEvent AMBIENT_LEVEL_4 = create("ambient.level_4");
    public static final SoundEvent AMBIENT_LEVEL_5 = create("ambient.level_5");
    public static final SoundEvent AMBIENT_LEVEL_94 = create("ambient.level_94");
    public static final SoundEvent AMBIENT_LEVEL_11 = create("ambient.level_11");

    public static final SoundEvent NOCLIP_WHOOSH = create("sfx.noclip");
    public static final SoundEvent FLASHLIGHT_CLICK = create("sfx.flashlight_click");
    public static final SoundEvent STEAM_HISS = create("sfx.steam_hiss");
    public static final SoundEvent ENTITY_STALK = create("entity.stalk");
    public static final SoundEvent ENTITY_SCREECH = create("entity.screech");

    private ModSounds() {
    }

    private static SoundEvent create(String path) {
        ResourceLocation loc = new ResourceLocation(LegacyRoomMod.MODID, path);
        SoundEvent evt = new SoundEvent(loc).setRegistryName(loc);
        ALL.add(evt);
        return evt;
    }

    @SubscribeEvent
    public static void onRegisterSounds(RegistryEvent.Register<SoundEvent> event) {
        for (SoundEvent s : ALL) {
            event.getRegistry().register(s);
        }
    }
}
