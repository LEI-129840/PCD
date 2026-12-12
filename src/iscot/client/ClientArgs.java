package iscot.client;

import java.util.Arrays;

import iscot.enums.Areas;
import iscot.enums.Type;

public final class ClientArgs {

    public static final String USAGE = "Uso: java <Classe> <IP> <PORTO> <Area> [Tipo]";

    private final String host;
    private final int port;
    private final Areas area;
    private final Type type;

    public ClientArgs(String[] args, Type defaultType) {
        checkLength(args);
        this.host = parseHost(args[0]);
        this.port = parsePort(args[1]);
        this.area = findArea(args[2]);
        this.type = chooseType(args, defaultType);
    }

    public String getHost() { return host; }
    public int getPort() { return port; }
    public Areas getArea() { return area; }
    public Type getType() { return type; }


    private static void checkLength(String[] args) {
        if (args == null || args.length < 3 || args.length > 4) {
            throw new IllegalArgumentException(
                    "Número de argumentos inválido (esperados 3 ou 4).");
        }
    }

    
    private static String parseHost(String raw) {
        String host = raw.trim();
        if (host.isEmpty()) {
            throw new IllegalArgumentException("O endereço do servidor não pode ser vazio.");
        }
        return host;
    }

    private static int parsePort(String raw) {
        int port;
        try {
            port = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Porto inválido: '" + raw + "' (não é um número).");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException(
                    "Porto inválido: " + port + " (tem de estar entre 1 e 65535).");
        }
        return port;
    }

    private static Areas findArea(String raw) {
        for (Areas a : Areas.values()) {
            if (a.name().equalsIgnoreCase(raw.trim())) {
                return a;
            }
        }
        throw new IllegalArgumentException("Área inválida: '" + raw
                + "'. Valores possíveis: " + Arrays.toString(Areas.values()));
    }

    private static Type findType(String raw) {
        for (Type t : Type.values()) {
            if (t != Type.DWC && t.name().equalsIgnoreCase(raw.trim())) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo inválido: '" + raw
                + "'. Valores possíveis: " + validTypes());
    }

    private static String validTypes() {
        StringBuilder sb = new StringBuilder();
        for (Type t : Type.values()) {
            if (t != Type.DWC) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(t);
            }
        }
        return sb.toString();
    }

    private static Type chooseType(String[] args, Type defaultType) {
        Type chosen = defaultType;
        if (args.length == 4) {
            chosen = findType(args[3]);
        }
        if (chosen == null || chosen == Type.DWC) {
            throw new IllegalArgumentException("Tipo de cliente em falta ou não suportado.");
        }
        return chosen;
    }
}