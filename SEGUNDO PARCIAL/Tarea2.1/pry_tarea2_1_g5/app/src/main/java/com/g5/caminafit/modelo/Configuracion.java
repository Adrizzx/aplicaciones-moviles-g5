package com.g5.caminafit.modelo;

// MODELO: valores configurables para los calculos
public class Configuracion {

    public static final double LONGITUD_DEFECTO = 0.75;  // metros por paso
    public static final double FACTOR_DEFECTO = 60.0;    // kcal por km
    public static final int META_DEFECTO = 1000;         // pasos

    private double longitudPaso;
    private double factorCalorias;
    private int metaPasos;
    private boolean forzarAcelerometro;

    public Configuracion(double longitudPaso, double factorCalorias,
                         int metaPasos, boolean forzarAcelerometro) {
        this.longitudPaso = longitudPaso;
        this.factorCalorias = factorCalorias;
        this.metaPasos = metaPasos;
        this.forzarAcelerometro = forzarAcelerometro;
    }

    public double getLongitudPaso() { return longitudPaso; }
    public double getFactorCalorias() { return factorCalorias; }
    public int getMetaPasos() { return metaPasos; }
    public boolean isForzarAcelerometro() { return forzarAcelerometro; }
}
