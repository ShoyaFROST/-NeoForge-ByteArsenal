package net.shoya.byte_armories.items;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.shoya.byte_armories.client.ClientTime;
import net.shoya.byte_armories.component.ByteComponent;
import net.shoya.byte_armories.util.EntityTargeting;

/**
 * Behaves like the vanilla mace (smash attack, fall damage bonus, wind burst / density / breach)
 * because it extends MaceItem, plus:
 *  - right click fires a chain that reels in the first living entity you are looking at
 *  - the chain cooldown is drawn in the durability bar slot
 *  - never loses durability (registered without durability + UNBREAKABLE)
 */
public class PeridotsKeep extends MaceItem {

    public static final int COOLDOWN_TICKS = 1;   // 8 seconds
    private static final double RANGE = 20.0;       // blocks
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

        if (ticksLeft(stack, level.getGameTime()) > 0) {
            return InteractionResultHolder.fail(stack);
        }

        LivingEntity target = EntityTargeting.findLookTarget(level, player, RANGE, 0.35);
        if (target == null) {
            return InteractionResultHolder.fail(stack); // miss: no cooldown used
        }

        if (level instanceof ServerLevel serverLevel) {
            fireChain(serverLevel, player, target);
            stack.set(ByteComponent.CHAIN_READY_AT.get(), level.getGameTime() + COOLDOWN_TICKS);
        }
        player.swing(hand, false);
        return InteractionResultHolder.consume(stack);
    }

    private static void fireChain(ServerLevel level, Player player, LivingEntity target) {
        Vec3 from = player.getEyePosition().add(0, -0.3, 0);
        Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0);

        // Chain visual: a line of particles from you to the target.
        Vec3 line = to.subtract(from);
        int steps = Math.max(1, (int) (line.length() * 2));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.add(line.scale(i / (double) steps));
            level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }

        // Reel in: one velocity impulse towards the player (tune these numbers).
        Vec3 toPlayer = from.subtract(to);
        double dist = toPlayer.length();
        Vec3 motion = toPlayer.normalize()
                .scale(Math.min(0.5 + dist * 0.12, 2.5))
                .add(0, 0.08, 0);
        target.setDeltaMovement(motion);
        target.hurtMarked = true;   // forces the velocity to be sent to clients (needed for players)
        target.fallDistance = 0;

        level.playSound(null, player.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
        level.playSound(null, target.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 1.0F, 0.9F);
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