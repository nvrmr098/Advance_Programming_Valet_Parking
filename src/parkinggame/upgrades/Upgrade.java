package parkinggame.upgrades;

import parkinggame.exceptions.InsufficientFundsException;
import parkinggame.exceptions.UpgradeUnavailableException;
import parkinggame.model.PlayerProfile;

/**
 * Something the player can buy in the shop. The shop screen only knows this interface,
 * so a new kind of upgrade can be added without changing the shop.
 */
public interface Upgrade {

    String getName();

    String getDescription(PlayerProfile profile);

    /** Price for the next purchase. */
    int getCost(PlayerProfile profile);

    /** True if there is nothing more to buy. */
    boolean isMaxed(PlayerProfile profile);

    void purchase(PlayerProfile profile) throws InsufficientFundsException, UpgradeUnavailableException;
}
