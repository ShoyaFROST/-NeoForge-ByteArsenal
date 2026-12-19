package net.shoya.byte_armories.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.shoya.byte_armories.items.weaponItems;

/**
 * The Sunpiercer thrown like a trident: flies like an arrow, hurts what it hits, sticks in the
 * ground/target and can be picked up again (the exact stack, enchantments included, comes back).
 */
public class ThrownSunpiercer extends AbstractArrow {

    public ThrownSunpiercer(EntityType<? extends ThrownSunpiercer> type, Level level) {
        super(type, level);
        setBaseDamage(3.0);   // damage = speed (~2.5) * base damage
    }

    public ThrownSunpiercer(Level level, LivingEntity owner, ItemStack stack) {
        super(ByteEntities.THROWN_SUNPIERCER.get(), owner, level, stack, null);
        setBaseDamage(3.0);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(weaponItems.sunpiercer.get());
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }
}