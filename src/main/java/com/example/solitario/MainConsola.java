package com.example.solitario;

import java.util.Scanner;

public class MainConsola {

    private static void ejecutar(Solitario8 s, String cmd){
        String[] t = cmd.trim().split("\\s+");
        if (t.length == 0 || t[0].isBlank()) return;
        try {
            switch (t[0].toUpperCase()) {
                case "MAP" -> s.mazoAPozo();
                case "PAF" -> s.pozoAFuga(t.length==3?Integer.parseInt(t[1]):0,
                        Integer.parseInt(t[t.length-1]));
                case "PAC" -> s.pozoAColumna(t.length==3?Integer.parseInt(t[1]):0,
                        Integer.parseInt(t[t.length-1]));
                case "FAC" -> s.fugaAColumna(Integer.parseInt(t[1]), Integer.parseInt(t[2]));
                case "CAF" -> s.columnaAFuga(Integer.parseInt(t[1]), Integer.parseInt(t[2]));
                case "CAC" -> s.columnaAColumna(Integer.parseInt(t[1]),
                        Integer.parseInt(t[2]),
                        Integer.parseInt(t[3]));
                case "FIN" -> {
                    System.out.println("Gracias por jugar!");
                    return; // clean exit from the main method
                }
                default -> System.out.println("Comando no reconocido.");
            }
        } catch (Exception ignored) {}
        System.out.println(s);
    }

    public static void main(String[] args) {
        Solitario8 juego = new Solitario8(2);
        System.out.println(juego);
        System.out.print("""
Commandos:
MAP: mazo a pozo
PAC columna: cima pozo a columna
PAC pos columna: pos de pozo a columna
PAF fuga: cima pozo a fuga
PAF fuga: pos de pozo a fuga
FAC fuga columna: fuga a columna
CAF columna fuga: columna a fuga
CAC color filaOr colDe: de columna origen, a partir de filaOr a columna destino
FIN: fin del juego
""");

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Comando> ");
            String line = sc.nextLine();

            if (line.trim().equalsIgnoreCase("FIN")) {
                System.out.println("Gracias por jugar!");
                return; // ✅ clean exit, no unreachable code
            }

            ejecutar(juego, line);
        }
    }
}
