package com.g5.caminafit.modelo;

import org.json.JSONException;
import org.json.JSONObject;

// MODELO: una caminata finalizada que se guarda en el historial
public class Sesion {

    private final String fecha;
    private final int pasos;
    private final long duracionSeg;
    private final double distanciaKm;
    private final double calorias;
    private final String sensor;

    public Sesion(String fecha, int pasos, long duracionSeg,
                  double distanciaKm, double calorias, String sensor) {
        this.fecha = fecha;
        this.pasos = Math.max(0, pasos);
        this.duracionSeg = Math.max(0, duracionSeg);
        this.distanciaKm = distanciaKm;
        this.calorias = calorias;
        this.sensor = sensor;
    }

    public String getFecha() { return fecha; }
    public int getPasos() { return pasos; }
    public long getDuracionSeg() { return duracionSeg; }
    public double getDistanciaKm() { return distanciaKm; }
    public double getCalorias() { return calorias; }
    public String getSensor() { return sensor; }

    // convierte la sesion a JSON para guardarla en SharedPreferences
    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("fecha", fecha);
        json.put("pasos", pasos);
        json.put("duracion", duracionSeg);
        json.put("distancia", distanciaKm);
        json.put("calorias", calorias);
        json.put("sensor", sensor);
        return json;
    }

    // crea la sesion a partir del JSON guardado
    public static Sesion fromJson(JSONObject json) {
        return new Sesion(
                json.optString("fecha", ""),
                json.optInt("pasos", 0),
                json.optLong("duracion", 0),
                json.optDouble("distancia", 0),
                json.optDouble("calorias", 0),
                json.optString("sensor", "")
        );
    }
}
