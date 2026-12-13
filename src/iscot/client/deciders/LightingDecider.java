package iscot.client.deciders;

import java.io.EOFException;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaLightingOrderEvent;
import iscot.events.sensors.LightSensorEvent;

public class LightingDecider {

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
            System.out.println("[LightingDecider] Ligado ao servidor com ID: " + conn.getDeviceId());

            while (true) {
                Object obj = conn.getIn().readObject();
                if (obj == null) break;

                if (obj instanceof LightSensorEvent sensorEvent) {
                    AreaLightingOrderEvent order = decideLighting(sensorEvent);
                    synchronized (conn.getOut()) {
                        conn.getOut().writeObject(order);
                        conn.getOut().flush();
                    }
                    System.out.println("[LightingDecider] Recebeu " + sensorEvent
                            + " -> Enviou " + order);
                } else if (obj instanceof Event e) {
                    System.out.println("[LightingDecider] Evento ignorado: " + e);
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("[LightingDecider] Ligacao terminada.");
        } catch (Exception e) {
            System.err.println("[LightingDecider] Erro: " + e.getMessage());
        }
    }

    private static AreaLightingOrderEvent decideLighting(LightSensorEvent event) {
        double lux = event.getValue();
        Areas area = event.getArea();

        if (lux >= 500) {
            return new AreaLightingOrderEvent(area, false, 0);
        } else if (lux >= 200) {
            return new AreaLightingOrderEvent(area, true, 30);
        } else {
            return new AreaLightingOrderEvent(area, true, 80);
        }
    }
}