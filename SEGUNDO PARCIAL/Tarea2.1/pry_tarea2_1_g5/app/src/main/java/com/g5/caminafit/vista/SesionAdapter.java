package com.g5.caminafit.vista;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.g5.caminafit.R;
import com.g5.caminafit.logica.Calculadora;
import com.g5.caminafit.modelo.Sesion;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// ADAPTER: arma cada tarjeta del historial
public class SesionAdapter extends RecyclerView.Adapter<SesionAdapter.ViewHolder> {

    private List<Sesion> sesiones = new ArrayList<>();

    public void setSesiones(List<Sesion> lista) {
        sesiones = lista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sesion, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Sesion s = sesiones.get(position);

        holder.txtFecha.setText(s.getFecha() + "  -  " + s.getSensor());
        holder.txtPasos.setText(String.format(Locale.US, "%,d pasos", s.getPasos()));
        holder.txtDetalle.setText(String.format(Locale.US, "%s   |   %.2f km",
                Calculadora.formatoTiempo(s.getDuracionSeg()), s.getDistanciaKm()));
        holder.txtCalorias.setText(String.format(Locale.US, "%.1f kcal", s.getCalorias()));
    }

    @Override
    public int getItemCount() {
        return sesiones.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtFecha, txtPasos, txtDetalle, txtCalorias;

        ViewHolder(View v) {
            super(v);
            txtFecha = v.findViewById(R.id.txtFecha);
            txtPasos = v.findViewById(R.id.txtPasosItem);
            txtDetalle = v.findViewById(R.id.txtDetalle);
            txtCalorias = v.findViewById(R.id.txtCaloriasItem);
        }
    }
}
