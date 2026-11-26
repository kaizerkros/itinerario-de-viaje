package com.example.itinerarioviaje;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegistroActivity extends Activity {
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        EditText edtNombre = findViewById(R.id.edtNombre);
        EditText edtRut = findViewById(R.id.edtRut);
        EditText edtCorreo = findViewById(R.id.edtCorreoRegistro);
        EditText edtContrasena = findViewById(R.id.edtContrasenaRegistro);
        EditText edtRepetir = findViewById(R.id.edtRepetirContrasena);
        RadioGroup tiposViaje = findViewById(R.id.rbgTipoViaje);
        CheckBox terminos = findViewById(R.id.chkTerminos);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> {
            String nombre = edtNombre.getText().toString().trim();
            String rut = edtRut.getText().toString().trim();
            String correo = edtCorreo.getText().toString().trim();
            String contrasena = edtContrasena.getText().toString();
            String repetir = edtRepetir.getText().toString();

            if (nombre.isEmpty() || rut.isEmpty() || correo.isEmpty()
                    || contrasena.isEmpty() || repetir.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!contrasena.equals(repetir)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }
            if (contrasena.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }
            if (tiposViaje.getCheckedRadioButtonId() == -1) {
                Toast.makeText(this, "Selecciona tu tipo de viaje", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!terminos.isChecked()) {
                Toast.makeText(this, "Debes aceptar los términos", Toast.LENGTH_SHORT).show();
                return;
            }

            int seleccionado = tiposViaje.getCheckedRadioButtonId();
            String tipoViaje = seleccionado == R.id.rbNaturaleza ? "Naturaleza"
                    : seleccionado == R.id.rbCiudad ? "Ciudad" : "Playa";

            btnRegistrar.setEnabled(false);
            auth.createUserWithEmailAndPassword(correo, contrasena)
                    .addOnSuccessListener(result -> guardarPerfil(
                            result.getUser(), nombre, rut, tipoViaje, btnRegistrar))
                    .addOnFailureListener(error -> {
                        btnRegistrar.setEnabled(true);
                        String codigo = error.getClass().getSimpleName();
                        String mensaje;
                        if (error.getMessage() != null && error.getMessage().contains("CONFIGURATION_NOT_FOUND")) {
                            mensaje = "Firebase Authentication no está configurado. Habilita Email/Contraseña en Firebase Console.";
                        } else {
                            mensaje = "No se pudo registrar: " + error.getMessage();
                        }
                        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void guardarPerfil(FirebaseUser user, String nombre, String rut,
                              String tipoViaje, Button btnRegistrar) {
        if (user == null) return;

        Map<String, Object> perfil = new HashMap<>();
        perfil.put("nombre", nombre);
        perfil.put("rut", rut);
        perfil.put("tipoViaje", tipoViaje);

        firestore.collection("usuarios").document(user.getUid()).set(perfil)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Cuenta creada", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, ListaActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .addOnFailureListener(error -> {
                    btnRegistrar.setEnabled(true);
                    Toast.makeText(this, "Cuenta creada, pero no se guardó el perfil: "
                            + error.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
