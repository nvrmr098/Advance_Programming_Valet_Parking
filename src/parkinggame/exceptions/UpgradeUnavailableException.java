package parkinggame.exceptions;

/**
 * Thrown when an upgrade cannot be bought, for example because it is already at its maximum level
 * or the car model is already unlocked.
 */
public class UpgradeUnavailableException extends ParkingException {

    public UpgradeUnavailableException(String message) {
        super(message);
    }
}
