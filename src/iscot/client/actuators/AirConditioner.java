package iscot.client.actuators;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Type;
import iscot.events.orderEvent.AreaTemperatureOrderEvent;

public class AirConditioner {

    public void receive(AreaTemperatureOrderEvent order) {
        if (order == null) {
            return;
        }
        System.out.println("[AC/" + order.getArea() + "] recebeu " + order);
    }

    private void listenToServer(ObjectInputStream in) {
        try {
            while (true) {
                Object obj = in.readObject();
                if (obj == null) {
                    break;
                }
                if (obj instanceof AreaTemperatureOrderEvent order) {
                    receive(order);
                } else {
                    System.err.println("[AirConditioner] Evento ignorado: " + obj.getClass().getName());
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("[AirConditioner] Ligacao encerrada pelo servidor.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[AirConditioner] Erro ao receber eventos: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ClientArgs cfg = new ClientArgs(args, Type.ACTUATOR);
        try {
            ServerConnection conn = ServerConnection.connectAndRegister(
                    cfg.getHost(), cfg.getPort(), cfg.getArea(), cfg.getType());
            System.out.println("[AirConditioner] Ligado ao servidor com ID: " + conn.getDeviceId());

            AirConditioner ac = new AirConditioner();
            Thread listener = new Thread(() -> ac.listenToServer(conn.getIn()), "ac-listener");
            listener.setDaemon(true);
            listener.start();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[AirConditioner] Falha ao ligar/registar: " + e.getMessage());
        }
    }
}