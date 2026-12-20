package net.shoya.byte_armories.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.shoya.byte_armories.RhenTutorial;

/** Registers how weapons are drawn when worn in Curios slots. */
@EventBusSubscriber(modid = RhenTutorial.MODID, value = Dist.CLIENT)
public class HolsterClient {

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(CuriosHolsterRenderer::registerAll);
    }
}