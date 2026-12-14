package iscot.client.actuators;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketException;

import iscot.client.ClientArgs;
import iscot.client.ServerConnection;
import iscot.enums.Type;
import iscot.client.ActuatorWindow;
import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.events.Event;
import iscot.events.orderevent.AreaTemperatureOrderEvent;
import iscot.events.orderevent.AreaVentilationOrderEvent;

public class AirConditioner extends ActuatorWindow {
	private final ACIcon icon;

	public AirConditioner(Areas area) {
		this(area, new ACIcon());
	}

	private AirConditioner(Areas area, ACIcon icon) {
		super(area, "Ar condicionado", icon);
		this.icon = icon;
		setInfo("Desligado");
	}

	@Override
	protected void handle(Event e) {
		if (e instanceof AreaTemperatureOrderEvent) {
			handleTemperature((AreaTemperatureOrderEvent) e);
		} else if (e instanceof AreaVentilationOrderEvent) {
			handleVentilation((AreaVentilationOrderEvent) e);
		}
	}

	private void handleTemperature(AreaTemperatureOrderEvent order) {
		AirConditioningMode modo = order.getMode();
		boolean comTemperatura = modo == AirConditioningMode.Frio || modo == AirConditioningMode.Aquecimento;
		if (comTemperatura) {
			icon.setTemperatura(order.getTargetTemperature());
		}
		icon.setModo(modo);
		if (modo == AirConditioningMode.Desligado) {
			setInfo("Desligado");
			register("Ar condicionado desligado");
		} else if (comTemperatura) {
			setInfo(modo + " - alvo " + order.getTargetTemperature() + " ºC");
			register("Ar condicionado em " + modo + " (" + order.getTargetTemperature() + " ºC)");
		} else {
			setInfo(modo.toString());
			register("Ar condicionado em " + modo);
		}
	}

	private void handleVentilation(AreaVentilationOrderEvent order) {
		AirConditioningMode atual = icon.getModo();
		if (order.isOn()) {
			if (atual == AirConditioningMode.Frio || atual == AirConditioningMode.Aquecimento) {
				register("Ventilação ignorada (ar condicionado em " + atual + ")");
			} else {
				icon.setModo(AirConditioningMode.Ventilação);
				setInfo(AirConditioningMode.Ventilação.toString());
				register("Ar condicionado em " + AirConditioningMode.Ventilação);
			}
		} else if (atual == AirConditioningMode.Ventilação) {
			icon.setModo(AirConditioningMode.Desligado);
			setInfo("Desligado");
			register("Ar condicionado desligado");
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
				System.out.println("[AirConditioner] Ligacao ao servidor terminada.");
			} catch (IOException | ClassNotFoundException e) {
				System.err.println("[AirConditioner] Erro ao receber evento: " + e.getMessage());
			} finally {
				try {
					conn.close();
				} catch (IOException ignored) {
				}
			}
		}, "airconditioner-listener-" + area);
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
			System.out.println("[AirConditioner] Ligado ao servidor com ID: " + conn.getDeviceId());

			AirConditioner ac = new AirConditioner(area);
			ac.show();
			ac.listenToServer(conn);
		} catch (Exception e) {
			System.err.println("[AirConditioner] Falha na ligacao inicial: " + e.getMessage());
		}
	}

}