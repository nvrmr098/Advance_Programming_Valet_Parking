package parkinggame.ui;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import parkinggame.exceptions.SaveDataException;
import parkinggame.mode.Difficulty;
import parkinggame.mode.SandboxMode;
import parkinggame.mode.StoryMode;
import parkinggame.model.ParkingLot;
import parkinggame.model.PlayerProfile;
import parkinggame.storage.SaveManager;

/**
 * The main window. It owns the player profile and the save manager and switches between
 * the three screens (menu, game, shop) with a CardLayout.
 */
public class GameWindow extends JFrame {

    private static final String MENU = "menu";
    private static final String GAME = "game";
    private static final String SHOP = "shop";

    private final CardLayout layout = new CardLayout();
    private final JPanel cards = new JPanel(layout);
    private final SaveManager saveManager = new SaveManager();
    private final PlayerProfile profile;
    private final MenuPanel menuPanel;
    private final ShopPanel shopPanel;
    private final GamePanel gamePanel;

    public GameWindow() {
        super("Valet Parking Rush");
        profile = loadProfile();

        menuPanel = new MenuPanel(this);
        shopPanel = new ShopPanel(this);
        gamePanel = new GamePanel(this);

        cards.setPreferredSize(new Dimension(ParkingLot.WIDTH, ParkingLot.HEIGHT));
        cards.add(menuPanel, MENU);
        cards.add(gamePanel, GAME);
        cards.add(shopPanel, SHOP);

        setContentPane(cards);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                saveProfile();
            }
        });
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        showMenu();
    }

    /** Loads the save file. If it is broken the player is told and starts with a fresh profile. */
    private PlayerProfile loadProfile() {
        try {
            return saveManager.load();
        } catch (SaveDataException e) {
            JOptionPane.showMessageDialog(null,
                    e.getMessage() + "\nA new game will be started.",
                    "Save file problem", JOptionPane.WARNING_MESSAGE);
            return new PlayerProfile();
        }
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    public void saveProfile() {
        try {
            saveManager.save(profile);
        } catch (SaveDataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Save problem", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void showMenu() {
        menuPanel.refresh();
        layout.show(cards, MENU);
    }

    public void showShop() {
        shopPanel.refresh();
        layout.show(cards, SHOP);
    }

    public void startStory() {
        layout.show(cards, GAME);
        gamePanel.startGame(profile, new StoryMode(profile));
    }

    public void startSandbox(Difficulty difficulty) {
        layout.show(cards, GAME);
        gamePanel.startGame(profile, new SandboxMode(profile, difficulty));
    }

    public void quit() {
        saveProfile();
        dispose();
        System.exit(0);
    }
}
