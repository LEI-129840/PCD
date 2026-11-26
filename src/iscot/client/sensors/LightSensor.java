package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.client.events.Sensors.LightSensorEvent;

public class LightSensor {
    public static void main(String[] args) {
        SensorWindow.launch(args, "Luminosidade", "☀", "Luminosidade", "lux",
                0, 1000, 10, 500, LightSensorEvent::new);
    }
}