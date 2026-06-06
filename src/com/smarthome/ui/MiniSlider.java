package com.smarthome.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.function.IntConsumer;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

class MiniSlider extends JComponent {

    private static final int H = 28;
    private static final int KN = 18;

    private final int min;
    private final int max;
    private int value;
    private IntConsumer onChange;
    private IntConsumer onCommit;
    private boolean dragging;
    private Window dragWindow;

    private final MouseAdapter windowMouseListener = new MouseAdapter() {
        @Override
        public void mouseReleased(MouseEvent e) {
            finishDrag();
        }
    };

    private final MouseMotionAdapter windowMotionListener = new MouseMotionAdapter() {
        @Override
        public void mouseDragged(MouseEvent e) {
            if (!dragging) {
                return;
            }
            Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), MiniSlider.this);
            setFromX(p.x);
        }
    };

    MiniSlider(int min, int max, int value) {
        this.min = min;
        this.max = max;
        this.value = clamp(value);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(180, H));

        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragging = true;
                hookWindow();
                setFromX(e.getX());
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                setFromX(e.getX());
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                finishDrag();
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private void hookWindow() {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w == null || w == dragWindow) {
            return;
        }
        unhookWindow();
        dragWindow = w;
        dragWindow.addMouseListener(windowMouseListener);
        dragWindow.addMouseMotionListener(windowMotionListener);
    }

    private void unhookWindow() {
        if (dragWindow == null) {
            return;
        }
        dragWindow.removeMouseListener(windowMouseListener);
        dragWindow.removeMouseMotionListener(windowMotionListener);
        dragWindow = null;
    }

    private void finishDrag() {
        if (!dragging) {
            return;
        }
        dragging = false;
        unhookWindow();
        if (onCommit != null) {
            onCommit.accept(value);
        }
    }

    void setOnChange(IntConsumer c) {
        this.onChange = c;
    }

    void setOnCommit(IntConsumer c) {
        this.onCommit = c;
    }

    int getValue() {
        return value;
    }

    void setValue(int v, boolean fire) {
        v = clamp(v);
        boolean changed = v != value;
        value = v;
        repaint();
        if (changed && fire && onChange != null) {
            onChange.accept(v);
        }
    }

    private void setFromX(int x) {
        int trackX = KN / 2;
        int trackW = getWidth() - KN;
        if (trackW <= 0) {
            return;
        }
        x = Math.max(trackX, Math.min(trackX + trackW, x));
        double t = (x - trackX) / (double) trackW;
        int v = (int) Math.round(min + t * (max - min));
        setValue(v, true);
    }

    private int clamp(int v) {
        return Math.max(min, Math.min(max, v));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.aa(g);
        int w = getWidth();
        int cy = getHeight() / 2;
        int trackX = KN / 2;
        int trackW = w - KN;
        int th = 6;

        Theme.fillRound(g, trackX, cy - th / 2.0, trackW, th, th, Theme.TRACK);
        double t = (value - min) / (double) Math.max(1, (max - min));
        int fillW = (int) Math.round(trackW * t);
        Theme.fillRound(g, trackX, cy - th / 2.0, fillW, th, th, Theme.ACCENT);

        int kx = trackX + fillW - KN / 2;
        g.setColor(new Color(0, 0, 0, 28));
        g.fillOval(kx, cy - KN / 2 + 1, KN, KN);
        g.setColor(Color.WHITE);
        g.fillOval(kx, cy - KN / 2, KN, KN);
        g.setColor(Theme.ACCENT);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(kx, cy - KN / 2, KN - 1, KN - 1);
        g.dispose();
    }
}
