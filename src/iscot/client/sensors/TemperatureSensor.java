package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.client.events.Sensors.TemperatureSensorEvent;

public class TemperatureSensor {
    public static void main(String[] args) {
        SensorWindow.launch(args, "Temperatura", "🌡", "Temperatura", "ºC",
                -5, 45, 0.5, 20, TemperatureSensorEvent::new);
    }
}