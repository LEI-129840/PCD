package iscot.client.sensors;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.sensors.LightSensorEvent;

public class LightSensorClient {

    public static void main(String[] args) {
    	ClientArgs cliArgs;
    	try {
    	    cliArgs = new ClientArgs(args, Type.SENSOR);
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
                    host, port, area, Type.SENSOR);
            System.out.println("[LightSensor] Ligado ao servidor com ID: " + conn.getDeviceId());

            SwingUtilities.invokeLater(() -> {
                JFrame janela = new JFrame("Sensor de Luz em " + area);
                janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                SensorControl control = new SensorControl(
                        "☀", "Luminosidade - " + area, "lux",
                        0, 1000, 10, 200,
                        valor -> {
                            LightSensorEvent evento = new LightSensorEvent(area, valor);
                            synchronized (conn.getOut()) {
                                try {
                                    conn.getOut().writeObject(evento);
                                    conn.getOut().flush();
                                    System.out.println("[LightSensor] Enviado: " + evento);
                                } catch (IOException ex) {
                                    System.err.println("[LightSensor] Erro ao enviar evento: "
                                            + ex.getMessage());
                                }
                            }
                        });

                JPanel painel = new JPanel(new BorderLayout());
                painel.add(control, BorderLayout.CENTER);
                janela.setContentPane(painel);
                janela.pack();
                janela.setMinimumSize(janela.getSize());
                janela.setLocationByPlatform(true);
                janela.setVisible(true);
            });

        } catch (Exception e) {
            System.err.println("[LightSensor] Falha na ligacao inicial: " + e.getMessage());
        }
    }
}