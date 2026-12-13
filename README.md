# Itinerario Viaje

Aplicación Android desarrollada para las evaluaciones sumativas de Aplicaciones Móviles para IoT. La interfaz está implementada en XML y la lógica en Kotlin.

## Funciones

- Registro e inicio de sesión con Firebase Authentication.
- Sesión persistente y cierre de sesión desde la Lista con confirmación.
- Lectura ordenada de itinerarios propios desde `usuarios/{uid}/viajes` en Cloud Firestore.
- Crear, editar, actualizar horas/estado y eliminar itinerarios en Firestore.
- Sugerencias de Gemini mediante Firebase AI Logic, basadas en los itinerarios actuales de la cuenta.

## Abrir y ejecutar

1. Abrir esta carpeta desde Android Studio.
2. Dejar que Gradle sincronice e instalar el SDK solicitado si hace falta.
3. Ejecutar en un emulador o dispositivo Android con conexión a internet para probar Firebase.

El proyecto incluye `app/google-services.json`. En Firebase Console, usa el mismo proyecto y:

1. Habilita **Correo electrónico/contraseña** en Authentication.
2. Crea Firestore en modo producción y publica las reglas de [`firestore.rules`](./firestore.rules).
3. Habilita Firebase AI Logic con Gemini Developer API. La app solicita el modelo `gemini-3.5-flash-lite`; no agregues claves de API al código.
4. Inicia sesión y crea al menos cinco viajes desde la app para preparar la cuenta de evaluación. Los viajes se guardan bajo el UID autenticado y no se precargan datos de demostración.
5. Comprueba crear, editar, sumar horas, marcar como realizado, eliminar, consultar la IA sin viajes y consultar la IA con viajes. Inicia sesión con la misma cuenta en otro dispositivo para comprobar la sincronización.

La cuenta de prueba de la evaluación se entrega por el Ambiente de Aprendizaje; no se debe agregar al repositorio. La publicación de reglas y la habilitación de AI Logic deben hacerse en Firebase Console y no se ejecutan al compilar la app.
