package parkinggame;

import javax.swing.SwingUtilities;
import parkinggame.ui.GameWindow;

/**
 * Entry point of the game. Swing windows must be created on the event dispatch thread.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }
}
