package com.g5.caminafit;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;

import com.g5.caminafit.vista.ActividadFragment;
import com.g5.caminafit.vista.InicioFragment;
import com.g5.caminafit.vista.ResumenFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // iconos claros en la barra de estado (encabezado verde) y en la de navegacion (barra verde)
        WindowInsetsControllerCompat barrasSistema =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        barrasSistema.setAppearanceLightStatusBars(false);
        barrasSistema.setAppearanceLightNavigationBars(false);

        // la franja verde ocupa el alto de la barra de estado;
        // la barra inferior agrega sola su espacio para la barra de gestos
        View fondoBarraEstado = findViewById(R.id.fondoBarraEstado);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, 0, barras.right, 0);
            ViewGroup.LayoutParams lp = fondoBarraEstado.getLayoutParams();
            lp.height = barras.top;
            fondoBarraEstado.setLayoutParams(lp);
            return insets;
        });

        bottomNav = findViewById(R.id.bottomNav);

        // BottomNavigationView: Inicio | Actividad | Resumen
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_inicio) {
                mostrar(new InicioFragment());
            } else if (id == R.id.nav_actividad) {
                mostrar(new ActividadFragment());
            } else if (id == R.id.nav_resumen) {
                mostrar(new ResumenFragment());
            }
            return true;
        });

        if (savedInstanceState == null) {
            mostrar(new InicioFragment());
        }
    }

    private void mostrar(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.contenedor, fragment)
                .commit();
    }

    // lo usa el boton "Empezar a caminar" de Inicio
    public void irAActividad() {
        bottomNav.setSelectedItemId(R.id.nav_actividad);
    }

    public BottomNavigationView getBottomNav() {
        return bottomNav;
    }
}
