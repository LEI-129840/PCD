package iscot.client.sensors;

import iscot.client.SensorWindow;
import iscot.events.sensors.GroundMoistureSensorEvent;

public class IrrigationSensorClient {

	public static void main(String[] args) {
		SensorWindow.launch(args, "IrrigationSensor", 
				"Sensor de Humidade/Rega", "💧", 
				"Humidade do Solo", "%", 
				0, 100, 5, 50, 
				(area, valor) -> new GroundMoistureSensorEvent(area, valor));
	}
}