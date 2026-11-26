package iscot.client.actuators;

import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.client.events.OrderEvent.AreaTemperatureOrderEvent;
import iscot.client.events.Event;
import iscot.client.ActuatorWindow;
import iscot.client.ClientArgs;

public class AirConditioner extends ActuatorWindow {
    private final ACIcon icon;

    public AirConditioner(Areas area) { this(area, new ACIcon()); }

    private AirConditioner(Areas area, ACIcon icon) {
        super(area, "Ar condicionado", icon);
        this.icon = icon;
        setInfo("Desligado");
    }

    @Override
    protected void handle(Event e) {
        if (e instanceof AreaTemperatureOrderEvent o) {
            AirConditioningMode modo = o.getMode();
            boolean comTemperatura = modo == AirConditioningMode.Frio
                    || modo == AirConditioningMode.Aquecimento;
            if (comTemperatura) {
                icon.setTemperatura(o.getTargetTemperature());
            }
            icon.setModo(modo);
            if (modo == AirConditioningMode.Desligado) {
                setInfo("Desligado");
                register("Ar condicionado desligado");
            } else if (comTemperatura) {
                setInfo(modo + " - alvo " + o.getTargetTemperature() + " ºC");
                register("Ar condicionado em " + modo + " (" + o.getTargetTemperature() + " ºC)");
            } else {
                setInfo(modo.toString());
                register("Ar condicionado em " + modo);
            }
        }
    }

    public static void main(String[] args) {
        Areas area = ClientArgs.parseArea(args);
        if (area == null) return;
        AirConditioner ac = new AirConditioner(area);
        ac.show();
        ac.playDemo(3000,
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Frio, 22),
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Aquecimento, 24),
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Ventilação, 0),
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Desligado, 0));
    }
}