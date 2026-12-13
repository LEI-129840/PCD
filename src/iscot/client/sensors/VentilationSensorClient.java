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
import iscot.events.sensors.HumiditySensorEvent;

public class VentilationSensorClient {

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

        try {
            ServerConnection conn = ServerConnection.connectAndRegister(
                    cliArgs.getHost(), cliArgs.getPort(), area, Type.SENSOR);
            System.out.println("[VentilationSensor] Ligado ao servidor com ID: " + conn.getDeviceId());

            SwingUtilities.invokeLater(() -> {
                JFrame janela = new JFrame("Sensor de Ventilacao em " + area);
                janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                SensorControl control = new SensorControl(
                        "🌬", "Humidade do Ar - " + area, "%",
                        0, 100, 5, 50,
                        valor -> {
                            HumiditySensorEvent evento = new HumiditySensorEvent(area, valor);
                            synchronized (conn.getOut()) {
                                try {
                                    conn.getOut().writeObject(evento);
                                    conn.getOut().flush();
                                    System.out.println("[VentilationSensor] Enviado: " + evento);
                                } catch (IOException ex) {
                                    System.err.println("[VentilationSensor] Erro ao enviar evento: "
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
            System.err.println("[VentilationSensor] Falha na ligacao inicial: " + e.getMessage());
        }
    }
}