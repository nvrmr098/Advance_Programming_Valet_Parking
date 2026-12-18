package parkinggame.mode;

import parkinggame.model.PlayerProfile;

/**
 * Story mode: every level has a time limit and a number of cars to park.
 * When you finish a level the next one starts with a harder parking lot.
 * If the time runs out, the game is over.
 */
public class StoryMode extends GameMode {

    private static final double BUMP_TIME_PENALTY = 2.0;

    private int level = 1;
    private int carsThisLevel;
    private double timeRemaining;

    public StoryMode(PlayerProfile profile) {
        super(profile);
        timeRemaining = computeTimeLimit();
    }

    private int carsRequired() {
        return 2 + level;
    }

    private double computeTimeLimit() {
        return getDifficulty().getTimePerCar() * carsRequired();
    }

    @Override
    public String getName() {
        return "Story Mode";
    }

    @Override
    public Difficulty getDifficulty() {
        return Difficulty.forLevel(level);
    }

    @Override
    public boolean hasTimeLimit() {
        return true;
    }

    @Override
    public double getTimeRemaining() {
        return timeRemaining;
    }

    @Override
    public boolean isGameOver() {
        return timeRemaining <= 0;
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        timeRemaining = Math.max(0, timeRemaining - dt);
    }

    @Override
    public void onBump() {
        timeRemaining = Math.max(0, timeRemaining - BUMP_TIME_PENALTY);
    }

    @Override
    public void onCarParked(int payout) {
        super.onCarParked(payout);
        carsThisLevel += 1;
    }

    @Override
    public boolean isLevelComplete() {
        return carsThisLevel >= carsRequired();
    }

    @Override
    public void advanceLevel() {
        level += 1;
        carsThisLevel = 0;
        timeRemaining = computeTimeLimit();
        profile.recordLevel(level);
    }

    @Override
    public int getLevelBonus() {
        return 25 * level;
    }

    @Override
    public String getHudText() {
        return "Level " + level + " (" + getDifficulty() + ")   Cars " + carsThisLevel + "/" + carsRequired();
    }

    @Override
    public String getEndMessage() {
        return "Time is up! You reached level " + level + " and parked " + getCarsParked() + " cars.";
    }
}
