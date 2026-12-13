package iscot.client.actuators;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Type;
import iscot.events.orderEvent.AreaVentilationOrderEvent;

public class Ventilator {

    public void receive(AreaVentilationOrderEvent order) {
        if (order == null) {
            return;
        }
        System.out.println("[Ventilator/" + order.getArea() + "] recebeu " + order);
    }

    private void listenToServer(ObjectInputStream in) {
        try {
            while (true) {
                Object obj = in.readObject();
                if (obj == null) {
                    break;
                }
                if (obj instanceof AreaVentilationOrderEvent order) {
                    receive(order);
                } else {
                    System.err.println("[Ventilator] Evento ignorado: " + obj.getClass().getName());
                }
            }
        } catch (EOFException | SocketException e) {
            System.out.println("[Ventilator] Ligacao encerrada pelo servidor.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Ventilator] Erro ao receber eventos: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ClientArgs cfg = new ClientArgs(args, Type.ACTUATOR);
        try {
            ServerConnection conn = ServerConnection.connectAndRegister(
                    cfg.getHost(), cfg.getPort(), cfg.getArea(), cfg.getType());
            System.out.println("[Ventilator] Ligado ao servidor com ID: " + conn.getDeviceId());

            Ventilator ventilator = new Ventilator();
            Thread listener = new Thread(() -> ventilator.listenToServer(conn.getIn()), "ventilator-listener");
            listener.setDaemon(true);
            listener.start();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Ventilator] Falha ao ligar/registar: " + e.getMessage());
        }
    }
}