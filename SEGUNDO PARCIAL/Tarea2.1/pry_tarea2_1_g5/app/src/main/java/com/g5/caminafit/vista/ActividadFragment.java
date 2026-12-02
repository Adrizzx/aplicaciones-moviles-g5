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
import androidx.appcompat.app.AlertDialog;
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
    private TextView txtPorcentaje;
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
        txtPorcentaje = view.findViewById(R.id.txtPorcentaje);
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
        View contenido = getLayoutInflater().inflate(R.layout.dialogo_finalizar_caminata, null);
        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.dialogo_caminata_fondo))
                .setView(contenido)
                .create();
        contenido.findViewById(R.id.dialogoCancelar).setOnClickListener(v -> dialogo.dismiss());
        contenido.findViewById(R.id.dialogoFinalizar).setOnClickListener(v -> {
            dialogo.dismiss();
            Sesion sesion = controlador.finalizar();
            if (sesion != null) mostrarResumen(sesion);
        });
        dialogo.show();
    }

    private void mostrarResumen(Sesion s) {
        View contenido = getLayoutInflater().inflate(R.layout.dialogo_caminata_guardada, null);
        TextView pasos = contenido.findViewById(R.id.dialogoPasos);
        TextView duracion = contenido.findViewById(R.id.dialogoDuracion);
        TextView distancia = contenido.findViewById(R.id.dialogoDistancia);
        TextView calorias = contenido.findViewById(R.id.dialogoCalorias);
        pasos.setText(String.format(Locale.US, "%,d", s.getPasos()));
        duracion.setText(Calculadora.formatoTiempo(s.getDuracionSeg()));
        distancia.setText(String.format(Locale.US, "%.2f km", s.getDistanciaKm()));
        calorias.setText(String.format(Locale.US, "%.1f kcal", s.getCalorias()));

        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.dialogo_caminata_fondo))
                .setView(contenido)
                .create();
        contenido.findViewById(R.id.dialogoAceptar).setOnClickListener(v -> dialogo.dismiss());
        dialogo.show();
    }

    // ---------- pantalla ----------

    private void actualizar() {
        if (getView() == null) return;

        int pasos = controlador.getPasos();
        int meta = controlador.getConfiguracion().getMetaPasos();

        txtPasos.setText(String.format(Locale.US, "%,d", pasos));
        txtMeta.setText(String.format(Locale.US, "Meta: %,d pasos", meta));
        progreso.setMax(meta);
        int pasosHaciaMeta = Math.min(pasos, meta);
        progreso.setProgressCompat(pasosHaciaMeta, true);
        int porcentaje = meta > 0 ? Math.round(100f * pasosHaciaMeta / meta) : 0;
        txtPorcentaje.setText(getString(R.string.actividad_porcentaje_meta, porcentaje));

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
                ponerEstado("Caminando", R.color.marca_oscuro, R.color.marca_claro);
                btnPausar.setText("Pausar");
                btnPausar.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.actividad_pausa_fondo));
                btnPausar.setIconTintResource(R.color.inicio_naranja);
                btnPausar.setIconResource(R.drawable.ic_pause);
                break;
            case PAUSADA:
                ponerEstado("En pausa", R.color.inicio_texto, R.color.naranja_claro);
                btnPausar.setText("Continuar");
                btnPausar.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.marca_claro));
                btnPausar.setIconTintResource(R.color.marca);
                btnPausar.setIconResource(R.drawable.ic_play);
                break;
            case FINALIZADA:
                ponerEstado("Sesión finalizada", R.color.marca_oscuro, R.color.inicio_azul_claro);
                break;
            default:
                ponerEstado("Lista para iniciar", R.color.inicio_texto, R.color.inicio_borde);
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
