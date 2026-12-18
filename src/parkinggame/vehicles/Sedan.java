package parkinggame.vehicles;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import parkinggame.model.SizeCategory;

/**
 * Medium sized family car. Needs a standard (or large) slot.
 */
public class Sedan extends Car {

    public Sedan(double x, double y) {
        super(x, y, 36, 70, 200, 220, 2.3, new Color(70, 130, 200), 45, SizeCategory.MEDIUM);
    }

    @Override
    public String getModelName() {
        return "Sedan";
    }

    @Override
    protected void drawDetails(Graphics2D g, double w, double h) {
        // trunk line
        g.setColor(new Color(0, 0, 0, 70));
        g.draw(new Line2D.Double(-w / 2 + 3, h * 0.30, w / 2 - 3, h * 0.30));
    }
}
