# Unidad 4 – Integración con Firebase

**Materia:** Desarrollo de Aplicaciones para Dispositivos Móviles
**Evaluación:** Unidad 4 – Integración con Firebase, Seguridad, Bases de datos en la nube y Crashlytics
**Alumno:** Axel Johab Rodriguez Ortiz (23151212)
**Instituto Tecnológico de Aguascalientes**

## Descripción
Aplicación Android hecha con Kotlin y Jetpack Compose, conectada a Firebase. Permite iniciar sesión y administrar una lista de contactos guardados en la nube.

## Funciones
- **Firebase Authentication:** registro e inicio de sesión con correo y contraseña. Solo usuarios autenticados entran a la app.
- **Cloud Firestore:** CRUD de contactos (crear, consultar, editar y eliminar). Cada contacto guarda Nombre, Apellido, Teléfono, Correo, Empresa, Estado, Ciudad, Dirección y Código Postal, ligado al usuario.
- **Realtime Database:** muestra en vivo el número de registros activos.
- **App Check (Play Integrity):** protege el acceso a las bases de datos. Se inicializa en `U4App.kt`.
- **Crashlytics:** botón "Test Crashlytics" que provoca un error de prueba.

## Estructura
```
app/src/main/java/com/example/unidad4/
├── U4App.kt              # Inicializa Firebase y App Check
├── MainActivity.kt       # Navegación entre pantallas
├── data/
│   ├── Contacto.kt       # Modelo del registro
│   └── ContactosRepository.kt  # Firestore y Realtime Database
└── ui/
    ├── AuthViewModel.kt
    ├── ContactosViewModel.kt
    ├── LoginScreen.kt
    ├── ListaScreen.kt
    └── FormScreen.kt
reglas/                   # Reglas de seguridad de Firestore y Realtime Database
```

## Tecnologías
Android Studio, Kotlin, Jetpack Compose, Firebase BoM (Authentication, Cloud Firestore, Realtime Database, App Check, Crashlytics).
