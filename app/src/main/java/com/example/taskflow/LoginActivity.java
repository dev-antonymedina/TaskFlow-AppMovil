package com.example.taskflow;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.taskflow.models.Usuario;
import com.example.taskflow.utils.TareaDB;
import com.example.taskflow.utils.Utils;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin, btnGoogleSignIn;
    private GoogleSignInClient googleSignInClient;
    private static final int RC_SIGN_IN = 100;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si ya hay usuario logueado, lo mando directo al Home
        if (Utils.isUserLoggedIn(this)) {
            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Referencias a los campos
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        TextView txtRegister = findViewById(R.id.txtRegister);

        // Acción al presionar botón de login normal
        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (!Utils.isValidEmail(email)) {
                Utils.showToast(this, "Correo inválido");
                return;
            }

            if (password.isEmpty()) {
                Utils.showToast(this, "La contraseña no puede estar vacía");
                return;
            }

            // Validar usuario en BD local
            TareaDB db = TareaDB.getDatabase(this);
            Usuario usuario = db.usuarioDao().login(email, password);

            if (usuario != null) {
                Utils.login(this, usuario.getEmail());
                Utils.showToast(this, "Bienvenido " + usuario.getEmail());
                startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                finish();
            } else {
                Utils.showToast(this, "Credenciales incorrectas");
            }
        });

        // 🔹 Configurar Google Sign-In con ID de cliente Web de Firebase
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) // <-- viene de google-services.json
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // Acción para login con Google
        btnGoogleSignIn.setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });

        // Acción para registro
        txtRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    firebaseAuthWithGoogle(account.getIdToken());
                }
            } catch (ApiException e) {
                Utils.showToast(this, "Error en Google Sign-In: " + e.getMessage());
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null) {
                    String email = user.getEmail();
                    String nombre = user.getDisplayName();

                    Utils.login(this, email);
                    Utils.showToast(this, "Bienvenido " + nombre);

                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finish();
                }
            } else {
                Utils.showToast(this, "Error autenticando con Firebase");
            }
        });
    }
}
