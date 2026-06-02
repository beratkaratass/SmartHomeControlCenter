package com.smarthome.ui;

import javax.swing.JLabel;

import com.smarthome.adapter.Dimmable;
import com.smarthome.command.SetBrightnessCommand;
import com.smarthome.command.SmartHomeController;

/** Tile for a dimmable lamp: power switch + brightness slider. */
class LampCard extends DeviceCard {

    private final Dimmable lamp;
    private final MiniSlider slider;
    private final JLabel value;

    LampCard(Dimmable lamp, SmartHomeController controller, Runnable onChange) {
        super(Icons.Kind.LAMP, lamp, controller, onChange);
        this.lamp = lamp;

        value = new JLabel(lamp.getBrightness() + "%");
        slider = new MiniSlider(0, 100, lamp.getBrightness());
        slider.setOnChange(v -> value.setText(v + "%"));
        slider.setOnCommit(v -> {
            controller.submit(new SetBrightnessCommand(lamp, v));
            onChange.run();
        });

        content.add(labeledControl("Brightness", value, slider));
    }

    @Override
    String stateText() {
        return lamp.isOn() ? "On · " + lamp.getBrightness() + "%" : "Off";
    }

    @Override
    void syncExtras() {
        slider.setValue(lamp.getBrightness(), false);
        value.setText(lamp.getBrightness() + "%");
    }
}
