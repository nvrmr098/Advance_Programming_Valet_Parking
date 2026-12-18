package parkinggame.rules;

import parkinggame.exceptions.InvalidParkingException;
import parkinggame.mode.Difficulty;
import parkinggame.model.ParkingSlot;
import parkinggame.vehicles.Car;

/** The car must stand still before the driver may leave it. */
public class StoppedRule implements ParkingRule {

    private static final double MAX_SPEED_WHEN_STOPPED = 20.0;

    @Override
    public void check(Car car, ParkingSlot slot, Difficulty difficulty) throws InvalidParkingException {
        if (Math.abs(car.getSpeed()) > MAX_SPEED_WHEN_STOPPED) {
            throw new InvalidParkingException("Stop the car completely first.");
        }
    }
}
