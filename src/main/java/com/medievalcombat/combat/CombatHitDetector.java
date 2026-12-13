package com.medievalcombat.combat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Multi-ray directional strike approximation. Each ray is clipped against
 * blocks and the nearest valid entity contact is retained.
 */
public final class CombatHitDetector {
    private CombatHitDetector() {}

    public static EntityHitResult findTarget(ServerPlayer player, WeaponProfile weapon,
            AttackDirection attack) {
        Vec3 start = player.getEyePosition();
        Vec3 baseLook = player.getViewVector(1.0F);
        float[] samples = samplesFor(attack);
        EntityHitResult nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (float sample : samples) {
            Vec3 direction;
            if (attack == AttackDirection.OVERHEAD) {
                direction = baseLook.xRot(sample);
            } else if (attack == AttackDirection.THRUST) {
                direction = baseLook;
            } else {
                direction = baseLook.yRot(sample);
            }
            Vec3 fullEnd = start.add(direction.scale(weapon.reach()));
            HitResult blockHit = player.level().clip(new ClipContext(start, fullEnd,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 end = blockHit.getType() == HitResult.Type.MISS ? fullEnd : blockHit.getLocation();
            AABB searchBox = player.getBoundingBox()
                    .expandTowards(direction.scale(weapon.reach())).inflate(0.75D);

            EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end, searchBox,
                    entity -> entity instanceof LivingEntity && entity.isAlive()
                            && entity.isPickable() && entity != player,
                    weapon.reach() * weapon.reach());
            if (hit == null) continue;
            double distance = hit.getLocation().distanceToSqr(start);
            if (distance < nearestDistance) {
                nearest = hit;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private static float[] samplesFor(AttackDirection attack) {
        return switch (attack) {
            case THRUST -> new float[] {0.0F};
            case LEFT -> new float[] {-0.48F, -0.32F, -0.16F, 0.0F, 0.16F};
            case RIGHT -> new float[] {0.48F, 0.32F, 0.16F, 0.0F, -0.16F};
            case OVERHEAD -> new float[] {-0.38F, -0.19F, 0.0F, 0.19F, 0.38F};
            case FRONT -> new float[] {-0.14F, -0.07F, 0.0F, 0.07F, 0.14F};
        };
    }
}
