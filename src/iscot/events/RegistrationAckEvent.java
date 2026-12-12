package iscot.events;

import iscot.enums.Areas;

public class RegistrationAckEvent extends Event {
    private static final long serialVersionUID = 1L;

    private final boolean accepted;
    private final String deviceId;
    private final String message;

    public RegistrationAckEvent(Areas area, boolean accepted, String deviceId, String message) {
        super(area);
        this.accepted = accepted;
        this.deviceId = deviceId;
        this.message = message;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getMessage() {
        return message;
    }

    @Override
    protected String details() {
        return "accepted=" + accepted + ", deviceId=" + deviceId + ", msg=" + message;
    }
}