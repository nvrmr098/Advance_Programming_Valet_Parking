import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import parkinggame.engine.GameWorld;
import parkinggame.engine.InputState;
import parkinggame.exceptions.InsufficientFundsException;
import parkinggame.exceptions.SaveDataException;
import parkinggame.exceptions.UpgradeUnavailableException;
import parkinggame.mode.Difficulty;
import parkinggame.mode.SandboxMode;
import parkinggame.mode.StoryMode;
import parkinggame.model.ParkingSlot;
import parkinggame.model.PlayerProfile;
import parkinggame.model.SlotType;
import parkinggame.storage.SaveManager;
import parkinggame.upgrades.CarUnlockUpgrade;
import parkinggame.upgrades.SpeedUpgrade;
import parkinggame.vehicles.Car;
import parkinggame.vehicles.CarType;

public class TestHarness {

    static int failures = 0;

    static void check(String name, boolean condition) {
        System.out.println((condition ? "PASS  " : "FAIL  ") + name);
        if (!condition) {
            failures += 1;
        }
    }

    static void run(GameWorld world, InputState input, double seconds) {
        for (double t = 0; t < seconds; t += 0.016) {
            world.update(0.016, input);
        }
    }

    static ParkingSlot freeSlot(GameWorld world, SlotType type) {
        for (ParkingSlot s : world.getLot().getSlots()) {
            if (s.isFree() && s.getType() == type) {
                return s;
            }
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        // ---------- save and load
        Path file = Paths.get("/tmp/test_save.txt");
        Files.deleteIfExists(file);
        SaveManager sm = new SaveManager(file.toString());
        check("load without file gives fresh profile", sm.load().getMoney() == 0);

        PlayerProfile p = new PlayerProfile();
        p.addMoney(777);
        p.setSpeedLevel(2);
        p.setPayoutLevel(3);
        p.unlockCar(CarType.SUV);
        p.recordLevel(5);
        sm.save(p);
        PlayerProfile q = sm.load();
        check("save/load money", q.getMoney() == 777);
        check("save/load levels", q.getSpeedLevel() == 2 && q.getPayoutLevel() == 3 && q.getHighestLevel() == 5);
        check("save/load unlocked cars", q.isUnlocked(CarType.SUV) && q.isUnlocked(CarType.HATCHBACK)
                && !q.isUnlocked(CarType.SPORTS));

        Files.write(file, "money=abc\n".getBytes());
        try {
            sm.load();
            check("corrupt save throws", false);
        } catch (SaveDataException e) {
            check("corrupt save throws SaveDataException", true);
        }
        Files.write(file, "garbage line\n".getBytes());
        try {
            sm.load();
            check("broken line throws", false);
        } catch (SaveDataException e) {
            check("broken line throws SaveDataException", true);
        }

        // ---------- upgrades
        PlayerProfile poor = new PlayerProfile();
        try {
            new SpeedUpgrade().purchase(poor);
            check("buying without money throws", false);
        } catch (InsufficientFundsException e) {
            check("buying without money throws InsufficientFundsException", poor.getSpeedLevel() == 0);
        }
        poor.addMoney(1000);
        new SpeedUpgrade().purchase(poor);
        check("speed upgrade bought", poor.getSpeedLevel() == 1 && poor.getMoney() == 900);
        new CarUnlockUpgrade(CarType.SEDAN).purchase(poor);
        check("sedan unlocked", poor.isUnlocked(CarType.SEDAN) && poor.getMoney() == 500);
        try {
            new CarUnlockUpgrade(CarType.SEDAN).purchase(poor);
            check("second unlock throws", false);
        } catch (UpgradeUnavailableException e) {
            check("second unlock throws UpgradeUnavailableException", poor.getMoney() == 500);
        }

        // ---------- sandbox gameplay
        PlayerProfile profile = new PlayerProfile();
        SandboxMode sandbox = new SandboxMode(profile, Difficulty.EASY);
        GameWorld world = new GameWorld(profile, sandbox, new Random(1));
        InputState input = new InputState();

        run(world, input, 0.5);
        check("no car before spawn delay", world.getActiveCars().isEmpty());
        run(world, input, 2.0);
        check("car spawned at entrance", world.getActiveCars().size() == 1);

        Car car = world.getActiveCars().get(0);
        // walk to the car: player starts at (175,600), car at (90,570)
        input.setLeft(true);
        run(world, input, 0.4);
        input.setLeft(false);
        check("player is near the car", world.getNearbyCar() == car);

        input.queueInteract();
        run(world, input, 0.05);
        check("player entered the car", world.getPlayer().isDriving());

        // drive forward
        double y0 = car.getY();
        input.setUp(true);
        run(world, input, 0.5);
        input.setUp(false);
        check("car drives forward (up on screen)", car.getY() < y0 - 10);

        // bump against the lot border: drive straight left from the drop-off
        car.setPose(60, 570, -Math.PI / 2);
        input.setUp(true);
        run(world, input, 2.0);
        input.setUp(false);
        check("car cannot leave the lot", car.getShape().getBounds2D().getMinX() >= 0);
        check("bump was counted", car.getBumps() >= 1);

        // try to leave the car outside a slot
        car.setPose(90, 570, 0);
        car.stop();
        run(world, input, 0.1);
        input.queueInteract();
        run(world, input, 0.05);
        check("cannot leave car outside slot", world.getPlayer().isDriving());
        check("message tells why", world.getMessage().contains("parking slot"));

        // crooked in a slot
        ParkingSlot slot = freeSlot(world, SlotType.STANDARD);
        car.setPose(slot.getX(), slot.getY(), 0.6);
        car.stop();
        input.queueInteract();
        run(world, input, 0.05);
        check("crooked car is rejected", world.getPlayer().isDriving() && world.getMessage().contains("straight")
                || world.getMessage().contains("sticks out"));

        // sticking out of the slot
        car.setPose(slot.getX() + slot.getWidth() / 2, slot.getY(), 0);
        car.stop();
        input.queueInteract();
        run(world, input, 0.05);
        check("car sticking out is rejected", world.getPlayer().isDriving());

        // perfect parking
        car.setPose(slot.getX(), slot.getY(), 0);
        car.stop();
        int moneyBefore = profile.getMoney();
        input.queueInteract();
        run(world, input, 0.05);
        check("perfect parking accepted", !world.getPlayer().isDriving() && car.isParked());
        check("slot is occupied", slot.getOccupant() == car && !slot.isFree());
        check("player got paid", profile.getMoney() > moneyBefore);
        check("player stands outside the car", !world.getLot().blocks(world.getPlayer().getShape(), null));
        check("statistics updated", sandbox.getCarsParked() == 1 && profile.getTotalCarsParked() == 1);
        System.out.println("      payout was $" + (profile.getMoney() - moneyBefore));

        // parked cars leave after a while and free the slot
        run(world, input, 26);
        check("customer picked up the car, slot free again", slot.isFree());

        // reversing into a slot also works (angle PI)
        run(world, input, 3.0);
        Car second = world.getActiveCars().get(0);
        // enter directly by teleporting player to the car
        world.getPlayer().setPosition(second.getX() + 30, second.getY());
        input.queueInteract();
        run(world, input, 0.05);
        check("entered second car", world.getPlayer().isDriving());
        ParkingSlot slot2 = freeSlot(world, SlotType.STANDARD);
        second.setPose(slot2.getX(), slot2.getY(), Math.PI);
        second.stop();
        input.queueInteract();
        run(world, input, 0.05);
        check("back-in parking (180 degrees) accepted", second.isParked());

        // large cars need large slots
        PlayerProfile rich = new PlayerProfile();
        rich.unlockCar(CarType.SUV);
        GameWorld w2 = new GameWorld(rich, new SandboxMode(rich, Difficulty.MEDIUM), new Random(5));
        InputState in2 = new InputState();
        Car suv = null;
        for (int tries = 0; tries < 20 && suv == null; tries += 1) {
            w2 = new GameWorld(rich, new SandboxMode(rich, Difficulty.MEDIUM), new Random(tries));
            run(w2, in2, 3);
            Car c = w2.getActiveCars().get(0);
            if (c.getModelName().equals("SUV")) {
                suv = c;
            }
        }
        check("an SUV spawned in some try", suv != null);
        if (suv != null) {
            w2.getPlayer().setPosition(suv.getX() + 30, suv.getY());
            in2.queueInteract();
            run(w2, in2, 0.05);
            ParkingSlot std = freeSlot(w2, SlotType.STANDARD);
            suv.setPose(std.getX(), std.getY(), 0);
            suv.stop();
            in2.queueInteract();
            run(w2, in2, 0.05);
            check("SUV rejected in standard slot", w2.getPlayer().isDriving()
                    && w2.getMessage().contains("does not fit"));
            ParkingSlot large = freeSlot(w2, SlotType.LARGE);
            suv.setPose(large.getX(), large.getY(), 0);
            suv.stop();
            in2.queueInteract();
            run(w2, in2, 0.05);
            check("SUV accepted in large slot", suv.isParked());
        }

        // ---------- story mode
        PlayerProfile sp = new PlayerProfile();
        StoryMode story = new StoryMode(sp);
        GameWorld sw = new GameWorld(sp, story, new Random(3));
        InputState si = new InputState();
        check("story level 1 has a time limit", story.hasTimeLimit() && story.getTimeRemaining() > 100);
        int cars = 0;
        for (int i = 0; i < 3; i += 1) {
            run(sw, si, 2.0);
            Car c = sw.getActiveCars().get(0);
            sw.getPlayer().setPosition(c.getX() + 30, c.getY());
            si.queueInteract();
            run(sw, si, 0.05);
            ParkingSlot s = freeSlot(sw, SlotType.STANDARD);
            c.setPose(s.getX(), s.getY(), 0);
            c.stop();
            si.queueInteract();
            run(sw, si, 0.05);
            if (c.isParked() || story.getCarsParked() > cars) {
                cars += 1;
            }
        }
        check("level 1 finished after 3 cars, now level 2", story.getHudText().startsWith("Level 2"));
        check("level bonus paid", sp.getMoney() > 25);
        check("highest level recorded", sp.getHighestLevel() == 2);

        run(sw, si, 400);
        check("story ends when time is up", story.isGameOver());

        System.out.println();
        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}
