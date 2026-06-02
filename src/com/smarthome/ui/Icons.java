package com.smarthome.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Tiny hand-drawn monoline device icons. Drawn with vectors (not Unicode
 * glyphs) so they render identically on every OS and never show as tofu boxes.
 */
final class Icons {

    private Icons() {
    }

    enum Kind { LAMP, AC, CAMERA }

    static void paint(Graphics2D base, Kind kind, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) base.create();
        Theme.aa(g);
        g.translate(x, y);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double s = size;
        switch (kind) {
            case LAMP: {
                double r = s * 0.30;
                double cx = s * 0.5, cy = s * 0.40;
                g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                g.draw(new Line2D.Double(cx - r * 0.55, cy + r * 1.25, cx + r * 0.55, cy + r * 1.25));
                g.draw(new Line2D.Double(cx - r * 0.35, cy + r * 1.75, cx + r * 0.35, cy + r * 1.75));
                break;
            }
            case AC: {
                double w = s * 0.78, h = s * 0.34, ax = s * 0.11, ay = s * 0.16;
                g.draw(new RoundRectangle2D.Double(ax, ay, w, h, 6, 6));
                g.draw(new Line2D.Double(ax + w * 0.15, ay + h * 0.62, ax + w * 0.85, ay + h * 0.62));
                g.draw(new Line2D.Double(s * 0.32, s * 0.62, s * 0.32, s * 0.78));
                g.draw(new Line2D.Double(s * 0.50, s * 0.62, s * 0.50, s * 0.84));
                g.draw(new Line2D.Double(s * 0.68, s * 0.62, s * 0.68, s * 0.78));
                break;
            }
            case CAMERA: {
                double w = s * 0.70, h = s * 0.50, ax = s * 0.15, ay = s * 0.25;
                g.draw(new RoundRectangle2D.Double(ax, ay, w, h, 6, 6));
                double r = s * 0.13, cx = ax + w * 0.5, cy = ay + h * 0.5;
                g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                break;
            }
            default:
                break;
        }
        g.dispose();
    }
}
