package net.shoya.byte_armories.items;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.shoya.byte_armories.client.ClientTime;
import net.shoya.byte_armories.component.ByteComponent;
import net.shoya.byte_armories.entity.ChainHookEntity;

/**
 * Behaves like the vanilla mace (smash attack, fall damage bonus, wind burst / density / breach)
 * because it extends MaceItem, and like a sword for sweeping (SWORD_SWEEP ability), plus:
 *  - right click shoots a chain hook (ChainHookEntity). It flies out at a fixed speed and, when it
 *    latches onto a block or entity, PULLS YOU towards it. Right click again to reel it in early.
 *  - the cooldown is drawn in the durability bar slot
 *  - never loses durability (registered without durability + UNBREAKABLE)
 */
public class PeridotsKeep extends MaceItem {

    public static final int COOLDOWN_TICKS = 1;   // ticks between shots (set to 160 for 8 seconds)
    private static final int BAR_COLOR = 0x55D7FF;  // RGB

    public PeridotsKeep(Properties properties) {
        super(properties);
    }

    // ------------------------------------------------------------------
    // Right click
    // ------------------------------------------------------------------

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // A hook is already out: this click reels it back in (works even during the cooldown).
        if (level instanceof ServerLevel serverLevel) {
            ChainHookEntity active = ChainHookEntity.findActive(serverLevel, player);
            if (active != null) {
                active.recall();
                player.swing(hand, false);
                return InteractionResultHolder.consume(stack);
            }
        }

        if (ticksLeft(stack, level.getGameTime()) > 0) {
            return InteractionResultHolder.fail(stack);
        }

        if (level instanceof ServerLevel serverLevel) {
            launchHook(serverLevel, player);
            stack.set(ByteComponent.CHAIN_READY_AT.get(), level.getGameTime() + COOLDOWN_TICKS);
        }
        player.swing(hand, false);
        return InteractionResultHolder.consume(stack);
    }

    private static void launchHook(ServerLevel level, Player player) {
        Vec3 look = player.getLookAngle();
        ChainHookEntity hook = new ChainHookEntity(level, player);
        hook.setPos(player.getEyePosition().add(look.scale(0.5)).add(0, -0.25, 0));
        hook.shoot(look.x, look.y, look.z, (float) ChainHookEntity.SPEED, 0.0F);
        level.addFreshEntity(hook);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.8F, 0.9F);
    }

    // ------------------------------------------------------------------
    // Sweeps like a sword (vanilla's sweep checks this ability instead of "is a SwordItem")
    // ------------------------------------------------------------------

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        if (ability == ItemAbilities.SWORD_SWEEP) return true;
        return super.canPerformAction(stack, ability);
    }

    // ------------------------------------------------------------------
    // Cooldown stored on the stack
    // ------------------------------------------------------------------

    private static long ticksLeft(ItemStack stack, long now) {
        Long readyAt = stack.get(ByteComponent.CHAIN_READY_AT.get());
        if (readyAt == null) return 0;
        long left = readyAt - now;
        // left > COOLDOWN_TICKS can only happen if the world clock went backwards
        // (different world / save), so treat it as ready.
        return (left <= 0 || left > COOLDOWN_TICKS) ? 0 : left;
    }

    // ------------------------------------------------------------------
    // Cooldown drawn in the durability bar slot (client side)
    // ------------------------------------------------------------------

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return ticksLeft(stack, ClientTime.gameTime()) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        long left = ticksLeft(stack, ClientTime.gameTime());
        // bar fills up as the cooldown recharges; use (13 * left / COOLDOWN) to make it drain instead
        return Math.round(13.0F * (COOLDOWN_TICKS - left) / COOLDOWN_TICKS);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    // Optional: stops the held item dipping when the cooldown component changes.
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}