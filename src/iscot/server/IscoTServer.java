package iscot.server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.RegistrationAckEvent;
import iscot.events.RegistrationEvent;
import iscot.events.orderevent.HighLevelOrderEvent;
import iscot.events.sensors.SensorEvent;

public class IscoTServer {
	private static final int DEFAULT_PORT = 5001;
	private static final int CONSUMPTION_TIMEOUT_MS = 5000;

	private final int port;
	private final Object sessionsLock = new Object();
	private final List<ClientSession> sessions = new ArrayList<>();
	private final Map<Type, Map<Areas, EventQueue>> queues = new HashMap<>();
	private int nextId = 1;

	public IscoTServer(int port) {
		this.port = port;
		initQueuesAndDispatchers();
	}

	private void initQueuesAndDispatchers() {
		Type[] dispatchTypes = { Type.DECIDER, Type.ACTUATOR };
		for (Type type : dispatchTypes) {
			Map<Areas, EventQueue> byArea = new HashMap<>();
			queues.put(type, byArea);
			for (Areas area : Areas.values()) {
				EventQueue queue = new EventQueue();
				byArea.put(area, queue);

				Thread dispatcher = new Thread(() -> dispatchLoop(type, area, queue),
						"dispatcher-" + type + "-" + area);
				dispatcher.setDaemon(true);
				dispatcher.start();
			}
		}
	}

	public void start() throws IOException {
		ServerSocket serverSocket = new ServerSocket(port);
		System.out.println("[IscoTServer] A escutar na porta " + port);
		while (true) {
			Socket clientSocket = serverSocket.accept();
			Thread clientThread = new Thread(() -> handleClient(clientSocket));
			clientThread.setDaemon(true);
			clientThread.start();
		}
	}

	private void handleClient(Socket socket) {
		ClientSession session = null;
		try {
			ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
			out.flush();
			ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

			Object firstObj = in.readObject();
			if (!(firstObj instanceof RegistrationEvent)) {
				sendReject(out, null, "Primeiro evento tem de ser RegistrationEvent.");
				return;
			}
			RegistrationEvent reg = (RegistrationEvent) firstObj;

			Areas area = reg.getArea();
			Type type = reg.getType();

			if (!isValidArea(area) || !isValidType(type)) {
				sendReject(out, area, "Area ou tipo de dispositivo invalido.");
				System.err.println("[IscoTServer] Ligacao recusada: area=" + area + ", tipo=" + type);
				return;
			}

			session = registerSession(area, type, out, in);

			RegistrationAckEvent ack = new RegistrationAckEvent(area, true, session.getDeviceId(),
					"Registado com sucesso");
			synchronized (out) {
				out.writeObject(ack);
				out.flush();
			}

			System.out.println("[IscoTServer] Cliente registado -> id=" + session.getDeviceId() + ", tipo="
					+ session.getType() + ", area=" + session.getArea());

			while (true) {
				Object obj = in.readObject();
				if (obj == null) {
					break;
				}
				if (obj instanceof Event) {
					Event event = (Event) obj;
					System.out.println("[IscoTServer] Recebido de " + session.getDeviceId() + ": " + event);
					routeToQueue(session, event);
				} else {
					System.err.println("[IscoTServer] Objeto ignorado de " + session.getDeviceId() + ": "
							+ obj.getClass().getName());
				}
			}

		} catch (EOFException | SocketException e) {
			System.out.println(
					"[IscoTServer] Cliente desligou" + (session != null ? " (" + session.getDeviceId() + ")" : ""));
		} catch (IOException | ClassNotFoundException e) {
			System.err.println("[IscoTServer] Erro na sessao" + (session != null ? " " + session.getDeviceId() : "")
					+ ": " + e.getMessage());
		} finally {
			if (session != null) {
				removeSession(session);
			}
			try {
				socket.close();
			} catch (IOException ignored) {
			}
		}
	}

	private void routeToQueue(ClientSession sender, Event event) {
		Type targetType = resolveTargetType(sender, event);
		if (targetType == null || event.getArea() != sender.getArea()) {
			System.err.println("[IscoTServer] Evento ignorado de " + sender.getDeviceId() + " (" + sender.getType()
					+ ", " + sender.getArea() + "): " + event);
			return;
		}

		EventQueue queue = queues.get(targetType).get(event.getArea());
		if (queue != null) {
			queue.enqueue(event);
		}
	}

