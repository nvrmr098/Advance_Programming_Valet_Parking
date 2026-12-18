package parkinggame.upgrades;

import parkinggame.exceptions.InsufficientFundsException;
import parkinggame.exceptions.UpgradeUnavailableException;
import parkinggame.model.PlayerProfile;

/**
 * Shared buying logic of all upgrades (template method pattern):
 * purchase() checks, charges the money and then calls applyEffect(), which each upgrade implements itself.
 */
public abstract class AbstractUpgrade implements Upgrade {

    @Override
    public final void purchase(PlayerProfile profile)
            throws InsufficientFundsException, UpgradeUnavailableException {
        if (isMaxed(profile)) {
            throw new UpgradeUnavailableException(getName() + " cannot be upgraded any further.");
        }
        profile.spend(getCost(profile)); // throws InsufficientFundsException if the player is too poor
        applyEffect(profile);
    }

    /** Changes the profile after the payment went through. */
    protected abstract void applyEffect(PlayerProfile profile);
}
