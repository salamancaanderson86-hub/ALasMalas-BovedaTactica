package com.alasmalas.bovedatactica.model.enums;

/**
 * Equivalente a TOL_MIN = {bajo:15, medio:5, cero:0} del prototipo HTML.
 */
public enum Tolerancia {
    BAJO(15),
    MEDIO(5),
    CERO(0);

    private final int minutosGracia;

    Tolerancia(int minutosGracia) {
        this.minutosGracia = minutosGracia;
    }

    public int getMinutosGracia() {
        return minutosGracia;
    }
}
