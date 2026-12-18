package parkinggame.exceptions;

/**
 * Thrown when the player types a code that does not exist.
 */
public class InvalidCodeException extends ParkingException {

    public InvalidCodeException(String code) {
        super("\"" + code + "\" is not a valid code.");
    }
}
