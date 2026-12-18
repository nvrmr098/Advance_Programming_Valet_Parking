package parkinggame.rules;

import parkinggame.exceptions.InvalidParkingException;
import parkinggame.mode.Difficulty;
import parkinggame.model.ParkingSlot;
import parkinggame.vehicles.Car;

/** The slot must be big enough for the model of the car (for example an SUV needs a large slot). */
public class SlotSizeRule implements ParkingRule {

    @Override
    public void check(Car car, ParkingSlot slot, Difficulty difficulty) throws InvalidParkingException {
        if (!slot.getType().canFit(car.getSizeCategory())) {
            throw new InvalidParkingException("A " + car.getModelName() + " does not fit into a "
                    + slot.getType().getLabel().toLowerCase() + " slot.");
        }
    }
}
