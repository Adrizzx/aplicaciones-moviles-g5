package com.g5.caminafit.controlador;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import com.g5.caminafit.datos.SesionRepositorio;
import com.g5.caminafit.logica.Calculadora;
import com.g5.caminafit.logica.DetectorPasos;
import com.g5.caminafit.modelo.Configuracion;
import com.g5.caminafit.modelo.Sesion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// CONTROLADOR: maneja la caminata, el sensor y las reglas de negocio.
// Es uno solo para toda la app (singleton) para que la caminata
// siga contando aunque se cambie de pestana.
public class CaminataControlador implements SensorEventListener {

    public enum Estado { SIN_INICIAR, ACTIVA, PAUSADA, FINALIZADA }

    // las pantallas se registran para enterarse de los cambios
    public interface Listener {
        void onActualizar();
    }

    private static CaminataControlador instancia;

    public static synchronized CaminataControlador getInstance(Context context) {
        if (instancia == null) {
            instancia = new CaminataControlador(context.getApplicationContext());
        }
        return instancia;
    }

    private final SensorManager sensorManager;
    private final Sensor sensorPasos;
    private final Sensor acelerometro;
    private final SesionRepositorio repositorio;
    private final DetectorPasos detector = new DetectorPasos();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Listener> listeners = new ArrayList<>();

    private Estado estado = Estado.SIN_INICIAR;
    private int pasos = 0;
    private long tiempoAcumuladoMs = 0;
    private long inicioTramoMs = 0;
    private boolean usandoAcelerometro = false;
    private Sesion ultimaSesion;

    // reloj que actualiza el tiempo cada segundo mientras se camina
    private final Runnable reloj = new Runnable() {
        @Override
        public void run() {
            notificar();
            if (estado == Estado.ACTIVA) {
                handler.postDelayed(this, 1000);
            }
        }
    };

    private CaminataControlador(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        repositorio = new SesionRepositorio(context);

        if (sensorManager != null) {
            sensorPasos = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        } else {
            sensorPasos = null;
            acelerometro = null;
        }
    }

    // ---------- sensores disponibles ----------

    public boolean tieneSensorPasos() { return sensorPasos != null; }

    public boolean tieneAcelerometro() { return acelerometro != null; }

    public boolean hayAlgunSensor() { return tieneSensorPasos() || tieneAcelerometro(); }

    public Configuracion getConfiguracion() { return repositorio.obtenerConfiguracion(); }

    // true si se va a usar el sensor de pasos (y hace falta pedir permiso)
    public boolean usaraSensorPasos() {
        return tieneSensorPasos() && !getConfiguracion().isForzarAcelerometro();
    }

    // ---------- acciones ----------

    // Regla: el contador inicia solo cuando el usuario presiona Iniciar.
    // Devuelve un mensaje de error o null si todo salio bien.
    public String iniciar(boolean permisoPasos) {
        if (estado == Estado.ACTIVA || estado == Estado.PAUSADA) {
            return "Ya hay una caminata en curso";
        }
        if (estado == Estado.FINALIZADA) {
            return "Esta sesion ya finalizo, presiona Nueva caminata";
        }

        boolean puedeUsarPasos = usaraSensorPasos() && permisoPasos;

        // Regla: si no hay sensor de pasos se usa el acelerometro
        if (!puedeUsarPasos && !tieneAcelerometro()) {
            return "El dispositivo no tiene sensor de pasos ni acelerometro";
        }
        usandoAcelerometro = !puedeUsarPasos;

        pasos = 0;
        tiempoAcumuladoMs = 0;
        detector.reiniciar();
        estado = Estado.ACTIVA;
        inicioTramoMs = SystemClock.elapsedRealtime();

        registrarSensor();
        handler.removeCallbacks(reloj);
        handler.post(reloj);
        notificar();
        return null;
    }

