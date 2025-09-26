package com.example.taskflow;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // tu layout de splash

        // Simula un delay de 2 segundos
        new Handler().postDelayed(() -> {
            // TODO: Aquí deberías validar si el usuario ya está logueado
            boolean usuarioLogueado = false; // más adelante revisaremos SharedPreferences o DB

            if (usuarioLogueado) {
                startActivity(new Intent(this, HomeActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        }, 2000); // 2 segundos
    }
}
