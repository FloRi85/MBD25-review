package com.example.solitario;

public interface Solitario {
    void pozoAFuga(int pos, int fug);
    void pozoAColumna(int pos, int col);
    void fugaAColumna(int fug, int col);
    void columnaAFuga(int col, int fug);
    void columnaAColumna(int colOrg, int fila, int colDst);
    void mazoAPozo();
    String toString();
}

