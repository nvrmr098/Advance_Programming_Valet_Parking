package parkinggame.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import parkinggame.exceptions.InsufficientFundsException;
import parkinggame.vehicles.CarType;

/**
 * Everything that is kept between two game sessions: money, upgrades, unlocked cars and progress.
 * The SaveManager writes this object to a file and reads it back.
 */
public class PlayerProfile {

    public static final int MAX_UPGRADE_LEVEL = 5;

    private int money;
    private int speedLevel;
    private int payoutLevel;
    private int highestLevel = 1;
    private int totalCarsParked;
    private final EnumSet<CarType> unlockedCars = EnumSet.of(CarType.HATCHBACK);

    // ---------------------------------------------------------------- money

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public void addMoney(int amount) {
        money += amount;
    }

    /** Takes money from the player. Throws if there is not enough. */
    public void spend(int amount) throws InsufficientFundsException {
        if (amount > money) {
            throw new InsufficientFundsException(amount, money);
        }
        money -= amount;
    }

    // ---------------------------------------------------------------- upgrades

    public int getSpeedLevel() {
        return speedLevel;
    }

    public void setSpeedLevel(int speedLevel) {
        this.speedLevel = speedLevel;
    }

    public int getPayoutLevel() {
        return payoutLevel;
    }

    public void setPayoutLevel(int payoutLevel) {
        this.payoutLevel = payoutLevel;
    }

    /** Factor for walking speed and top speed of the cars. */
    public double getSpeedMultiplier() {
        return 1.0 + 0.10 * speedLevel;
    }

    /** Factor for the money earned per parked car. */
    public double getPayoutMultiplier() {
        return 1.0 + 0.15 * payoutLevel;
    }

    // ---------------------------------------------------------------- cars

    public Set<CarType> getUnlockedCars() {
        return Collections.unmodifiableSet(unlockedCars);
    }

    public boolean isUnlocked(CarType type) {
        return unlockedCars.contains(type);
    }

    public void unlockCar(CarType type) {
        unlockedCars.add(type);
    }

    // ---------------------------------------------------------------- progress

    public int getHighestLevel() {
        return highestLevel;
    }

    public void setHighestLevel(int level) {
        this.highestLevel = Math.max(1, level);
    }

    public void recordLevel(int level) {
        if (level > highestLevel) {
            highestLevel = level;
        }
    }

    public int getTotalCarsParked() {
        return totalCarsParked;
    }

    public void setTotalCarsParked(int total) {
        this.totalCarsParked = total;
    }

    public void addParkedCar() {
        totalCarsParked += 1;
    }
}
