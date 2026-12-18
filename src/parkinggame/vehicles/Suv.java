package parkinggame.vehicles;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import parkinggame.model.SizeCategory;

/**
 * Big and heavy. Slow to turn and only fits into large slots, but pays well.
 */
public class Suv extends Car {

    public Suv(double x, double y) {
        super(x, y, 42, 78, 185, 200, 2.0, new Color(60, 140, 90), 70, SizeCategory.LARGE);
    }

    @Override
    public String getModelName() {
        return "SUV";
    }

    @Override
    protected void drawDetails(Graphics2D g, double w, double h) {
        // roof rack
        g.setColor(new Color(30, 30, 30, 160));
        g.fill(new Rectangle2D.Double(-w / 2 + 6, -h * 0.05, 3, h * 0.28));
        g.fill(new Rectangle2D.Double(w / 2 - 9, -h * 0.05, 3, h * 0.28));
    }
}
