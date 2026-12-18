# Valet Parking Rush

A 2D top-down Java (Swing) game. Cars arrive at the entrance of a parking lot. You walk to the car, drive it
into a free parking slot, park it correctly, and walk back for the next customer.

## Game modes

| Mode | Description |
|------|-------------|
| **Story Mode** | Timed levels. Park a number of cars before the time runs out. Every two levels the difficulty rises (Easy, Medium, Hard, Expert): narrower slots, stricter rules, more obstacles, more parked cars, less time. Bumping into something costs 2 seconds. |
| **Sandbox Mode** | No time limit. Choose a difficulty and grind money. |
| **Shop** | Spend money on a speed boost (walk and drive faster), better tips (more money per car) and new car models (Sedan, SUV, Sports Car). Progress is saved automatically. |

## Controls

| Key | Action |
|-----|--------|
| `W A S D` or arrow keys | Walk, or drive when you are in a car (up = gas, down = brake and reverse) |
| `E` or `Space` | Enter the car at the entrance, or leave the car after parking |
| `Esc` | Back to the menu |
| `Enter` | Return to the menu from the game over screen |

## How to park correctly

The slot under your car turns **green** when everything is fine and **red** when a guideline is broken.
The reason is shown at the bottom of the screen. The guidelines are:

1. The car must stand still (stopped rule).
2. The car model must fit the slot: an SUV needs a large slot (`L`), a hatchback fits everywhere, compact slots are marked `C`.
3. All four corners of the car must be inside the slot lines. The allowed overlap shrinks with the difficulty.
4. The car must be straight. Driving in forwards or backwards both count.

Your payout is: base price of the car model x difficulty multiplier, plus a speed bonus for being quick,
times your tip upgrade, minus $5 for every bump. Customers pick up their car after 25 seconds,
which frees the slot again.

## How to compile and run

You need a JDK (Java 11 or newer).

```bash
# from the project folder
mkdir out
javac -d out $(find src -name "*.java")
java -cp out parkinggame.Main
```

Windows (PowerShell):

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp out parkinggame.Main
```

You can also open the folder in IntelliJ IDEA or Eclipse, mark `src` as the source folder and run `parkinggame.Main`.

The game saves to `parking_save.txt` in the folder where you start it.

## Project structure (one class per file)

```
src/parkinggame
  Main.java                      entry point
  exceptions/                    custom checked exceptions
    ParkingException             base class of all game exceptions
    InvalidParkingException      parking guideline broken
    InsufficientFundsException   not enough money
    UpgradeUnavailableException  upgrade maxed out or already owned
    SaveDataException            save file problem
  model/                         world objects and data
    Entity                       abstract base of everything in the world
    Player, ParkingSlot, Obstacle, ParkingLot
    SlotType, SizeCategory       enums
    PlayerProfile                money, upgrades, unlocked cars, progress
    CollisionChecker             functional interface
    Collisions                   utility class for shape collisions
  vehicles/
    Drivable                     interface (drive, getSpeed)
    Car                          abstract class: physics, collision shape, drawing
    Hatchback, Sedan, Suv, SportsCar
    CarType                      enum + factory for car models
  rules/                         parking guidelines
    ParkingRule                  interface
    StoppedRule, SlotSizeRule, InsideSlotRule, AlignmentRule
    ParkingValidator             runs all rules
  mode/
    GameMode                     abstract class
    StoryMode, SandboxMode
    Difficulty                   enum with all difficulty numbers
  upgrades/
    Upgrade                      interface
    AbstractUpgrade              template method for buying
    SpeedUpgrade, PayoutUpgrade, CarUnlockUpgrade
  storage/
    SaveManager                  file I/O (key=value text file)
  engine/
    GameWorld                    all game rules, no drawing code
    InputState                   keyboard state, independent of Swing
  ui/                            Swing screens
    GameWindow, MenuPanel, ShopPanel, GamePanel, InputHandler
```

## Where the course topics are used

| Topic | Where |
|-------|-------|
| Classes and objects, encapsulation | All classes use private fields with getters and setters, e.g. `PlayerProfile`, `ParkingSlot` |
| Inheritance | `Entity` to `Player`, `ParkingSlot`, `Obstacle`, `Car`; `Car` to `Hatchback`, `Sedan`, `Suv`, `SportsCar`; `GameMode` to `StoryMode`, `SandboxMode`; `ParkingException` to the specific exceptions |
| Polymorphism | `entity.draw()` and `update()`; every `Car` model draws its own details through `drawDetails()`; `GameWorld` works with any `GameMode`; `ParkingValidator` calls `check()` on any `ParkingRule` |
| Abstract classes | `Entity`, `Car`, `GameMode`, `AbstractUpgrade` |
| Interfaces | `Drivable`, `ParkingRule`, `Upgrade`, `CollisionChecker` |
| Exception handling | Custom checked exceptions, `try/catch` in `GameWorld.tryToPark`, `ShopPanel.buy`, `GameWindow`, multi-catch, exceptions that wrap other exceptions (`SaveDataException`) |
| File I/O | `SaveManager` with `BufferedReader` and `BufferedWriter` in try-with-resources |
| Enums | `Difficulty`, `CarType`, `SlotType`, `SizeCategory` |
| Collections | `ArrayList`, `EnumSet`, `Collections.shuffle`, unmodifiable sets |
| Design patterns | Template method (`AbstractUpgrade.purchase`), factory (`CarType.create`), strategy (`ParkingRule`) |

## Testing

`test/TestHarness.java` runs 37 automatic checks (save and load, shop, spawning and driving, parking rules,
payout and pickup, car orientation and size, story mode) without opening a window.

```bash
mkdir out
javac -d out $(find src -name "*.java") test/TestHarness.java
java -cp out TestHarness
```

It should end with `ALL TESTS PASSED`.

## Screenshots

| Menu | Driving |
|------|---------|
| ![Menu](docs/screenshots/1_menu.png) | ![Driving](docs/screenshots/2_driving.png) |

| Green slot (correct) | Red slot (rule broken) |
|----------------------|------------------------|
| ![Green slot](docs/screenshots/3_green_slot.png) | ![Red slot](docs/screenshots/4_red_slot.png) |

![Shop](docs/screenshots/5_shop.png)
