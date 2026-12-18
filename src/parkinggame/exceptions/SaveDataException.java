package parkinggame.exceptions;

/**
 * Thrown when the save file cannot be written or read (I/O problem or corrupt content).
 * It wraps the lower level exception (for example an IOException) as its cause.
 */
public class SaveDataException extends ParkingException {

    public SaveDataException(String message) {
        super(message);
    }

    public SaveDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
