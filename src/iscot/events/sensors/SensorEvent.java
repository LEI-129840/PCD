package iscot.events.sensors;

import iscot.enums.Areas;
import iscot.events.Event;

public abstract class SensorEvent extends Event {
    private static final long serialVersionUID = 1L;
    private final double value;

    protected SensorEvent(Areas area, double value) {
        super(area);
        this.value = value;
    }

    public double getValue() { return value; }

    protected abstract String unit();

    @Override
    protected String details() { return "valor=" + value + " " + unit(); }
}