	private Type resolveTargetType(ClientSession sender, Event event) {
		if (sender.getType() == Type.SENSOR && event instanceof SensorEvent) {
			return Type.DECIDER;
		}
		if (sender.getType() == Type.DECIDER && event instanceof HighLevelOrderEvent) {
			return Type.ACTUATOR;
		}
		return null;
	}

	private void dispatchLoop(Type type, Areas area, EventQueue queue) {
		try {
			while (true) {
				Event event = queue.dequeue();

				List<ClientSession> targets = new ArrayList<>();
				synchronized (sessionsLock) {
					for (ClientSession s : sessions) {
						if (s.getType() == type && s.getArea() == area) {
							targets.add(s);
						}
					}
				}

				if (targets.isEmpty()) {
					continue;
				}

				ModifiedCountdownLatch latch = new ModifiedCountdownLatch(targets.size());
				for (ClientSession target : targets) {
					Thread sendThread = new Thread(() -> {
						try {
							synchronized (target.getOut()) {
								target.getOut().writeObject(event);
								target.getOut().flush();
							}
						} catch (IOException e) {
							System.err.println("[IscoTServer] Falha ao enviar para " + target.getDeviceId() + ": "
									+ e.getMessage());
						} finally {
							latch.countdown();
						}
					}, "send-" + target.getDeviceId());
					sendThread.setDaemon(true);
					sendThread.start();
				}

				latch.await(CONSUMPTION_TIMEOUT_MS);
				if (latch.getCount() > 0) {
					System.err.println("[IscoTServer] Tempo esgotado no topico " + type + "/" + area + ": faltam "
							+ latch.getCount() + " cliente(s)");
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private void sendReject(ObjectOutputStream out, Areas area, String reason) throws IOException {
		RegistrationAckEvent reject = new RegistrationAckEvent(area, false, null, reason);
		synchronized (out) {
			out.writeObject(reject);
			out.flush();
		}
	}

	private boolean isValidArea(Areas area) {
		if (area == null)
			return false;
		for (Areas a : Areas.values()) {
			if (a == area)
				return true;
		}
		return false;
	}

	private boolean isValidType(Type type) {
		if (type == null || type == Type.DWC)
			return false;
		for (Type t : Type.values()) {
			if (t == type)
				return true;
		}
		return false;
	}

	private ClientSession registerSession(Areas area, Type type, ObjectOutputStream out, ObjectInputStream in) {
		synchronized (sessionsLock) {
			String deviceId = type.name() + "-" + (nextId++);
			ClientSession session = new ClientSession(deviceId, area, type, out, in);
			sessions.add(session);
			return session;
		}
	}

	private void removeSession(ClientSession session) {
		synchronized (sessionsLock) {
			sessions.remove(session);
		}
	}

	public static class ClientSession {
		private final String deviceId;
		private final Areas area;
		private final Type type;
		private final ObjectOutputStream out;
		private final ObjectInputStream in;

		public ClientSession(String deviceId, Areas area, Type type, ObjectOutputStream out, ObjectInputStream in) {
			this.deviceId = deviceId;
			this.area = area;
			this.type = type;
			this.out = out;
			this.in = in;
		}

		public String getDeviceId() {
			return deviceId;
		}

		public Areas getArea() {
			return area;
		}

		public Type getType() {
			return type;
		}

		public ObjectOutputStream getOut() {
			return out;
		}

		public ObjectInputStream getIn() {
			return in;
		}
	}

	public static void main(String[] args) throws IOException {
		int port = DEFAULT_PORT;
		if (args.length >= 1) {
			try {
				port = Integer.parseInt(args[0]);
			} catch (NumberFormatException e) {
				System.err.println("Erro: porto invalido: '" + args[0] + "'");
				System.err.println("Uso: java iscot.server.IscoTServer [PORTO]");
				return;
			}
		}
		new IscoTServer(port).start();
	}
}