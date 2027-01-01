package nekotune.minecraft.slashed.common.core.util;

import org.joml.Intersectiond;
import org.joml.Vector3d;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record OrientedBox(Vec3 center, Vec3 right, Vec3 up, Vec3 forward, Vec3 half) {

    public boolean intersects(final AABB box) {
        return Intersectiond.testObOb(
                vec3d(this.center()),
                vec3d(this.right()),
                vec3d(this.up()),
                vec3d(this.forward()),
                vec3d(this.half()),
                vec3d(box.getCenter()),
                new Vector3d(1, 0, 0),
                new Vector3d(0, 1, 0),
                new Vector3d(0, 0, 1),
                new Vector3d(box.getXsize() / 2D, box.getYsize() / 2D, box.getZsize() / 2D));
    }

    private static Vector3d vec3d(final Vec3 v) {
        return new Vector3d(v.x, v.y, v.z);
    }
}