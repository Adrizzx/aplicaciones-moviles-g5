package com.g5.caminafit.logica;

import java.util.Locale;

// LOGICA: formulas de la practica
public class Calculadora {

    // Distancia = pasos x longitud promedio del paso (resultado en km)
    public static double distanciaKm(int pasos, double longitudPasoM) {
        if (pasos < 0) pasos = 0;
        return pasos * longitudPasoM / 1000.0;
    }

    // Calorias = distancia (km) x factor de consumo (kcal por km)
    public static double calorias(double distanciaKm, double factor) {
        if (distanciaKm < 0) distanciaKm = 0;
        return distanciaKm * factor;
    }

    // segundos -> 00:00:00
    public static String formatoTiempo(long segundos) {
        if (segundos < 0) segundos = 0;
        long h = segundos / 3600;
        long m = (segundos % 3600) / 60;
        long s = segundos % 60;
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s);
    }
}
