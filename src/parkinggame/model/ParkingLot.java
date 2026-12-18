package parkinggame.model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import parkinggame.mode.Difficulty;
import parkinggame.vehicles.Car;
import parkinggame.vehicles.CarType;

/**
 * The parking lot: three rows of parking slots, two driving aisles, a drop-off zone at the entrance,
 * obstacles and cars of other customers that are already parked.
 * The lot is generated from a Difficulty, so a harder level gives a harder lot.
 */
public class ParkingLot {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 640;

    private static final double LANE_WIDTH = 200;
    private static final double SLOT_HEIGHT = 100;
    private static final double[] ROW_TOP = {30, 250, 350};

    private final Difficulty difficulty;
    private final List<ParkingSlot> slots = new ArrayList<>();
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final Rectangle2D bounds = new Rectangle2D.Double(0, 0, WIDTH, HEIGHT);
    private final Rectangle2D dropOffZone = new Rectangle2D.Double(20, 510, 140, 120);
    private double rowEnd = LANE_WIDTH;

    public ParkingLot(Difficulty difficulty, Random random) {
        this.difficulty = difficulty;
        buildSlots();
        buildCurb();
        buildPillars(random);
        parkOtherCars(random);
    }

    // ---------------------------------------------------------------- building

    private void buildSlots() {
        for (double top : ROW_TOP) {
            double x = LANE_WIDTH;
            int index = 0;
            while (true) {
                SlotType type = typeForIndex(index);
                double w = difficulty.getSlotWidth() + type.getWidthOffset();
                if (x + w > WIDTH - 12) {
                    break;
                }
                slots.add(new ParkingSlot(x + w / 2, top + SLOT_HEIGHT / 2, w, SLOT_HEIGHT, type));
                x += w;
                index += 1;
            }
            rowEnd = Math.max(rowEnd, x);
        }
    }

    /** Pattern along a row: standard, standard, large, standard, compact, and so on. */
    private SlotType typeForIndex(int index) {
        int position = index % 5;
        if (position == 2) {
            return SlotType.LARGE;
        } else if (position == 4) {
            return SlotType.COMPACT;
        }
        return SlotType.STANDARD;
    }

    /** A low wall between the two back-to-back rows so that nobody drives from one row into the other. */
    private void buildCurb() {
        double curbWidth = rowEnd - LANE_WIDTH;
        obstacles.add(new Obstacle(LANE_WIDTH + curbWidth / 2, ROW_TOP[2], curbWidth, 8));
    }

    private void buildPillars(Random random) {
        List<double[]> candidates = new ArrayList<>();
        for (double px = 270; px < WIDTH - 40; px += 110) {
            candidates.add(new double[] {px, 190});
            candidates.add(new double[] {px, 500});
            candidates.add(new double[] {px, 580});
        }
        Collections.shuffle(candidates, random);
        int count = Math.min(difficulty.getObstacleCount(), candidates.size());
        for (int i = 0; i < count; i += 1) {
            double[] c = candidates.get(i);
            obstacles.add(new Obstacle(c[0], c[1], 20, 20));
        }
    }

    /** Fills a share of the slots with cars of other customers. They never leave. */
    private void parkOtherCars(Random random) {
        for (ParkingSlot slot : slots) {
            if (slot.getType() == SlotType.LARGE) {
                continue; // keep the large slots free so that an SUV always finds a place
            }
            if (random.nextDouble() > difficulty.getOccupiedFraction()) {
                continue;
            }
            Car other = createFittingCar(slot, random);
            other.setColor(Color.getHSBColor(random.nextFloat(), 0.55f, 0.80f));
            double angle = (random.nextBoolean() ? 0 : Math.PI) + (random.nextDouble() - 0.5) * 0.06;
            other.setPose(slot.getX() + (random.nextDouble() - 0.5) * 4,
                          slot.getY() + (random.nextDouble() - 0.5) * 8, angle);
            other.markParked();
            slot.setOccupant(other);
        }
    }

    private Car createFittingCar(ParkingSlot slot, Random random) {
        CarType[] types = CarType.values();
        for (int attempt = 0; attempt < 20; attempt += 1) {
            Car car = types[random.nextInt(types.length)].create(slot.getX(), slot.getY());
            if (slot.getType().canFit(car.getSizeCategory())) {
                return car;
            }
        }
        return CarType.HATCHBACK.create(slot.getX(), slot.getY());
    }

    // ---------------------------------------------------------------- queries

    public List<ParkingSlot> getSlots() {
        return slots;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    /** X position where new cars appear (center of the drop-off zone). */
    public double getDropOffX() {
        return dropOffZone.getCenterX();
    }

    /** Y position where new cars appear (center of the drop-off zone). */
    public double getDropOffY() {
        return dropOffZone.getCenterY();
    }

    /** The free slot that contains the given point, or null if there is none. */
    public ParkingSlot getSlotAt(double x, double y) {
        for (ParkingSlot slot : slots) {
            if (slot.isFree() && slot.getBounds().contains(x, y)) {
                return slot;
            }
        }
        return null;
    }

    /** True if at least one free slot can take a car of this size. */
    public boolean hasFreeSlotFor(SizeCategory size) {
        for (ParkingSlot slot : slots) {
            if (slot.isFree() && slot.getType().canFit(size)) {
                return true;
            }
        }
        return false;
    }

    /**
     * True if the shape leaves the lot or hits an obstacle or a parked car.
     * A car can be excluded so that it does not collide with itself.
     */
    public boolean blocks(Shape shape, Car ignore) {
        if (!bounds.contains(shape.getBounds2D())) {
            return true;
        }
        for (Obstacle obstacle : obstacles) {
            if (Collisions.intersects(shape, obstacle.getShape())) {
                return true;
            }
        }
        for (ParkingSlot slot : slots) {
            Car parked = slot.getOccupant();
            if (parked != null && parked != ignore && Collisions.intersects(shape, parked.getShape())) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- update and draw

    /** Updates the parked cars and lets customers pick up their cars when their time is over. */
    public void update(double dt) {
        for (ParkingSlot slot : slots) {
            Car parked = slot.getOccupant();
            if (parked != null) {
                parked.update(dt);
                if (parked.shouldLeave()) {
                    slot.clear();
                }
            }
        }
    }

    public void draw(Graphics2D g) {
        // asphalt
        g.setColor(new Color(52, 56, 62));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // dashed center lines of the aisles
        Stroke oldStroke = g.getStroke();
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[] {14f, 12f}, 0f));
        g.setColor(new Color(240, 200, 60, 110));
        g.drawLine((int) LANE_WIDTH, 190, WIDTH, 190);
        g.drawLine((int) LANE_WIDTH, 545, WIDTH, 545);
        g.drawLine(100, 20, 100, 500);

        // drop-off zone
        g.setColor(new Color(255, 210, 0, 40));
        g.fill(dropOffZone);
        g.setColor(new Color(255, 210, 0, 200));
        g.draw(dropOffZone);
        g.setStroke(oldStroke);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("DROP-OFF", (int) dropOffZone.getX() + 28, (int) dropOffZone.getY() + 16);

        for (ParkingSlot slot : slots) {
            slot.draw(g);
        }
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(g);
        }
        for (ParkingSlot slot : slots) {
            if (slot.getOccupant() != null) {
                slot.getOccupant().draw(g);
            }
        }
    }
}
