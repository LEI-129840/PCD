package iscot.client.deciders;

import java.io.EOFException;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.AreaTemperatureOrderEvent;
import iscot.events.sensors.TemperatureSensorEvent;

public class TemperatureDecider {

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
            System.out.println("[TemperatureDecider] Ligado ao servidor com ID: " + conn.getDeviceId());

            while (true) {
                Object obj = conn.getIn().readObject();
                if (obj == null) break;

                if (obj instanceof TemperatureSensorEvent sensorEvent) {
                    AreaTemperatureOrderEvent order = decideTemperature(sensorEvent);
                    synchronized (conn.getOut()) {
                        conn.getOut().writeObject(order);
                        conn.getOut().flush();
                    }
                    System.out.println("[TemperatureDecider] Recebeu " + sensorEvent
                            + " -> Enviou " + order);
                } else if (obj instanceof Event e) {
                    System.out.println("[TemperatureDecider] Evento ignorado: " + e);
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("[TemperatureDecider] Ligacao terminada.");
        } catch (Exception e) {
            System.err.println("[TemperatureDecider] Erro: " + e.getMessage());
        }
    }

    private static AreaTemperatureOrderEvent decideTemperature(TemperatureSensorEvent event) {
        double temp = event.getValue();
        Areas area = event.getArea();

        // Ajusta os nomes das constantes para os que tens em iscot.enums.AirConditioningMode
        if (temp >= 24.0) {
            return new AreaTemperatureOrderEvent(area, AirConditioningMode.Ventilação, 21.0);
        } else if (temp <= 18.0) {
            return new AreaTemperatureOrderEvent(area, AirConditioningMode.Aquecimento, 20.0);
        } else {
            double clamped = Math.max(16.0, Math.min(30.0, temp));
            return new AreaTemperatureOrderEvent(area, AirConditioningMode.Desligado, clamped);
        }
    }
}