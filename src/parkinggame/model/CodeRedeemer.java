package parkinggame.model;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import parkinggame.exceptions.InvalidCodeException;

/**
 * Handles codes that the player can type in the shop. Every code gives a fixed amount of money
 * and can be used as often as you like. Codes are not case sensitive.
 * To add a new code, add one line to the constructor.
 */
public class CodeRedeemer {

    private final Map<String, Integer> codes = new HashMap<>();

    public CodeRedeemer() {
        codes.put("xylof", 10_000);
    }

    /**
     * Checks the code and adds its reward to the profile.
     *
     * @return the amount of money that was added
     * @throws InvalidCodeException if the code is unknown
     */
    public int redeem(String code, PlayerProfile profile) throws InvalidCodeException {
        String cleaned = code == null ? "" : code.trim();
        Integer reward = codes.get(cleaned.toLowerCase(Locale.ROOT));
        if (reward == null) {
            throw new InvalidCodeException(cleaned);
        }
        profile.addMoney(reward);
        return reward;
    }
}
