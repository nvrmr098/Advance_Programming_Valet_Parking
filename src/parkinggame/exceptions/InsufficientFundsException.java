package parkinggame.exceptions;

/**
 * Thrown when the player wants to buy something but does not have enough money.
 */
public class InsufficientFundsException extends ParkingException {

    private final int needed;
    private final int available;

    public InsufficientFundsException(int needed, int available) {
        super("Not enough money: you need $" + needed + " but only have $" + available + ".");
        this.needed = needed;
        this.available = available;
    }

    public int getNeeded() {
        return needed;
    }

    public int getAvailable() {
        return available;
    }
}
