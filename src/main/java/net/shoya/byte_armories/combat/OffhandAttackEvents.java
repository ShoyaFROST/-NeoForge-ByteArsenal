package net.shoya.byte_armories.combat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.component.ByteComponent;
import net.shoya.byte_armories.util.EntityTargeting;

/**
 * Data-driven off-hand attack.
 *
 * Any item carrying the byte_armories:offhand_attack component attacks the entity you are
 * looking at when you right click while it is in the OFF hand. No item subclass needed:
 *
 *     new Item.Properties().component(ByteComponent.OFFHAND_ATTACK.get(), Unit.INSTANCE)
 *
 * The attack is the real vanilla Player.attack(): the main-hand and off-hand stacks (and their
 * attribute modifiers) are swapped for the duration of the call, so enchantments, fire aspect,
 * knockback, crits, sweep and durability behave like a normal swing. The off hand has its own
 * cooldown (OffhandCooldown) and the main hand's vanilla charge is saved and restored.
 *
 * The main hand is always handled first by Minecraft, so this only runs when the main-hand item
 * did not consume the right click.
 */
@EventBusSubscriber(modid = RhenTutorial.MODID)
public class OffhandAttackEvents {

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.OFF_HAND) return;

        ItemStack stack = event.getItemStack();
        if (!stack.has(ByteComponent.OFFHAND_ATTACK.get())) return;

        Player player = event.getEntity();
        Level level = event.getLevel();

        double reach = player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        LivingEntity target = EntityTargeting.findLookTarget(level, player, reach, 0.1);
        if (target == null) return;   // nothing to hit: let the item do its normal right-click

        if (!level.isClientSide) {
            attack(player, target);
        }
        // Own off-hand cooldown on both sides (the client draws it under the crosshair).
        OffhandCooldown.reset(player);
        // Off-hand swing animation without resetting the main-hand charge.
        player.swing(InteractionHand.OFF_HAND, false);

        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }

    private static void attack(Player player, LivingEntity target) {
        Inventory inv = player.getInventory();
        ItemStack main = inv.items.get(inv.selected);
        ItemStack off = inv.offhand.get(0);

        // The main hand's charge, saved so the off-hand swing leaves it exactly as it was.
        int mainCharge = player.attackStrengthTicker;

        // Belt and braces: IFrameEvents already handles this for every hit by the weapon.
        if (off.has(ByteComponent.IGNORE_IFRAMES.get())) {
            target.invulnerableTime = 0;
        }

        swapModifiers(player, main, off);
        inv.items.set(inv.selected, off);
        inv.offhand.set(0, main);
        try {
            // attack() scales damage by the charge: give it the off hand's own charge instead.
            player.attackStrengthTicker = player.getData(OffhandCooldown.TICKS);
            player.attack(target);
        } finally {
            inv.items.set(inv.selected, main);
            inv.offhand.set(0, off);
            swapModifiers(player, off, main);
            player.attackStrengthTicker = mainCharge; // attack() reset it to 0
        }
    }

    /** Moves the "main hand" attribute modifiers (damage, speed, ...) from one stack to another. */
    private static void swapModifiers(Player player, ItemStack remove, ItemStack add) {
        remove.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            AttributeInstance instance = player.getAttributes().getInstance(attribute);
            if (instance != null) {
                instance.removeModifier(modifier.id());
            }
        });
        add.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            AttributeInstance instance = player.getAttributes().getInstance(attribute);
            if (instance != null) {
                instance.removeModifier(modifier.id());
                instance.addTransientModifier(modifier);
            }
        });
    }
}