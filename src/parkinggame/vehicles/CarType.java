package parkinggame.vehicles;

/**
 * The car models of the game with their unlock price in the shop.
 * It also works as a small factory: create() builds a new car of this model.
 */
public enum CarType {
    HATCHBACK("Hatchback", 0),
    SEDAN("Sedan", 400),
    SUV("SUV", 900),
    SPORTS("Sports Car", 1800);

    private final String label;
    private final int unlockPrice;

    CarType(String label, int unlockPrice) {
        this.label = label;
        this.unlockPrice = unlockPrice;
    }

    public String getLabel() {
        return label;
    }

    public int getUnlockPrice() {
        return unlockPrice;
    }

    /** Builds a new car of this model at the given center position. */
    public Car create(double x, double y) {
        switch (this) {
            case HATCHBACK:
                return new Hatchback(x, y);
            case SEDAN:
                return new Sedan(x, y);
            case SUV:
                return new Suv(x, y);
            case SPORTS:
                return new SportsCar(x, y);
            default:
                throw new IllegalStateException("Unknown car type: " + this);
        }
    }
}
