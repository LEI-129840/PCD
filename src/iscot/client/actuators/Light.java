package iscot.client.actuators;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketException;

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

    private void listenToServer(ServerConnection conn) {
        Thread listener = new Thread(() -> {
            try {
                while (true) {
                    Object obj = conn.getIn().readObject();
                    if (obj == null) break;
                    if (obj instanceof Event e) {
                        receive(e);
                    }
                }
            } catch (EOFException | SocketException e) {
                System.out.println("[Light] Ligacao ao servidor terminada.");
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("[Light] Erro ao receber evento: " + e.getMessage());
            } finally {
                try {
                    conn.close();
                } catch (IOException ignored) {
                }
            }
        }, "light-listener-" + area);
        listener.setDaemon(true);
        listener.start();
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
            luz.listenToServer(conn);
        } catch (Exception e) {
            System.err.println("[Light] Falha na ligacao inicial: " + e.getMessage());
        }
    }
}