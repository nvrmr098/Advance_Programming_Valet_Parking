package parkinggame.model;

import java.awt.Shape;

/**
 * Small functional interface that answers one question: does this shape hit something solid?
 * The player uses it to move without knowing anything about the parking lot itself.
 */
public interface CollisionChecker {

    boolean collides(Shape shape);
}
