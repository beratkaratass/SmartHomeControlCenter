package com.smarthome.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

class LogPanel extends RoundedPanel {
    private final JTextArea area;

    LogPanel() {
        super(18, 8, 14, 16, 14, 16);
        setLayout(new BorderLayout(0, 10));
        JLabel title = new JLabel("Activity");
        title.setFont(Theme.CARD_TITLE);
        title.setForeground(Theme.TEXT);
        area = new JTextArea();
        area.setEditable(false);
        area.setFont(Theme.MONO);
        area.setForeground(new Color(0x3A3F4B));
        area.setBackground(Theme.CARD);
        area.setBorder(null);
        area.setLineWrap(false);
        JScrollPane sp = new JScrollPane(area,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        add(title, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
    }

    void append(String text) {
        Runnable r = () -> {
            area.append(text);
            area.setCaretPosition(area.getDocument().getLength());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
        } else {
            SwingUtilities.invokeLater(r);
        }
    }

    OutputStream tee(final PrintStream mirror) {
        return new OutputStream() {
            private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            @Override
            public void write(int b) {
                mirror.write(b);
                if (b == '\n') {
                    append(new String(buffer.toByteArray(), StandardCharsets.UTF_8) + "\n");
                    buffer.reset();
                } else {
                    buffer.write(b);
                }
            }
        };
    }
}
