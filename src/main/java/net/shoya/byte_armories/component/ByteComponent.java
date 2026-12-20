package net.shoya.byte_armories.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shoya.byte_armories.RhenTutorial;

public class ByteComponent {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, RhenTutorial.MODID);

    /** Game time (ticks) at which the chain mace can fire again. Saved to disk and synced to the client. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> CHAIN_READY_AT =
            COMPONENTS.register("chain_ready_at", () -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build());

    /** Game time (ticks) of the last off-hand swing of the Crimson Fang. Drives its own cooldown + crosshair bar. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> OFFHAND_LAST_ATTACK =
            COMPONENTS.register("offhand_last_attack", () -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build());

    // ------------------------------------------------------------------
    // Marker components: put one on an item and it gets the behaviour.
    // ------------------------------------------------------------------

    /** Item attacks with right click when held in the OFF hand (see combat/OffhandAttackEvents). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> OFFHAND_ATTACK =
            COMPONENTS.register("offhand_attack", () -> DataComponentType.<Unit>builder()
                    .persistent(Unit.CODEC)
                    .networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
                    .build());

    /** Hits from this weapon ignore the target's invulnerability frames (see combat/IFrameEvents). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> IGNORE_IFRAMES =
            COMPONENTS.register("ignore_iframes", () -> DataComponentType.<Unit>builder()
                    .persistent(Unit.CODEC)
                    .networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
                    .build());

    // ------------------------------------------------------------------
    // Sunpiercer
    // ------------------------------------------------------------------

    /** true = throw mode, false/absent = spear mode (lunge + beam). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SUNPIERCER_THROW =
            COMPONENTS.register("sunpiercer_throw", () -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    /** Game time when the Sunpiercer can lunge again (stops lunge spam). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> LUNGE_READY_AT =
            COMPONENTS.register("lunge_ready_at", () -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build());

    // ------------------------------------------------------------------
    // Generic ability cooldown (drawn in the durability-bar slot). See AbilityCooldown.
    // ------------------------------------------------------------------

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AbilityCooldown>> ABILITY_COOLDOWN =
            COMPONENTS.register("ability_cooldown", () -> DataComponentType.<AbilityCooldown>builder()
                    .persistent(AbilityCooldown.CODEC)
                    .networkSynchronized(AbilityCooldown.STREAM_CODEC)
                    .build());

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}