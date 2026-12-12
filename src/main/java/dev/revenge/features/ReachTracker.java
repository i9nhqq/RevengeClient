package dev.revenge.features;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class ReachTracker {
    public static double last = -1;

    public static void onAttack(PlayerEntity player, Entity target) {
        Vec3d eye = player.getEyePos();
        Box b = target.getBoundingBox();
        double x = Math.max(b.minX, Math.min(eye.x, b.maxX));
        double y = Math.max(b.minY, Math.min(eye.y, b.maxY));
        double z = Math.max(b.minZ, Math.min(eye.z, b.maxZ));
        last = eye.distanceTo(new Vec3d(x, y, z));
    }

    public static String text() {
        return last < 0 ? "Reach: -" : String.format("Reach: %.2f", last);
    }
}
