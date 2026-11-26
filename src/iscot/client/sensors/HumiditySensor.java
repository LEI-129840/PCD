package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.client.events.Sensors.HumiditySensorEvent;

public class HumiditySensor {
    public static void main(String[] args) {
        SensorWindow.launch(args, "Humidade", "💧", "Humidade", "%",
                0, 100, 1, 50, HumiditySensorEvent::new);
    }
}