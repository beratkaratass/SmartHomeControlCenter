package com.smarthome.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * A flat white "card" panel with rounded corners, a hairline border and a soft
 * drop shadow. The {@code margin} reserves space around the card so the shadow
 * is not clipped; content padding is added on top of that via the border.
 */
class RoundedPanel extends JPanel {

    private final int arc;
    private final int margin;

    RoundedPanel(int arc, int margin, int padTop, int padLeft, int padBottom, int padRight) {
        this.arc = arc;
        this.margin = margin;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(
                margin + padTop, margin + padLeft, margin + padBottom, margin + padRight));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.aa(g);
        int w = getWidth();
        int h = getHeight();
        double x = margin, y = margin, cw = w - 2.0 * margin, ch = h - 2.0 * margin;
        Theme.shadow(g, x, y, cw, ch, arc);
        Theme.fillRound(g, x, y, cw, ch, arc, Theme.CARD);
        Theme.strokeRound(g, x + 0.5, y + 0.5, cw - 1, ch - 1, arc, Theme.CARD_BORDER, 1f);
        g.dispose();
        super.paintComponent(g0);
    }
}
