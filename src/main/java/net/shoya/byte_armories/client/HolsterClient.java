package net.shoya.byte_armories.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.holster.Holster;
import net.shoya.byte_armories.holster.OpenHolsterPayload;
import org.lwjgl.glfw.GLFW;

/** Client wiring for the holster: key, screen and the body layer. */
@EventBusSubscriber(modid = RhenTutorial.MODID, value = Dist.CLIENT)
public class HolsterClient {

    public static final KeyMapping OPEN_KEY = new KeyMapping(
            "key.byte_armories.holster", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.byte_armories");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_KEY);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Holster.MENU.get(), HolsterScreen::new);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new HolsterLayer(renderer));
            }
        }
    }

    /** Curios is optional: only touch its classes when it is installed. */
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("curios")) {
            event.enqueueWork(CuriosHolsterRenderer::registerAll);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new OpenHolsterPayload());
            }
        }
    }
}