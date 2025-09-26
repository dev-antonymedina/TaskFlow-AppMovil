package com.example.taskflow;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskflow.adapters.TareaAdapter;
import com.example.taskflow.models.Tarea;
import com.example.taskflow.utils.TareaDB;
import com.example.taskflow.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    RecyclerView recyclerTareas;
    Button btnAgregarTarea, btnVerCompletadas, btnCerrarSesion;

    ArrayList<Tarea> listaTareas;
    TareaAdapter adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerTareas = findViewById(R.id.recyclerTareas);
        btnAgregarTarea = findViewById(R.id.btnAgregarTarea);
        btnVerCompletadas = findViewById(R.id.btnVerCompletadas);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        listaTareas = new ArrayList<>();
        adaptador = new TareaAdapter(listaTareas, HomeActivity.this);
        recyclerTareas.setLayoutManager(new LinearLayoutManager(this));
        recyclerTareas.setAdapter(adaptador);

        // 🚀 cargar solo pendientes
//       cargarTareas();

        btnAgregarTarea.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, CrearTareaActivity.class));
        });

        btnVerCompletadas.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, TareasCompletadasActivity.class));
        });

        btnCerrarSesion.setOnClickListener(v -> {
            Utils.logout(this);
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
        });
    }


    private void cargarTareas() {
        new Thread(() -> {
            listaTareas = new ArrayList<>(TareaDB.getDatabase(this).tareaDao().obtenerPendientes());

            runOnUiThread(() -> {
                adaptador = new TareaAdapter(listaTareas, HomeActivity.this);
                recyclerTareas.setLayoutManager(new LinearLayoutManager(this));
                recyclerTareas.setAdapter(adaptador);
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 👌 recargar siempre que volvamos de CrearTareaActivity
        cargarTareas();
    }
}
