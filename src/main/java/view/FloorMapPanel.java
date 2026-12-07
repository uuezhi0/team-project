package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

/**
 * A simple map of a Robarts stacks floor. Floors 9 to 13 share one layout: a triangle
 * with Harbord at the top left, Sussex at the top right and St. George at the bottom.
 * Each coloured section runs along one wall, and the section being looked up is
 * shaded in its colour with an arrow showing which way the call numbers run.
 */

public class FloorMapPanel extends JPanel {
        private static final Color FLOOR = new Color(0xF7F7F7);
    private static final Color WALL = new Color(0x333333);
    private static final Color OTHER_SECTION = new Color(0xE2E2E2);
    private static final Color CORE = new Color(0xC8C8C8);
    private static final Font CORNER_FONT = new Font("Georgia", Font.PLAIN, 14);
    private static final double STACKS_DEPTH = 0.72;

    private String colour = null;

    public FloorMapPanel() {
        setPreferredSize(new Dimension(420, 340));
        setMaximumSize(getPreferredSize());
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setOpaque(false);
    }

    /**
     * Shades a section, or none.
     *
     * @param colour the section colour e.g. "Blue", or null to shade nothing
     */
    public void setSection(String colour) {
        this.colour = colour;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // The three corners, leaving room around the edge for the street names
        final double margin = 40;
        final double width = getWidth() - 2 * margin;
        final double height = getHeight() - 2 * margin;
        if (width <= 0 || height <= 0) {
            g.dispose();
            return;
        }
        final Point2D harbord = new Point2D.Double(margin, margin);
        final Point2D sussex = new Point2D.Double(margin + width, margin);
        final Point2D stGeorge = new Point2D.Double(margin + width / 2, margin + height);
        final Point2D centre = new Point2D.Double(
                (harbord.getX() + sussex.getX() + stGeorge.getX()) / 3,
                (harbord.getY() + sussex.getY() + stGeorge.getY()) / 3);

        // The inner edge of the stacks along each wall
        final Point2D innerHarbord = towards(harbord, centre, 1 - STACKS_DEPTH);
        final Point2D innerSussex = towards(sussex, centre, 1 - STACKS_DEPTH);
        final Point2D innerStGeorge = towards(stGeorge, centre, 1 - STACKS_DEPTH);

        g.setColor(FLOOR);
        g.fill(polygon(harbord, sussex, stGeorge));

        // Each section runs along one wall, from its start corner to its end corner
        drawSection(g, "Yellow", harbord, sussex, innerSussex, innerHarbord);
        drawSection(g, "Blue", sussex, stGeorge, innerStGeorge, innerSussex);
        drawSection(g, "Red", stGeorge, harbord, innerHarbord, innerStGeorge);

        // The core: stairs, elevators and washrooms
        g.setColor(CORE);
        g.fill(polygon(towards(centre, harbord, 0.25), towards(centre, sussex, 0.25),
                towards(centre, stGeorge, 0.25)));

        g.setColor(WALL);
        g.setStroke(new BasicStroke(2.5f));
        g.draw(polygon(harbord, sussex, stGeorge));

        g.setFont(CORNER_FONT);
        g.drawString("Harbord", (float) harbord.getX() - 10, (float) harbord.getY() - 12);
        final int sussexWidth = g.getFontMetrics().stringWidth("Sussex");
        g.drawString("Sussex", (float) sussex.getX() - sussexWidth + 10, (float) sussex.getY() - 12);
        g.drawString("St. George", (float) stGeorge.getX() + 14, (float) stGeorge.getY() + 4);

        g.dispose();
    }

    private void drawSection(Graphics2D g, String sectionColour, Point2D start, Point2D end,
                             Point2D innerEnd, Point2D innerStart) {
        final boolean selected = sectionColour.equalsIgnoreCase(colour);
        g.setColor(selected ? FindFloorView.swatchColour(sectionColour) : OTHER_SECTION);
        g.fill(polygon(start, end, innerEnd, innerStart));
        if (selected) {
            drawArrow(g, midpoint(start, innerStart), midpoint(end, innerEnd));
        }
    }

    /** Draws an arrow along the middle of a section, from its start towards its end. */
    private static void drawArrow(Graphics2D g, Point2D start, Point2D end) {
        final Point2D from = towards(start, end, 0.3);
        final Point2D to = towards(start, end, 0.7);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) from.getX(), (int) from.getY(), (int) to.getX(), (int) to.getY());

        final double angle = Math.atan2(to.getY() - from.getY(), to.getX() - from.getX());
        final double head = 12;
        final Path2D arrowHead = new Path2D.Double();
        arrowHead.moveTo(to.getX(), to.getY());
        arrowHead.lineTo(to.getX() - head * Math.cos(angle - 0.5),
                to.getY() - head * Math.sin(angle - 0.5));
        arrowHead.lineTo(to.getX() - head * Math.cos(angle + 0.5),
                to.getY() - head * Math.sin(angle + 0.5));
        arrowHead.closePath();
        g.fill(arrowHead);
    }

    /** The point a fraction of the way from one point to another. */
    private static Point2D towards(Point2D from, Point2D to, double fraction) {
        return new Point2D.Double(from.getX() + (to.getX() - from.getX()) * fraction,
                from.getY() + (to.getY() - from.getY()) * fraction);
    }

    private static Point2D midpoint(Point2D a, Point2D b) {
        return towards(a, b, 0.5);
    }

    private static Path2D polygon(Point2D... points) {
        final Path2D path = new Path2D.Double();
        path.moveTo(points[0].getX(), points[0].getY());
        for (int i = 1; i < points.length; i++) {
            path.lineTo(points[i].getX(), points[i].getY());
        }
        path.closePath();
        return path;
    }
}
