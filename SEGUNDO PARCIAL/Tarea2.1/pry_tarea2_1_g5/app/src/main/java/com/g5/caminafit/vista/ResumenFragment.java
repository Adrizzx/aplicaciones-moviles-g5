package com.g5.caminafit.vista;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.g5.caminafit.R;
import com.g5.caminafit.controlador.CaminataControlador;
import com.g5.caminafit.modelo.Sesion;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

// VISTA: pantalla Resumen (totales e historial de caminatas)
public class ResumenFragment extends Fragment implements CaminataControlador.Listener {

    private CaminataControlador controlador;
    private SesionAdapter adapter;

    private TextView txtTotalSesiones, txtTotalPasos, txtTotalDistancia, txtTotalCalorias;
    private View vacio;
    private MaterialButton btnBorrar;

    public ResumenFragment() {
        super(R.layout.fragment_resumen);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        controlador = CaminataControlador.getInstance(requireContext());

        txtTotalSesiones = view.findViewById(R.id.txtTotalSesiones);
        txtTotalPasos = view.findViewById(R.id.txtTotalPasos);
        txtTotalDistancia = view.findViewById(R.id.txtTotalDistancia);
        txtTotalCalorias = view.findViewById(R.id.txtTotalCalorias);
        vacio = view.findViewById(R.id.vacio);
        btnBorrar = view.findViewById(R.id.btnBorrar);

        RecyclerView rv = view.findViewById(R.id.rvSesiones);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SesionAdapter();
        rv.setAdapter(adapter);

        btnBorrar.setOnClickListener(v -> confirmarBorrar());
    }

    @Override
    public void onStart() {
        super.onStart();
        controlador.agregarListener(this);
        cargar();
    }

    @Override
    public void onStop() {
        super.onStop();
        controlador.quitarListener(this);
    }

    @Override
    public void onActualizar() {
        // solo cambia cuando se guarda una sesion nueva
        if (controlador.getEstado() == CaminataControlador.Estado.FINALIZADA) {
            cargar();
        }
    }

    private void cargar() {
        if (getView() == null) return;

        List<Sesion> sesiones = controlador.getRepositorio().obtenerSesiones();
        adapter.setSesiones(sesiones);

        int pasos = 0;
        double distancia = 0;
        double calorias = 0;
        for (Sesion s : sesiones) {
            pasos += s.getPasos();
            distancia += s.getDistanciaKm();
            calorias += s.getCalorias();
        }

        txtTotalSesiones.setText(String.valueOf(sesiones.size()));
        txtTotalPasos.setText(String.format(Locale.US, "%,d", pasos));
        txtTotalDistancia.setText(String.format(Locale.US, "%.2f km", distancia));
        txtTotalCalorias.setText(String.format(Locale.US, "%.1f kcal", calorias));

        vacio.setVisibility(sesiones.isEmpty() ? View.VISIBLE : View.GONE);
        btnBorrar.setEnabled(!sesiones.isEmpty());
    }

    private void confirmarBorrar() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Borrar historial")
                .setMessage("Se eliminaran todas las caminatas guardadas.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Borrar", (d, w) -> {
                    controlador.getRepositorio().borrarSesiones();
                    cargar();
                })
                .show();
    }
}
