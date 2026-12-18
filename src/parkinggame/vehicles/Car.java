package parkinggame.vehicles;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import parkinggame.model.Entity;
import parkinggame.model.SizeCategory;

/**
 * Abstract base class of all car models.
 *
 * It holds everything that all cars share: position, heading, speed, driving physics,
 * collision shape and drawing. Concrete models (Hatchback, Sedan, Suv, SportsCar) only provide
 * their own numbers (size, speed, payout) and their own drawing details.
 *
 * The heading angle is in radians. Angle 0 means the car points UP on the screen,
 * a positive angle turns it clockwise.
 */
public abstract class Car extends Entity implements Drivable {

    private static final double STEER_REFERENCE_SPEED = 60.0;
    private static final double FRICTION_FACTOR = 0.8;

    private double angle;
    private double speed;
    private double maxSpeed;
    private double acceleration;
    private final double turnRate;
    private Color color;
    private final int basePayout;
    private final SizeCategory sizeCategory;

    private double age;
    private int bumps;
    private boolean parked;
    private double parkedTime;
    private double leaveAfter = Double.MAX_VALUE;

    protected Car(double x, double y, double width, double height,
                  double maxSpeed, double acceleration, double turnRate,
                  Color color, int basePayout, SizeCategory sizeCategory) {
        super(x, y, width, height);
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.turnRate = turnRate;
        this.color = color;
        this.basePayout = basePayout;
        this.sizeCategory = sizeCategory;
    }

    /** Name of the model, for example "Sedan". */
    public abstract String getModelName();

    /** Lets every model add its own details on top of the common body (called with rotated coordinates). */
    protected abstract void drawDetails(Graphics2D g, double w, double h);

    // ---------------------------------------------------------------- driving

    @Override
    public void drive(boolean accelerate, boolean brake, boolean left, boolean right, double dt) {
        if (accelerate && !brake) {
            double rate = speed < 0 ? acceleration * 2 : acceleration;
            speed = Math.min(maxSpeed, speed + rate * dt);
        } else if (brake && !accelerate) {
            double rate = speed > 0 ? acceleration * 2 : acceleration;
            speed = Math.max(-maxSpeed * 0.5, speed - rate * dt);
        } else {
            // no pedal pressed: the car rolls out
            double drag = acceleration * FRICTION_FACTOR * dt;
            if (speed > drag) {
                speed -= drag;
            } else if (speed < -drag) {
                speed += drag;
            } else {
                speed = 0;
            }
        }

        // the car can only turn while it is moving, and turns tighter at low speed
        double steer = (right ? 1 : 0) - (left ? 1 : 0);
        double factor = Math.max(-1, Math.min(1, speed / STEER_REFERENCE_SPEED));
        angle += steer * turnRate * factor * dt;
    }

    @Override
    public void update(double dt) {
        if (parked) {
            parkedTime += dt;
            return;
        }
        age += dt;
        x += Math.sin(angle) * speed * dt;
        y -= Math.cos(angle) * speed * dt;
    }

    public void setPose(double x, double y, double angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
    }

    public void stop() {
        speed = 0;
    }

    /** Used by the speed upgrade of the player. */
    public void applySpeedMultiplier(double multiplier) {
        maxSpeed *= multiplier;
        acceleration *= multiplier;
    }

    // ---------------------------------------------------------------- state

    @Override
    public double getSpeed() {
        return speed;
    }

    public double getAngle() {
        return angle;
    }

    public SizeCategory getSizeCategory() {
        return sizeCategory;
    }

    public int getBasePayout() {
        return basePayout;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    /** Seconds since the car arrived at the entrance. */
    public double getAge() {
        return age;
    }

    public int getBumps() {
        return bumps;
    }

    public void addBump() {
        bumps += 1;
    }

    public boolean isParked() {
        return parked;
    }

    public void markParked() {
        parked = true;
        speed = 0;
        parkedTime = 0;
    }

    /** After this many seconds the car is picked up by its owner and the slot becomes free again. */
    public void setLeaveAfter(double seconds) {
        this.leaveAfter = seconds;
    }

    public boolean shouldLeave() {
        return parked && parkedTime >= leaveAfter;
    }

    // ---------------------------------------------------------------- geometry

    /** Rotated rectangle of the car body. */
    @Override
    public Shape getShape() {
        AffineTransform transform = AffineTransform.getTranslateInstance(x, y);
        transform.rotate(angle);
        return transform.createTransformedShape(new Rectangle2D.Double(-width / 2, -height / 2, width, height));
    }

    /** The four corners of the car in world coordinates. */
    public Point2D[] getCorners() {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double[][] local = {
            {-width / 2, -height / 2}, {width / 2, -height / 2},
            {width / 2, height / 2}, {-width / 2, height / 2}
        };
        Point2D[] corners = new Point2D[4];
        for (int i = 0; i < 4; i += 1) {
            double lx = local[i][0];
            double ly = local[i][1];
            corners[i] = new Point2D.Double(x + lx * cos - ly * sin, y + lx * sin + ly * cos);
        }
        return corners;
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void draw(Graphics2D g) {
        AffineTransform oldTransform = g.getTransform();
        Stroke oldStroke = g.getStroke();
        g.translate(x, y);
        g.rotate(angle);

        double w = width;
        double h = height;

        // shadow and body
        g.setColor(new Color(0, 0, 0, 70));
        g.fill(new RoundRectangle2D.Double(-w / 2 + 3, -h / 2 + 3, w, h, 10, 10));
        g.setColor(color);
        g.fill(new RoundRectangle2D.Double(-w / 2, -h / 2, w, h, 10, 10));
        g.setColor(color.darker().darker());
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(-w / 2, -h / 2, w, h, 10, 10));

        // windows
        g.setColor(new Color(170, 215, 240));
        g.fill(new Rectangle2D.Double(-w / 2 + 4, -h / 2 + h * 0.22, w - 8, h * 0.16));
        g.fill(new Rectangle2D.Double(-w / 2 + 4, h / 2 - h * 0.30, w - 8, h * 0.12));

        // lights: yellow at the front (top), red at the back (bottom)
        g.setColor(new Color(255, 240, 150));
        g.fill(new Rectangle2D.Double(-w / 2 + 2, -h / 2 + 1, 6, 4));
        g.fill(new Rectangle2D.Double(w / 2 - 8, -h / 2 + 1, 6, 4));
        g.setColor(new Color(210, 30, 30));
        g.fill(new Rectangle2D.Double(-w / 2 + 2, h / 2 - 5, 6, 4));
        g.fill(new Rectangle2D.Double(w / 2 - 8, h / 2 - 5, 6, 4));

        drawDetails(g, w, h);

        g.setStroke(oldStroke);
        g.setTransform(oldTransform);
    }
}
