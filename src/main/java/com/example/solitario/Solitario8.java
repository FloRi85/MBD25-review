package com.example.solitario;

import java.util.*;

public class Solitario8 implements com.example.solitario.Solitario {

    private final Deque<com.example.solitario.Card> mazo = new ArrayDeque<>();
    private final List<com.example.solitario.Card> pozo = new ArrayList<>();
    private final List<Deque<com.example.solitario.Card>> fugas = new ArrayList<>(8);
    private final List<List<com.example.solitario.Card>> columnas = new ArrayList<>(8);
    private final int maxVisibleWaste;

    public Solitario8(int visibles) {
        this.maxVisibleWaste = Math.max(1, Math.min(3, visibles));
        for (int i = 0; i < 8; i++) {
            fugas.add(new ArrayDeque<>());
            columnas.add(new ArrayList<>());
        }
        inicializarMazoDobles();
        prepararInicio();
    }

    private void inicializarMazoDobles() {
        List<com.example.solitario.Card> tmp = new ArrayList<>(104);
        for (int k = 0; k < 2; k++)
            for (com.example.solitario.Suit s : com.example.solitario.Suit.values())
                for (com.example.solitario.Rank r : com.example.solitario.Rank.values())
                    tmp.add(new com.example.solitario.Card(r, s));
        Collections.shuffle(tmp);
        // push so pop() draws from the end
        for (com.example.solitario.Card c : tmp) mazo.push(c);
    }

    private void prepararInicio() {
        while (hayColumnasVacias() && !mazo.isEmpty()) {
            mazoAPozo();
            com.example.solitario.Card top = topPozo();
            if (top == null) break;

            if (top.rank == com.example.solitario.Rank.ACE && hayFugaVacia()) {
                for (int i = 0; i < 8; i++) {
                    if (fugas.get(i).isEmpty()) {
                        fugas.get(i).push(pozo.remove(pozo.size() - 1));
                        break;
                    }
                }
            } else if (top.rank != com.example.solitario.Rank.ACE) {
                for (List<com.example.solitario.Card> col : columnas) {
                    if (col.isEmpty()) {
                        col.add(pozo.remove(pozo.size() - 1));
                        break;
                    }
                }
            }
        }
        while (pozo.size() < maxVisibleWaste && !mazo.isEmpty()) mazoAPozo();
    }

    private boolean hayColumnasVacias() {
        return columnas.stream().anyMatch(List::isEmpty);
    }

    private boolean hayFugaVacia() {
        return fugas.stream().anyMatch(Deque::isEmpty);
    }

    private com.example.solitario.Card topPozo() {
        return pozo.isEmpty() ? null : pozo.get(pozo.size() - 1);
    }

    private boolean idxFugaOk(int f) {
        return 0 <= f && f < 8;
    }

    private boolean idxColOk(int c) {
        return 0 <= c && c < 8;
    }

    private boolean puedeSobreColumna(com.example.solitario.Card c, List<com.example.solitario.Card> col) {
        if (c.rank == com.example.solitario.Rank.ACE) return false; // never ACE in column
        if (col.isEmpty()) return true;
        com.example.solitario.Card base = col.get(col.size() - 1);
        return c.isOneLower(base) && c.isAltColor(base);
    }

    private boolean puedeSobreFuga(com.example.solitario.Card c, Deque<com.example.solitario.Card> fuga) {
        if (fuga.isEmpty()) return c.rank == com.example.solitario.Rank.ACE;
        com.example.solitario.Card top = fuga.peek();
        return c.suit == top.suit && c.isOneHigher(top);
    }

    private boolean bloqueValido(List<com.example.solitario.Card> col, int fila) {
        for (int i = fila; i < col.size() - 1; i++) {
            com.example.solitario.Card a = col.get(i), b = col.get(i + 1);
            if (!(a.isOneHigher(b) && a.isAltColor(b))) return false;
        }
        return true;
    }

    @Override
    public void mazoAPozo() {
        if (mazo.isEmpty()) return;
        pozo.add(mazo.pop());
    }

    @Override
    public void pozoAFuga(int pos, int fug) {
        if (!idxFugaOk(fug)) return;
        int idx = pozo.size() - 1 - pos;
        if (idx < 0 || idx >= pozo.size()) return;
        com.example.solitario.Card c = pozo.get(idx);
        if (puedeSobreFuga(c, fugas.get(fug))) {
            pozo.remove(idx);
            fugas.get(fug).push(c);
        }
    }

