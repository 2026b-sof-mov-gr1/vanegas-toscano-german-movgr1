package com.example.holamundokmp

import android.content.Context
import com.example.holamundokmp.data.CouchbaseReportRepository
import com.example.holamundokmp.data.RoomReportRepository
import com.example.holamundokmp.data.StorageType

/** Debe crearse una sola vez por proceso: las bases de datos se comparten entre pantallas. */
fun createAndroidDependencies(context: Context): AppDependencies {
    val appContext = context.applicationContext
    return AppDependencies(
        reportRepositories = mapOf(
            StorageType.SQL to RoomReportRepository(appContext),
            StorageType.NOSQL to CouchbaseReportRepository(appContext)
        )
    )
}
