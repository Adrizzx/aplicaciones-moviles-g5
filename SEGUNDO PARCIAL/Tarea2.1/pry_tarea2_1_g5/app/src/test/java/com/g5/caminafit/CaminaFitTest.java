package com.g5.caminafit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.g5.caminafit.logica.Calculadora;
import com.g5.caminafit.logica.DetectorPasos;

import org.junit.Test;

// Pruebas de las formulas y de las reglas del detector de pasos
public class CaminaFitTest {

    @Test
    public void distancia_pasosPorLongitud() {
        // 1000 pasos x 0.75 m = 750 m = 0.75 km
        assertEquals(0.75, Calculadora.distanciaKm(1000, 0.75), 0.0001);
    }

    @Test
    public void calorias_distanciaPorFactor() {
        // 0.75 km x 60 kcal = 45 kcal
        assertEquals(45.0, Calculadora.calorias(0.75, 60), 0.0001);
    }

    @Test
    public void pasosNegativos_seTomanComoCero() {
        assertEquals(0.0, Calculadora.distanciaKm(-50, 0.75), 0.0001);
    }

    @Test
    public void formatoTiempo() {
        assertEquals("01:02:05", Calculadora.formatoTiempo(3725));
    }

    @Test
    public void movimientoPequeno_noEsPaso() {
        DetectorPasos d = new DetectorPasos();
        assertFalse(d.procesar(10.0, 1000));
        assertFalse(d.procesar(11.5, 1500));
    }

    @Test
    public void movimientoFuerte_esPaso() {
        DetectorPasos d = new DetectorPasos();
        assertTrue(d.procesar(13.0, 1000));
    }

    @Test
    public void mismoMovimiento_cuentaUnaSolaVez() {
        DetectorPasos d = new DetectorPasos();
        assertTrue(d.procesar(13.0, 1000));
        // sigue arriba del umbral: es el mismo paso
        assertFalse(d.procesar(14.0, 1100));
        // baja y vuelve a subir muy rapido (menos de 300 ms)
        assertFalse(d.procesar(9.0, 1150));
        assertFalse(d.procesar(13.0, 1200));
        // baja y sube despues de 300 ms: nuevo paso
        assertFalse(d.procesar(9.0, 1400));
        assertTrue(d.procesar(13.0, 1600));
    }
}
