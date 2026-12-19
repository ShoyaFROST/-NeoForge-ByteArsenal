package net.shoya.byte_armories.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.shoya.byte_armories.items.PeridotsKeep;

/**
 * Grappling chain fired by Peridot's Keep.
 *
 *  FLYING     travels at SPEED blocks/tick until it hits a block or a living entity, or runs out of range.
 *  HOOKED     stuck to the block / entity: the OWNER is pulled towards the hook until close, the pull
 *             runs out, or the owner sneaks.
 *  RETRACTING flies back to the owner and disappears (after a miss, or when the grapple ends).
 *
 * All logic runs on the server. The client only receives the position (updateInterval 1) and draws
 * the chain in client/ChainHookRenderer.
 */
public class ChainHookEntity extends Projectile {

    // ---- tuning ---------------------------------------------------------
    public static final double SPEED = 2.2;             // blocks per tick while flying (lower = more delay)
    public static final double MAX_RANGE = 20.0;        // blocks before it gives up
    private static final double RETRACT_SPEED = 2.5;    // blocks per tick on the way back
    private static final double PULL_SPEED = 1.1;       // blocks per tick the owner is pulled at
    private static final double PULL_EASE = 0.35;       // 0..1, how fast the owner reaches PULL_SPEED
    private static final double STOP_DISTANCE = 2.5;    // stop pulling this close to the hook
    private static final int MAX_PULL_TICKS = 50;       // hard limit on a single pull

    private enum State { FLYING, HOOKED, RETRACTING }

    private State state = State.FLYING;
    private int hookedEntityId = -1;
    private int stateTicks;
    private double travelled;

    public ChainHookEntity(EntityType<? extends ChainHookEntity> type, Level level) {
        super(type, level);
    }

    public ChainHookEntity(Level level, Player owner) {
        this(ByteEntities.CHAIN_HOOK.get(), level);
        setOwner(owner);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public Player getPlayerOwner() {
        return getOwner() instanceof Player p ? p : null;
    }

    /** The hook this player currently has out, if any. */
    public static ChainHookEntity findActive(ServerLevel level, Player player) {
        return level.getEntitiesOfClass(ChainHookEntity.class, player.getBoundingBox().inflate(64.0),
                h -> h.getOwner() == player).stream().findFirst().orElse(null);
    }

    /** Called when the player clicks again: reel the chain back in. */
    public void recall() {
        if (state != State.RETRACTING) {
            startRetract();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && entity instanceof LivingEntity && entity != getOwner();
    }

    // ------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        if (!(getOwner() instanceof Player player) || !player.isAlive() || !holdsKeep(player)
                || distanceToSqr(player) > 64.0 * 64.0) {
            discard();
            return;
        }

        switch (state) {
            case FLYING -> tickFlying();
            case HOOKED -> tickHooked(player);
            case RETRACTING -> tickRetracting(player);
        }
    }

    private static boolean holdsKeep(Player player) {
        return player.getMainHandItem().getItem() instanceof PeridotsKeep
                || player.getOffhandItem().getItem() instanceof PeridotsKeep;
    }

    private void tickFlying() {
        Vec3 motion = getDeltaMovement();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            hitTargetOrDeflectSelf(hit);
            if (state != State.FLYING) return;   // it latched on
        }
        setPos(position().add(motion));
        travelled += motion.length();
        if (travelled >= MAX_RANGE) {
            startRetract();
        }
    }

    private void tickHooked(Player player) {
        Vec3 anchor;
        if (hookedEntityId != -1) {
            Entity hooked = level().getEntity(hookedEntityId);
            if (hooked == null || !hooked.isAlive()) {
                startRetract();
                return;
            }
            anchor = hooked.position().add(0, hooked.getBbHeight() * 0.5, 0);
            setPos(anchor);
        } else {
            anchor = position();
        }

        stateTicks++;
        Vec3 center = player.position().add(0, player.getBbHeight() * 0.5, 0);
        Vec3 toAnchor = anchor.subtract(center);
        double dist = toAnchor.length();
        if (dist < STOP_DISTANCE || stateTicks > MAX_PULL_TICKS || player.isShiftKeyDown()) {
            startRetract();
            return;
        }

        // Ease the owner's velocity towards the pull velocity (slight wind-up, then a strong tug).
        Vec3 wanted = toAnchor.scale(PULL_SPEED / dist);
        Vec3 velocity = player.getDeltaMovement();
        Vec3 next = velocity.add(wanted.subtract(velocity).scale(PULL_EASE));
        if (player.onGround() && next.y < 0.2) {
            next = new Vec3(next.x, 0.2, next.z);   // lift off the ground so you don't scrape along it
        }
        player.setDeltaMovement(next);
        player.hurtMarked = true;      // send the new velocity to the player's client
        player.resetFallDistance();
    }

    private void tickRetracting(Player player) {
        Vec3 toOwner = player.getEyePosition().subtract(position());
        double len = toOwner.length();
        if (len < 1.5) {
            discard();
            return;
        }
        setPos(position().add(toOwner.scale(Math.min(RETRACT_SPEED, len) / len)));
    }

    private void startRetract() {
        state = State.RETRACTING;
        hookedEntityId = -1;
        setDeltaMovement(Vec3.ZERO);
    }

    // ------------------------------------------------------------------

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        setPos(hit.getLocation());
        setDeltaMovement(Vec3.ZERO);
        state = State.HOOKED;
        hookedEntityId = -1;
        stateTicks = 0;
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        setDeltaMovement(Vec3.ZERO);
        state = State.HOOKED;
        hookedEntityId = hit.getEntity().getId();
        stateTicks = 0;
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 1.0F, 1.2F);
    }
}