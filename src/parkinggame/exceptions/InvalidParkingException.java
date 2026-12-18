package parkinggame.exceptions;

/**
 * Thrown by a parking rule when the car is not parked according to the guidelines.
 * The message tells the player what is wrong.
 */
public class InvalidParkingException extends ParkingException {

    public InvalidParkingException(String reason) {
        super(reason);
    }
}
