package com.g5.caminafit.vista;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.g5.caminafit.MainActivity;
import com.g5.caminafit.R;
import com.g5.caminafit.controlador.CaminataControlador;
import com.g5.caminafit.logica.Calculadora;
import com.g5.caminafit.modelo.Sesion;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

// VISTA: pantalla Actividad (pasos, tiempo, distancia y calorias)
public class ActividadFragment extends Fragment implements CaminataControlador.Listener {

    private CaminataControlador controlador;

    private TextView txtEstado, txtPasos, txtMeta, txtTiempo, txtDistancia, txtCalorias, txtSensorUsado;
    private CircularProgressIndicator progreso;
    private MaterialButton btnIniciar, btnPausar, btnFinalizar, btnNueva;
    private View filaBotones;

    // pide el permiso de actividad fisica (Android 10 o superior)
    private final ActivityResultLauncher<String> pedirPermiso =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (!concedido) {
                    mensaje("Sin permiso de actividad fisica, se usara el acelerometro");
                }
                iniciar(concedido);
            });

    public ActividadFragment() {
        super(R.layout.fragment_actividad);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        controlador = CaminataControlador.getInstance(requireContext());

        txtEstado = view.findViewById(R.id.txtEstado);
        txtPasos = view.findViewById(R.id.txtPasos);
        txtMeta = view.findViewById(R.id.txtMeta);
        txtTiempo = view.findViewById(R.id.txtTiempo);
        txtDistancia = view.findViewById(R.id.txtDistancia);
        txtCalorias = view.findViewById(R.id.txtCalorias);
        txtSensorUsado = view.findViewById(R.id.txtSensorUsado);
        progreso = view.findViewById(R.id.progreso);
        btnIniciar = view.findViewById(R.id.btnIniciar);
        btnPausar = view.findViewById(R.id.btnPausar);
        btnFinalizar = view.findViewById(R.id.btnFinalizar);
        btnNueva = view.findViewById(R.id.btnNueva);
        filaBotones = view.findViewById(R.id.filaBotones);

        btnIniciar.setOnClickListener(v -> alPresionarIniciar());

        btnPausar.setOnClickListener(v -> {
            if (controlador.getEstado() == CaminataControlador.Estado.ACTIVA) {
                controlador.pausar();
            } else {
                controlador.continuar();
            }
        });

        btnFinalizar.setOnClickListener(v -> confirmarFinalizar());
        btnNueva.setOnClickListener(v -> controlador.nuevaCaminata());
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

    // ---------- acciones ----------

    private void alPresionarIniciar() {
        if (!controlador.hayAlgunSensor()) {
            mensaje("El dispositivo no tiene sensor de pasos ni acelerometro");
            return;
        }
        if (controlador.usaraSensorPasos() && !tienePermiso()) {
            pedirPermiso.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            iniciar(tienePermiso());
        }
    }

    private boolean tienePermiso() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return true;
        return ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
    }

    private void iniciar(boolean permiso) {
        String error = controlador.iniciar(permiso);
        if (error != null) {
            mensaje(error);
        }
    }

    private void confirmarFinalizar() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Finalizar caminata")
                .setMessage("Se guardara la sesion y ya no se podran sumar mas pasos.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Finalizar", (d, w) -> {
                    Sesion s = controlador.finalizar();
                    if (s != null) mostrarResumen(s);
                })
                .show();
    }

    private void mostrarResumen(Sesion s) {
        String texto = String.format(Locale.US,
                "Pasos: %,d\nDuracion: %s\nDistancia: %.2f km\nCalorias: %.1f kcal",
                s.getPasos(), Calculadora.formatoTiempo(s.getDuracionSeg()),
                s.getDistanciaKm(), s.getCalorias());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Caminata guardada")
                .setMessage(texto)
                .setPositiveButton("Aceptar", null)
                .show();
    }

    // ---------- pantalla ----------

    private void actualizar() {
        if (getView() == null) return;

        int pasos = controlador.getPasos();
        int meta = controlador.getConfiguracion().getMetaPasos();

        txtPasos.setText(String.format(Locale.US, "%,d", pasos));
        txtMeta.setText(String.format(Locale.US, "Meta: %,d pasos", meta));
        progreso.setMax(meta);
        progreso.setProgressCompat(Math.min(pasos, meta), true);

        txtTiempo.setText(Calculadora.formatoTiempo(controlador.getTiempoSeg()));
        txtDistancia.setText(String.format(Locale.US, "%.2f km", controlador.getDistanciaKm()));
        txtCalorias.setText(String.format(Locale.US, "%.1f kcal", controlador.getCalorias()));

        CaminataControlador.Estado estado = controlador.getEstado();

        if (estado == CaminataControlador.Estado.SIN_INICIAR) {
            txtSensorUsado.setText("Presiona Iniciar para empezar a contar");
        } else {
            txtSensorUsado.setText("Contando con: " + controlador.getNombreSensor());
        }

        // botones y estado segun la etapa de la caminata
        btnIniciar.setVisibility(estado == CaminataControlador.Estado.SIN_INICIAR ? View.VISIBLE : View.GONE);
        filaBotones.setVisibility(controlador.enCurso() ? View.VISIBLE : View.GONE);
        btnNueva.setVisibility(estado == CaminataControlador.Estado.FINALIZADA ? View.VISIBLE : View.GONE);

        switch (estado) {
            case ACTIVA:
                ponerEstado("Caminando", R.color.primario, R.color.primario_claro);
                btnPausar.setText("Pausar");
                btnPausar.setIconResource(R.drawable.ic_pause);
                break;
            case PAUSADA:
                ponerEstado("En pausa", R.color.naranja, R.color.naranja_claro);
                btnPausar.setText("Continuar");
                btnPausar.setIconResource(R.drawable.ic_play);
                break;
            case FINALIZADA:
                ponerEstado("Sesion finalizada", R.color.azul, R.color.azul_claro);
                break;
            default:
                ponerEstado("Lista para iniciar", R.color.texto_suave, R.color.gris_claro);
                break;
        }
    }

    private void ponerEstado(String texto, int colorTexto, int colorFondo) {
        txtEstado.setText(texto);
        txtEstado.setTextColor(ContextCompat.getColor(requireContext(), colorTexto));
        txtEstado.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), colorFondo)));
    }

    private void mensaje(String texto) {
        Snackbar.make(requireView(), texto, Snackbar.LENGTH_LONG)
                .setAnchorView(((MainActivity) requireActivity()).getBottomNav())
                .show();
    }
}
