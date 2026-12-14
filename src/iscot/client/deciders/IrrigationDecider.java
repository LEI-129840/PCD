package iscot.client.deciders;

import iscot.client.Decider;
import iscot.events.Event;
import iscot.events.orderevent.AreaIrrigationOrderEvent;
import iscot.events.orderevent.HighLevelOrderEvent;
import iscot.events.sensors.GroundMoistureSensorEvent;

public class IrrigationDecider extends Decider {

	private static final double HUMIDADE_MUITO_SECO = 35.0;
	private static final double HUMIDADE_SECO = 50.0;
	private static final int DURACAO_MUITO_SECO = 15;
	private static final int DURACAO_SECO = 5;
	private static final int ZONA = 1;

	public IrrigationDecider() {
		super("IrrigationDecider");
	}

	@Override
	protected boolean accepts(Event event) {
		return event instanceof GroundMoistureSensorEvent;
	}

	@Override
	protected HighLevelOrderEvent decide(Event event) {
		GroundMoistureSensorEvent sensorEvent = (GroundMoistureSensorEvent) event;
		double humidity = sensorEvent.getValue();

		if (humidity < HUMIDADE_MUITO_SECO) {
			return new AreaIrrigationOrderEvent(sensorEvent.getArea(), true, ZONA, DURACAO_MUITO_SECO);
		} else if (humidity < HUMIDADE_SECO) {
			return new AreaIrrigationOrderEvent(sensorEvent.getArea(), true, ZONA, DURACAO_SECO);
		} else {
			return new AreaIrrigationOrderEvent(sensorEvent.getArea(), false, ZONA, 0);
		}
	}

	public static void main(String[] args) {
		new IrrigationDecider().run(args);
	}
}
