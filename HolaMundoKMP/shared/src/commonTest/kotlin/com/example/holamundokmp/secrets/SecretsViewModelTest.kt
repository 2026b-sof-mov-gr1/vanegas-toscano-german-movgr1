package com.example.holamundokmp.secrets

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SecretsViewModelTest {

    private val viewModel = SecretsViewModel(SecretStorage.entries.associateWith { InMemorySecretStore() })

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val result get() = viewModel.state.value.result

    @Test
    fun secretIsOnlyFoundInTheStorageWhereItWasSaved() {
        viewModel.onKeyChange(" token ")
        viewModel.onValueChange("abc")
        viewModel.onStorageChange(SecretStorage.DATASTORE)
        viewModel.save()
        assertEquals(SecretResult.Saved(SecretStorage.DATASTORE), result)
        assertEquals("", viewModel.state.value.value)

        viewModel.onKeyChange("token")
        viewModel.read()
        assertEquals(SecretResult.Found("abc", SecretStorage.DATASTORE), result)

        viewModel.onStorageChange(SecretStorage.SHARED_PREFERENCES)
        assertNull(result)
        viewModel.read()
        assertEquals(SecretResult.NotFound(SecretStorage.SHARED_PREFERENCES), result)
    }

    @Test
    fun missingKeyOrValueIsRejected() {
        viewModel.read()
        assertIs<SecretResult.Error>(result)
        viewModel.onKeyChange("token")
        viewModel.save()
        assertIs<SecretResult.Error>(result)
    }
}
