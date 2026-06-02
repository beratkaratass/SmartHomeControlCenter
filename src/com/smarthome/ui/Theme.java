package com.smarthome.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.HashSet;
import java.util.Set;

/**
 * Central design tokens (colors, fonts) and small Graphics2D helpers used by
 * every custom-painted widget. Keeping them here gives the whole UI one
 * consistent, minimalist visual language.
 */
final class Theme {

    private Theme() {
    }

    // ---- palette -------------------------------------------------------
    static final Color BG          = new Color(0xF4F5F7);
    static final Color CARD        = new Color(0xFFFFFF);
    static final Color CARD_BORDER = new Color(0xECEDF1);
    static final Color HOVER       = new Color(0xEDEFF3);
    static final Color TEXT        = new Color(0x21242B);
    static final Color TEXT_DIM    = new Color(0x8A8F9C);
    static final Color ACCENT      = new Color(0x4F6BFF);
    static final Color ACCENT_DARK = new Color(0x3E55E0);
    static final Color ACCENT_SOFT = new Color(0xEAEEFF);
    static final Color TRACK       = new Color(0xE3E5EC);
    static final Color REC         = new Color(0xF2495C);

    // ---- fonts ---------------------------------------------------------
    static final Font H1;
    static final Font CARD_TITLE;
    static final Font BODY;
    static final Font SMALL;
    static final Font BADGE;
    static final Font MONO;

    static {
        H1         = pick(Font.BOLD,  19, "SF Pro Display", "Helvetica Neue", "Segoe UI", "Inter", "Roboto");
        CARD_TITLE = pick(Font.BOLD,  15, "SF Pro Text", "Helvetica Neue", "Segoe UI", "Inter", "Roboto");
        BODY       = pick(Font.PLAIN, 13, "SF Pro Text", "Helvetica Neue", "Segoe UI", "Inter", "Roboto");
        SMALL      = pick(Font.PLAIN, 12, "SF Pro Text", "Helvetica Neue", "Segoe UI", "Inter", "Roboto");
        BADGE      = pick(Font.BOLD,  12, "SF Pro Text", "Helvetica Neue", "Segoe UI", "Inter", "Roboto");
        MONO       = pick(Font.PLAIN, 12, "Menlo", "Consolas", "DejaVu Sans Mono", "Monospaced");
    }

    /** Return the first installed font family from {@code names}, else a sane default. */
    static Font pick(int style, float size, String... names) {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Set<String> available = new HashSet<>();
        for (String family : ge.getAvailableFontFamilyNames()) {
            available.add(family);
        }
        for (String name : names) {
            if (available.contains(name)) {
                return new Font(name, style, Math.round(size)).deriveFont(size);
            }
        }
        return new Font(Font.SANS_SERIF, style, Math.round(size)).deriveFont(size);
    }

    // ---- graphics helpers ---------------------------------------------
    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    static void fillRound(Graphics2D g, double x, double y, double w, double h, double arc, Color c) {
        g.setColor(c);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
    }

    static void strokeRound(Graphics2D g, double x, double y, double w, double h, double arc, Color c, float sw) {
        g.setColor(c);
        g.setStroke(new BasicStroke(sw));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
    }

    /** Cheap soft drop-shadow: a few stacked translucent rounded rectangles. */
    static void shadow(Graphics2D g, double x, double y, double w, double h, double arc) {
        for (int i = 6; i >= 1; i--) {
            g.setColor(new Color(0, 0, 0, 6));
            g.fill(new RoundRectangle2D.Double(x - i, y - i + 2, w + 2 * i, h + 2 * i, arc + i, arc + i));
        }
    }

    static Color blend(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) (a.getRed()   + (b.getRed()   - a.getRed())   * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue()  + (b.getBlue()  - a.getBlue())  * t));
    }
}
