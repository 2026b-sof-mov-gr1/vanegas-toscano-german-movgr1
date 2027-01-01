package com.example.holamundokmp

import com.example.holamundokmp.data.InMemoryReportRepository
import com.example.holamundokmp.data.ReportRepository
import com.example.holamundokmp.data.StorageType
import com.example.holamundokmp.secrets.InMemorySecretStore
import com.example.holamundokmp.secrets.SecretStorage
import com.example.holamundokmp.secrets.SecretStore
import io.ktor.client.HttpClient

/** Servicios que cada plataforma construye con sus propias APIs. */
class AppDependencies(
    val reportRepositories: Map<StorageType, ReportRepository>,
    val secretStores: Map<SecretStorage, SecretStore>,
    /** Cliente HTTP que descarga las imágenes del mapa. */
    val tileClient: HttpClient = HttpClient()
)

/** Dependencias en memoria para iOS y vistas previas: los datos se pierden al cerrar la app. */
fun inMemoryDependencies() = AppDependencies(
    reportRepositories = mapOf(
        StorageType.SQL to InMemoryReportRepository(sampleSqlReports()),
        StorageType.NOSQL to InMemoryReportRepository(sampleNoSqlReports())
    ),
    secretStores = SecretStorage.entries.associateWith { InMemorySecretStore() }
)
