package parkinggame.exceptions;

/**
 * Base class of all checked exceptions of the game.
 * Every game specific problem (bad parking, no money, broken save file)
 * extends this class, so they can be caught together or one by one.
 */
public class ParkingException extends Exception {

    public ParkingException(String message) {
        super(message);
    }

    public ParkingException(String message, Throwable cause) {
        super(message, cause);
    }
}
