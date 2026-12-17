package net.shoya.byte_armories.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class EntityTargeting {
    private EntityTargeting() {}

    /**
     * First living, non-allied entity along the player's look direction within range,
     * not hidden behind a solid block. inflate = extra aim forgiveness around hitboxes.
     */
    public static LivingEntity findLookTarget(Level level, Player player, double range, double inflate) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(range));

        HitResult blocks = level.clip(new ClipContext(eye, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double limit = blocks.getType() == HitResult.Type.MISS
                ? range : blocks.getLocation().distanceTo(eye);

        AABB search = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        LivingEntity best = null;
        double bestDist = limit;

        for (Entity e : level.getEntities(player, search,
                x -> x instanceof LivingEntity && x.isAlive() && !x.isSpectator() && !player.isAlliedTo(x))) {
            Optional<Vec3> hit = e.getBoundingBox().inflate(inflate).clip(eye, end);
            if (hit.isPresent()) {
                double d = eye.distanceTo(hit.get());
                if (d < bestDist) {
                    best = (LivingEntity) e;
                    bestDist = d;
                }
            }
        }
        return best;
    }
}