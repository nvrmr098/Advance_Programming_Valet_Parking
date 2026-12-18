package parkinggame.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import parkinggame.mode.Difficulty;
import parkinggame.model.ParkingLot;
import parkinggame.model.PlayerProfile;

/**
 * Main menu: start story mode, start sandbox mode (with a difficulty choice), open the shop or quit.
 */
public class MenuPanel extends JPanel {

    private final GameWindow window;
    private final JLabel statsLabel = new JLabel();
    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());

    public MenuPanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(ParkingLot.WIDTH, ParkingLot.HEIGHT));
        setBackground(new Color(24, 28, 40));
        setLayout(new GridBagLayout());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("VALET PARKING RUSH");
        title.setFont(new Font("SansSerif", Font.BOLD, 46));
        title.setForeground(new Color(255, 210, 60));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Fetch the car, park it perfectly, walk back. Fast.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitle.setForeground(new Color(200, 205, 220));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statsLabel.setForeground(new Color(120, 230, 150));
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton storyButton = createButton("Story Mode (timed levels)", window::startStory);
        JButton sandboxButton = createButton("Sandbox Mode (no time limit)",
                () -> window.startSandbox((Difficulty) difficultyBox.getSelectedItem()));
        JButton shopButton = createButton("Shop", window::showShop);
        JButton quitButton = createButton("Quit", window::quit);

        difficultyBox.setFont(new Font("SansSerif", Font.PLAIN, 16));
        difficultyBox.setFocusable(false);
        JLabel difficultyLabel = new JLabel("Sandbox difficulty:");
        difficultyLabel.setForeground(Color.WHITE);
        difficultyLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JPanel difficultyRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        difficultyRow.setOpaque(false);
        difficultyRow.add(difficultyLabel);
        difficultyRow.add(difficultyBox);

        JLabel controls = new JLabel("<html><div style='text-align:center'>"
                + "WASD or arrow keys: walk and drive &nbsp;|&nbsp; E or Space: enter / leave the car &nbsp;|&nbsp; "
                + "Esc: back to menu</div></html>");
        controls.setFont(new Font("SansSerif", Font.PLAIN, 14));
        controls.setForeground(new Color(170, 175, 195));
        controls.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(title);
        box.add(Box.createVerticalStrut(8));
        box.add(subtitle);
        box.add(Box.createVerticalStrut(24));
        box.add(statsLabel);
        box.add(Box.createVerticalStrut(28));
        box.add(storyButton);
        box.add(Box.createVerticalStrut(14));
        box.add(sandboxButton);
        box.add(Box.createVerticalStrut(8));
        box.add(difficultyRow);
        box.add(Box.createVerticalStrut(14));
        box.add(shopButton);
        box.add(Box.createVerticalStrut(14));
        box.add(quitButton);
        box.add(Box.createVerticalStrut(34));
        box.add(controls);
        add(box);
    }

    private JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(380, 48));
        button.setPreferredSize(new Dimension(380, 48));
        button.setFocusable(false);
        button.addActionListener(event -> action.run());
        return button;
    }

    /** Updates the money and progress line. Called every time the menu is shown. */
    public void refresh() {
        PlayerProfile profile = window.getProfile();
        statsLabel.setText("Money: $" + profile.getMoney()
                + "     Best story level: " + profile.getHighestLevel()
                + "     Cars parked: " + profile.getTotalCarsParked());
    }
}
