package org.gachafarm.gachafarm

import android.app.Application
import android.util.Log

/**
 * Application class — entry point aplikasi.
 *
 * IDENTIK peran dengan class App di Kivy (main.py GachaFarmApp).
 * Tidak ada inisialisasi khusus di sini — semua dilakukan di ViewModel.
 */
class GachaFarmApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "GachaFarmApp.onCreate() — Native Android version")
    }

    companion object {
        private const val TAG = "GachaFarmApp"
    }
}
