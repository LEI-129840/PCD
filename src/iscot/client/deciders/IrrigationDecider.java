package iscot.client.deciders;

import java.io.EOFException;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaIrrigationOrderEvent;
import iscot.events.sensors.HumiditySensorEvent;

public class IrrigationDecider {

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
            System.out.println("[IrrigationDecider] Ligado ao servidor com ID: " + conn.getDeviceId());

            while (true) {
                Object obj = conn.getIn().readObject();
                if (obj == null) break;

                if (obj instanceof HumiditySensorEvent sensorEvent) {
                    AreaIrrigationOrderEvent order = decideIrrigation(sensorEvent);
                    synchronized (conn.getOut()) {
                        conn.getOut().writeObject(order);
                        conn.getOut().flush();
                    }
                    System.out.println("[IrrigationDecider] Recebeu " + sensorEvent
                            + " -> Enviou " + order);
                } else if (obj instanceof Event e) {
                    System.out.println("[IrrigationDecider] Evento ignorado: " + e);
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("[IrrigationDecider] Ligacao terminada.");
        } catch (Exception e) {
            System.err.println("[IrrigationDecider] Erro: " + e.getMessage());
        }
    }

    private static AreaIrrigationOrderEvent decideIrrigation(HumiditySensorEvent event) {
        double humidity = event.getValue();
        Areas area = event.getArea();
        int zone = 1;

        if (humidity < 35) {
            return new AreaIrrigationOrderEvent(area, true, zone, 15);
        } else if (humidity < 50) {
            return new AreaIrrigationOrderEvent(area, true, zone, 5);
        } else {
            return new AreaIrrigationOrderEvent(area, false, zone, 0);
        }
    }
}