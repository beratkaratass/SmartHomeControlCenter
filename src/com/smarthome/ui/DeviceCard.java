package com.smarthome.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.smarthome.adapter.SmartDevice;
import com.smarthome.command.SmartHomeController;
import com.smarthome.command.TurnOffCommand;
import com.smarthome.command.TurnOnCommand;

/**
 * Base class for a device "tile": icon + name + live state line + a power
 * switch. Subclasses drop their extra control (a slider, a record switch) into
 * the {@link #content} area.
 *
 * Every interaction here is turned into a Command and pushed through the shared
 * {@link SmartHomeController} — the GUI is simply another invoker on top of the
 * exact same pattern core that drives the console demo.
 */
abstract class DeviceCard extends RoundedPanel {

    private final SmartDevice device;
    final SmartHomeController controller;
    final Runnable onChange;

    private final ToggleSwitch power;
    private final JLabel stateLbl;
    final JPanel content;

    DeviceCard(Icons.Kind icon, SmartDevice device, SmartHomeController controller, Runnable onChange) {
        super(18, 8, 16, 18, 16, 18);
        this.device = device;
        this.controller = controller;
        this.onChange = onChange;
        setLayout(new BorderLayout(0, 14));

        // ---- header: icon | name + state | power switch ----
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);

        final Icons.Kind iconKind = icon;
        JComponent badge = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(40, 40);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.aa(g2);
                Theme.fillRound(g2, 0, 0, 40, 40, 12, Theme.ACCENT_SOFT);
                Icons.paint(g2, iconKind, 9, 9, 22, Theme.ACCENT);
                g2.dispose();
            }
        };

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel nameLbl = new JLabel(device.getName());
        nameLbl.setFont(Theme.CARD_TITLE);
        nameLbl.setForeground(Theme.TEXT);
        nameLbl.setAlignmentX(LEFT_ALIGNMENT);
        stateLbl = new JLabel(" ");
        stateLbl.setFont(Theme.SMALL);
        stateLbl.setForeground(Theme.TEXT_DIM);
        stateLbl.setAlignmentX(LEFT_ALIGNMENT);
        titleBox.add(nameLbl);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(stateLbl);

        power = new ToggleSwitch(device.isOn());
        power.setListener(on -> {
            controller.submit(on ? new TurnOnCommand(device) : new TurnOffCommand(device));
            onChange.run();
        });
        JPanel powerWrap = new JPanel(new GridBagLayout());
        powerWrap.setOpaque(false);
        powerWrap.add(power);

        header.add(badge, BorderLayout.WEST);
        header.add(titleBox, BorderLayout.CENTER);
        header.add(powerWrap, BorderLayout.EAST);

        content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    /** Subclasses describe their current state line, e.g. "On · 60%". */
    abstract String stateText();

    /** Subclasses re-sync their extra control to the device state. */
    abstract void syncExtras();

    /** Pull fresh state from the device into all widgets (never fires commands). */
    final void refresh() {
        power.setOn(device.isOn(), false);
        stateLbl.setText(stateText());
        syncExtras();
        repaint();
    }

    final void setStateColor(Color c) {
        stateLbl.setForeground(c);
    }

    /** Shared builder for a captioned control row (caption + value over control). */
    static JPanel labeledControl(String caption, JLabel value, JComponent control) {
        JLabel cap = new JLabel(caption);
        cap.setFont(Theme.SMALL);
        cap.setForeground(Theme.TEXT_DIM);
        value.setFont(Theme.BADGE);
        value.setForeground(Theme.TEXT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(cap, BorderLayout.WEST);
        top.add(value, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(top, BorderLayout.NORTH);
        p.add(control, BorderLayout.CENTER);
        return p;
    }
}
