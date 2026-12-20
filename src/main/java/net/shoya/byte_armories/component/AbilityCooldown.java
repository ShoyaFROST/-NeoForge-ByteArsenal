package net.shoya.byte_armories.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * An ability cooldown stored ON the item stack (so it survives hotbar swaps and relogs and is synced
 * to the client). The client draws it in the durability-bar slot (client/CooldownBarDecorator).
 *
 * Use from any item:
 *   if (!AbilityCooldown.isReady(stack, level.getGameTime())) return fail;
 *   ... do the ability ...
 *   AbilityCooldown.start(stack, level.getGameTime(), 60);   // 60 ticks = 3 seconds
 *
 * @param readyAt game time (ticks) at which the ability is ready again
 * @param total   length of this cooldown in ticks (used to size the bar)
 */
public record AbilityCooldown(long readyAt, int total) {

    public static final Codec<AbilityCooldown> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("ready_at").forGetter(AbilityCooldown::readyAt),
            Codec.INT.fieldOf("total").forGetter(AbilityCooldown::total)
    ).apply(instance, AbilityCooldown::new));

    public static final StreamCodec<ByteBuf, AbilityCooldown> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, AbilityCooldown::readyAt,
            ByteBufCodecs.VAR_INT, AbilityCooldown::total,
            AbilityCooldown::new);

    /** Starts (or restarts) the cooldown on this stack. Call on the server. */
    public static void start(ItemStack stack, long now, int ticks) {
        stack.set(ByteComponent.ABILITY_COOLDOWN.get(), new AbilityCooldown(now + ticks, ticks));
    }

    /** Ticks left, 0 when ready. */
    public static long remaining(ItemStack stack, long now) {
        AbilityCooldown cooldown = stack.get(ByteComponent.ABILITY_COOLDOWN.get());
        if (cooldown == null) return 0;
        long left = cooldown.readyAt() - now;
        // left > total can only happen if the world clock went backwards (different world / save).
        return (left <= 0 || left > cooldown.total()) ? 0 : left;
    }

    public static boolean isReady(ItemStack stack, long now) {
        return remaining(stack, now) == 0;
    }

    /** 0..1 recharge progress, 1 = ready. */
    public static float charge(ItemStack stack, long now) {
        AbilityCooldown cooldown = stack.get(ByteComponent.ABILITY_COOLDOWN.get());
        long left = remaining(stack, now);
        if (cooldown == null || left == 0) return 1.0F;
        return 1.0F - (float) left / cooldown.total();
    }
}