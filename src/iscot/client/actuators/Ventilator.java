package iscot.client.actuators;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Type;
import iscot.events.orderEvent.AreaVentilationOrderEvent;
import iscot.client.ActuatorWindow;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.events.Event;

public class Ventilator extends ActuatorWindow {

	private final VentilatorIcon icon;

	public Ventilator(Areas area) {
		this(area, new VentilatorIcon());
	}

	private Ventilator(Areas area, VentilatorIcon icon) {
		super(area, "Ventilador", icon);
		this.icon = icon;
		setInfo("Desligado");
	}

	@Override
	protected void handle(Event e) {
		if (e instanceof AreaVentilationOrderEvent) {
			AreaVentilationOrderEvent order = (AreaVentilationOrderEvent) e;
			icon.setLigado(order.isOn());
			setInfo(order.isOn() ? "Ligado" : "Desligado");
			register(order.isOn() ? "Ventilador ligado" : "Ventilador desligado");
		}
	}

	private void listenToServer(ServerConnection conn) {
		Thread listener = new Thread(() -> {
			try {
				while (true) {
					Object obj = conn.getIn().readObject();
					if (obj == null)
						break;
					if (obj instanceof Event) {
						receive((Event) obj);
					}
				}
			} catch (EOFException | SocketException e) {
				System.out.println("[Ventilator] Ligacao ao servidor terminada.");
			} catch (IOException | ClassNotFoundException e) {
				System.err.println("[Ventilator] Erro ao receber evento: " + e.getMessage());
			} finally {
				try {
					conn.close();
				} catch (IOException ignored) {
				}
			}
		}, "ventilator-listener-" + area);
		listener.setDaemon(true);
		listener.start();
	}

	public static void main(String[] args) {
		ClientArgs cliArgs;
		try {
			cliArgs = new ClientArgs(args, Type.ACTUATOR);
		} catch (IllegalArgumentException e) {
			System.err.println("Erro: " + e.getMessage());
			System.err.println(ClientArgs.USAGE);
			return;
		}
		Areas area = cliArgs.getArea();

		try {
			ServerConnection conn = ServerConnection.connectAndRegister(cliArgs.getHost(), cliArgs.getPort(), area,
					Type.ACTUATOR);
			System.out.println("[Ventilator] Ligado ao servidor com ID: " + conn.getDeviceId());

			Ventilator ventilador = new Ventilator(area);
			ventilador.show();
			ventilador.listenToServer(conn);
		} catch (Exception e) {
			System.err.println("[Ventilator] Falha na ligacao inicial: " + e.getMessage());
		}
	}
}