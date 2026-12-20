package net.shoya.byte_armories.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.shoya.byte_armories.items.weaponItems;

/**
 * The Sunpiercer thrown like a trident, with built-in LOYALTY: after it hits something (or has sat
 * in a block for a few ticks, or falls into the void) it flies back to its owner and goes into
 * their inventory with the exact stack, enchantments included. The client draws a string between
 * the owner's hand and the spear while it is returning (client/ThrownSunpiercerRenderer).
 *
 * "Returning" is the arrow's no-physics flag (isNoPhysics), which vanilla already syncs to clients.
 */
public class ThrownSunpiercer extends AbstractArrow {

    private static final float THROW_DAMAGE = 9.0F;
    private static final int LOYALTY = 7;          // return strength, like Loyalty III (higher = faster)
    private static final int STUCK_TICKS = 4;      // ticks in a block before it comes back

    private boolean dealtDamage;
    private boolean hitBlock;
    private int stuckTicks;
    private int returnTicks;

    public ThrownSunpiercer(EntityType<? extends ThrownSunpiercer> type, Level level) {
        super(type, level);
    }

    public ThrownSunpiercer(Level level, LivingEntity owner, ItemStack stack) {
        // the stack is also the "weapon", so its enchantments (sharpness, fire aspect...) apply to hits
        super(ByteEntities.THROWN_SUNPIERCER.get(), owner, level, stack, stack);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(weaponItems.sunpiercer.get());
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    // ------------------------------------------------------------------
    // Loyalty
    // ------------------------------------------------------------------

    @Override
    public void tick() {
        if (hitBlock && ++stuckTicks > STUCK_TICKS) {
            dealtDamage = true;
        }
        boolean lost = getY() < level().getMinBuildHeight() - 16;   // fell into the void: call it back

        Entity owner = getOwner();
        boolean ownerCanReceive = owner != null && owner.isAlive()
                && !(owner instanceof Player player && player.isSpectator());

        if (ownerCanReceive && (dealtDamage || isNoPhysics() || lost)) {
            setNoPhysics(true);   // flies through blocks and is synced to clients (they draw the string)
            Vec3 toOwner = owner.getEyePosition().subtract(position());
            setPosRaw(getX(), getY() + toOwner.y * 0.015 * LOYALTY, getZ());
            if (level().isClientSide) {
                yOld = getY();
            }
            setDeltaMovement(getDeltaMovement().scale(0.95).add(toOwner.normalize().scale(0.05 * LOYALTY)));
            if (returnTicks == 0) {
                playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
            }
            returnTicks++;
        } else if (!level().isClientSide && isNoPhysics() && !ownerCanReceive) {
            setNoPhysics(false);  // owner died / left: stop returning and drop like a normal arrow
        }
        super.tick();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        hitBlock = true;
    }

    /** Only the owner can pick it up while it is on its way back. */
    @Override
    public void playerTouch(Player player) {
        if (getOwner() == null || getOwner() == player) {
            super.playerTouch(player);
        }
    }

    // ------------------------------------------------------------------
    // Damage (trident-style: a flat hit, then it comes back)
    // ------------------------------------------------------------------

    /** Once it has hit something it must not hit anything else on the way back. */
    @Override
    protected EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
        return dealtDamage ? null : super.findHitEntity(start, end);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Entity owner = getOwner();
        DamageSource source = damageSources().trident(this, owner == null ? this : owner);

        float damage = THROW_DAMAGE;
        ItemStack weapon = getWeaponItem();
        if (weapon != null && level() instanceof ServerLevel serverLevel) {
            damage = EnchantmentHelper.modifyDamage(serverLevel, weapon, target, source, damage);
        }

        dealtDamage = true;
        if (target.hurt(source, damage)) {
            if (target.getType() == EntityType.ENDERMAN) {
                return;
            }
            if (weapon != null && level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, target, source, weapon);
            }
            if (target instanceof LivingEntity living) {
                Vec3 flight = getDeltaMovement();
                double length = Math.hypot(flight.x, flight.z);
                if (length > 1.0E-4) {
                    living.knockback(0.6, -flight.x / length, -flight.z / length);
                }
            }
        }
        setDeltaMovement(getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
    }

    // ------------------------------------------------------------------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("DealtDamage", dealtDamage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        dealtDamage = tag.getBoolean("DealtDamage");
    }
}