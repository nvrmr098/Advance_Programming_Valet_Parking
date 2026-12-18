package parkinggame.upgrades;

import parkinggame.model.PlayerProfile;

/** Makes the valet walk faster and the cars drive faster: +10% per level. */
public class SpeedUpgrade extends AbstractUpgrade {

    @Override
    public String getName() {
        return "Speed Boost";
    }

    @Override
    public String getDescription(PlayerProfile profile) {
        return "Walk and drive 10% faster per level. Level " + profile.getSpeedLevel()
                + "/" + PlayerProfile.MAX_UPGRADE_LEVEL;
    }

    @Override
    public int getCost(PlayerProfile profile) {
        return 100 * (profile.getSpeedLevel() + 1);
    }

    @Override
    public boolean isMaxed(PlayerProfile profile) {
        return profile.getSpeedLevel() >= PlayerProfile.MAX_UPGRADE_LEVEL;
    }

    @Override
    protected void applyEffect(PlayerProfile profile) {
        profile.setSpeedLevel(profile.getSpeedLevel() + 1);
    }
}
