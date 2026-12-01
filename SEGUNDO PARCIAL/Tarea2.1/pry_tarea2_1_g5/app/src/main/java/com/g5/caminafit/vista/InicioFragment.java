package com.g5.caminafit.vista;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.g5.caminafit.MainActivity;
import com.g5.caminafit.R;
import com.g5.caminafit.controlador.CaminataControlador;
import com.g5.caminafit.modelo.Configuracion;
import com.g5.caminafit.modelo.Sesion;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// VISTA: pantalla Inicio (resumen del dia, sensor y configuracion)
public class InicioFragment extends Fragment implements CaminataControlador.Listener {

    private CaminataControlador controlador;

    private TextView txtPasosHoy, txtCaloriasHoy, txtSensor;
    private TextInputLayout tilLongitud, tilFactor, tilMeta;
    private TextInputEditText etLongitud, etFactor, etMeta;
    private SwitchMaterial swAcelerometro;

    public InicioFragment() {
        super(R.layout.fragment_inicio);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        controlador = CaminataControlador.getInstance(requireContext());

        txtPasosHoy = view.findViewById(R.id.txtPasosHoy);
        txtCaloriasHoy = view.findViewById(R.id.txtCaloriasHoy);
        txtSensor = view.findViewById(R.id.txtSensor);
        tilLongitud = view.findViewById(R.id.tilLongitud);
        tilFactor = view.findViewById(R.id.tilFactor);
        tilMeta = view.findViewById(R.id.tilMeta);
        etLongitud = view.findViewById(R.id.etLongitud);
        etFactor = view.findViewById(R.id.etFactor);
        etMeta = view.findViewById(R.id.etMeta);
        swAcelerometro = view.findViewById(R.id.swAcelerometro);

        MaterialButton btnGuardar = view.findViewById(R.id.btnGuardar);
        MaterialButton btnEmpezar = view.findViewById(R.id.btnEmpezar);

        cargarConfiguracion();
        mostrarSensor();

        btnGuardar.setOnClickListener(v -> guardarConfiguracion());
        btnEmpezar.setOnClickListener(v -> ((MainActivity) requireActivity()).irAActividad());
    }

    @Override
    public void onStart() {
        super.onStart();
        controlador.agregarListener(this);
        actualizar();
    }

    @Override
    public void onStop() {
        super.onStop();
        controlador.quitarListener(this);
    }

    @Override
    public void onActualizar() {
        actualizar();
    }

    private void cargarConfiguracion() {
        Configuracion c = controlador.getConfiguracion();
        etLongitud.setText(String.valueOf(c.getLongitudPaso()));
        etFactor.setText(String.valueOf(c.getFactorCalorias()));
        etMeta.setText(String.valueOf(c.getMetaPasos()));
        swAcelerometro.setChecked(c.isForzarAcelerometro());
    }

    private void mostrarSensor() {
        if (controlador.tieneSensorPasos()) {
            txtSensor.setText("Sensor de pasos disponible. Si no hay permiso se usara el acelerometro.");
        } else if (controlador.tieneAcelerometro()) {
            txtSensor.setText("No hay sensor de pasos, se usara el acelerometro.");
        } else {
            txtSensor.setText("El dispositivo no tiene sensores para contar pasos.");
        }
    }

    private void guardarConfiguracion() {
        tilLongitud.setError(null);
        tilFactor.setError(null);
        tilMeta.setError(null);

        // no se cambian los valores en plena caminata
        if (controlador.enCurso()) {
            mensaje("Finaliza la caminata para cambiar la configuracion");
            return;
        }

        Double longitud = leerDecimal(etLongitud);
        Double factor = leerDecimal(etFactor);
        Integer meta = leerEntero(etMeta);

        boolean valido = true;
        if (longitud == null || longitud < 0.3 || longitud > 1.5) {
            tilLongitud.setError("Ingrese un valor entre 0.3 y 1.5 m");
            valido = false;
        }
        if (factor == null || factor < 10 || factor > 200) {
            tilFactor.setError("Ingrese un valor entre 10 y 200 kcal");
            valido = false;
        }
        if (meta == null || meta < 100 || meta > 100000) {
            tilMeta.setError("Ingrese una meta entre 100 y 100000 pasos");
            valido = false;
        }
        if (!valido) return;

        controlador.getRepositorio().guardarConfiguracion(
                new Configuracion(longitud, factor, meta, swAcelerometro.isChecked()));
        mensaje("Configuracion guardada");
    }

    // pasos y calorias de las sesiones de hoy + la caminata en curso
    private void actualizar() {
        if (getView() == null) return;

        String hoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        int pasos = 0;
        double calorias = 0;

        for (Sesion s : controlador.getRepositorio().obtenerSesiones()) {
            if (s.getFecha().startsWith(hoy)) {
                pasos += s.getPasos();
                calorias += s.getCalorias();
            }
        }
        if (controlador.enCurso()) {
            pasos += controlador.getPasos();
            calorias += controlador.getCalorias();
        }

        txtPasosHoy.setText(String.format(Locale.US, "%,d", pasos));
        txtCaloriasHoy.setText(String.format(Locale.US, "%.1f kcal", calorias));
    }

    private Double leerDecimal(TextInputEditText campo) {
        try {
            return Double.parseDouble(campo.getText().toString().trim().replace(",", "."));
        } catch (Exception e) {
            return null;
        }
    }

    private Integer leerEntero(TextInputEditText campo) {
        try {
            return Integer.parseInt(campo.getText().toString().trim());
        } catch (Exception e) {
            return null;
        }
    }

    private void mensaje(String texto) {
        Snackbar.make(requireView(), texto, Snackbar.LENGTH_SHORT)
                .setAnchorView(((MainActivity) requireActivity()).getBottomNav())
                .show();
    }
}
