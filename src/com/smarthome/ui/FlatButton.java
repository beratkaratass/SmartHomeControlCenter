package com.smarthome.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;

/**
 * A flat, rounded, custom-painted button with hover/press feedback.
 *
 * PRIMARY  – solid accent fill (used for Facade scene buttons).
 * GHOST    – white chip with a hairline border (used for Undo / Redo).
 */
class FlatButton extends JComponent {

    enum Kind { PRIMARY, GHOST }

    private final String text;
    private final Kind kind;
    private Runnable action;
    private boolean hover;
    private boolean pressed;
    private boolean enabledFlat = true;

    FlatButton(String text, Kind kind) {
        this.text = text;
        this.kind = kind;
        setFont(Theme.BODY);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (enabledFlat) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                boolean fire = enabledFlat && pressed && contains(e.getPoint());
                pressed = false;
                repaint();
                if (fire && action != null) {
                    action.run();
                }
            }
        });
    }

    FlatButton onClick(Runnable r) {
        this.action = r;
        return this;
    }

    void setEnabledFlat(boolean b) {
        this.enabledFlat = b;
        setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(text) + 36;
        return new Dimension(Math.max(w, 76), 40);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.aa(g);
        int w = getWidth();
        int h = getHeight();
        int arc = 12;
        Color fg;

        if (kind == Kind.PRIMARY) {
            Color bg = !enabledFlat ? Theme.TRACK : (hover || pressed) ? Theme.ACCENT_DARK : Theme.ACCENT;
            fg = !enabledFlat ? Theme.TEXT_DIM : Color.WHITE;
            Theme.fillRound(g, 0, 0, w, h, arc, bg);
        } else {
            Color bg = (hover && enabledFlat) ? Theme.HOVER : Theme.CARD;
            fg = enabledFlat ? Theme.TEXT : new Color(0xC2C6CF);
            Theme.fillRound(g, 0, 0, w, h, arc, bg);
            Theme.strokeRound(g, 0.5, 0.5, w - 1, h - 1, arc, Theme.CARD_BORDER, 1f);
        }

        g.setFont(getFont());
        g.setColor(fg);
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - fm.stringWidth(text)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(text, tx, ty);
        g.dispose();
    }
}
