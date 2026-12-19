package net.shoya.byte_armories.combat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.component.ByteComponent;

/**
 * Data-driven: any weapon with the byte_armories:ignore_iframes component clears the target's
 * invulnerability frames right before its hit is processed, so rapid hits all land in full.
 * Works for normal swings and for the off-hand swing (the weapon is in the main hand during it).
 */
@EventBusSubscriber(modid = RhenTutorial.MODID)
public class IFrameEvents {

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon != null && weapon.has(ByteComponent.IGNORE_IFRAMES.get())) {
            event.getEntity().invulnerableTime = 0;
        }
    }
}