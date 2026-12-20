package net.shoya.byte_armories.holster;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.shoya.byte_armories.RhenTutorial;

import java.util.function.Supplier;

/**
 * The two body slots (back + hip): storage, menu type and the "open" packet.
 * Items in these slots are drawn on the player (see client/HolsterLayer).
 */
@EventBusSubscriber(modid = RhenTutorial.MODID)
public class Holster {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RhenTutorial.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, RhenTutorial.MODID);

    /** Saved with the player, kept on death/respawn, and synced to every player who can see them. */
    public static final Supplier<AttachmentType<HolsterData>> DATA = ATTACHMENTS.register("holster",
            () -> AttachmentType.builder(() -> HolsterData.EMPTY)
                    .serialize(HolsterData.CODEC)
                    .copyOnDeath()
                    .sync(HolsterData.STREAM_CODEC)
                    .build());

    public static final Supplier<MenuType<HolsterMenu>> MENU = MENUS.register("holster",
            () -> new MenuType<>(HolsterMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        MENUS.register(modBus);
    }

    public static void open(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new HolsterMenu(id, inventory, new HolsterContainer(player)),
                Component.translatable("container.byte_armories.holster")));
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(OpenHolsterPayload.TYPE, OpenHolsterPayload.CODEC,
                (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        open(player);
                    }
                });
    }
}
