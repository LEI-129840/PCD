package iscot.events.sensors;

import iscot.enums.Areas;

public class GroundMoistureSensorEvent extends SensorEvent {
    private static final long serialVersionUID = 1L;

    public GroundMoistureSensorEvent(Areas area, double value) {
        super(area, value);
    }

    @Override
    protected String unit() { return "%"; }
}