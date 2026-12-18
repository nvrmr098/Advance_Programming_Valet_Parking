package parkinggame.mode;

import parkinggame.model.PlayerProfile;

/**
 * Sandbox mode: no time limit and no game over. Park cars, earn money and spend it
 * in the shop on upgrades and better cars. The difficulty is chosen by the player.
 */
public class SandboxMode extends GameMode {

    private final Difficulty difficulty;

    public SandboxMode(PlayerProfile profile, Difficulty difficulty) {
        super(profile);
        this.difficulty = difficulty;
    }

    @Override
    public String getName() {
        return "Sandbox Mode";
    }

    @Override
    public Difficulty getDifficulty() {
        return difficulty;
    }

    @Override
    public boolean hasTimeLimit() {
        return false;
    }

    @Override
    public double getTimeRemaining() {
        return -1;
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public String getHudText() {
        return "Difficulty " + difficulty + "   Cars parked: " + getCarsParked();
    }

    @Override
    public String getEndMessage() {
        return "Sandbox finished.";
    }
}
