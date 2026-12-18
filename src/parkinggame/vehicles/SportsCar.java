package parkinggame.vehicles;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import parkinggame.model.SizeCategory;

/**
 * Very fast and very responsive, and it pays the most. Needs a standard slot.
 */
public class SportsCar extends Car {

    public SportsCar(double x, double y) {
        super(x, y, 36, 68, 260, 340, 2.6, new Color(210, 40, 50), 110, SizeCategory.MEDIUM);
    }

    @Override
    public String getModelName() {
        return "Sports Car";
    }

    @Override
    protected void drawDetails(Graphics2D g, double w, double h) {
        // two white racing stripes
        g.setColor(new Color(255, 255, 255, 200));
        g.fill(new Rectangle2D.Double(-5, -h / 2 + 6, 3, h * 0.2));
        g.fill(new Rectangle2D.Double(2, -h / 2 + 6, 3, h * 0.2));
        g.fill(new Rectangle2D.Double(-5, -h * 0.10, 3, h * 0.30));
        g.fill(new Rectangle2D.Double(2, -h * 0.10, 3, h * 0.30));
    }
}
