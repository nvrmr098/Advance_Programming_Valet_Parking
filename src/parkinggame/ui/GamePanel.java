package parkinggame.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import parkinggame.engine.GameWorld;
import parkinggame.engine.InputState;
import parkinggame.mode.GameMode;
import parkinggame.model.ParkingLot;
import parkinggame.model.ParkingSlot;
import parkinggame.model.PlayerProfile;
import parkinggame.vehicles.Car;

/**
 * Draws the running game and drives the game loop.
 * A Swing Timer calls tick() about 60 times per second: tick() updates the GameWorld and repaints.
 * All game rules live in GameWorld, this class only shows them.
 */
public class GamePanel extends JPanel {

    private final GameWindow window;
    private final InputState input = new InputState();
    private final Timer timer;
    private GameWorld world;
    private long lastTime;
    private boolean savedAfterGameOver;

    public GamePanel(GameWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(ParkingLot.WIDTH, ParkingLot.HEIGHT));
        setFocusable(true);
        addKeyListener(new InputHandler(input));
        timer = new Timer(16, event -> tick());
    }

    /** Starts a new game with the given mode. */
    public void startGame(PlayerProfile profile, GameMode mode) {
        world = new GameWorld(profile, mode, new Random());
        savedAfterGameOver = false;
        input.reset();
        lastTime = System.nanoTime();
        timer.start();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;

        world.update(dt, input);

        if (input.consumeEscape()) {
            leaveGame();
            return;
        }
        if (world.getMode().isGameOver()) {
            if (!savedAfterGameOver) {
                window.saveProfile();
                savedAfterGameOver = true;
            }
            if (input.consumeEnter()) {
                leaveGame();
                return;
            }
        }
        repaint();
    }

    private void leaveGame() {
        timer.stop();
        window.saveProfile();
        window.showMenu();
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (world == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        world.getLot().draw(g);
        drawSlotHint(g);
        for (Car car : world.getActiveCars()) {
            car.draw(g);
        }
        world.getPlayer().draw(g);
        drawEnterPrompt(g);
        drawHud(g);
        if (world.getMode().isGameOver()) {
            drawGameOver(g);
        }
        g.dispose();
    }

    /** Colors the slot under the car green (correct) or red (something is wrong). */
    private void drawSlotHint(Graphics2D g) {
        ParkingSlot slot = world.getHintSlot();
        if (slot == null) {
            return;
        }
        g.setColor(world.isHintOk() ? new Color(60, 220, 90, 100) : new Color(230, 60, 60, 80));
        g.fill(slot.getBounds());
        g.setStroke(new BasicStroke(3f));
        g.setColor(world.isHintOk() ? new Color(60, 220, 90) : new Color(230, 60, 60));
        g.draw(slot.getBounds());
        g.setStroke(new BasicStroke(1f));
    }

    private void drawEnterPrompt(Graphics2D g) {
        Car nearby = world.getNearbyCar();
        if (nearby == null) {
            return;
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        drawCentered(g, "Press E to drive", (int) nearby.getX(), (int) (nearby.getY() - nearby.getHeight() / 2 - 12),
                Color.WHITE);
    }

    private void drawHud(Graphics2D g) {
        GameMode mode = world.getMode();
        PlayerProfile profile = world.getProfile();

        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, ParkingLot.WIDTH, 44);

        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString(mode.getName() + ":  " + mode.getHudText(), 14, 28);

        String timeText;
        Color timeColor = Color.WHITE;
        if (mode.hasTimeLimit()) {
            timeText = "Time " + formatTime(mode.getTimeRemaining());
            if (mode.getTimeRemaining() < 10) {
                timeColor = new Color(255, 100, 100);
            }
        } else {
            timeText = "Time " + formatTime(mode.getElapsed());
        }
        g.setColor(timeColor);
        g.drawString(timeText, 640, 28);

        String money = "$" + profile.getMoney();
        FontMetrics fm = g.getFontMetrics();
        g.setColor(new Color(255, 215, 80));
        g.drawString(money, ParkingLot.WIDTH - 14 - fm.stringWidth(money), 28);

        // message line: important events first, otherwise the live parking hint
        String text = world.getMessage();
        Color textColor = Color.WHITE;
        if (text.isEmpty() && !world.getParkingHint().isEmpty()) {
            text = world.getParkingHint();
            textColor = world.isHintOk() ? new Color(120, 255, 140) : new Color(255, 170, 150);
        }
        if (!text.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            FontMetrics tm = g.getFontMetrics();
            int boxWidth = tm.stringWidth(text) + 24;
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRoundRect((ParkingLot.WIDTH - boxWidth) / 2, ParkingLot.HEIGHT - 62, boxWidth, 28, 12, 12);
            drawCentered(g, text, ParkingLot.WIDTH / 2, ParkingLot.HEIGHT - 42, textColor);
        }

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String help = "WASD / Arrows: walk or drive     E or Space: enter / leave car     Esc: back to menu";
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, ParkingLot.HEIGHT - 22, ParkingLot.WIDTH, 22);
        g.setColor(new Color(220, 220, 220));
        g.drawString(help, 12, ParkingLot.HEIGHT - 7);
    }

    private void drawGameOver(Graphics2D g) {
        GameMode mode = world.getMode();
        g.setColor(new Color(0, 0, 0, 190));
        g.fill(new Rectangle2D.Double(0, 0, ParkingLot.WIDTH, ParkingLot.HEIGHT));

        g.setFont(new Font("SansSerif", Font.BOLD, 56));
        drawCentered(g, "GAME OVER", ParkingLot.WIDTH / 2, 250, new Color(255, 110, 100));
        g.setFont(new Font("SansSerif", Font.PLAIN, 22));
        drawCentered(g, mode.getEndMessage(), ParkingLot.WIDTH / 2, 300, Color.WHITE);
        drawCentered(g, "Earned this session: $" + mode.getSessionEarnings(), ParkingLot.WIDTH / 2, 340,
                new Color(255, 215, 80));
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        drawCentered(g, "Press ENTER to return to the menu and spend your money in the shop",
                ParkingLot.WIDTH / 2, 400, Color.WHITE);
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int baselineY, Color color) {
        FontMetrics fm = g.getFontMetrics();
        g.setColor(color);
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }

    private String formatTime(double seconds) {
        int total = (int) Math.ceil(Math.max(0, seconds));
        return String.format("%d:%02d", total / 60, total % 60);
    }
}
