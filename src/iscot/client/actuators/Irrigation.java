package iscot.client.actuators;

import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaIrrigationOrderEvent;
import iscot.client.ActuatorWindow;
import iscot.client.ClientArgs;

public class Irrigation extends ActuatorWindow {
    private final IrrigationIcon icon;

    public Irrigation(Areas area) { this(area, new IrrigationIcon()); }

    private Irrigation(Areas area, IrrigationIcon icon) {
        super(area, "Rega", icon);
        this.icon = icon;
        setInfo("Desligada");
    }

    @Override
    protected void handle(Event e) {
        if (e instanceof AreaIrrigationOrderEvent o) {
            if (o.isOn()) {
                icon.setZona(o.getZone());
                icon.setDuracao(o.getDurationMinutes());
                icon.setAtiva(true);
                setInfo("Ativa - zona " + o.getZone() + ", " + o.getDurationMinutes() + " min");
                register("Rega ligada (zona " + o.getZone() + ", " + o.getDurationMinutes() + " min)");
            } else {
                icon.setAtiva(false);
                setInfo("Desligada");
                register("Rega desligada");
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
    	
        Irrigation r = new Irrigation(area);
        r.show();
        r.playDemo(3000,
                new AreaIrrigationOrderEvent(area, true, 2, 15),
                new AreaIrrigationOrderEvent(area, true, 9, 15),
                new AreaIrrigationOrderEvent(area, false, 2, 0));
    }
}