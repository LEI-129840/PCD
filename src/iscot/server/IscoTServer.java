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
import iscot.events.orderEvent.HighLevelOrderEvent;
import iscot.events.sensors.SensorEvent;

public class IscoTServer {
    private record TopicArea(Type type, Areas area) {}

    private final int port;
    private final Object sessionsLock = new Object();
    private final List<ClientSession> sessions = new ArrayList<>();
    private final Map<TopicArea, EventQueue> queues = new HashMap<>();
    private int nextId = 1;

    public IscoTServer(int port) {
        this.port = port;
        initQueuesAndDispatchers();
    }

    private void initQueuesAndDispatchers() {
        Type[] dispatchTypes = { Type.DECIDER, Type.ACTUATOR };
        for (Type type : dispatchTypes) {
            for (Areas area : Areas.values()) {
                TopicArea key = new TopicArea(type, area);
                EventQueue queue = new EventQueue();
                queues.put(key, queue);

                Thread dispatcher = new Thread(
                        () -> dispatchLoop(key, queue),
                        "dispatcher-" + type + "-" + area);
                dispatcher.setDaemon(true);
                dispatcher.start();
            }
        }
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[IscoTServer] A escutar na porta " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                Thread clientThread = new Thread(() -> handleClient(clientSocket));
                clientThread.setDaemon(true);
                clientThread.start();
            }
        }
    }

    private void handleClient(Socket socket) {
        ClientSession session = null;
        try (socket;
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.flush();

            Object firstObj = in.readObject();
            if (!(firstObj instanceof RegistrationEvent reg)) {
                sendReject(out, null, "Primeiro evento tem de ser RegistrationEvent.");
                return;
            }

            Areas area = reg.getArea();
            Type type = reg.getType();

            if (!isValidArea(area) || !isValidType(type)) {
                sendReject(out, area, "Area ou tipo de dispositivo invalido.");
                System.err.println("[IscoTServer] Ligacao recusada: area=" + area + ", tipo=" + type);
                return;
            }

            session = registerSession(area, type, out, in);

            RegistrationAckEvent ack = new RegistrationAckEvent(
                    area, true, session.deviceId(), "Registado com sucesso");
            synchronized (out) {
                out.writeObject(ack);
                out.flush();
            }

            System.out.println("[IscoTServer] Cliente registado -> id=" + session.deviceId()
                    + ", tipo=" + session.type() + ", area=" + session.area());

            while (true) {
                Object obj = in.readObject();
                if (obj == null) {
                    break;
                }
                if (obj instanceof Event event) {
                    System.out.println("[IscoTServer] Recebido de " + session.deviceId() + ": " + event);
                    routeToQueue(session, event);
                } else {
                    System.err.println("[IscoTServer] Objeto ignorado de " + session.deviceId()
                            + ": " + obj.getClass().getName());
                }
            }

        } catch (EOFException | SocketException e) {
            System.out.println("[IscoTServer] Cliente desligou"
                    + (session != null ? " (" + session.deviceId() + ")" : ""));
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[IscoTServer] Erro na sessao"
                    + (session != null ? " " + session.deviceId() : "") + ": " + e.getMessage());
        } finally {
            if (session != null) {
                removeSession(session);
            }
        }
    }

    private void routeToQueue(ClientSession sender, Event event) {
        Type targetType = resolveTargetType(event);
        Areas targetArea = event.getArea();
        if (targetType == null || targetArea == null) {
            return;
        }

        EventQueue queue = queues.get(new TopicArea(targetType, targetArea));
        if (queue != null) {
            queue.enqueue(event);
        }
    }

    private void dispatchLoop(TopicArea topicArea, EventQueue queue) {
        try {
            while (true) {
                Event event = queue.dequeue();

                List<ClientSession> targets;
                synchronized (sessionsLock) {
                    targets = new ArrayList<>();
                    for (ClientSession s : sessions) {
                        if (s.type() == topicArea.type() && s.area() == topicArea.area()) {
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
                            synchronized (target.out()) {
                                target.out().writeObject(event);
                                target.out().flush();
                            }
                        } catch (IOException e) {
                            System.err.println("[IscoTServer] Falha ao enviar para " + target.deviceId()
                                    + ": " + e.getMessage());
                        } finally {
                            latch.countDown();
                        }
                    }, "send-" + target.deviceId());
                    sendThread.setDaemon(true);
                    sendThread.start();
                }

                latch.await();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Type resolveTargetType(Event event) {
        if (event instanceof SensorEvent) {
            return Type.DECIDER;
        }
        if (event instanceof HighLevelOrderEvent) {
            return Type.ACTUATOR;
        }
        return null;
    }

    private void sendReject(ObjectOutputStream out, Areas area, String reason) throws IOException {
        RegistrationAckEvent reject = new RegistrationAckEvent(area, false, null, reason);
        synchronized (out) {
            out.writeObject(reject);
            out.flush();
        }
    }

    private boolean isValidArea(Areas area) {
        if (area == null) return false;
        for (Areas a : Areas.values()) {
            if (a == area) return true;
        }
        return false;
    }

    private boolean isValidType(Type type) {
        if (type == null || type == Type.DWC) return false;
        for (Type t : Type.values()) {
            if (t == type) return true;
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

    public record ClientSession(
            String deviceId,
            Areas area,
            Type type,
            ObjectOutputStream out,
            ObjectInputStream in) {}

    public static void main(String[] args) throws IOException {
        int port = 5001;
        if (args.length >= 1) {
            port = Integer.parseInt(args[0]);
        }
        new IscoTServer(port).start();
    }
}