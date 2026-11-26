package iscot.client.events.OrderEvent;

import iscot.client.events.HighLevelOrderEvent;
import iscot.enums.Areas;

public class AreaVentilationOrderEvent extends HighLevelOrderEvent {
    private static final long serialVersionUID = 1L;
    private final boolean on;

    public AreaVentilationOrderEvent(Areas area, boolean on) {
        super(area);
        this.on = on;
    }

    public boolean isOn() { return on; }

    @Override
    protected String details() { return "ligar=" + on; }
}
