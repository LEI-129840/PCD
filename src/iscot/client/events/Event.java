package iscot.client.events;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import iscot.enums.Areas;

public abstract class Event implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Areas area;
    private final LocalDateTime timestamp = LocalDateTime.now();

    protected Event(Areas area) {
        this.area = area;
    }

    public Areas getArea() { return area; }
    public LocalDateTime getTimestamp() { return timestamp; }

    protected abstract String details();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{area=" + area + ", " + details()
                + ", hora=" + timestamp.format(TIME) + "}";
    }
}