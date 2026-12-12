package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationAckEvent;
import iscot.events.RegistrationEvent;

public class ServerConnection implements AutoCloseable {
    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;
    private final String deviceId;

    private ServerConnection(Socket socket, ObjectOutputStream out, ObjectInputStream in, String deviceId) {
        this.socket = socket;
        this.out = out;
        this.in = in;
        this.deviceId = deviceId;
    }

    public static ServerConnection connectAndRegister(String host, int port, Areas area, Type type)
            throws IOException, ClassNotFoundException {
        Socket socket = new Socket(host, port);
        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        out.writeObject(new RegistrationEvent(area, type));
        out.flush();

        Object response = in.readObject();
        if (!(response instanceof RegistrationAckEvent ack)) {
            socket.close();
            throw new IOException("Resposta inesperada do servidor no registo.");
        }

        if (!ack.isAccepted() || ack.getDeviceId() == null) {
            socket.close();
            throw new IOException("Registo recusado pelo servidor: " + ack.getMessage());
        }

        return new ServerConnection(socket, out, in, ack.getDeviceId());
    }

    public String getDeviceId() {
        return deviceId;
    }

    public ObjectOutputStream getOut() {
        return out;
    }

    public ObjectInputStream getIn() {
        return in;
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}