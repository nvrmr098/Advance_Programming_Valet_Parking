package parkinggame.vehicles;

/**
 * Anything that can be steered by the player with the four direction keys.
 * Car implements this interface.
 */
public interface Drivable {

    /**
     * Applies the player input for dt seconds. Changes speed and heading, but does not move the vehicle.
     */
    void drive(boolean accelerate, boolean brake, boolean left, boolean right, double dt);

    /** Current speed in pixels per second. Negative means reversing. */
    double getSpeed();
}
