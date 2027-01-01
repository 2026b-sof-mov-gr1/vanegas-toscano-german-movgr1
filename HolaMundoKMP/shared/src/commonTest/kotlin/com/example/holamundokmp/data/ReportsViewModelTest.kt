package com.example.holamundokmp.data

import com.example.holamundokmp.CURRENT_USER_ID
import com.example.holamundokmp.Report
import com.example.holamundokmp.ReportCategory
import com.example.holamundokmp.ReportStatus
import com.example.holamundokmp.relativeTime
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelTest {

    private fun report(description: String) = Report(
        id = "",
        category = ReportCategory.BACHE,
        description = description,
        location = "Calle",
        distance = "20 m",
        createdAt = 0,
        status = ReportStatus.RECIBIDO,
        usuarioId = CURRENT_USER_ID
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        sql: ReportRepository = InMemoryReportRepository(listOf(report("sql"))),
        noSql: ReportRepository = InMemoryReportRepository(listOf(report("nosql")))
    ) = ReportsViewModel(mapOf(StorageType.SQL to sql, StorageType.NOSQL to noSql))

    private val ReportsViewModel.descriptions get() = state.value.reports.map { it.description }

    @Test
    fun writesOnlyAffectTheSelectedStorage() {
        val viewModel = viewModel()
        assertEquals(listOf("sql"), viewModel.descriptions)

        viewModel.selectStorage(StorageType.NOSQL)
        viewModel.insert(report("nuevo")) {}
        assertEquals(setOf("nosql", "nuevo"), viewModel.descriptions.toSet())
        viewModel.delete(viewModel.state.value.reports.first { it.description == "nosql" }.id) {}
        assertEquals(listOf("nuevo"), viewModel.descriptions)

        viewModel.selectStorage(StorageType.SQL)
        assertEquals(listOf("sql"), viewModel.descriptions)
    }

    @Test
    fun slowLoadOfThePreviousStorageIsDiscarded() {
        val gate = CompletableDeferred<Unit>()
        val slow = object : ReportRepository by InMemoryReportRepository() {
            override suspend fun getAll(): List<Report> {
                gate.await()
                return listOf(report("lento"))
            }
        }
        val viewModel = viewModel(sql = slow)
        viewModel.selectStorage(StorageType.NOSQL)
        gate.complete(Unit)
        assertEquals(listOf("nosql"), viewModel.descriptions)
    }

    @Test
    fun failedWriteReportsErrorAndDoesNotConfirm() {
        val failing = object : ReportRepository by InMemoryReportRepository() {
            override suspend fun insert(report: Report) = error("disco lleno")
        }
        val viewModel = viewModel(sql = failing)
        var confirmed = false
        viewModel.insert(report("x")) { confirmed = true }
        assertFalse(confirmed)
        assertTrue("SQLite" in assertNotNull(viewModel.state.value.error))
    }

    @Test
    fun relativeTimeUsesTheLargestUnit() {
        val hour = 3_600_000L
        assertEquals("Hace un momento", relativeTime(0, now = 30_000))
        assertEquals("Hace 5 min", relativeTime(0, now = 5 * 60_000))
        assertEquals("Hace 1 hora", relativeTime(0, now = hour))
        assertEquals("Hace 3 horas", relativeTime(0, now = 3 * hour))
        assertEquals("Hace 2 días", relativeTime(0, now = 50 * hour))
    }
}