    // Regla: el usuario puede pausar la caminata
    public void pausar() {
        if (estado != Estado.ACTIVA) return;

        tiempoAcumuladoMs += SystemClock.elapsedRealtime() - inicioTramoMs;
        estado = Estado.PAUSADA;
        quitarSensor();
        handler.removeCallbacks(reloj);
        notificar();
    }

    // Regla: y continuar desde donde se quedo
    public void continuar() {
        if (estado != Estado.PAUSADA) return;

        estado = Estado.ACTIVA;
        inicioTramoMs = SystemClock.elapsedRealtime();
        detector.reiniciar();
        registrarSensor();
        handler.post(reloj);
        notificar();
    }

    // Regla: al finalizar se guardan pasos, duracion, distancia y calorias
    public Sesion finalizar() {
        if (estado != Estado.ACTIVA && estado != Estado.PAUSADA) return null;

        if (estado == Estado.ACTIVA) {
            tiempoAcumuladoMs += SystemClock.elapsedRealtime() - inicioTramoMs;
        }
        // Regla: una sesion finalizada ya no acumula pasos
        estado = Estado.FINALIZADA;
        quitarSensor();
        handler.removeCallbacks(reloj);

        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        Sesion sesion = new Sesion(fecha, pasos, getTiempoSeg(),
                getDistanciaKm(), getCalorias(), getNombreSensor());

        repositorio.guardarSesion(sesion);
        ultimaSesion = sesion;
        notificar();
        return sesion;
    }

    // deja todo listo para otra caminata
    public void nuevaCaminata() {
        if (estado != Estado.FINALIZADA) return;

        estado = Estado.SIN_INICIAR;
        pasos = 0;
        tiempoAcumuladoMs = 0;
        detector.reiniciar();
        notificar();
    }

    // ---------- sensor ----------

    private void registrarSensor() {
        if (sensorManager == null) return;

        if (usandoAcelerometro) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_GAME);
        } else {
            sensorManager.registerListener(this, sensorPasos, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    private void quitarSensor() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // Regla: no se cuentan pasos si la caminata no esta activa
        if (estado != Estado.ACTIVA) return;

        long tiempoMs = event.timestamp / 1000000L;
        boolean esPaso = false;

        if (event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR) {
            esPaso = detector.pasoValido(tiempoMs);
        } else if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            double magnitud = DetectorPasos.magnitud(
                    event.values[0], event.values[1], event.values[2]);
            // Regla: los movimientos pequenos no se cuentan como pasos
            esPaso = detector.procesar(magnitud, tiempoMs);
        }

        if (esPaso) {
            // Regla: los pasos nunca pueden ser negativos
            pasos = Math.max(0, pasos + 1);
            notificar();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // no se usa
    }

    // ---------- datos para mostrar ----------

    public Estado getEstado() { return estado; }

    public boolean enCurso() {
        return estado == Estado.ACTIVA || estado == Estado.PAUSADA;
    }

    public int getPasos() { return pasos; }

    public long getTiempoSeg() {
        long total = tiempoAcumuladoMs;
        if (estado == Estado.ACTIVA) {
            total += SystemClock.elapsedRealtime() - inicioTramoMs;
        }
        return total / 1000;
    }

    public double getDistanciaKm() {
        return Calculadora.distanciaKm(pasos, getConfiguracion().getLongitudPaso());
    }

    public double getCalorias() {
        return Calculadora.calorias(getDistanciaKm(), getConfiguracion().getFactorCalorias());
    }

    public String getNombreSensor() {
        return usandoAcelerometro ? "Acelerometro" : "Sensor de pasos";
    }

    public Sesion getUltimaSesion() { return ultimaSesion; }

    public SesionRepositorio getRepositorio() { return repositorio; }

    // ---------- listeners ----------

    public void agregarListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    public void quitarListener(Listener l) {
        listeners.remove(l);
    }

    private void notificar() {
        for (Listener l : new ArrayList<>(listeners)) {
            l.onActualizar();
        }
    }
}
