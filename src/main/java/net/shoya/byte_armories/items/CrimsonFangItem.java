package net.shoya.byte_armories.items;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.shoya.byte_armories.util.EntityTargeting;

/**
 * A sword that, when held in the OFF hand, attacks the entity you are looking at on right click.
 *
 * The attack is the real vanilla Player.attack(): to make it use this sword, the main-hand and
 * off-hand stacks (and their attribute modifiers) are swapped for the duration of the call and
 * swapped back right after. Enchantments, fire aspect, knockback, crits, sweep and durability
 * therefore all behave like a normal swing.
 *
 * Note: use() is only reached for the off hand if the main-hand item did not consume the click
 * (an empty hand or a plain sword passes the click on; the chain mace does when it fires).
 */
public class CrimsonFangItem extends SwordItem {

    public CrimsonFangItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (hand != InteractionHand.OFF_HAND) {
            return InteractionResultHolder.pass(stack);          // main hand: behave like a normal sword
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        double reach = player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        LivingEntity target = EntityTargeting.findLookTarget(level, player, reach, 0.1);
        if (target == null) {
            return InteractionResultHolder.pass(stack);
        }

        if (level instanceof ServerLevel) {
            offhandAttack(player, target);
        }
        // The client uses this result to play the off-hand swing animation.
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void offhandAttack(Player player, LivingEntity target) {
        Inventory inv = player.getInventory();
        ItemStack main = inv.items.get(inv.selected);
        ItemStack off = inv.offhand.get(0);

        swapModifiers(player, main, off);
        inv.items.set(inv.selected, off);
        inv.offhand.set(0, main);
        try {
            player.attack(target);
            // Cooldown from this sword's attack speed (shown as the usual grey overlay).
            player.getCooldowns().addCooldown(this, Math.max(1, Math.round(player.getCurrentItemAttackStrengthDelay())));
        } finally {
            inv.items.set(inv.selected, main);
            inv.offhand.set(0, off);
            swapModifiers(player, off, main);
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