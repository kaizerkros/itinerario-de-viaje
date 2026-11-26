package com.example.itinerarioviaje;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends Activity {
    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();

        authListener = firebaseAuth -> validarSesionYRedirigir(firebaseAuth.getCurrentUser() != null);
    }

    @Override
    protected void onStart() {
        super.onStart();
        auth.addAuthStateListener(authListener);
    }

    @Override
    protected void onStop() {
        if (auth != null && authListener != null) {
            auth.removeAuthStateListener(authListener);
        }
        super.onStop();
    }

    private void validarSesionYRedirigir(boolean haySesionActiva) {
        Class<?> destino = haySesionActiva ? ListaActivity.class : LoginActivity.class;
        Intent intent = new Intent(this, destino);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
