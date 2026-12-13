package com.medievalcombat.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Maps a world-space contact point to a coarse body region.
 * This is a geometric approximation, not a skeletal hitbox system.
 */
public final class AnatomyResolver {
    private AnatomyResolver() {}

    public static BodyRegion resolve(Entity entity, Vec3 contact) {
        if (entity == null || contact == null) return BodyRegion.UNKNOWN;
        AABB box = entity.getBoundingBox();
        double height = Math.max(0.001D, box.getYsize());
        double vertical = (contact.y - box.minY) / height;
        double halfWidth = Math.max(0.001D, Math.max(box.getXsize(), box.getZsize()) * 0.5D);
        double horizontal = Math.hypot(contact.x - entity.getX(), contact.z - entity.getZ()) / halfWidth;

        if (vertical >= 0.82D) return BodyRegion.HEAD;
        if (vertical >= 0.74D) return BodyRegion.NECK;

        if (horizontal >= 0.62D && vertical >= 0.34D && vertical < 0.78D) {
            // Side is determined in the target's local coordinate system.
            double yaw = Math.toRadians(entity.getYRot());
            double rightX = Math.cos(yaw);
            double rightZ = Math.sin(yaw);
            double offsetX = contact.x - entity.getX();
            double offsetZ = contact.z - entity.getZ();
            boolean rightSide = offsetX * rightX + offsetZ * rightZ > 0.0D;
            if (vertical < 0.48D) return rightSide ? BodyRegion.RIGHT_HAND : BodyRegion.LEFT_HAND;
            return rightSide ? BodyRegion.RIGHT_ARM : BodyRegion.LEFT_ARM;
        }

        if (vertical < 0.38D) {
            double yaw = Math.toRadians(entity.getYRot());
            double rightX = Math.cos(yaw);
            double rightZ = Math.sin(yaw);
            double offsetX = contact.x - entity.getX();
            double offsetZ = contact.z - entity.getZ();
            boolean rightSide = offsetX * rightX + offsetZ * rightZ > 0.0D;
            return rightSide ? BodyRegion.RIGHT_LEG : BodyRegion.LEFT_LEG;
        }
        return BodyRegion.TORSO;
    }
}
