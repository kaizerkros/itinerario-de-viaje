# Itinerario Viaje

Aplicación Android desarrollada para las evaluaciones sumativas de Aplicaciones Móviles para IoT. La interfaz está implementada en XML y la lógica en Kotlin.

## Funciones

- Registro e inicio de sesión con Firebase Authentication.
- Sesión persistente y cierre de sesión desde la Lista con confirmación.
- Perfil del usuario con datos guardados en Firestore.
- Lista dinámica de itinerarios con `RecyclerView`; permite sumar horas y abrir el detalle de cada viaje.
- Crear, editar, marcar y eliminar itinerarios. Se guardan localmente; los cambios se envían a Firestore cuando hay una sesión activa.
- Asistente de sugerencias de viaje de ejemplo, disponible sin conexión; no utiliza Gemini.

## Abrir y ejecutar

1. Abrir esta carpeta desde Android Studio.
2. Dejar que Gradle sincronice e instalar el SDK solicitado si hace falta.
3. Ejecutar en un emulador o dispositivo Android con conexión a internet para probar Firebase.

El proyecto incluye `app/google-services.json`. Para probar registro e inicio de sesión, el proveedor **Correo electrónico/contraseña** debe estar habilitado en Firebase. La cuenta de prueba de la evaluación se entrega por el Ambiente de Aprendizaje, no se debe agregar al repositorio.
