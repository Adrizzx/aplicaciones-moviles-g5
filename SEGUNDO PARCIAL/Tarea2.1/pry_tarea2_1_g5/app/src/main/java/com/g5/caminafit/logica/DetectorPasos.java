package com.g5.caminafit.logica;

// LOGICA: decide si una lectura del sensor es un paso real.
// Sirve para no contar movimientos pequenos como pasos.
public class DetectorPasos {

    // con el acelerometro (m/s2). En reposo la gravedad da 9.8
    public static final double UMBRAL_ALTO = 12.0;  // debe superar esto para ser paso
    public static final double UMBRAL_BAJO = 10.5;  // debe bajar de esto para el siguiente paso
    // tiempo minimo entre dos pasos (una persona no da mas de 3 pasos por segundo)
    public static final long INTERVALO_MIN_MS = 300;

    private boolean enPico = false;
    private long ultimoPasoMs = -100000;

    // Acelerometro: recibe la magnitud del movimiento y el tiempo en ms
    public boolean procesar(double magnitud, long tiempoMs) {
        if (!enPico && magnitud > UMBRAL_ALTO) {
            enPico = true;
            return pasoValido(tiempoMs);
        }
        if (enPico && magnitud < UMBRAL_BAJO) {
            enPico = false;
        }
        return false;
    }

    // Sensor de pasos: cada evento es un paso, solo se revisa el tiempo
    public boolean pasoValido(long tiempoMs) {
        if (tiempoMs - ultimoPasoMs >= INTERVALO_MIN_MS) {
            ultimoPasoMs = tiempoMs;
            return true;
        }
        return false;
    }

    public void reiniciar() {
        enPico = false;
        ultimoPasoMs = -100000;
    }

    // magnitud del vector x, y, z
    public static double magnitud(float x, float y, float z) {
        return Math.sqrt(x * x + y * y + z * z);
    }
}
