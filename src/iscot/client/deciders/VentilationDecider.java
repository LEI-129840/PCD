package iscot.client.deciders;

import java.io.EOFException;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaVentilationOrderEvent;
import iscot.events.sensors.HumiditySensorEvent;

public class VentilationDecider {

    public static void main(String[] args) {
        ClientArgs cliArgs;
        try {
            cliArgs = new ClientArgs(args, Type.DECIDER);
        } catch (IllegalArgumentException e) {
            System.err.println("Erro: " + e.getMessage());
            System.err.println(ClientArgs.USAGE);
            return;
        }

        Areas area = cliArgs.getArea();

        try {
            ServerConnection conn = ServerConnection.connectAndRegister(
                    cliArgs.getHost(), cliArgs.getPort(), area, Type.DECIDER);
            System.out.println("[VentilationDecider] Ligado ao servidor com ID: " + conn.getDeviceId());

            while (true) {
                Object obj = conn.getIn().readObject();
                if (obj == null) break;

                if (obj instanceof HumiditySensorEvent sensorEvent) {
                    AreaVentilationOrderEvent order = decideVentilation(sensorEvent);
                    synchronized (conn.getOut()) {
                        conn.getOut().writeObject(order);
                        conn.getOut().flush();
                    }
                    System.out.println("[VentilationDecider] Recebeu " + sensorEvent
                            + " -> Enviou " + order);
                } else if (obj instanceof Event e) {
                    System.out.println("[VentilationDecider] Evento ignorado: " + e);
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("[VentilationDecider] Ligacao terminada.");
        } catch (Exception e) {
            System.err.println("[VentilationDecider] Erro: " + e.getMessage());
        }
    }

    private static AreaVentilationOrderEvent decideVentilation(HumiditySensorEvent event) {
        double humidity = event.getValue();
        Areas area = event.getArea();

        boolean turnOn = humidity >= 70.0;
        return new AreaVentilationOrderEvent(area, turnOn);
    }
}