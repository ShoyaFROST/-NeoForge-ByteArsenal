package net.shoya.byte_armories.combat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingSwingEvent;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.items.SunpiercerItem;

/** Lunge: every main-hand swing (jab) with the Sunpiercer in spear mode dashes you forward. */
@EventBusSubscriber(modid = RhenTutorial.MODID)
public class SunpiercerEvents {

    @SubscribeEvent
    public static void onSwing(LivingSwingEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SunpiercerItem) {
            SunpiercerItem.lunge(player, stack);
        }
    }
}