package parkinggame.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.StringJoiner;
import parkinggame.exceptions.SaveDataException;
import parkinggame.model.PlayerProfile;
import parkinggame.vehicles.CarType;

/**
 * Saves and loads the PlayerProfile as a small text file with lines in the form key=value.
 * Both methods use try-with-resources so the file is always closed, and they translate
 * low level problems (IOException, number format errors) into a SaveDataException.
 */
public class SaveManager {

    private final Path file;

    public SaveManager() {
        this("parking_save.txt");
    }

    public SaveManager(String fileName) {
        this.file = Paths.get(fileName);
    }

    public void save(PlayerProfile profile) throws SaveDataException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writeLine(writer, "money", String.valueOf(profile.getMoney()));
            writeLine(writer, "speedLevel", String.valueOf(profile.getSpeedLevel()));
            writeLine(writer, "payoutLevel", String.valueOf(profile.getPayoutLevel()));
            writeLine(writer, "highestLevel", String.valueOf(profile.getHighestLevel()));
            writeLine(writer, "totalCarsParked", String.valueOf(profile.getTotalCarsParked()));

            StringJoiner unlocked = new StringJoiner(",");
            for (CarType type : profile.getUnlockedCars()) {
                unlocked.add(type.name());
            }
            writeLine(writer, "unlockedCars", unlocked.toString());
        } catch (IOException e) {
            throw new SaveDataException("Could not save the game: " + e.getMessage(), e);
        }
    }

    /** Loads the profile. If there is no save file yet, a fresh profile is returned. */
    public PlayerProfile load() throws SaveDataException {
        PlayerProfile profile = new PlayerProfile();
        if (!Files.exists(file)) {
            return profile;
        }
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length != 2) {
                    throw new SaveDataException("Broken line in the save file: " + line);
                }
                apply(profile, parts[0].trim(), parts[1].trim());
            }
        } catch (IOException e) {
            throw new SaveDataException("Could not read the save file: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            // NumberFormatException and an unknown car name both end up here
            throw new SaveDataException("The save file contains invalid data: " + e.getMessage(), e);
        }
        return profile;
    }

    private void writeLine(BufferedWriter writer, String key, String value) throws IOException {
        writer.write(key + "=" + value);
        writer.newLine();
    }

    private void apply(PlayerProfile profile, String key, String value) {
        switch (key) {
            case "money":
                profile.setMoney(Integer.parseInt(value));
                break;
            case "speedLevel":
                profile.setSpeedLevel(Integer.parseInt(value));
                break;
            case "payoutLevel":
                profile.setPayoutLevel(Integer.parseInt(value));
                break;
            case "highestLevel":
                profile.setHighestLevel(Integer.parseInt(value));
                break;
            case "totalCarsParked":
                profile.setTotalCarsParked(Integer.parseInt(value));
                break;
            case "unlockedCars":
                for (String name : value.split(",")) {
                    if (!name.trim().isEmpty()) {
                        profile.unlockCar(CarType.valueOf(name.trim()));
                    }
                }
                break;
            default:
                // unknown keys are ignored so that older or newer save files still load
                break;
        }
    }
}
