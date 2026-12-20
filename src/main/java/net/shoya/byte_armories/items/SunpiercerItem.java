package net.shoya.byte_armories.items;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.shoya.byte_armories.RhenTutorial;
import net.shoya.byte_armories.component.AbilityCooldown;
import net.shoya.byte_armories.component.ByteComponent;
import net.shoya.byte_armories.entity.ThrownSunpiercer;
import net.shoya.byte_armories.util.EntityTargeting;

import java.util.List;

/**
 * Sunpiercer: one item, two modes. Shift + right click switches between them.
 *
 *  SPEAR mode  - long-reach jab (left click) that also LUNGES you forward (Lunge III: costs 5 hunger,
 *                like the 26.x spear). HOLD right click: while you hold it, anything you run into in front
 *                of you is hit for damage based on your closing SPEED (like the 26.x spear's charge attack,
 *                enchantments included), and the sun beam charges up. Release to fire the beam.
 *  THROW mode  - hold right click and release to throw it like a trident. It can be picked up again.
 *
 * The mode lives in the byte_armories:sunpiercer_throw component. The lunge is triggered from
 * onEntitySwing (every main-hand swing). Registered unbreakable, so no durability is ever used.
 */
public class SunpiercerItem extends Item {

    // ---- tuning ---------------------------------------------------------
    private static final int USE_DURATION = 72000;
    public static final int THROW_MIN_CHARGE = 10;    // ticks held before a throw counts
    public static final int BEAM_MIN_CHARGE = 20;     // ticks held before the beam can fire
    public static final int BEAM_FULL_CHARGE = 40;    // ticks held for a full-power beam
    private static final int ACTION_COOLDOWN = 60;    // vanilla cooldown overlay after a beam
    private static final double BEAM_RANGE = 40.0;
    private static final float BEAM_DAMAGE_MIN = 6.0F;
    private static final float BEAM_DAMAGE_MAX = 16.0F;

    // Held-right-click "charge attack": damage from how fast you close in on the target.
    private static final double KINETIC_MIN_SPEED = 0.15;   // blocks/tick closing speed needed (~3 b/s)
    private static final double KINETIC_FACTOR = 14.0;      // extra damage per block/tick (sprint ~ +4, lunge ~ +17)
    private static final int KINETIC_HIT_GAP = 10;          // a target must be at least this many ticks past its i-frames

    public static final int LUNGE_HUNGER = 5;         // Lunge III
    private static final double LUNGE_SPEED = 1.2;    // blocks per tick at the start of the dash
    private static final int LUNGE_COOLDOWN_TICKS = 10;

    public SunpiercerItem(Properties properties) {
        super(properties);
    }

