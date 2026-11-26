package iscot.client.events;

import iscot.enums.Areas;
import iscot.enums.Type;

public class RegistrationEvent extends Event {
    private static final long serialVersionUID = 1L;
    private final Type type;

    public RegistrationEvent(Areas area, Type type) {
        super(area);
        this.type = type;
    }

    public Type getType() { return type; }

    @Override
    protected String details() { return "tipo=" + type; }
}