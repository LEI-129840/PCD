package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.events.sensors.HumiditySensorEvent;

public class VentilationSensorClient {

	public static void main(String[] args) {
		SensorWindow.launch(args, "VentilationSensor",
				"Sensor de Ventilação", "🌬",
				"Humidade do Ar", "%",
				0, 100, 5, 50,
				(area, valor) -> new HumiditySensorEvent(area, valor));
	}
}