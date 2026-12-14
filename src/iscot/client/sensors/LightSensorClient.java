package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.events.sensors.LightSensorEvent;

public class LightSensorClient {

	public static void main(String[] args) {
		SensorWindow.launch(args, "LightSensor",
				"Sensor de Luz", "☀",
				"Luminosidade", "lux",
				0, 1000, 10, 200,
				(area, valor) -> new LightSensorEvent(area, valor));
	}
}