package iscot.client.actuators;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Type;
import iscot.events.orderEvent.AreaIrrigationOrderEvent;
import iscot.client.ActuatorWindow;
import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.events.Event;

public class Irrigation extends ActuatorWindow {
	private final IrrigationIcon icon;

	public Irrigation(Areas area) {
		this(area, new IrrigationIcon());
	}

	private Irrigation(Areas area, IrrigationIcon icon) {
		super(area, "Rega", icon);
		this.icon = icon;
		setInfo("Desligada");
	}

	@Override
	protected void handle(Event e) {
		if (e instanceof AreaIrrigationOrderEvent) {
			AreaIrrigationOrderEvent order = (AreaIrrigationOrderEvent) e;
			if (order.isOn()) {
				icon.setZona(order.getZone());
				icon.setDuracao(order.getDurationMinutes());
				icon.setAtiva(true);
				setInfo("Ativa - zona " + order.getZone() + ", " + order.getDurationMinutes() + " min");
				register("Rega ligada (zona " + order.getZone() + ", " + order.getDurationMinutes() + " min)");
			} else {
				icon.setAtiva(false);
				setInfo("Desligada");
				register("Rega desligada");
			}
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
				System.out.println("[Irrigation] Ligacao ao servidor terminada.");
			} catch (IOException | ClassNotFoundException e) {
				System.err.println("[Irrigation] Erro ao receber evento: " + e.getMessage());
			} finally {
				try {
					conn.close();
				} catch (IOException ignored) {
				}
			}
		}, "irrigation-listener-" + area);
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
			System.out.println("[Irrigation] Ligado ao servidor com ID: " + conn.getDeviceId());

			Irrigation rega = new Irrigation(area);
			rega.show();
			rega.listenToServer(conn);
		} catch (Exception e) {
			System.err.println("[Irrigation] Falha na ligacao inicial: " + e.getMessage());
		}
	}
}