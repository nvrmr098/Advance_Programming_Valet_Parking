package parkinggame.engine;

/**
 * Holds the current state of the keyboard in a form that the game logic understands.
 * The direction flags are true as long as the key is held down.
 * Interact, escape and enter are "events": they are queued once per key press and read with consume().
 * This keeps the game logic independent of Swing.
 */
public class InputState {

    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;
    private boolean interactQueued;
    private boolean escapeQueued;
    private boolean enterQueued;

    public boolean isUp() {
        return up;
    }

    public boolean isDown() {
        return down;
    }

    public boolean isLeft() {
        return left;
    }

    public boolean isRight() {
        return right;
    }

    public void setUp(boolean value) {
        up = value;
    }

    public void setDown(boolean value) {
        down = value;
    }

    public void setLeft(boolean value) {
        left = value;
    }

    public void setRight(boolean value) {
        right = value;
    }

    public void queueInteract() {
        interactQueued = true;
    }

    public void queueEscape() {
        escapeQueued = true;
    }

    public void queueEnter() {
        enterQueued = true;
    }

    /** Returns true once per press of the interact key (E or Space). */
    public boolean consumeInteract() {
        boolean value = interactQueued;
        interactQueued = false;
        return value;
    }

    public boolean consumeEscape() {
        boolean value = escapeQueued;
        escapeQueued = false;
        return value;
    }

    public boolean consumeEnter() {
        boolean value = enterQueued;
        enterQueued = false;
        return value;
    }

    public void reset() {
        up = false;
        down = false;
        left = false;
        right = false;
        interactQueued = false;
        escapeQueued = false;
        enterQueued = false;
    }
}
