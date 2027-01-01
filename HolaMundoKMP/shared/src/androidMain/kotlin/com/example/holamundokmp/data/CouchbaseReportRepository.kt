package com.example.holamundokmp.data

import android.content.Context
import com.couchbase.lite.Collection
import com.couchbase.lite.CouchbaseLite
import com.couchbase.lite.Database
import com.couchbase.lite.Dictionary
import com.couchbase.lite.MutableDictionary
import com.couchbase.lite.MutableDocument
import com.example.holamundokmp.Report
import com.example.holamundokmp.ReportCategory
import com.example.holamundokmp.ReportStatus
import com.example.holamundokmp.legacyPoint
import com.example.holamundokmp.map.GeoPoint
import com.example.holamundokmp.sampleNoSqlReports
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Posición B del interruptor: documentos JSON en Couchbase Lite.
 * No hay tabla ni esquema; el ID es un UUID y la posición del mapa es un objeto anidado.
 */
class CouchbaseReportRepository(private val context: Context) : ReportRepository {

    private class Store(val database: Database, val reports: Collection)

    private val openMutex = Mutex()
    private var store: Store? = null

    /** Couchbase Lite es bloqueante, así que todo el acceso se hace en el hilo de E/S. */
    private suspend fun <T> withStore(block: (Store) -> T): T = withContext(Dispatchers.IO) {
        block(openMutex.withLock { store ?: open().also { store = it } })
    }

    private fun open(): Store {
        CouchbaseLite.init(context)
        val database = Database(DB_NAME)
        // createCollection devuelve la existente si ya se había creado; null significa que aún no existe.
        val isNew = database.getCollection(COLLECTION) == null
        val reports = database.createCollection(COLLECTION)
        if (isNew) sampleNoSqlReports().forEach { reports.save(MutableDocument().fill(it)) }
        return Store(database, reports)
    }

    override suspend fun getAll(): List<Report> = withStore { store ->
        store.database
            .createQuery("SELECT META().id AS docId, * FROM $COLLECTION ORDER BY createdAt DESC")
            .execute()
            .use { results ->
                results.allResults().map { row ->
                    row.getDictionary(COLLECTION)!!.toReport(row.getString("docId")!!)
                }
            }
    }

    override suspend fun insert(report: Report) = withStore {
        it.reports.save(MutableDocument().fill(report))
    }

    override suspend fun update(report: Report) = withStore {
        val document = it.reports.getDocument(report.id) ?: error("El documento ya no existe")
        it.reports.save(document.toMutable().fill(report))
    }

    override suspend fun delete(id: String) = withStore {
        it.reports.getDocument(id)?.let(it.reports::delete) ?: Unit
    }

    private companion object {
        const val DB_NAME = "reports-nosql"
        const val COLLECTION = "reports"
    }
}

private fun MutableDocument.fill(report: Report): MutableDocument = apply {
    setString("category", report.category.name)
    setString("description", report.description)
    setString("location", report.location)
    setLong("createdAt", report.createdAt)
    setString("status", report.status.name)
    setString("usuarioId", report.usuarioId)
    setBoolean("hasPhoto", report.hasPhoto)
    setDictionary(
        "map",
        MutableDictionary().setDouble("lat", report.point.latitude).setDouble("lon", report.point.longitude)
    )
}

private fun Dictionary.toReport(id: String): Report {
    val map = getDictionary("map")
    val description = getString("description").orEmpty()
    return Report(
        id = id,
        category = ReportCategory.valueOf(getString("category")!!),
        description = description,
        location = getString("location").orEmpty(),
        createdAt = getLong("createdAt"),
        status = ReportStatus.valueOf(getString("status")!!),
        usuarioId = getString("usuarioId").orEmpty(),
        hasPhoto = getBoolean("hasPhoto"),
        // Sin esquema no hay migración: los documentos antiguos se convierten al leerlos.
        point = if (map != null && map.contains("lat")) {
            GeoPoint(map.getDouble("lat"), map.getDouble("lon"))
        } else {
            legacyPoint(description, map?.getFloat("x") ?: 0.5f, map?.getFloat("y") ?: 0.5f)
        }
    )
}
