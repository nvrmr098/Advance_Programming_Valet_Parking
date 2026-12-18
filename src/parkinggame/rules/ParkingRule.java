package parkinggame.rules;

import parkinggame.exceptions.InvalidParkingException;
import parkinggame.mode.Difficulty;
import parkinggame.model.ParkingSlot;
import parkinggame.vehicles.Car;

/**
 * One single parking guideline. Each rule checks one thing and throws an
 * InvalidParkingException with an explanation if the car breaks it.
 * New rules can be added without changing the existing ones.
 */
public interface ParkingRule {

    void check(Car car, ParkingSlot slot, Difficulty difficulty) throws InvalidParkingException;
}
