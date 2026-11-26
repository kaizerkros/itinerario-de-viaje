package com.example.itinerarioviaje;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends Activity {
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        EditText edtCorreo = findViewById(R.id.edtCorreo);
        EditText edtContrasena = findViewById(R.id.edtContrasena);
        Button btnIngresar = findViewById(R.id.btnIngresar);
        Button btnCrearCuenta = findViewById(R.id.btnCrearCuenta);

        btnIngresar.setOnClickListener(v -> {
            String correo = edtCorreo.getText().toString().trim();
            String contrasena = edtContrasena.getText().toString();
            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Ingresa correo y contraseña", Toast.LENGTH_SHORT).show();
                return;
            }

            btnIngresar.setEnabled(false);
            auth.signInWithEmailAndPassword(correo, contrasena)
                    .addOnSuccessListener(result -> abrirLista())
                    .addOnFailureListener(error -> {
                        btnIngresar.setEnabled(true);
                        Toast.makeText(this, "No se pudo iniciar sesión: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        });

        btnCrearCuenta.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroActivity.class)));
    }

    private void abrirLista() {
        Intent intent = new Intent(this, ListaActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
