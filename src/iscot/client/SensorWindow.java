package iscot.client;

import java.awt.BorderLayout;
import java.util.function.BiFunction;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.sensors.SensorEvent;

// Comum a todos os sensores, valida os argumentos, liga-se e regista-se no servidor,
// abre a janela com o slider e envia um evento sempre que atualiza o slider
// Cada sensor só diz qual é o seu evento, texto, ícone e intervalo de valores

public final class SensorWindow {
	private SensorWindow() {
	}

	public static void launch(String[] args, String tag, String title, String icon, String name, String unit,
			double min, double max, double step, double initial, BiFunction<Areas, Double, SensorEvent> factory) {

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
			ServerConnection conn = ServerConnection.connectAndRegister(cliArgs.getHost(), cliArgs.getPort(), area,
					Type.SENSOR);
			System.out.println("[" + tag + "] Ligado ao servidor com ID: " + conn.getDeviceId());

			SwingUtilities.invokeLater(() -> {
				JFrame janela = new JFrame(title + " em " + area);
				janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

				SensorControl control = new SensorControl(icon, name + " - " + area, unit, min, max, step, initial,
						valor -> {
							SensorEvent evento = factory.apply(area, valor);
							synchronized (conn.getOut()) {
								try {
									conn.getOut().writeObject(evento);
									conn.getOut().flush();
									System.out.println("[" + tag + "] Enviado: " + evento);
								} catch (IOException ex) {
									System.err.println("[" + tag + "] Erro ao enviar evento: " + ex.getMessage());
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
			System.err.println("[" + tag + "] Falha na ligacao inicial: " + e.getMessage());
		}
	}
}