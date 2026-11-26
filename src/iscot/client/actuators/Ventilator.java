package iscot.client.actuators;

import iscot.client.ClientArgs;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.client.events.OrderEvent.AreaVentilationOrderEvent;
import iscot.client.ActuatorWindow;
import iscot.client.events.Event;

public class Ventilator extends ActuatorWindow {
    private final VentilatorIcon icon;

    public Ventilator(Areas area) { this(area, new VentilatorIcon()); }

    private Ventilator(Areas area, VentilatorIcon icon) {
        super(area, "Ventilador", icon);
        this.icon = icon;
        setInfo("Desligado");
    }

    @Override
    protected void handle(Event e) {
        if (e instanceof AreaVentilationOrderEvent o) {
            icon.setLigado(o.isOn());
            setInfo(o.isOn() ? "Ligado" : "Desligado");
            register(o.isOn() ? "Ventilador ligado" : "Ventilador desligado");
        }
    }

    public static void main(String[] args) {
        Areas area = ClientArgs.parseArea(args);
        if (area == null) return;
        Ventilator v = new Ventilator(area);
        v.show();
        v.playDemo(3000,
                new AreaVentilationOrderEvent(area, true),
                new AreaVentilationOrderEvent(area, false));
    }
}