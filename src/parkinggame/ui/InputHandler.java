package parkinggame.ui;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;
import parkinggame.engine.InputState;

/**
 * Translates Swing key events into the InputState of the game.
 * Arrow keys and WASD both work. E or Space interacts, Escape goes back, Enter confirms.
 */
public class InputHandler extends KeyAdapter {

    private final InputState state;
    private final Set<Integer> heldKeys = new HashSet<>();

    public InputHandler(InputState state) {
        this.state = state;
    }

    @Override
    public void keyPressed(KeyEvent event) {
        int code = event.getKeyCode();
        updateDirection(code, true);

        // add() is false for auto-repeat events, so holding a key only counts once
        if (!heldKeys.add(code)) {
            return;
        }
        if (code == KeyEvent.VK_E || code == KeyEvent.VK_SPACE) {
            state.queueInteract();
        } else if (code == KeyEvent.VK_ESCAPE) {
            state.queueEscape();
        } else if (code == KeyEvent.VK_ENTER) {
            state.queueEnter();
        }
    }

    @Override
    public void keyReleased(KeyEvent event) {
        int code = event.getKeyCode();
        heldKeys.remove(code);
        updateDirection(code, false);
    }

    private void updateDirection(int code, boolean down) {
        switch (code) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                state.setUp(down);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                state.setDown(down);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                state.setLeft(down);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                state.setRight(down);
                break;
            default:
                break;
        }
    }
}
