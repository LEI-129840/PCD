package iscot.events.sensors;

import iscot.enums.Areas;

public class LightSensorEvent extends SensorEvent {
    private static final long serialVersionUID = 1L;

    public LightSensorEvent(Areas area, double value) {
        super(area, value);
    }

    @Override
    protected String unit() { return "lux"; }
}
