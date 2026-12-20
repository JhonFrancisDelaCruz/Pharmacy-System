package util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Small line icons for the sidebar, drawn with Java2D so no image files are needed. */
public class Icons {

    public static final int SIZE = 18;

    // Creates icons with the supplied values and prepares its required state.
    private Icons() {
    }

    /** Draws the named icon with its top-left corner at (x, y). */

    public static void paint(Graphics2D g, String name, int x, int y, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "Dashboard" -> {
                g2.draw(new RoundRectangle2D.Float(2, 2, 5.5f, 5.5f, 2, 2));
                g2.draw(new RoundRectangle2D.Float(10.5f, 2, 5.5f, 5.5f, 2, 2));
                g2.draw(new RoundRectangle2D.Float(2, 10.5f, 5.5f, 5.5f, 2, 2));
                g2.draw(new RoundRectangle2D.Float(10.5f, 10.5f, 5.5f, 5.5f, 2, 2));
            }
            case "Medicines" -> { // a capsule
                g2.rotate(Math.toRadians(-45), 9, 9);
                g2.draw(new RoundRectangle2D.Float(1.5f, 5.5f, 15, 7, 7, 7));
                g2.draw(new Line2D.Float(9, 5.5f, 9, 12.5f));
            }
            case "Alerts" -> { // a bell
                Path2D bell = new Path2D.Float();
                bell.moveTo(3.5, 13);
                bell.curveTo(5, 12, 5.5, 10.5, 5.5, 8);
                bell.curveTo(5.5, 5, 7, 3.5, 9, 3.5);
                bell.curveTo(11, 3.5, 12.5, 5, 12.5, 8);
                bell.curveTo(12.5, 10.5, 13, 12, 14.5, 13);
                bell.closePath();
                g2.draw(bell);
                g2.draw(new Line2D.Float(7.5f, 15.5f, 10.5f, 15.5f));
            }
            case "Sales" -> { // a cart
                Path2D cart = new Path2D.Float();
                cart.moveTo(1.5, 3);
                cart.lineTo(3.5, 3);
                cart.lineTo(5, 11.5);
                cart.lineTo(14, 11.5);
                cart.lineTo(15.5, 5.5);
                cart.lineTo(4, 5.5);
                g2.draw(cart);
                g2.fill(new Ellipse2D.Float(5, 13.5f, 2.6f, 2.6f));
                g2.fill(new Ellipse2D.Float(11.5f, 13.5f, 2.6f, 2.6f));
            }
            case "Suppliers" -> { // a delivery truck
                g2.draw(new RoundRectangle2D.Float(1.5f, 4, 9.5f, 8, 2, 2));
                Path2D cab = new Path2D.Float();
                cab.moveTo(11, 7);
                cab.lineTo(14, 7);
                cab.lineTo(16.5, 9.5);
                cab.lineTo(16.5, 12);
                cab.lineTo(11, 12);
                g2.draw(cab);
                g2.fill(new Ellipse2D.Float(4, 12.5f, 3, 3));
                g2.fill(new Ellipse2D.Float(12, 12.5f, 3, 3));
            }
            case "Reports" -> { // bar chart
                g2.draw(new Line2D.Float(2.5f, 15.5f, 15.5f, 15.5f));
                g2.draw(new Line2D.Float(5, 13, 5, 9));
                g2.draw(new Line2D.Float(9, 13, 9, 3.5f));
                g2.draw(new Line2D.Float(13, 13, 13, 7));
            }
            case "Reorder" -> { // circular arrows
                g2.draw(new Arc2D.Float(2.5f, 2.5f, 13, 13, 30, 130, Arc2D.OPEN));
                g2.draw(new Arc2D.Float(2.5f, 2.5f, 13, 13, 210, 130, Arc2D.OPEN));
                g2.draw(new Line2D.Float(14.5f, 2.5f, 14.5f, 6));
                g2.draw(new Line2D.Float(14.5f, 6, 11, 6));
                g2.draw(new Line2D.Float(3.5f, 15.5f, 3.5f, 12));
                g2.draw(new Line2D.Float(3.5f, 12, 7, 12));
            }
            case "Shelf map" -> { // shelves
                g2.draw(new RoundRectangle2D.Float(2, 2, 14, 14, 2, 2));
                g2.draw(new Line2D.Float(2, 9, 16, 9));
                g2.draw(new Line2D.Float(9, 2, 9, 16));
            }
            case "Bundles" -> { // a box
                Path2D box = new Path2D.Float();
                box.moveTo(9, 2);
                box.lineTo(15.5, 5.5);
                box.lineTo(15.5, 12.5);
                box.lineTo(9, 16);
                box.lineTo(2.5, 12.5);
                box.lineTo(2.5, 5.5);
                box.closePath();
                g2.draw(box);
                g2.draw(new Line2D.Float(2.5f, 5.5f, 9, 9));
                g2.draw(new Line2D.Float(15.5f, 5.5f, 9, 9));
                g2.draw(new Line2D.Float(9, 9, 9, 16));
            }
            case "Receipts" -> { // a paper slip with lines
                Path2D slip = new Path2D.Float();
                slip.moveTo(4, 2.5);
                slip.lineTo(14, 2.5);
                slip.lineTo(14, 15.5);
                slip.lineTo(11.5, 14);
                slip.lineTo(9, 15.5);
                slip.lineTo(6.5, 14);
                slip.lineTo(4, 15.5);
                slip.closePath();
                g2.draw(slip);
                g2.draw(new Line2D.Float(6.5f, 6, 11.5f, 6));
                g2.draw(new Line2D.Float(6.5f, 9, 11.5f, 9));
            }
            case "Audit Logs" -> { // a list of entries
                g2.draw(new RoundRectangle2D.Float(3, 2.5f, 12, 13, 3, 3));
                g2.draw(new Line2D.Float(6, 6.5f, 12, 6.5f));
                g2.draw(new Line2D.Float(6, 9, 12, 9));
                g2.draw(new Line2D.Float(6, 11.5f, 10, 11.5f));
            }
            case "Database Backup" -> { // a database cylinder
                g2.draw(new Ellipse2D.Float(3.5f, 2.5f, 11, 4));
                g2.draw(new Line2D.Float(3.5f, 4.5f, 3.5f, 13.5f));
                g2.draw(new Line2D.Float(14.5f, 4.5f, 14.5f, 13.5f));
                g2.draw(new Arc2D.Float(3.5f, 11.5f, 11, 4, 180, 180, Arc2D.OPEN));
                g2.draw(new Arc2D.Float(3.5f, 7.5f, 11, 4, 180, 180, Arc2D.OPEN));
            }
            case "Minimize" -> g2.draw(new Line2D.Float(4, 13, 14, 13));
            case "Exit" -> { // a power symbol
                g2.draw(new Arc2D.Float(3.5f, 4, 11, 11, 120, 300, Arc2D.OPEN));
                g2.draw(new Line2D.Float(9, 2.5f, 9, 9));
            }
            case "Users", "User Management" -> { // a person
                g2.draw(new Ellipse2D.Float(5.5f, 2.5f, 7, 7));
                g2.draw(new Arc2D.Float(2.5f, 11.5f, 13, 10, 0, 180, Arc2D.OPEN));
            }
            case "Logout" -> {
                Path2D door = new Path2D.Float();
                door.moveTo(7, 2.5);
                door.lineTo(3, 2.5);
                door.lineTo(3, 15.5);
                door.lineTo(7, 15.5);
                g2.draw(door);
                g2.draw(new Line2D.Float(7, 9, 15, 9));
                g2.draw(new Line2D.Float(12, 6, 15, 9));
                g2.draw(new Line2D.Float(12, 12, 15, 9));
            }
            case "Settings" -> { // balanced cog with a clear center
                // Draw eight evenly spaced teeth around a circular gear body.
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Float(3.7f, 3.7f, 10.6f, 10.6f));
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    float cx = 9f, cy = 9f;
                    float inner = 6.0f, outer = 8.0f;
                    float x1 = cx + (float) (Math.cos(a) * inner);
                    float y1 = cy + (float) (Math.sin(a) * inner);
                    float x2 = cx + (float) (Math.cos(a) * outer);
                    float y2 = cy + (float) (Math.sin(a) * outer);
                    g2.draw(new Line2D.Float(x1, y1, x2, y2));
                }
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Float(6.5f, 6.5f, 5, 5));
            }
            case "Dark Mode" -> { // solid crescent moon with two small stars
                Area crescent = new Area(new Ellipse2D.Float(3, 2.5f, 12.5f, 13));
                crescent.subtract(new Area(new Ellipse2D.Float(8.5f, 0.5f, 11, 11)));
                g2.fill(crescent);
                g2.fill(new Ellipse2D.Float(14.2f, 3, 1.7f, 1.7f));
                g2.fill(new Ellipse2D.Float(14.5f, 11.8f, 1.2f, 1.2f));
            }
            case "Light Mode" -> { // balanced sun with a crisp center and eight rays
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Float(5.2f, 5.2f, 7.6f, 7.6f));
                for (int n = 0; n < 8; n++) {
                    double a = Math.toRadians(n * 45);
                    float x1 = 9f + (float) (Math.cos(a) * 6.2f);
                    float y1 = 9f + (float) (Math.sin(a) * 6.2f);
                    float x2 = 9f + (float) (Math.cos(a) * 8.1f);
                    float y2 = 9f + (float) (Math.sin(a) * 8.1f);
                    g2.draw(new Line2D.Float(x1, y1, x2, y2));
                }
            }
            default -> g2.draw(new Ellipse2D.Float(3, 3, 12, 12));
        }
        g2.dispose();
    }
}
