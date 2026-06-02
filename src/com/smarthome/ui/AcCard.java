package com.smarthome.ui;

import javax.swing.JLabel;

import com.smarthome.adapter.Climate;
import com.smarthome.command.SetTemperatureCommand;
import com.smarthome.command.SmartHomeController;

/** Tile for an air conditioner: power switch + target-temperature slider. */
class AcCard extends DeviceCard {

    private final Climate ac;
    private final MiniSlider slider;
    private final JLabel value;

    AcCard(Climate ac, SmartHomeController controller, Runnable onChange) {
        super(Icons.Kind.AC, ac, controller, onChange);
        this.ac = ac;

        int temp = round(ac.getTemperature());
        value = new JLabel(temp + "°C");
        slider = new MiniSlider(16, 30, temp);
        slider.setOnChange(v -> value.setText(v + "°C"));
        slider.setOnCommit(v -> {
            controller.submit(new SetTemperatureCommand(ac, v));
            onChange.run();
        });

        content.add(labeledControl("Temperature", value, slider));
    }

    @Override
    String stateText() {
        return ac.isOn() ? "Cooling · " + round(ac.getTemperature()) + "°C" : "Off";
    }

    @Override
    void syncExtras() {
        int temp = round(ac.getTemperature());
        slider.setValue(temp, false);
        value.setText(temp + "°C");
    }

    private static int round(double d) {
        return (int) Math.round(d);
    }
}
