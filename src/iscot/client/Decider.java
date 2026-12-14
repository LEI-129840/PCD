package iscot.client;

import java.io.EOFException;
import java.net.SocketException;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.orderEvent.HighLevelOrderEvent;

public abstract class Decider {

	private final String tag;

	protected Decider(String tag) {
		this.tag = tag;
	}

	protected abstract boolean accepts(Event event);

	protected abstract HighLevelOrderEvent decide(Event event);

	public final void run(String[] args) {
		ClientArgs cliArgs;
		try {
			cliArgs = new ClientArgs(args, Type.DECIDER);
		} catch (IllegalArgumentException e) {
			System.err.println("Erro: " + e.getMessage());
			System.err.println(ClientArgs.USAGE);
			return;
		}
		Areas area = cliArgs.getArea();

		ServerConnection conn;
		try {
			conn = ServerConnection.connectAndRegister(cliArgs.getHost(), cliArgs.getPort(), area, Type.DECIDER);
		} catch (Exception e) {
			System.err.println("[" + tag + "] Falha na ligacao inicial: " + e.getMessage());
			return;
		}
		System.out.println("[" + tag + "] Ligado ao servidor com ID: " + conn.getDeviceId());

		try {
			while (true) {
				Object obj = conn.getIn().readObject();
				if (obj == null)
					break;

				if (obj instanceof Event) {
					Event event = (Event) obj;
					if (accepts(event)) {
						HighLevelOrderEvent order = decide(event);
						synchronized (conn.getOut()) {
							conn.getOut().writeObject(order);
							conn.getOut().flush();
						}
						System.out.println("[" + tag + "] Recebeu " + event + " -> Enviou " + order);
					} else {
						System.out.println("[" + tag + "] Evento ignorado: " + event);
					}
				}
			}
		} catch (EOFException | SocketException e) {
			System.out.println("[" + tag + "] Ligacao terminada.");
		} catch (Exception e) {
			System.err.println("[" + tag + "] Erro: " + e.getMessage());
		}
	}
}