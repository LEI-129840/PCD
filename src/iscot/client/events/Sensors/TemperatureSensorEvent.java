package iscot.client.events.Sensors;


import iscot.client.events.SensorEvent;
import iscot.enums.Areas;

public class TemperatureSensorEvent extends SensorEvent {
    private static final long serialVersionUID = 1L;

    public TemperatureSensorEvent(Areas area, double value) {
        super(area, value);
    }

    @Override
    protected String unit() { return "ºC"; }
}
