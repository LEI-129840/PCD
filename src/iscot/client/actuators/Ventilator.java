package iscot.client.actuators;

import iscot.client.ClientArgs;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaVentilationOrderEvent;
import iscot.client.ActuatorWindow;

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
    	ClientArgs cliArgs;
    	try {
    	    cliArgs = new ClientArgs(args, Type.ACTUATOR);
    	} catch (IllegalArgumentException e) {
    	    System.err.println("Erro: " + e.getMessage());
    	    System.err.println(ClientArgs.USAGE);
    	    return;
    	}
    	Areas area = cliArgs.getArea();
    	
        Ventilator v = new Ventilator(area);
        v.show();
        v.playDemo(3000,
                new AreaVentilationOrderEvent(area, true),
                new AreaVentilationOrderEvent(area, false));
    }
}