    @Override
    public void pozoAColumna(int pos, int col) {
        if (!idxColOk(col)) return;
        int idx = pozo.size() - 1 - pos;
        if (idx < 0 || idx >= pozo.size()) return;
        com.example.solitario.Card c = pozo.get(idx);
        List<com.example.solitario.Card> columna = columnas.get(col);
        if (puedeSobreColumna(c, columna)) {
            pozo.remove(idx);
            columna.add(c);
        }
    }

    @Override
    public void fugaAColumna(int fug, int col) {
        if (!idxFugaOk(fug) || !idxColOk(col)) return;
        Deque<com.example.solitario.Card> f = fugas.get(fug);
        if (f.isEmpty()) return;
        com.example.solitario.Card c = f.peek();
        List<com.example.solitario.Card> columna = columnas.get(col);
        if (puedeSobreColumna(c, columna)) {
            f.pop();
            columna.add(c);
        }
    }

    @Override
    public void columnaAFuga(int col, int fug) {
        if (!idxFugaOk(fug) || !idxColOk(col)) return;
        List<com.example.solitario.Card> columna = columnas.get(col);
        if (columna.isEmpty()) return;
        com.example.solitario.Card c = columna.get(columna.size() - 1);
        Deque<com.example.solitario.Card> f = fugas.get(fug);
        if (puedeSobreFuga(c, f)) {
            columna.remove(columna.size() - 1);
            f.push(c);
        }
    }

    @Override
    public void columnaAColumna(int colOrg, int fila, int colDst) {
        if (!idxColOk(colOrg) || !idxColOk(colDst) || colOrg == colDst) return;
        List<com.example.solitario.Card> org = columnas.get(colOrg), dst = columnas.get(colDst);
        if (fila < 0 || fila >= org.size()) return;
        if (!bloqueValido(org, fila)) return;
        com.example.solitario.Card cabeza = org.get(fila);
        if (!puedeSobreColumna(cabeza, dst)) return;
        List<com.example.solitario.Card> mover = new ArrayList<>(org.subList(fila, org.size()));
        dst.addAll(mover);
        org.subList(fila, org.size()).clear();
    }

    private static final java.util.regex.Pattern ANSI =
            java.util.regex.Pattern.compile("\\u001B\\[[;\\d]*m");

    private static String stripAnsi(String s) {
        return ANSI.matcher(s).replaceAll("");
    }

    private static String padAnsiCell(String s, int width) {
        if (s == null) s = "";
        String visible = stripAnsi(s);
        int pad = Math.max(0, width - visible.length());
        return s + " ".repeat(pad);
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        final int CELL = 3;
        final int GAP = 2;
        final String SEP = " ".repeat(GAP);

        final String ROWLABEL_FMT = "%-2d ";
        final String LEFT_HEADER = String.format(ROWLABEL_FMT, 0).replace('0', ' ').replace('1', ' '); // same width but spaces

        sb.append(LEFT_HEADER);
        for (int i = 0; i < 8; i++) {
            String top = (fugas.get(i).peek() == null) ? "" : fugas.get(i).peek().toAnsi();
            sb.append(padAnsiCell(top, CELL));
            if (i < 7) sb.append(SEP);
        }
        sb.append("\n");

        sb.append(LEFT_HEADER);
        for (int i = 0; i < 8; i++) {
            sb.append(padAnsiCell(String.valueOf(i), CELL));
            if (i < 7) sb.append(SEP);
        }
        sb.append("\n");

        int gridWidth = (CELL * 8) + (GAP * 7);
        sb.append(LEFT_HEADER).append("-".repeat(gridWidth)).append("\n");

        int max = columnas.stream().mapToInt(java.util.List::size).max().orElse(0);
        int rows = Math.max(max, 12);
        for (int fila = 0; fila < rows; fila++) {
            sb.append(String.format(ROWLABEL_FMT, fila));
            for (int c = 0; c < 8; c++) {
                java.util.List<com.example.solitario.Card> col = columnas.get(c);
                String cell = (fila < col.size()) ? col.get(fila).toAnsi() : "";
                sb.append(padAnsiCell(cell, CELL));
                if (c < 7) sb.append(SEP);
            }
            sb.append("\n");
        }

        sb.append("< ");
        int visibles = Math.min(3, pozo.size());
        for (int i = visibles - 1; i >= 0; i--) {
            com.example.solitario.Card x = pozo.get(pozo.size() - 1 - i);
            sb.append("| ").append(padAnsiCell(x.toAnsi(), CELL)).append(" ");
        }
        sb.append(">").append("\n");

        return sb.toString();
    }
}
