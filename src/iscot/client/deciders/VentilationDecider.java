package iscot.client.deciders;

import iscot.client.Decider;
import iscot.events.Event;
import iscot.events.orderevent.AreaVentilationOrderEvent;
import iscot.events.orderevent.HighLevelOrderEvent;
import iscot.events.sensors.HumiditySensorEvent;

public class VentilationDecider extends Decider {

	private static final double HUMIDADE_LIGAR = 70.0;

	public VentilationDecider() {
		super("VentilationDecider");
	}

	@Override
	protected boolean accepts(Event event) {
		return event instanceof HumiditySensorEvent;
	}

	@Override
	protected HighLevelOrderEvent decide(Event event) {
		HumiditySensorEvent sensorEvent = (HumiditySensorEvent) event;
		boolean ligar = sensorEvent.getValue() >= HUMIDADE_LIGAR;
		return new AreaVentilationOrderEvent(sensorEvent.getArea(), ligar);
	}

	public static void main(String[] args) {
		new VentilationDecider().run(args);
	}
}