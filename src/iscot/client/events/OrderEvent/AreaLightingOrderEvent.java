package iscot.client.events.OrderEvent;

import iscot.client.events.HighLevelOrderEvent;
import iscot.enums.Areas;

public class AreaLightingOrderEvent extends HighLevelOrderEvent {
    private static final long serialVersionUID = 1L;
    private final boolean on;
    private final int intensity; // 0-100

    public AreaLightingOrderEvent(Areas area, boolean on, int intensity) {
        super(area);
        this.on = on;
        this.intensity = intensity;
    }

    public boolean isOn() { return on; }
    public int getIntensity() { return intensity; }

    @Override
    protected String details() { return "ligar=" + on + ", intensidade=" + intensity + "%"; }
}