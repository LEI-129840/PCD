package iscot.client.actuators;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Type;
import iscot.events.orderEvent.AreaIrrigationOrderEvent;

public class Irrigation {

    public void receive(AreaIrrigationOrderEvent order) {
        if (order == null) {
            return;
        }
        System.out.println("[Irrigation/" + order.getArea() + "] recebeu " + order);
    }

    private void listenToServer(ObjectInputStream in) {
        try {
            while (true) {
                Object obj = in.readObject();
                if (obj == null) {
                    break;
                }
                if (obj instanceof AreaIrrigationOrderEvent order) {
                    receive(order);
                } else {
                    System.err.println("[Irrigation] Evento ignorado: " + obj.getClass().getName());
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("[Irrigation] Ligacao encerrada pelo servidor.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Irrigation] Erro ao receber eventos: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ClientArgs cfg = new ClientArgs(args, Type.ACTUATOR);
        try {
            ServerConnection conn = ServerConnection.connectAndRegister(
                    cfg.getHost(), cfg.getPort(), cfg.getArea(), cfg.getType());
            System.out.println("[Irrigation] Ligado ao servidor com ID: " + conn.getDeviceId());

            Irrigation irrigation = new Irrigation();
            Thread listener = new Thread(() -> irrigation.listenToServer(conn.getIn()), "irrigation-listener");
            listener.setDaemon(true);
            listener.start();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Irrigation] Falha ao ligar/registar: " + e.getMessage());
        }
    }
}