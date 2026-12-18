package parkinggame.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import parkinggame.exceptions.InvalidParkingException;
import parkinggame.mode.Difficulty;
import parkinggame.mode.GameMode;
import parkinggame.model.ParkingLot;
import parkinggame.model.ParkingSlot;
import parkinggame.model.Player;
import parkinggame.model.PlayerProfile;
import parkinggame.rules.ParkingValidator;
import parkinggame.vehicles.Car;
import parkinggame.vehicles.CarType;

/**
 * The rules of the game without any drawing code.
 *
 * GameWorld owns the parking lot, the player and the cars, and moves everything forward in update().
 * One round: a car arrives at the drop-off zone, the player walks there, enters the car,
 * drives it to a free slot, parks it correctly, leaves the car and walks back for the next customer.
 * The GamePanel only reads the state of this class to draw it.
 */
public class GameWorld {

    private static final double PLAYER_START_X = 175;
    private static final double PLAYER_START_Y = 600;
    private static final double BASE_WALK_SPEED = 140;
    private static final double INTERACT_DISTANCE = 60;
    private static final double BUMP_SPEED = 40;
    private static final double BUMP_COOLDOWN = 0.6;
    private static final int BUMP_PENALTY = 5;
    private static final int MINIMUM_PAYOUT = 5;
    private static final double LEAVE_AFTER_SECONDS = 25;

    private final PlayerProfile profile;
    private final GameMode mode;
    private final Random random;
    private final ParkingValidator validator = new ParkingValidator();
    private final List<Car> activeCars = new ArrayList<>();

    private ParkingLot lot;
    private Player player;
    private double spawnTimer;
    private double bumpCooldown;
    private String message = "";
    private double messageTimer;

    private ParkingSlot hintSlot;
    private String parkingHint = "";
    private boolean hintOk;

    public GameWorld(PlayerProfile profile, GameMode mode, Random random) {
        this.profile = profile;
        this.mode = mode;
        this.random = random;
        buildLevel();
        setMessage("Walk to the car at the entrance and press E to get in.", 5);
    }

    /** Creates a fresh parking lot for the current difficulty and puts the player at the start. */
    private void buildLevel() {
        lot = new ParkingLot(mode.getDifficulty(), random);
        activeCars.clear();
        player = new Player(PLAYER_START_X, PLAYER_START_Y, BASE_WALK_SPEED * profile.getSpeedMultiplier());
        spawnTimer = 0;
    }

    // ---------------------------------------------------------------- main update

    public void update(double dt, InputState input) {
        boolean interact = input.consumeInteract();
        if (mode.isGameOver()) {
            return;
        }
        dt = Math.min(dt, 0.05);

        mode.update(dt);
        messageTimer = Math.max(0, messageTimer - dt);
        bumpCooldown = Math.max(0, bumpCooldown - dt);
        lot.update(dt);
        spawnCarIfNeeded(dt);

        if (player.isDriving()) {
            updateDriving(dt, input, interact);
        } else {
            updateWalking(dt, input, interact);
        }
        updateParkingHint();
    }

    private void updateWalking(double dt, InputState input, boolean interact) {
        double dx = (input.isRight() ? 1 : 0) - (input.isLeft() ? 1 : 0);
        double dy = (input.isDown() ? 1 : 0) - (input.isUp() ? 1 : 0);
        player.move(dx, dy, dt, shape -> lot.blocks(shape, null));

        if (interact) {
            Car nearby = findNearbyCar();
            if (nearby != null) {
                player.enterCar(nearby);
                setMessage("Drive into a free slot, stop, then press E.", 4);
            } else {
                setMessage("There is no car close to you.", 1.5);
            }
        }
    }

    private void updateDriving(double dt, InputState input, boolean interact) {
        Car car = player.getCurrentCar();
        double oldX = car.getX();
        double oldY = car.getY();
        double oldAngle = car.getAngle();

        car.drive(input.isUp(), input.isDown(), input.isLeft(), input.isRight(), dt);
        car.update(dt);

        if (lot.blocks(car.getShape(), car)) {
            boolean hardHit = Math.abs(car.getSpeed()) > BUMP_SPEED;
            car.setPose(oldX, oldY, oldAngle);
            car.stop();
            if (hardHit && bumpCooldown <= 0) {
                registerBump(car);
            }
        }
        player.followCar();

        if (interact) {
            tryToPark(car);
        }
    }

    // ---------------------------------------------------------------- cars arriving

    private void spawnCarIfNeeded(double dt) {
        if (!activeCars.isEmpty()) {
            return;
        }
        spawnTimer += dt;
        if (spawnTimer < mode.getDifficulty().getSpawnDelay()) {
            return;
        }

        List<CarType> types = new ArrayList<>(profile.getUnlockedCars());
        Collections.shuffle(types, random);
        for (CarType type : types) {
            Car car = type.create(lot.getDropOffX(), lot.getDropOffY());
            if (lot.hasFreeSlotFor(car.getSizeCategory())) {
                car.applySpeedMultiplier(profile.getSpeedMultiplier());
                activeCars.add(car);
                spawnTimer = 0;
                setMessage("A " + car.getModelName() + " arrived at the entrance!", 3);
                return;
            }
        }
    }

