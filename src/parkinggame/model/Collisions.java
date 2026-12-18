package parkinggame.model;

import java.awt.Shape;
import java.awt.geom.Area;

/**
 * Utility class for shape collision tests. Works for rotated shapes too.
 */
public final class Collisions {

    private Collisions() {
        // utility class, no instances
    }

    /** True if the two shapes overlap. */
    public static boolean intersects(Shape a, Shape b) {
        // cheap test first: if the bounding boxes do not touch, the shapes cannot touch
        if (!a.getBounds2D().intersects(b.getBounds2D())) {
            return false;
        }
        Area overlap = new Area(a);
        overlap.intersect(new Area(b));
        return !overlap.isEmpty();
    }
}
