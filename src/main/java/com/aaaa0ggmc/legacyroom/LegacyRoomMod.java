package com.aaaa0ggmc.legacyroom;

import com.aaaa0ggmc.legacyroom.core.LegacyRoomCommand;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = LegacyRoomMod.MODID,
        name = LegacyRoomMod.NAME,
        version = LegacyRoomMod.VERSION,
        acceptedMinecraftVersions = "[1.12.2]"
)
public final class LegacyRoomMod {
    public static final String MODID = "legacyroom";
    public static final String NAME = "LegacyRoom";
    public static final String VERSION = "0.1.0";

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static LegacyRoomMod instance;

    @SidedProxy(
            clientSide = "com.aaaa0ggmc.legacyroom.ClientProxy",
            serverSide = "com.aaaa0ggmc.legacyroom.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new LegacyRoomCommand());
    }
}
