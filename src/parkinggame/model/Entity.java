package parkinggame.model;

import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;

/**
 * Abstract base class of everything that exists in the parking lot world
 * (player, cars, parking slots, obstacles).
 *
 * The position (x, y) is the CENTER of the entity.
 * Subclasses must say how they update themselves and how they draw themselves,
 * which makes it possible to treat all entities in the same way (polymorphism).
 */
public abstract class Entity {

    protected double x;
    protected double y;
    protected double width;
    protected double height;

    protected Entity(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** Advances the entity by dt seconds. */
    public abstract void update(double dt);

    /** Draws the entity in world coordinates. */
    public abstract void draw(Graphics2D g);

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** Axis aligned bounding rectangle. */
    public Rectangle2D getBounds() {
        return new Rectangle2D.Double(x - width / 2, y - height / 2, width, height);
    }

    /** Exact shape used for collisions. Rotated entities (cars) override this. */
    public Shape getShape() {
        return getBounds();
    }
}
