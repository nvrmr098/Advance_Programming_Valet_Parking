package parkinggame.rules;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import parkinggame.exceptions.InvalidParkingException;
import parkinggame.mode.Difficulty;
import parkinggame.model.ParkingSlot;
import parkinggame.vehicles.Car;

/**
 * All four corners of the car must be inside the slot lines.
 * The difficulty decides how many pixels the car may stick out.
 */
public class InsideSlotRule implements ParkingRule {

    @Override
    public void check(Car car, ParkingSlot slot, Difficulty difficulty) throws InvalidParkingException {
        double margin = difficulty.getCornerMargin();
        Rectangle2D area = slot.getBounds();
        Rectangle2D allowed = new Rectangle2D.Double(
                area.getX() - margin, area.getY() - margin,
                area.getWidth() + 2 * margin, area.getHeight() + 2 * margin);

        for (Point2D corner : car.getCorners()) {
            if (!allowed.contains(corner)) {
                throw new InvalidParkingException("The car sticks out of the parking lines.");
            }
        }
    }
}
