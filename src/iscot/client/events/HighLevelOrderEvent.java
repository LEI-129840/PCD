package iscot.client.events;

import iscot.enums.Areas;

public abstract class HighLevelOrderEvent extends Event {
    private static final long serialVersionUID = 1L;

    protected HighLevelOrderEvent(Areas area) {
        super(area);
    }
}