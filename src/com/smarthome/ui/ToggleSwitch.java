package com.smarthome.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * A minimalist iOS-style on/off switch, fully custom painted with a short
 * slide animation. Clicking it fires the listener; programmatic
 * {@link #setOn(boolean, boolean)} can update it silently during refresh.
 */
class ToggleSwitch extends JComponent {

    private static final int W = 46;
    private static final int H = 26;

    private boolean on;
    private double pos; // animated knob position 0..1
    private Consumer<Boolean> listener;
    private final Timer animator;

    ToggleSwitch(boolean on) {
        this.on = on;
        this.pos = on ? 1 : 0;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(W, H));
        setMinimumSize(new Dimension(W, H));
        setMaximumSize(new Dimension(W, H));

        animator = new Timer(12, e -> {
            double target = this.on ? 1 : 0;
            if (Math.abs(pos - target) < 0.04) {
                pos = target;
                ((Timer) e.getSource()).stop();
            } else {
                pos += (target - pos) * 0.35;
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                setOn(!ToggleSwitch.this.on, true);
            }
        });
    }

    void setListener(Consumer<Boolean> l) {
        this.listener = l;
    }

    boolean isOn() {
        return on;
    }

    void setOn(boolean value, boolean fire) {
        if (this.on != value) {
            this.on = value;
            if (!animator.isRunning()) {
                animator.start();
            }
        }
        if (fire && listener != null) {
            listener.accept(value);
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.aa(g);
        int x = (getWidth() - W) / 2;
        int y = (getHeight() - H) / 2;

        Color track = Theme.blend(Theme.TRACK, Theme.ACCENT, pos);
        Theme.fillRound(g, x, y, W, H, H, track);

        int knob = H - 6;
        double kx = x + 3 + pos * (W - knob - 6);
        g.setColor(new Color(0, 0, 0, 30));
        g.fillOval((int) Math.round(kx), y + 4, knob, knob);
        g.setColor(Color.WHITE);
        g.fillOval((int) Math.round(kx), y + 3, knob, knob);
        g.dispose();
    }
}
