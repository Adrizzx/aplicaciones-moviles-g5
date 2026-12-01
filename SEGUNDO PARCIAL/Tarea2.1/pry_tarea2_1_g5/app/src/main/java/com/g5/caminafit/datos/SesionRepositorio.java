package com.g5.caminafit.datos;

import android.content.Context;
import android.content.SharedPreferences;

import com.g5.caminafit.modelo.Configuracion;
import com.g5.caminafit.modelo.Sesion;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

// DATOS: guarda el historial y la configuracion con SharedPreferences
public class SesionRepositorio {

    private static final String PREFS = "caminafit_prefs";
    private static final String CLAVE_SESIONES = "sesiones";
    private static final String CLAVE_LONGITUD = "longitud_paso";
    private static final String CLAVE_FACTOR = "factor_calorias";
    private static final String CLAVE_META = "meta_pasos";
    private static final String CLAVE_ACELEROMETRO = "forzar_acelerometro";

    private final SharedPreferences prefs;

    public SesionRepositorio(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- historial ----------

    public List<Sesion> obtenerSesiones() {
        List<Sesion> lista = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(CLAVE_SESIONES, "[]"));
            for (int i = 0; i < array.length(); i++) {
                lista.add(Sesion.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            // si el JSON esta danado se devuelve la lista vacia
        }
        return lista;
    }

    // la sesion nueva se pone primero
    public void guardarSesion(Sesion sesion) {
        List<Sesion> lista = obtenerSesiones();
        lista.add(0, sesion);

        JSONArray array = new JSONArray();
        try {
            for (Sesion s : lista) {
                array.put(s.toJson());
            }
        } catch (JSONException e) {
            return;
        }
        prefs.edit().putString(CLAVE_SESIONES, array.toString()).apply();
    }

    public void borrarSesiones() {
        prefs.edit().remove(CLAVE_SESIONES).apply();
    }

    // ---------- configuracion ----------

    public Configuracion obtenerConfiguracion() {
        return new Configuracion(
                prefs.getFloat(CLAVE_LONGITUD, (float) Configuracion.LONGITUD_DEFECTO),
                prefs.getFloat(CLAVE_FACTOR, (float) Configuracion.FACTOR_DEFECTO),
                prefs.getInt(CLAVE_META, Configuracion.META_DEFECTO),
                prefs.getBoolean(CLAVE_ACELEROMETRO, false)
        );
    }

    public void guardarConfiguracion(Configuracion c) {
        prefs.edit()
                .putFloat(CLAVE_LONGITUD, (float) c.getLongitudPaso())
                .putFloat(CLAVE_FACTOR, (float) c.getFactorCalorias())
                .putInt(CLAVE_META, c.getMetaPasos())
                .putBoolean(CLAVE_ACELEROMETRO, c.isForzarAcelerometro())
                .apply();
    }
}
