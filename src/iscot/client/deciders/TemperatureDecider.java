package iscot.client.deciders;

import iscot.client.Decider;
import iscot.events.Event;
import iscot.enums.AirConditioningMode;
import iscot.events.orderEvent.AreaTemperatureOrderEvent;
import iscot.events.orderEvent.HighLevelOrderEvent;
import iscot.events.sensors.TemperatureSensorEvent;

public class TemperatureDecider extends Decider {

	// Limites para mudanca de modo
	private static final double TEMP_FRIO = 28.0;
	private static final double TEMP_VENTILACAO = 24.0;
	private static final double TEMP_AQUECIMENTO = 18.0;

	// Temperatura alvo enviada ao ar condicionado
	private static final double ALVO_FRIO = 24.0;
	private static final double ALVO_AQUECIMENTO = 20.0;
	private static final double ALVO_NEUTRO = 21.0;

	public TemperatureDecider() {
		super("TemperatureDecider");
	}

	@Override
	protected boolean accepts(Event event) {
		return event instanceof TemperatureSensorEvent;
	}

	@Override
	protected HighLevelOrderEvent decide(Event event) {
		TemperatureSensorEvent sensorEvent = (TemperatureSensorEvent) event;
		double temp = sensorEvent.getValue();

		if (temp >= TEMP_FRIO) {
			return new AreaTemperatureOrderEvent(sensorEvent.getArea(), AirConditioningMode.Frio, ALVO_FRIO);
		} else if (temp >= TEMP_VENTILACAO) {
			return new AreaTemperatureOrderEvent(sensorEvent.getArea(), AirConditioningMode.Ventilação, ALVO_NEUTRO);
		} else if (temp <= TEMP_AQUECIMENTO) {
			return new AreaTemperatureOrderEvent(sensorEvent.getArea(), AirConditioningMode.Aquecimento, ALVO_AQUECIMENTO);
		} else {
			return new AreaTemperatureOrderEvent(sensorEvent.getArea(), AirConditioningMode.Desligado, ALVO_NEUTRO);
		}
	}

	public static void main(String[] args) {
		new TemperatureDecider().run(args);
	}
}