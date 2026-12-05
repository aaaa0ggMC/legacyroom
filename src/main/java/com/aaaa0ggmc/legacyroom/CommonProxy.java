package com.aaaa0ggmc.legacyroom;

import com.aaaa0ggmc.legacyroom.gameplay.WorldGenGlitchSeam;
import com.aaaa0ggmc.legacyroom.init.ModDimensions;
import com.aaaa0ggmc.legacyroom.init.ModEntities;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event) {
        ModDimensions.registerDimensions();
        ModEntities.registerEntities();
    }

    public void init(FMLInitializationEvent event) {
        ModEntities.registerSpawns();
        WorldGenGlitchSeam.register();
    }

    public void postInit(FMLPostInitializationEvent event) {
    }
}
