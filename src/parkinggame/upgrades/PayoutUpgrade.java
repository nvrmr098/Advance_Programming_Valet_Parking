package parkinggame.upgrades;

import parkinggame.model.PlayerProfile;

/** Customers pay more for every parked car: +15% per level. */
public class PayoutUpgrade extends AbstractUpgrade {

    @Override
    public String getName() {
        return "Better Tips";
    }

    @Override
    public String getDescription(PlayerProfile profile) {
        return "Earn 15% more per car per level. Level " + profile.getPayoutLevel()
                + "/" + PlayerProfile.MAX_UPGRADE_LEVEL;
    }

    @Override
    public int getCost(PlayerProfile profile) {
        return 120 * (profile.getPayoutLevel() + 1);
    }

    @Override
    public boolean isMaxed(PlayerProfile profile) {
        return profile.getPayoutLevel() >= PlayerProfile.MAX_UPGRADE_LEVEL;
    }

    @Override
    protected void applyEffect(PlayerProfile profile) {
        profile.setPayoutLevel(profile.getPayoutLevel() + 1);
    }
}
