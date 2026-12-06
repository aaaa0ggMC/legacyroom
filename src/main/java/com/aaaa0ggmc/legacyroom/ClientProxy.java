package com.aaaa0ggmc.legacyroom;

import com.aaaa0ggmc.legacyroom.client.render.entity.RenderAnimation;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderBacteria;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderDeathmoth;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderFaceling;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderHound;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderHydroWraith;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderPartygoer;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderPoolSeat;
import com.aaaa0ggmc.legacyroom.client.render.entity.RenderSmiler;
import com.aaaa0ggmc.legacyroom.client.render.level.BackroomsSkyRenderer;
import com.aaaa0ggmc.legacyroom.entity.EntityAnimation;
import com.aaaa0ggmc.legacyroom.entity.EntityBacteria;
import com.aaaa0ggmc.legacyroom.entity.EntityDeathmoth;
import com.aaaa0ggmc.legacyroom.entity.EntityFaceling;
import com.aaaa0ggmc.legacyroom.entity.EntityHound;
import com.aaaa0ggmc.legacyroom.entity.EntityHydroWraith;
import com.aaaa0ggmc.legacyroom.entity.EntityPartygoer;
import com.aaaa0ggmc.legacyroom.entity.EntityPoolSeat;
import com.aaaa0ggmc.legacyroom.entity.EntitySmiler;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(EntityBacteria.class, RenderBacteria::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityHound.class, RenderHound::new);
        RenderingRegistry.registerEntityRenderingHandler(EntitySmiler.class, RenderSmiler::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityHydroWraith.class, RenderHydroWraith::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityFaceling.class, RenderFaceling::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityDeathmoth.class, RenderDeathmoth::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityAnimation.class, RenderAnimation::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPartygoer.class, RenderPartygoer::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPoolSeat.class, RenderPoolSeat::new);
        BackroomsSkyRenderer.attachToWorldProviders();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }
}
