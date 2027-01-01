package com.example.holamundokmp

import android.content.Context
import com.example.holamundokmp.data.CouchbaseReportRepository
import com.example.holamundokmp.data.RoomReportRepository
import com.example.holamundokmp.data.StorageType
import com.example.holamundokmp.secrets.createAndroidSecretStores
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import okhttp3.Cache
import java.io.File

/** Debe crearse una sola vez por proceso: las bases de datos se comparten entre pantallas. */
fun createAndroidDependencies(context: Context): AppDependencies {
    val appContext = context.applicationContext
    return AppDependencies(
        reportRepositories = mapOf(
            StorageType.SQL to RoomReportRepository(appContext),
            StorageType.NOSQL to CouchbaseReportRepository(appContext)
        ),
        secretStores = createAndroidSecretStores(appContext),
        tileClient = createTileClient(appContext)
    )
}

/** Guarda en disco las zonas del mapa ya vistas: ahorra datos y permite verlas sin conexión. */
private fun createTileClient(context: Context) = HttpClient(OkHttp) {
    engine {
        config { cache(Cache(File(context.cacheDir, "map-tiles"), maxSize = 50L * 1024 * 1024)) }
    }
}
