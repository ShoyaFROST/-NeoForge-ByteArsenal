package net.shoya.byte_armories.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shoya.byte_armories.RhenTutorial;

public class ByteComponents {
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

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}