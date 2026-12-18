package parkinggame.rules;

import java.util.ArrayList;
import java.util.List;
import parkinggame.exceptions.InvalidParkingException;
import parkinggame.mode.Difficulty;
import parkinggame.model.ParkingSlot;
import parkinggame.vehicles.Car;

/**
 * Checks a parked car against a list of ParkingRule objects.
 * The validator does not know what the single rules do: it only calls check() on each of them
 * (polymorphism through the ParkingRule interface).
 */
public class ParkingValidator {

    private final List<ParkingRule> rules = new ArrayList<>();

    /** Creates a validator with the standard guidelines of the game. */
    public ParkingValidator() {
        rules.add(new StoppedRule());
        rules.add(new SlotSizeRule());
        rules.add(new InsideSlotRule());
        rules.add(new AlignmentRule());
    }

    public void addRule(ParkingRule rule) {
        rules.add(rule);
    }

    /** Throws an InvalidParkingException for the first rule that is broken. */
    public void validate(Car car, ParkingSlot slot, Difficulty difficulty) throws InvalidParkingException {
        for (ParkingRule rule : rules) {
            rule.check(car, slot, difficulty);
        }
    }
}
