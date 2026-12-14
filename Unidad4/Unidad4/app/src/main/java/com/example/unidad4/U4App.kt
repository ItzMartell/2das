package com.example.unidad4

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/**
 * Clase Application: se ejecuta antes que cualquier pantalla.
 * Aquí se inicializa Firebase y App Check con Play Integrity.
 */
class U4App : Application() {

    companion object {
        // false = Play Integrity (lo que pide la práctica).
        // true  = proveedor de depuración, solo si activas "Aplicar" (enforce) en App Check
        //         y pruebas en un emulador. Ver INSTRUCCIONES.md, paso 9.
        const val USAR_PROVEEDOR_DEBUG = false
    }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)

        val appCheck = FirebaseAppCheck.getInstance()
        if (USAR_PROVEEDOR_DEBUG) {
            appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            Log.d("AppCheck", "Proveedor: Debug")
        } else {
            appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
            Log.d("AppCheck", "Proveedor: Play Integrity")
        }

        // Pide un token para comprobar en Logcat que App Check quedó inicializado
        appCheck.getAppCheckToken(false)
            .addOnSuccessListener { Log.d("AppCheck", "Token de App Check obtenido correctamente") }
            .addOnFailureListener { Log.w("AppCheck", "No se obtuvo token: ${it.message}") }
    }
}
