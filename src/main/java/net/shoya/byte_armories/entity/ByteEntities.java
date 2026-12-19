package net.shoya.byte_armories.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shoya.byte_armories.RhenTutorial;

import java.util.function.Supplier;

public class ByteEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, RhenTutorial.MODID);

    /** The grappling chain fired by Peridot's Keep. Not saved; position sent every tick so it moves smoothly. */
    public static final Supplier<EntityType<ChainHookEntity>> CHAIN_HOOK = ENTITY_TYPES.register("chain_hook",
            () -> EntityType.Builder.<ChainHookEntity>of(ChainHookEntity::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .noSave()
                    .build("chain_hook"));

    /** The thrown Sunpiercer. */
    public static final Supplier<EntityType<ThrownSunpiercer>> THROWN_SUNPIERCER = ENTITY_TYPES.register("thrown_sunpiercer",
            () -> EntityType.Builder.<ThrownSunpiercer>of(ThrownSunpiercer::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("thrown_sunpiercer"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}