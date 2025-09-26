package com.example.taskflow;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.taskflow.models.Tarea;
import com.example.taskflow.utils.TareaDB;

public class CrearTareaActivity extends AppCompatActivity {

    private EditText edtTitulo, edtDescripcion;
    private Button btnGuardar;
    private TareaDB db;  // Instancia de la BD

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_tarea);

        // Inicializar vistas
        edtTitulo = findViewById(R.id.edtTitulo);
        edtDescripcion = findViewById(R.id.edtDescripcion);
        btnGuardar = findViewById(R.id.btnGuardar);

        // Inicializar la base de datos
        db = TareaDB.getDatabase(this);

        btnGuardar.setOnClickListener(v -> {
            String titulo = edtTitulo.getText().toString().trim();
            String descripcion = edtDescripcion.getText().toString().trim();

            if (titulo.isEmpty() || descripcion.isEmpty()) {
                Toast.makeText(CrearTareaActivity.this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear la tarea
            Tarea nuevaTarea = new Tarea(titulo, descripcion, false);

            // Guardar en la base de datos en un hilo aparte
            new Thread(() -> {
                db.tareaDao().insertarTarea(nuevaTarea);

                runOnUiThread(() -> {
                    Toast.makeText(CrearTareaActivity.this, "Tarea creada correctamente", Toast.LENGTH_SHORT).show();

                    // Volver a la pantalla principal
                    Intent intent = new Intent(CrearTareaActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                });
            }).start();
        });
    }
}
