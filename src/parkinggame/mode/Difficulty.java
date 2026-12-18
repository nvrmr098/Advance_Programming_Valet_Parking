package parkinggame.mode;

/**
 * Difficulty levels. Each level bundles all numbers that make the game harder:
 * less time, narrower slots, stricter parking rules, more obstacles and more parked cars,
 * but also a higher payout.
 */
public enum Difficulty {
    //        label     timePerCar slotWidth margin angleTol obstacles occupied payout spawn par
    EASY("Easy", 55, 74, 10, 0.26, 0, 0.15, 1.0, 1.5, 35),
    MEDIUM("Medium", 48, 68, 6, 0.18, 2, 0.30, 1.5, 1.2, 32),
    HARD("Hard", 42, 62, 4, 0.13, 4, 0.45, 2.0, 1.0, 28),
    EXPERT("Expert", 38, 56, 2, 0.09, 6, 0.55, 3.0, 0.8, 25);

    private final String label;
    private final int timePerCar;
    private final double slotWidth;
    private final double cornerMargin;
    private final double angleTolerance;
    private final int obstacleCount;
    private final double occupiedFraction;
    private final double payoutMultiplier;
    private final double spawnDelay;
    private final double parTime;

    Difficulty(String label, int timePerCar, double slotWidth, double cornerMargin,
               double angleTolerance, int obstacleCount, double occupiedFraction,
               double payoutMultiplier, double spawnDelay, double parTime) {
        this.label = label;
        this.timePerCar = timePerCar;
        this.slotWidth = slotWidth;
        this.cornerMargin = cornerMargin;
        this.angleTolerance = angleTolerance;
        this.obstacleCount = obstacleCount;
        this.occupiedFraction = occupiedFraction;
        this.payoutMultiplier = payoutMultiplier;
        this.spawnDelay = spawnDelay;
        this.parTime = parTime;
    }

    /** Difficulty used for a given story level: it gets harder every two levels. */
    public static Difficulty forLevel(int level) {
        if (level <= 2) {
            return EASY;
        } else if (level <= 4) {
            return MEDIUM;
        } else if (level <= 6) {
            return HARD;
        }
        return EXPERT;
    }

    /** Seconds the story mode gives you per car that has to be parked. */
    public int getTimePerCar() {
        return timePerCar;
    }

    /** Width of a standard parking slot in pixels. */
    public double getSlotWidth() {
        return slotWidth;
    }

    /** How many pixels the car corners may stick out of the slot lines. */
    public double getCornerMargin() {
        return cornerMargin;
    }

    /** How crooked (in radians) the car may stand in the slot. */
    public double getAngleTolerance() {
        return angleTolerance;
    }

    public int getObstacleCount() {
        return obstacleCount;
    }

    /** Share of the slots that are already taken by other cars. */
    public double getOccupiedFraction() {
        return occupiedFraction;
    }

    public double getPayoutMultiplier() {
        return payoutMultiplier;
    }

    /** Seconds between parking a car and the arrival of the next one. */
    public double getSpawnDelay() {
        return spawnDelay;
    }

    /** Seconds in which a car should be parked to get the full speed bonus. */
    public double getParTime() {
        return parTime;
    }

    @Override
    public String toString() {
        return label;
    }
}
