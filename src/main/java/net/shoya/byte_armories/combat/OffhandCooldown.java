package net.shoya.byte_armories.combat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.shoya.byte_armories.RhenTutorial;

import java.util.function.Supplier;

@EventBusSubscriber(modid = RhenTutorial.MODID)
public class OffhandCooldown {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RhenTutorial.MODID);

    public static final Supplier<AttachmentType<Integer>> TICKS =
            ATTACHMENTS.register("offhand_ticks", () -> AttachmentType.builder(() -> 1000).build());

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        p.setData(TICKS, Math.min(p.getData(TICKS) + 1, 1000));
    }

    public static void reset(Player player) {
        player.setData(TICKS, 0);
    }

    public static float delay(Player player) {
        ItemStack stack = player.getOffhandItem();
        double speed = 4.0; // player's base attack speed
        ItemAttributeModifiers mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry e : mods.modifiers()) {
            if (e.attribute().is(Attributes.ATTACK_SPEED) && e.slot().test(EquipmentSlot.MAINHAND)
                    && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                speed += e.modifier().amount();
            }
        }
        return (float) (20.0 / Math.max(speed, 0.1));
    }

    public static float scale(Player player, float partialTick) {
        return Math.min(1.0F, (player.getData(TICKS) + partialTick) / delay(player));
    }
}
