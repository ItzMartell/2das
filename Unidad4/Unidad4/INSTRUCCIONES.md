# Unidad 4 – Solo falta conectar a Firebase

El código ya está completo: login, CRUD en Firestore, contador en Realtime DB, App Check (Play Integrity) y botón de Crashlytics.
Paquete de la app: **com.example.unidad4**

Hasta que pongas el `google-services.json` el proyecto NO va a compilar (es normal).

## 0. Captura antes de crear el proyecto
Entra a https://console.firebase.google.com y toma captura de tu lista de proyectos (Figura 1).

## 1. Crear el proyecto en Firebase
1. **Crear proyecto** (ej. `unidad4-axel`). Analytics puede quedar activado.
2. **Authentication** > Comenzar > **Correo electrónico/contraseña** > Habilitar > Guardar.
3. **Firestore Database** > Crear base de datos > modo producción > Crear.
   Pestaña **Reglas**: pega `reglas/firestore.rules` > Publicar.
4. **Realtime Database** > Crear base de datos > modo bloqueado.
   Pestaña **Reglas**: pega `reglas/database.rules.json` > Publicar.
5. **Crashlytics** > Habilitar (si te lo pide).

## 2. Registrar la app y poner el google-services.json
1. Página principal del proyecto > ícono de Android.
2. Nombre del paquete: `com.example.unidad4` > Registrar.
3. Descarga `google-services.json` y ponlo en la carpeta **app/** (junto a `app/build.gradle.kts`).
4. Los demás pasos del asistente (Gradle) ya están hechos: Siguiente hasta terminar.
5. Abre el proyecto en Android Studio > **Sync Now**.

## 3. Huella SHA-256
1. Terminal de Android Studio: `gradlew signingReport`
2. En `Variant: debug` copia **SHA1** y **SHA-256** (captura).
3. Firebase > ⚙ Configuración del proyecto > tu app > **Agregar huella digital** > pega las dos > Guardar (captura).

## 4. App Check (Play Integrity)
1. Firebase > App Check > pestaña **Apps** > tu app > **Play Integrity** > Guardar.
2. NO le des "Aplicar" (Enforce); déjalo en supervisión. Si lo aplicas, Firestore puede rechazar la app porque no está en Google Play.
3. En Logcat filtra `AppCheck` para ver "Proveedor: Play Integrity" (captura). El código está en `U4App.kt`.
   - Si el profe exige Enforce: en `U4App.kt` pon `USAR_PROVEEDOR_DEBUG = true`, corre la app, busca `DebugAppCheckProvider` en Logcat, copia el token y agrégalo en App Check > tu app > ⋮ > Administrar tokens de depuración.

## 5. Probar
1. Emulador con imagen **Google Play** o tu celular > Run.
2. Correo + contraseña (6+ caracteres) > **Crear cuenta**.
3. **+** para agregar, toca un contacto para ver, lápiz para editar, bote para eliminar.
4. Revisa en la consola: Authentication (usuario), Firestore (`usuarios/{uid}/contactos`) y Realtime Database (`usuarios/{uid}/registrosActivos`).
5. **Test Crashlytics** > la app se cierra > **ábrela otra vez** > en ~5 min aparece en Crashlytics.

## 6. GitHub
```
git init
git add .
git commit -m "Unidad 4: Firebase Auth, Firestore, Realtime DB, App Check y Crashlytics"
git branch -M main
git remote add origin https://github.com/AxelRodriguez-dot/Unidad4-Firebase-Moviles.git
git push -u origin main
```

## Capturas para el PDF
Portada · proyectos antes · proyecto nuevo y app registrada · google-services.json en app/ · signingReport y SHA en Firebase · Authentication · App Check + código + Logcat · pantallas de la app (lista, alta, edición, eliminar) · Firestore y Realtime DB · Crashlytics · URL de GitHub.

## Si algo falla
- **google-services.json is missing**: no está en `app/` o el paquete no es `com.example.unidad4`.
- **PERMISSION_DENIED**: no publicaste las reglas o activaste Enforce en App Check.
- **Letrero verde en "conectando..."**: creaste Realtime DB después de bajar el json; vuelve a descargarlo y reemplázalo.
- **Error al sincronizar con el plugin de Crashlytics o google-services**: sube su versión en `gradle/libs.versions.toml` (`crashlyticsPlugin`, `googleServices`) a la más nueva que te sugiera Android Studio.
