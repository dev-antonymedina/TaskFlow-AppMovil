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

import java.util.ArrayList;
import java.util.List;

public class TareasCompletadasActivity extends AppCompatActivity {

    private RecyclerView recyclerCompletadas;
    private TareaAdapter adapter;
    private List<Tarea> listaCompletadas;
    private Button btnRegresar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tareas_completadas);

        recyclerCompletadas = findViewById(R.id.recyclerCompletadas);
        btnRegresar = findViewById(R.id.btnRegresar);
        recyclerCompletadas.setLayoutManager(new LinearLayoutManager(this));

        listaCompletadas = new ArrayList<>();
        adapter = new TareaAdapter(listaCompletadas, this, false); // 👈 false = sin botón editar
        recyclerCompletadas.setAdapter(adapter);

        cargarTareasCompletadas();

        btnRegresar.setOnClickListener(v -> {
            finish(); // 👈 mejor finish() que startActivity(), así regresas al Home
        });
    }

    private void cargarTareasCompletadas() {
        new Thread(() -> {
            List<Tarea> completadas = TareaDB.getDatabase(this).tareaDao().obtenerCompletadas();

            runOnUiThread(() -> {
                listaCompletadas.clear();
                listaCompletadas.addAll(completadas);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTareasCompletadas(); // 👌 refrescar al volver
    }
}
