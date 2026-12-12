package iscot.client.actuators;

import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaTemperatureOrderEvent;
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
    	ClientArgs cliArgs;
    	try {
    	    cliArgs = new ClientArgs(args, Type.ACTUATOR);
    	} catch (IllegalArgumentException e) {
    	    System.err.println("Erro: " + e.getMessage());
    	    System.err.println(ClientArgs.USAGE);
    	    return;
    	}
    	Areas area = cliArgs.getArea();
    	
        AirConditioner ac = new AirConditioner(area);
        ac.show();
        ac.playDemo(3000,
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Frio, 22),
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Aquecimento, 24),
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Ventilação, 0),
                new AreaTemperatureOrderEvent(area, AirConditioningMode.Desligado, 0));
    }
}