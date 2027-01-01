package com.example.holamundokmp.data

import com.example.holamundokmp.Report

/** Origen de datos que se elige con el interruptor de la barra superior. */
enum class StorageType(val label: String, val engine: String) {
    SQL("SQL", "SQLite (Room)"),
    NOSQL("NoSQL", "Couchbase Lite")
}

/** Operaciones CRUD comunes a los dos paradigmas de persistencia. */
interface ReportRepository {
    /** Devuelve los reportes del más reciente al más antiguo. */
    suspend fun getAll(): List<Report>

    /** Inserta ignorando [Report.id]: cada motor genera su propio identificador. */
    suspend fun insert(report: Report)

    suspend fun update(report: Report)

    suspend fun delete(id: String)
}

/** Implementación volátil para iOS (sin motor local todavía), vistas previas y pruebas. */
class InMemoryReportRepository(initial: List<Report> = emptyList()) : ReportRepository {
    private var nextId = 1
    private val reports = initial.map { it.copy(id = "${nextId++}") }.toMutableList()

    override suspend fun getAll() = reports.sortedByDescending { it.createdAt }

    override suspend fun insert(report: Report) {
        reports += report.copy(id = "${nextId++}")
    }

    override suspend fun update(report: Report) {
        val index = reports.indexOfFirst { it.id == report.id }
        if (index >= 0) reports[index] = report
    }

    override suspend fun delete(id: String) {
        reports.removeAll { it.id == id }
    }
}
