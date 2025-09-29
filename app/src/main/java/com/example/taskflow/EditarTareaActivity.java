package com.example.taskflow;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.taskflow.models.Tarea;
import com.example.taskflow.utils.TareaDB;

public class EditarTareaActivity extends AppCompatActivity {

    private EditText edtTitulo, edtDescripcion;
    private Button btnGuardar;

    private int tareaId;
    private Tarea tarea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_tarea);

        edtTitulo = findViewById(R.id.edtTitulo);
        edtDescripcion = findViewById(R.id.edtDescripcion);
        btnGuardar = findViewById(R.id.btnGuardar);

        // 📌 Recibir el ID de la tarea desde el intent
        tareaId = getIntent().getIntExtra("tarea_id", -1);

        if (tareaId == -1) {
            Toast.makeText(this, "Error: no se pudo cargar la tarea", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 📌 Cargar la tarea desde la BD
        new Thread(() -> {
            tarea = TareaDB.getDatabase(this).tareaDao().obtenerPorId(tareaId);

            runOnUiThread(() -> {
                if (tarea != null) {
                    edtTitulo.setText(tarea.getTitulo());
                    edtDescripcion.setText(tarea.getDescripcion());
                }
            });
        }).start();

        // 📌 Guardar cambios
        btnGuardar.setOnClickListener(v -> {
            String nuevoTitulo = edtTitulo.getText().toString().trim();
            String nuevaDescripcion = edtDescripcion.getText().toString().trim();

            if (nuevoTitulo.isEmpty()) {
                edtTitulo.setError("El título es obligatorio");
                return;
            }

            if (tarea != null) {
                tarea.setTitulo(nuevoTitulo);
                tarea.setDescripcion(nuevaDescripcion);

                new Thread(() -> {
                    TareaDB.getDatabase(this).tareaDao().actualizarTarea(tarea);

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show();
                        finish(); // cerrar y volver al HomeActivity
                    });
                }).start();
            }
        });
    }
}
