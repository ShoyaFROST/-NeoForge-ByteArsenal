package net.shoya.byte_armories;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.shoya.byte_armories.client.ChainHookRenderer;
import net.shoya.byte_armories.client.CooldownBarDecorator;
import net.shoya.byte_armories.client.CooldownStyles;
import net.shoya.byte_armories.client.ThrownSunpiercerRenderer;
import net.shoya.byte_armories.component.ByteComponent;
import net.shoya.byte_armories.entity.ByteEntities;
import net.shoya.byte_armories.items.OreItems;
import net.shoya.byte_armories.items.weaponItems;
import net.shoya.byte_armories.particle.BlueSoulParticle;
import net.shoya.byte_armories.particle.ByteParticles;
import net.shoya.byte_armories.particle.Glow;
import net.minecraft.client.particle.AttackSweepParticle;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(RhenTutorial.MODID)
public class RhenTutorial {
    public static final String MODID = "byte_armories";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RhenTutorial(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        ModCreativeModeTab.register(modEventBus);
        ByteParticles.register(modEventBus);
        net.shoya.byte_armories.combat.OffhandCooldown.register(modEventBus);
        net.shoya.byte_armories.holster.Holster.register(modEventBus);

        OreItems.register(modEventBus);
        weaponItems.register(modEventBus);
        ByteComponent.register(modEventBus);
        ByteEntities.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, net.shoya.byte_armories.client.HolsterConfig.SPEC, "byte_armories-holster.toml");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ByteParticles.BlueSoulParticle.get(), BlueSoulParticle.Provider::new);
            event.registerSpriteSet(ByteParticles.Glow.get(), Glow.Provider::new);
            event.registerSpriteSet(ByteParticles.ScytheSweep.get(), AttackSweepParticle.Provider::new);
        }

        @SubscribeEvent
        public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ByteEntities.CHAIN_HOOK.get(), ChainHookRenderer::new);
            event.registerEntityRenderer(ByteEntities.THROWN_SUNPIERCER.get(), ThrownSunpiercerRenderer::new);
        }

        // Cooldown bar in the durability slot, for every weapon (it only draws while one is recharging).
        @SubscribeEvent
        public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
            weaponItems.ITEMS.getEntries().forEach(holder ->
                    event.register(holder.get(), new CooldownBarDecorator(CooldownStyles.forItem(holder.get()))));
        }
    }
}