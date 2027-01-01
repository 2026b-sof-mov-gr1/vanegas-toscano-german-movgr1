package com.example.holamundokmp.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.holamundokmp.Report
import com.example.holamundokmp.ReportCategory
import com.example.holamundokmp.ReportStatus
import com.example.holamundokmp.sampleSqlReports
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Fila de la tabla `reports`: esquema fijo, una columna por campo y clave primaria autoincremental. */
@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: ReportCategory,
    val description: String,
    val location: String,
    val distance: String,
    val createdAt: Long,
    val status: ReportStatus,
    val usuarioId: String,
    val hasPhoto: Boolean,
    val mapXFraction: Float,
    val mapYFraction: Float
)

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    suspend fun getAll(): List<ReportEntity>

    @Insert
    suspend fun insert(reports: List<ReportEntity>)

    @Update
    suspend fun update(report: ReportEntity)

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun delete(id: Long)
}

@Database(entities = [ReportEntity::class], version = 1, exportSchema = false)
abstract class ReportDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
}

/** Posición A del interruptor: base de datos relacional SQLite a través de Room. */
class RoomReportRepository(private val context: Context) : ReportRepository {

    private val openMutex = Mutex()
    private var dao: ReportDao? = null

    /** Abre la base en el primer uso y, si el archivo aún no existía, inserta los ejemplos. */
    private suspend fun dao(): ReportDao = openMutex.withLock {
        dao ?: withContext(Dispatchers.IO) {
            val isNew = !context.getDatabasePath(DB_NAME).exists()
            val opened = Room.databaseBuilder(context, ReportDatabase::class.java, DB_NAME).build().reportDao()
            if (isNew) opened.insert(sampleSqlReports().map { it.toEntity(id = 0) })
            opened
        }.also { dao = it }
    }

    override suspend fun getAll() = dao().getAll().map { it.toReport() }

    override suspend fun insert(report: Report) = dao().insert(listOf(report.toEntity(id = 0)))

    override suspend fun update(report: Report) = dao().update(report.toEntity(report.id.toLong()))

    override suspend fun delete(id: String) = dao().delete(id.toLong())

    private companion object {
        const val DB_NAME = "reports.db"
    }
}

private fun Report.toEntity(id: Long) = ReportEntity(
    id, category, description, location, distance, createdAt, status, usuarioId, hasPhoto, mapXFraction, mapYFraction
)

private fun ReportEntity.toReport() = Report(
    id.toString(), category, description, location, distance, createdAt, status, usuarioId, hasPhoto, mapXFraction, mapYFraction
)
