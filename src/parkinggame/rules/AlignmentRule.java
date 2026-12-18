package parkinggame.rules;

import parkinggame.exceptions.InvalidParkingException;
import parkinggame.mode.Difficulty;
import parkinggame.model.ParkingSlot;
import parkinggame.vehicles.Car;

/**
 * The car must stand straight in the slot. Front first and back first are both fine,
 * so the angle is compared modulo 180 degrees.
 */
public class AlignmentRule implements ParkingRule {

    @Override
    public void check(Car car, ParkingSlot slot, Difficulty difficulty) throws InvalidParkingException {
        double deviation = Math.abs(car.getAngle()) % Math.PI;
        deviation = Math.min(deviation, Math.PI - deviation);
        if (deviation > difficulty.getAngleTolerance()) {
            throw new InvalidParkingException("The car is not straight in the slot.");
        }
    }
}
