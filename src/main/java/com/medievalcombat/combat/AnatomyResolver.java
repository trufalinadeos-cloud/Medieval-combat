package com.medievalcombat.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Converts contact points into coarse body regions using normalized height
 * and the target's local left/right axis. This remains an approximation:
 * vanilla entities do not expose stable anatomical skeletal hitboxes.
 */
public final class AnatomyResolver {
    private AnatomyResolver() {}

    public static BodyRegion resolve(Entity entity, Vec3 contact) {
        if (entity == null || contact == null) return BodyRegion.UNKNOWN;
        AABB box = entity.getBoundingBox();
        double height = Math.max(0.001D, box.getYsize());
        double vertical = clamp((contact.y - box.minY) / height, 0.0D, 1.0D);
        double halfWidth = Math.max(0.001D, Math.max(box.getXsize(), box.getZsize()) * 0.5D);

        double yaw = Math.toRadians(entity.getYRot());
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);
        double offsetX = contact.x - entity.getX();
        double offsetZ = contact.z - entity.getZ();
        double lateral = (offsetX * rightX + offsetZ * rightZ) / halfWidth;
        boolean rightSide = lateral >= 0.0D;
        double sideDistance = Math.abs(lateral);

        if (vertical >= 0.84D) return BodyRegion.HEAD;
        if (vertical >= 0.76D) return BodyRegion.NECK;

        if (vertical < 0.34D) {
            if (sideDistance < 0.12D) return BodyRegion.TORSO;
            return rightSide ? BodyRegion.RIGHT_LEG : BodyRegion.LEFT_LEG;
        }
        if (vertical < 0.52D && sideDistance >= 0.28D) {
            return rightSide ? BodyRegion.RIGHT_HAND : BodyRegion.LEFT_HAND;
        }
        if (vertical < 0.79D && sideDistance >= 0.38D) {
            return rightSide ? BodyRegion.RIGHT_ARM : BodyRegion.LEFT_ARM;
        }
        return BodyRegion.TORSO;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
