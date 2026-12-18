package parkinggame.model;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * A solid block in the parking lot (concrete pillar or curb). Cars and the player cannot pass through it.
 */
public class Obstacle extends Entity {

    public Obstacle(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    @Override
    public void update(double dt) {
        // obstacles never move
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(new Color(128, 132, 138));
        g.fill(getBounds());
        g.setColor(new Color(40, 42, 46));
        g.draw(getBounds());
    }
}
