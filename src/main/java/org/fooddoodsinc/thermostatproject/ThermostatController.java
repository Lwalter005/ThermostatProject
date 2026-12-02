package org.fooddoodsinc.thermostatproject;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ThermostatController {
    @FXML
    protected Label currentTempDisplay;
    @FXML
    protected Label targetTempDisplay;
    @FXML
    private Label fanDisplay;
    @FXML
    private Label systemModeDisplay;
    @FXML
    private Label currentTempLabel;
    @FXML
    private Label targetTempLabel;

    // Recognition starts locked; this is independent of the thermostat's power.
    private boolean accessLocked = true;

    public void setAccessLocked(boolean locked) {
        accessLocked = locked;
    }

    private Boolean powerOn = false;
    protected Integer currentTemp = 75;
    protected Integer targetTemp = 75;
    private SystemMode systemMode = SystemMode.COOL;
    private FanMode fanMode = FanMode.AUTO;
    private CounterTask counterTask;

    // Stores system modes
    private enum SystemMode {
        COOL,
        HEAT
    }

    // Stores fan modes
    private enum FanMode {
        AUTO,
        OFF,
        ON
    }

    // Handles power button
    @FXML
    protected void onPowerButtonClick() {
        // If access is locked, do nothing
        if (accessLocked) return;
        // If power is currently off, turn it on and set all display values
        if (!powerOn) {
            currentTemp = 75;
            currentTempDisplay.setText(String.valueOf(currentTemp));
            currentTempLabel.setText("Temp");
            targetTempDisplay.setText(String.valueOf(targetTemp));
            targetTempLabel.setText("Set");
            switch(systemMode) {
                case COOL:
                    systemModeDisplay.setText("Cool");
                    break;
                case HEAT:
                    systemModeDisplay.setText("Heat");
                    break;
            }
            switch(fanMode) {
                case AUTO:
                    fanDisplay.setText("Auto");
                    break;
                case OFF:
                    fanDisplay.setText("Off");
                    break;
                case ON:
                    fanDisplay.setText("On");
                    break;
            }
            powerOn = true;
        // If power is on, set all display text to empty strings
        } else {
            currentTempDisplay.setText("");
            currentTempLabel.setText("");
            targetTempDisplay.setText("");
            targetTempLabel.setText("");
            systemModeDisplay.setText("");
            fanDisplay.setText("");
            powerOn = false;
        }
    }

    @FXML
    protected void onTempUpButtonClick() {
        if (accessLocked) return;
        if(powerOn && targetTemp < 99) {
            targetTempDisplay.setText(String.valueOf(++targetTemp));
            invokeCounterTask();
        }
    }

    @FXML
    protected void onTempDownButtonClick() {
        if (accessLocked) return;
        if(powerOn && targetTemp > 45) {
            targetTempDisplay.setText(String.valueOf(--targetTemp));
            invokeCounterTask();
        }
    }

    // Updates read temperature value slowly to simulate change over time
    private void invokeCounterTask() {
        // If a task is already running, cancel it
        if (counterTask != null && counterTask.isRunning()) {
            counterTask.cancel();
        }

        // Create a new task
        counterTask = new CounterTask(targetTemp, currentTemp);
        counterTask.valueProperty().addListener(new ChangeListener<Integer>() {
            @Override
            public void changed(ObservableValue<? extends Integer> observableValue, Integer integer, Integer newValue) {
                currentTempDisplay.setText(String.valueOf(newValue));
            }
        });

        // Create and start the new thread
        Thread thread = new Thread(counterTask);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    protected void onModeButtonClick() {
        if (accessLocked) return;
        if(powerOn) {
            switch (systemMode) {
                case COOL:
                    systemMode = SystemMode.HEAT;
                    systemModeDisplay.setText("Heat");
                    break;
                case HEAT:
                    systemMode = SystemMode.COOL;
                    systemModeDisplay.setText("Cool");
                    break;
            }
        }
    }

    @FXML
    protected void onFanButtonClick() {
        if (accessLocked) return;
        if(powerOn) {
        switch(fanMode) {
            case AUTO:
                fanMode = FanMode.OFF;
                fanDisplay.setText("Off");
                break;
            case OFF:
                fanMode = FanMode.ON;
                fanDisplay.setText("On");
                break;
            case ON:
                fanMode = FanMode.AUTO;
                fanDisplay.setText("Auto");
                break;
        }
        }
    }
}