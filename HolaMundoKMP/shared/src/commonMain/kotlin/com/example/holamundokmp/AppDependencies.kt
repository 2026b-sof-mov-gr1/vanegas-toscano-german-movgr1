package com.example.holamundokmp

import com.example.holamundokmp.data.InMemoryReportRepository
import com.example.holamundokmp.data.ReportRepository
import com.example.holamundokmp.data.StorageType

/** Servicios que cada plataforma construye con sus propias APIs. */
class AppDependencies(
    val reportRepositories: Map<StorageType, ReportRepository>
)

/** Dependencias en memoria para iOS y vistas previas: los datos se pierden al cerrar la app. */
fun inMemoryDependencies() = AppDependencies(
    reportRepositories = mapOf(
        StorageType.SQL to InMemoryReportRepository(sampleSqlReports()),
        StorageType.NOSQL to InMemoryReportRepository(sampleNoSqlReports())
    )
)
