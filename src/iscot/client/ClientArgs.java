package iscot.client;

import java.util.Arrays;

import iscot.enums.Areas;

public final class ClientArgs {
    private ClientArgs() {}

    public static Areas parseArea(String[] args) {
        if (args.length != 3) {
            System.err.println("Uso: java iscot.client.<Classe> <IP> <PORTO> <Area>");
            return null;
        }
        try {
            return Areas.valueOf(args[2]);
        } catch (IllegalArgumentException e) {
            System.err.println("Area invalida '" + args[2] + "'. Valores possiveis: "
                    + Arrays.toString(Areas.values()));
            return null;
        }
    }
}