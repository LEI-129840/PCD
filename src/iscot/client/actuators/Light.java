package iscot.client.actuators;

import iscot.client.ActuatorWindow;
import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaLightingOrderEvent;

public class Light extends ActuatorWindow {
    private final LightIcon icon;

    public Light(Areas area) { this(area, new LightIcon()); }

    private Light(Areas area, LightIcon icon) {
        super(area, "Luz", icon);
        this.icon = icon;
        setInfo("Desligada");
    }

    @Override
    protected void handle(Event e) {
        if (e instanceof AreaLightingOrderEvent o) {
            if (o.isOn()) {
                icon.setIntensidade(o.getIntensity());
                icon.setLigada(true);
                setInfo("Ligada - intensidade " + o.getIntensity() + "%");
                register("Lâmpada ligada (" + o.getIntensity() + "%)");
            } else {
                icon.setLigada(false);
                setInfo("Desligada");
                register("Lâmpada desligada");
            }
        }
    }

    public static void main(String[] args) {
        Areas area = ClientArgs.parseArea(args);
        if (area == null) return;

        String host = args[0];
        int port;
        try {
            port = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.err.println("Porto invalido: " + args[1]);
            return;
        }

        try {
            ServerConnection conn = ServerConnection.connectAndRegister(
                    host, port, area, Type.ACTUATOR);
            System.out.println("[Light] Ligado ao servidor com ID: " + conn.getDeviceId());

            Light luz = new Light(area);
            luz.show();
        } catch (Exception e) {
            System.err.println("[Light] Falha na ligacao inicial: " + e.getMessage());
        }
    }
}