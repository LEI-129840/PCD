package iscot.client.events.OrderEvent;

import iscot.client.events.HighLevelOrderEvent;
import iscot.enums.Areas;

public class AreaIrrigationOrderEvent extends HighLevelOrderEvent {
    private static final long serialVersionUID = 1L;
    private final boolean on;
    private final int zone;
    private final int durationMinutes;

    public AreaIrrigationOrderEvent(Areas area, boolean on, int zone, int durationMinutes) {
        super(area);
        this.on = on;
        this.zone = zone;
        this.durationMinutes = durationMinutes;
    }

    public boolean isOn() { return on; }
    public int getZone() { return zone; }
    public int getDurationMinutes() { return durationMinutes; }

    @Override
    protected String details() {
        return "ligar=" + on + ", zona=" + zone + ", duracao=" + durationMinutes + " min";
    }
}