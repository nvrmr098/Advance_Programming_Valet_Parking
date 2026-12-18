package parkinggame.mode;

import parkinggame.model.PlayerProfile;

/**
 * Abstract base class of the two game modes (story and sandbox).
 *
 * It keeps the statistics that both modes share. Everything that differs between the modes
 * (time limit, levels, game over) is an abstract method, so the game world can work with any
 * GameMode without knowing which one it is.
 */
public abstract class GameMode {

    protected final PlayerProfile profile;
    private int carsParked;
    private int sessionEarnings;
    private double elapsed;

    protected GameMode(PlayerProfile profile) {
        this.profile = profile;
    }

    public abstract String getName();

    /** The difficulty that is currently used to build the parking lot. */
    public abstract Difficulty getDifficulty();

    public abstract boolean hasTimeLimit();

    /** Seconds left, only meaningful if hasTimeLimit() is true. */
    public abstract double getTimeRemaining();

    public abstract boolean isGameOver();

    /** Text shown on the left side of the HUD. */
    public abstract String getHudText();

    /** Text shown on the game over screen. */
    public abstract String getEndMessage();

    // The next three methods have a default that does nothing. Modes with levels override them.

    public boolean isLevelComplete() {
        return false;
    }

    public void advanceLevel() {
        // no levels by default
    }

    public int getLevelBonus() {
        return 0;
    }

    /** Called when the player bumps into something. */
    public void onBump() {
        // no penalty by default
    }

    public void update(double dt) {
        elapsed += dt;
    }

    public void onCarParked(int payout) {
        carsParked += 1;
        sessionEarnings += payout;
        profile.addParkedCar();
    }

    public int getCarsParked() {
        return carsParked;
    }

    public int getSessionEarnings() {
        return sessionEarnings;
    }

    public void addSessionEarnings(int amount) {
        sessionEarnings += amount;
    }

    public double getElapsed() {
        return elapsed;
    }
}
