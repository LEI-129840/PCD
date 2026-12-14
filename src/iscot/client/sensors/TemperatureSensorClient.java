package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.events.sensors.TemperatureSensorEvent;

public class TemperatureSensorClient {

	public static void main(String[] args) {
		SensorWindow.launch(args, "TemperatureSensor",
				"Sensor de Temperatura", "🌡",
				"Temperatura", "ºC",
				5, 40, 1, 21,
				(area, valor) -> new TemperatureSensorEvent(area, valor));
	}
}