    private Car findNearbyCar() {
        Car best = null;
        double bestDistance = INTERACT_DISTANCE;
        for (Car car : activeCars) {
            double distance = Math.hypot(car.getX() - player.getX(), car.getY() - player.getY());
            if (distance <= bestDistance) {
                best = car;
                bestDistance = distance;
            }
        }
        return best;
    }

    // ---------------------------------------------------------------- parking

    /** Checks all parking guidelines. If everything is fine the car is parked and the player is paid. */
    private void tryToPark(Car car) {
        try {
            ParkingSlot slot = lot.getSlotAt(car.getX(), car.getY());
            if (slot == null) {
                throw new InvalidParkingException("You can only leave the car inside a free parking slot.");
            }
            validator.validate(car, slot, mode.getDifficulty());
            completeParking(car, slot);
        } catch (InvalidParkingException e) {
            setMessage(e.getMessage(), 2.5);
        }
    }

    private void completeParking(Car car, ParkingSlot slot) {
        car.markParked();
        car.setLeaveAfter(LEAVE_AFTER_SECONDS);
        slot.setOccupant(car);
        activeCars.remove(car);

        int payout = calculatePayout(car);
        profile.addMoney(payout);
        mode.onCarParked(payout);

        placePlayerBeside(car);
        player.leaveCar();
        setMessage("Parked! +$" + payout + "  Now walk back to the entrance.", 3);

        if (mode.isLevelComplete()) {
            int bonus = mode.getLevelBonus();
            profile.addMoney(bonus);
            mode.addSessionEarnings(bonus);
            mode.advanceLevel();
            buildLevel();
            setMessage("Level complete! Bonus +$" + bonus + ". The next lot is harder.", 4);
        }
    }

    /** Base payout of the model, plus a speed bonus, times the upgrades, minus a penalty for every bump. */
    private int calculatePayout(Car car) {
        Difficulty difficulty = mode.getDifficulty();
        double base = car.getBasePayout() * difficulty.getPayoutMultiplier();
        double speedBonus = Math.min(base, Math.max(0, difficulty.getParTime() - car.getAge()));
        double total = (base + speedBonus) * profile.getPayoutMultiplier();
        int payout = (int) Math.round(total) - car.getBumps() * BUMP_PENALTY;
        return Math.max(MINIMUM_PAYOUT, payout);
    }

    /** Puts the player next to the parked car on the first free spot (side, front or back). */
    private void placePlayerBeside(Car car) {
        double angle = car.getAngle();
        double rightX = Math.cos(angle);
        double rightY = Math.sin(angle);
        double forwardX = Math.sin(angle);
        double forwardY = -Math.cos(angle);
        double side = car.getWidth() / 2 + 16;
        double end = car.getHeight() / 2 + 16;

        // offsets as (right, forward) relative to the car
        double[][] offsets = {
            {side, 0}, {-side, 0}, {0, end}, {0, -end}, {0, end + 20}, {0, -end - 20}
        };
        for (double[] offset : offsets) {
            double px = car.getX() + rightX * offset[0] + forwardX * offset[1];
            double py = car.getY() + rightY * offset[0] + forwardY * offset[1];
            if (!lot.blocks(player.shapeAt(px, py), null)) {
                player.setPosition(px, py);
                return;
            }
        }
        player.setPosition(car.getX(), car.getY() + end + 20);
    }

    private void registerBump(Car car) {
        car.addBump();
        bumpCooldown = BUMP_COOLDOWN;
        mode.onBump();
        setMessage("Bump! Your payout is reduced by $" + BUMP_PENALTY + ".", 2);
    }

    /** Works out what the parking check would say right now, so the player gets live feedback. */
    private void updateParkingHint() {
        hintSlot = null;
        parkingHint = "";
        hintOk = false;
        if (!player.isDriving()) {
            return;
        }
        Car car = player.getCurrentCar();
        ParkingSlot slot = lot.getSlotAt(car.getX(), car.getY());
        if (slot == null) {
            return;
        }
        hintSlot = slot;
        try {
            validator.validate(car, slot, mode.getDifficulty());
            parkingHint = "Perfect! Press E to park.";
            hintOk = true;
        } catch (InvalidParkingException e) {
            parkingHint = e.getMessage();
        }
    }

    private void setMessage(String text, double seconds) {
        message = text;
        messageTimer = seconds;
    }

    // ---------------------------------------------------------------- read access for the UI

    public GameMode getMode() {
        return mode;
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    public ParkingLot getLot() {
        return lot;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Car> getActiveCars() {
        return activeCars;
    }

    /** The car the player could enter right now, or null. */
    public Car getNearbyCar() {
        return player.isDriving() ? null : findNearbyCar();
    }

    public String getMessage() {
        return messageTimer > 0 ? message : "";
    }

    public String getParkingHint() {
        return parkingHint;
    }

    public boolean isHintOk() {
        return hintOk;
    }

    public ParkingSlot getHintSlot() {
        return hintSlot;
    }
}
