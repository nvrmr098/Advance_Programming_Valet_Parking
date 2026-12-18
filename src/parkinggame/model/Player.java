package parkinggame.model;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import parkinggame.vehicles.Car;

/**
 * The valet driver controlled by the player. Walks around on foot, or sits in a car.
 */
public class Player extends Entity {

    private final double walkSpeed;
    private double facing = -Math.PI / 2;
    private Car currentCar;

    public Player(double x, double y, double walkSpeed) {
        super(x, y, 18, 18);
        this.walkSpeed = walkSpeed;
    }

    public boolean isDriving() {
        return currentCar != null;
    }

    public Car getCurrentCar() {
        return currentCar;
    }

    public void enterCar(Car car) {
        currentCar = car;
        followCar();
    }

    public void leaveCar() {
        currentCar = null;
    }

    /** While driving, the player stays at the position of the car. */
    public void followCar() {
        if (currentCar != null) {
            x = currentCar.getX();
            y = currentCar.getY();
        }
    }

    /** The collision shape of the player if he stood at (cx, cy). */
    public Shape shapeAt(double cx, double cy) {
        return new Ellipse2D.Double(cx - width / 2, cy - height / 2, width, height);
    }

    @Override
    public Shape getShape() {
        return shapeAt(x, y);
    }

    /**
     * Walks in the direction (dx, dy) for dt seconds. The x and y movement are tested separately,
     * so the player slides along walls instead of getting stuck.
     */
    public void move(double dx, double dy, double dt, CollisionChecker checker) {
        if (dx == 0 && dy == 0) {
            return;
        }
        double length = Math.hypot(dx, dy);
        double stepX = dx / length * walkSpeed * dt;
        double stepY = dy / length * walkSpeed * dt;
        facing = Math.atan2(dy, dx);

        if (!checker.collides(shapeAt(x + stepX, y))) {
            x += stepX;
        }
        if (!checker.collides(shapeAt(x, y + stepY))) {
            y += stepY;
        }
    }

    @Override
    public void update(double dt) {
        // the player only changes through move(), nothing to do here
    }

    @Override
    public void draw(Graphics2D g) {
        if (isDriving()) {
            return;
        }
        g.setColor(new Color(0, 0, 0, 60));
        g.fill(new Ellipse2D.Double(x - 9, y - 6, 18, 18));
        g.setColor(new Color(40, 100, 210));
        g.fill(shapeAt(x, y));
        g.setColor(new Color(15, 40, 100));
        g.draw(shapeAt(x, y));
        // head, placed in the walking direction so you can see where the player looks
        g.setColor(new Color(255, 220, 180));
        g.fill(new Ellipse2D.Double(x + Math.cos(facing) * 4 - 4, y + Math.sin(facing) * 4 - 4, 8, 8));
    }
}