    /** Spear-like melee stats: long reach, fast-ish jab. */
    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 6.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.6, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(ResourceLocation.fromNamespaceAndPath(RhenTutorial.MODID, "sunpiercer_reach"),
                                1.5, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public static boolean isThrowMode(ItemStack stack) {
        return stack.getOrDefault(ByteComponent.SUNPIERCER_THROW.get(), false);
    }

    // ------------------------------------------------------------------
    // Right click: shift = switch mode, otherwise start charging
    // ------------------------------------------------------------------

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                boolean throwMode = !isThrowMode(stack);
                stack.set(ByteComponent.SUNPIERCER_THROW.get(), throwMode);
                player.displayClientMessage(Component.translatable(throwMode
                        ? "message.byte_armories.sunpiercer.throw"
                        : "message.byte_armories.sunpiercer.spear"), true);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, throwMode ? 1.3F : 0.9F);
            }
            return InteractionResultHolder.consume(stack);   // consume = no swing, so no accidental lunge
        }

        // The beam cooldown only blocks spear mode; throwing is always allowed.
        if (!isThrowMode(stack) && !AbilityCooldown.isReady(stack, level.getGameTime())) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel serverLevel) || isThrowMode(stack)) return;
        int charge = USE_DURATION - remaining;

        // Beam charging: sparks once it can fire, a ping at the start and again when full.
        if (charge >= BEAM_MIN_CHARGE && charge % 3 == 0) {
            Vec3 p = entity.getEyePosition().add(entity.getLookAngle().scale(1.0)).add(0, -0.2, 0);
            serverLevel.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 2, 0.15, 0.15, 0.15, 0.01);
        }
        if (charge == BEAM_MIN_CHARGE) {
            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8F, 1.4F);
        }
        if (charge == BEAM_FULL_CHARGE) {
            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.6F);
        }

        // Charge attack: ram whatever is in front of you while you hold right click.
        if (entity instanceof Player player) {
            ram(serverLevel, player, stack);
        }
    }

    /**
     * Damage from SPEED, like the 26.x spear's charge attack: the faster you close in on the target
     * (your movement minus its movement, along your look direction), the harder it hits.
     */
    private static void ram(ServerLevel level, Player player, ItemStack stack) {
        double reach = player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        LivingEntity target = EntityTargeting.findLookTarget(level, player, reach, 0.3);
        if (target == null || target.invulnerableTime > KINETIC_HIT_GAP) return;

        // Movement over the last tick (the server only knows positions, so use the difference).
        Vec3 playerMove = player.position().subtract(player.xo, player.yo, player.zo);
        Vec3 targetMove = target.position().subtract(target.xo, target.yo, target.zo);
        double closing = playerMove.subtract(targetMove).dot(player.getLookAngle());
        if (closing < KINETIC_MIN_SPEED) return;

        DamageSource source = level.damageSources().playerAttack(player);
        float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) + closing * KINETIC_FACTOR);
        damage = EnchantmentHelper.modifyDamage(level, stack, target, source, damage);   // sharpness etc.
        if (target.hurt(source, damage)) {
            float yawRad = player.getYRot() * ((float) Math.PI / 180F);
            target.knockback(Math.min(0.4 + closing * 1.5, 2.0), Mth.sin(yawRad), -Mth.cos(yawRad));
            EnchantmentHelper.doPostAttackEffectsWithItemSource(level, target, source, stack);   // fire aspect etc.
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(),
                    12, 0.3, 0.3, 0.3, 0.2);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel)) return;
        int charge = USE_DURATION - timeLeft;

        if (isThrowMode(stack)) {
            if (charge >= THROW_MIN_CHARGE) {
                throwSpear(serverLevel, player, stack);
            }
        } else if (charge >= BEAM_MIN_CHARGE) {
            float power = Mth.clamp((charge - BEAM_MIN_CHARGE) / (float) (BEAM_FULL_CHARGE - BEAM_MIN_CHARGE), 0.0F, 1.0F);
            fireBeam(serverLevel, player, power);
            AbilityCooldown.start(stack, level.getGameTime(), ACTION_COOLDOWN);   // bar in the durability slot
        }
    }

    // ------------------------------------------------------------------
    // Throw (like a trident)
    // ------------------------------------------------------------------

    private static void throwSpear(ServerLevel level, Player player, ItemStack stack) {
        ThrownSunpiercer thrown = new ThrownSunpiercer(level, player, stack.copyWithCount(1));
        thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);
        thrown.pickup = player.hasInfiniteMaterials()
                ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
        level.addFreshEntity(thrown);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!player.hasInfiniteMaterials()) {
            stack.shrink(1);
        }
    }

    // ------------------------------------------------------------------
    // Beam: instant, pierces every entity on the line, stops at the first block
    // ------------------------------------------------------------------

    private static void fireBeam(ServerLevel level, Player player, float power) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(BEAM_RANGE));

        BlockHitResult block = level.clip(new ClipContext(eye, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) {
            end = block.getLocation();
        }

        float damage = Mth.lerp(power, BEAM_DAMAGE_MIN, BEAM_DAMAGE_MAX);
        AABB search = new AABB(eye, end).inflate(1.0);
        for (Entity e : level.getEntities(player, search,
                x -> x instanceof LivingEntity && x.isAlive() && !x.isSpectator() && !player.isAlliedTo(x))) {
            if (e.getBoundingBox().inflate(0.4).clip(eye, end).isPresent()) {
                e.hurt(level.damageSources().indirectMagic(player, player), damage);
                e.igniteForSeconds(3.0F + 4.0F * power);
            }
        }

        // Visual: a line of sparks and flames along the beam.
        Vec3 line = end.subtract(eye);
        int steps = Math.max(1, (int) (line.length() / 0.5));
        Vec3 origin = eye.add(look.scale(0.8)).add(0, -0.2, 0);
        for (int i = 0; i <= steps; i++) {
            Vec3 p = origin.add(line.scale(i / (double) steps));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0);
            if (i % 3 == 0) {
                level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.01);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    // ------------------------------------------------------------------
    // Lunge III: every main-hand swing (jab) in spear mode dashes you forward
    // ------------------------------------------------------------------

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && entity instanceof ServerPlayer player) {
            lunge(player, stack);
        }
        return false;   // false = let the swing animation play as normal
    }

    public static void lunge(Player player, ItemStack stack) {
        if (isThrowMode(stack)) return;

        long now = player.level().getGameTime();
        Long ready = stack.get(ByteComponent.LUNGE_READY_AT.get());
        if (ready != null && ready - now > 0 && ready - now <= LUNGE_COOLDOWN_TICKS) return;

        boolean free = player.getAbilities().instabuild;
        FoodData food = player.getFoodData();
        if (!free && food.getFoodLevel() < LUNGE_HUNGER) return;   // too hungry to lunge
        if (!free) {
            food.setFoodLevel(food.getFoodLevel() - LUNGE_HUNGER);
        }

        Vec3 look = player.getLookAngle();
        Vec3 dir = new Vec3(look.x, Mth.clamp(look.y, -0.15, 0.35), look.z).normalize();
        player.setDeltaMovement(dir.scale(LUNGE_SPEED).add(0, player.onGround() ? 0.15 : 0.0, 0));
        player.hurtMarked = true;
        player.resetFallDistance();
        stack.set(ByteComponent.LUNGE_READY_AT.get(), now + LUNGE_COOLDOWN_TICKS);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    // ------------------------------------------------------------------

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(Component.translatable(isThrowMode(stack)
                ? "tooltip.byte_armories.sunpiercer.mode_throw"
                : "tooltip.byte_armories.sunpiercer.mode_spear"));
        tooltip.add(Component.translatable("tooltip.byte_armories.sunpiercer.switch"));
    }

    // Stops the held item dipping when the mode / lunge components change.
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}