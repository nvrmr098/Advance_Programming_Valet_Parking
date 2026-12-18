package parkinggame.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import parkinggame.exceptions.InsufficientFundsException;
import parkinggame.exceptions.InvalidCodeException;
import parkinggame.exceptions.UpgradeUnavailableException;
import parkinggame.model.CodeRedeemer;
import parkinggame.model.ParkingLot;
import parkinggame.model.PlayerProfile;
import parkinggame.upgrades.CarUnlockUpgrade;
import parkinggame.upgrades.PayoutUpgrade;
import parkinggame.upgrades.SpeedUpgrade;
import parkinggame.upgrades.Upgrade;
import parkinggame.vehicles.CarType;

/**
 * The shop. It shows every Upgrade of the list and a buy button for each of them.
 * The panel only works with the Upgrade interface, it does not care what an upgrade does.
 */
public class ShopPanel extends JPanel {

    private final GameWindow window;
    private final List<Upgrade> upgrades = new ArrayList<>();
    private final JLabel moneyLabel = new JLabel();
    private final JLabel messageLabel = new JLabel(" ");
    private final JTextField codeField = new JTextField(10);
    private final CodeRedeemer codeRedeemer = new CodeRedeemer();
    private final JPanel listPanel = new JPanel(new GridLayout(0, 1, 0, 10));

    public ShopPanel(GameWindow window) {
        this.window = window;
        upgrades.add(new SpeedUpgrade());
        upgrades.add(new PayoutUpgrade());
        upgrades.add(new CarUnlockUpgrade(CarType.SEDAN));
        upgrades.add(new CarUnlockUpgrade(CarType.SUV));
        upgrades.add(new CarUnlockUpgrade(CarType.SPORTS));

        setPreferredSize(new Dimension(ParkingLot.WIDTH, ParkingLot.HEIGHT));
        setBackground(new Color(24, 28, 40));
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 60, 24, 60));

        JLabel title = new JLabel("SHOP");
        title.setFont(new Font("SansSerif", Font.BOLD, 38));
        title.setForeground(new Color(255, 210, 60));
        moneyLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        moneyLabel.setForeground(new Color(120, 230, 150));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(moneyLabel, BorderLayout.EAST);

        listPanel.setOpaque(false);

        messageLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        messageLabel.setForeground(new Color(255, 190, 120));
        JButton back = new JButton("Back to menu");
        back.setFont(new Font("SansSerif", Font.BOLD, 18));
        back.setFocusable(false);
        back.addActionListener(event -> window.showMenu());

        JLabel codeLabel = new JLabel("Code:");
        codeLabel.setForeground(Color.WHITE);
        codeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        codeField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        codeField.addActionListener(event -> redeemCode()); // pressing Enter also redeems
        JButton redeem = new JButton("Redeem");
        redeem.setFont(new Font("SansSerif", Font.BOLD, 16));
        redeem.setFocusable(false);
        redeem.addActionListener(event -> redeemCode());
        JPanel codePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        codePanel.setOpaque(false);
        codePanel.add(codeLabel);
        codePanel.add(codeField);
        codePanel.add(redeem);

        messageLabel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(codePanel, BorderLayout.WEST);
        bottom.add(messageLabel, BorderLayout.CENTER);
        bottom.add(back, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(listPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Rebuilds the list so prices, levels and the money are up to date. */
    public void refresh() {
        PlayerProfile profile = window.getProfile();
        moneyLabel.setText("Money: $" + profile.getMoney());
        listPanel.removeAll();

        for (Upgrade upgrade : upgrades) {
            JLabel text = new JLabel("<html><b style='font-size:16px'>" + upgrade.getName() + "</b><br>"
                    + upgrade.getDescription(profile) + "</html>");
            text.setForeground(Color.WHITE);
            text.setFont(new Font("SansSerif", Font.PLAIN, 14));

            JButton buy = new JButton(upgrade.isMaxed(profile) ? "Owned" : "Buy $" + upgrade.getCost(profile));
            buy.setFont(new Font("SansSerif", Font.BOLD, 16));
            buy.setFocusable(false);
            buy.setEnabled(!upgrade.isMaxed(profile));
            buy.setPreferredSize(new Dimension(150, 40));
            buy.addActionListener(event -> buy(upgrade));

            JPanel row = new JPanel(new BorderLayout(20, 0));
            row.setBackground(new Color(40, 46, 64));
            row.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            row.add(text, BorderLayout.CENTER);
            row.add(buy, BorderLayout.EAST);
            listPanel.add(row);
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private void redeemCode() {
        try {
            int amount = codeRedeemer.redeem(codeField.getText(), window.getProfile());
            window.saveProfile();
            messageLabel.setText("Code accepted: +$" + amount);
        } catch (InvalidCodeException e) {
            messageLabel.setText(e.getMessage());
        }
        codeField.setText("");
        refresh();
    }

    private void buy(Upgrade upgrade) {
        try {
            upgrade.purchase(window.getProfile());
            window.saveProfile();
            messageLabel.setText("Bought: " + upgrade.getName());
        } catch (InsufficientFundsException | UpgradeUnavailableException e) {
            messageLabel.setText(e.getMessage());
        }
        refresh();
    }
}
