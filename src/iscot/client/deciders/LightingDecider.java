package iscot.client.deciders;

import iscot.client.Decider;
import iscot.events.Event;
import iscot.events.orderevent.AreaLightingOrderEvent;
import iscot.events.orderevent.HighLevelOrderEvent;
import iscot.events.sensors.LightSensorEvent;

public class LightingDecider extends Decider {

	// Limites de luminosidade
	private static final double LUX_DESLIGAR = 500.0;
	private static final double LUX_PENUMBRA = 200.0;

	// Intensidade da lâmpada
	private static final int INTENSIDADE_PENUMBRA = 30;
	private static final int INTENSIDADE_ESCURO = 80;

	public LightingDecider() {
		super("LightingDecider");
	}

	@Override
	protected boolean accepts(Event event) {
		return event instanceof LightSensorEvent;
	}

	@Override
	protected HighLevelOrderEvent decide(Event event) {
		LightSensorEvent sensorEvent = (LightSensorEvent) event;
		double lux = sensorEvent.getValue();

		if (lux >= LUX_DESLIGAR) {
			return new AreaLightingOrderEvent(sensorEvent.getArea(), false, 0);
		} else if (lux >= LUX_PENUMBRA) {
			return new AreaLightingOrderEvent(sensorEvent.getArea(), true, INTENSIDADE_PENUMBRA);
		} else {
			return new AreaLightingOrderEvent(sensorEvent.getArea(), true, INTENSIDADE_ESCURO);
		}
	}

	public static void main(String[] args) {
		new LightingDecider().run(args);
	}
}