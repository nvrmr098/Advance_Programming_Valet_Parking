package parkinggame.vehicles;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import parkinggame.model.SizeCategory;

/**
 * Small, handy and cheap. The starter car: fits into every slot.
 */
public class Hatchback extends Car {

    public Hatchback(double x, double y) {
        super(x, y, 32, 60, 190, 230, 2.6, new Color(240, 120, 60), 30, SizeCategory.SMALL);
    }

    @Override
    public String getModelName() {
        return "Hatchback";
    }

    @Override
    protected void drawDetails(Graphics2D g, double w, double h) {
        // line of the tailgate
        g.setColor(new Color(0, 0, 0, 70));
        g.draw(new Line2D.Double(-w / 2 + 3, h * 0.12, w / 2 - 3, h * 0.12));
    }
}
