package parkinggame.upgrades;

import parkinggame.model.PlayerProfile;
import parkinggame.vehicles.CarType;

/** Unlocks a new car model. Customers with that model start to arrive at the entrance. */
public class CarUnlockUpgrade extends AbstractUpgrade {

    private final CarType type;

    public CarUnlockUpgrade(CarType type) {
        this.type = type;
    }

    @Override
    public String getName() {
        return "Unlock " + type.getLabel();
    }

    @Override
    public String getDescription(PlayerProfile profile) {
        return profile.isUnlocked(type)
                ? type.getLabel() + " customers are already coming."
                : "Park " + type.getLabel() + " cars and earn more money per car.";
    }

    @Override
    public int getCost(PlayerProfile profile) {
        return type.getUnlockPrice();
    }

    @Override
    public boolean isMaxed(PlayerProfile profile) {
        return profile.isUnlocked(type);
    }

    @Override
    protected void applyEffect(PlayerProfile profile) {
        profile.unlockCar(type);
    }
}
