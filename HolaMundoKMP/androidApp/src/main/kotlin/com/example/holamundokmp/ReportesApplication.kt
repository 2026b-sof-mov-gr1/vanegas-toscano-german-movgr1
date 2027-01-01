package com.example.holamundokmp

import android.app.Application

class ReportesApplication : Application() {
    /** Única instancia por proceso; sobrevive a la recreación de la Activity. */
    val dependencies by lazy { createAndroidDependencies(this) }
}
