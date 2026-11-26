package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.client.events.Sensors.GroundMoistureSensorEvent;

public class GroundMoistureSensor {
    public static void main(String[] args) {
        SensorWindow.launch(args, "Humidade do solo", "🌱", "Humidade do solo", "%",
                0, 100, 1, 50, GroundMoistureSensorEvent::new);
    }
}