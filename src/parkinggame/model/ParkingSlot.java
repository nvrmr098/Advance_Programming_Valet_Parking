package parkinggame.model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import parkinggame.vehicles.Car;

/**
 * One marked parking space. It has a type (compact, standard, large) and can hold one car.
 */
public class ParkingSlot extends Entity {

    private final SlotType type;
    private Car occupant;

    public ParkingSlot(double x, double y, double width, double height, SlotType type) {
        super(x, y, width, height);
        this.type = type;
    }

    public SlotType getType() {
        return type;
    }

    public boolean isFree() {
        return occupant == null;
    }

    public Car getOccupant() {
        return occupant;
    }

    public void setOccupant(Car car) {
        this.occupant = car;
    }

    public void clear() {
        this.occupant = null;
    }

    @Override
    public void update(double dt) {
        // slots never change by themselves
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 14));
        g.fill(getBounds());
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(235, 235, 235));
        g.draw(getBounds());
        g.setStroke(old);

        if (isFree() && type != SlotType.STANDARD) {
            String letter = type == SlotType.COMPACT ? "C" : "L";
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.setColor(new Color(255, 255, 255, 90));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(letter, (float) (x - fm.stringWidth(letter) / 2.0), (float) (y + fm.getAscent() / 2.0 - 2));
        }
    }
}
