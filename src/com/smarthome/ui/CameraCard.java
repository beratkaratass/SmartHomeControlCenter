package com.smarthome.ui;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

import com.smarthome.adapter.Recordable;
import com.smarthome.command.SetRecordingCommand;
import com.smarthome.command.SmartHomeController;

/** Tile for a security camera: power switch + a dedicated recording switch. */
class CameraCard extends DeviceCard {

    private final Recordable camera;
    private final ToggleSwitch record;

    CameraCard(Recordable camera, SmartHomeController controller, Runnable onChange) {
        super(Icons.Kind.CAMERA, camera, controller, onChange);
        this.camera = camera;

        record = new ToggleSwitch(camera.isRecording());
        record.setListener(on -> {
            controller.submit(new SetRecordingCommand(camera, on));
            onChange.run();
        });

        JLabel cap = new JLabel("Recording");
        cap.setFont(Theme.SMALL);
        cap.setForeground(Theme.TEXT_DIM);
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(record);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(cap, BorderLayout.WEST);
        row.add(wrap, BorderLayout.EAST);
        content.add(row);
    }

    @Override
    String stateText() {
        if (!camera.isOn()) {
            return "Off";
        }
        return camera.isRecording() ? "● Recording" : "On";
    }

    @Override
    void syncExtras() {
        record.setOn(camera.isRecording(), false);
        setStateColor(camera.isRecording() ? Theme.REC : Theme.TEXT_DIM);
    }
}
