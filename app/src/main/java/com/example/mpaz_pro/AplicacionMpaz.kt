package com.example.mpaz_pro

import android.app.Application
import com.example.mpaz_pro.data.repository.RepositorioApp
import com.example.mpaz_pro.native.AyudanteTextoAVoz
import com.example.mpaz_pro.native.AyudanteVibracion

class AplicacionMpaz : Application() {

    lateinit var repositorio: RepositorioApp
        private set

    lateinit var ayudanteTextoAVoz: AyudanteTextoAVoz
        private set

    lateinit var ayudanteVibracion: AyudanteVibracion
        private set

    override fun onCreate() {
        super.onCreate()
        repositorio = RepositorioApp()
        ayudanteTextoAVoz = AyudanteTextoAVoz(this)
        ayudanteVibracion = AyudanteVibracion(this)
    }

    override fun onTerminate() {
        ayudanteTextoAVoz.cerrar()
        super.onTerminate()
    }
}
