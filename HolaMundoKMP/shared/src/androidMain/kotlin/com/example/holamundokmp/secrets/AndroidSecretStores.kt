package com.example.holamundokmp.secrets

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private const val PLAIN_FILE = "app_config"

/** Excluido de las copias de seguridad en res/xml: su llave maestra no sale del dispositivo. */
private const val ENCRYPTED_FILE = "app_secrets_encrypted"

/** DataStore exige una sola instancia por archivo; el delegado la garantiza. */
private val Context.configDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_config")

/**
 * Sirve para SharedPreferences y para EncryptedSharedPreferences, que implementa la misma interfaz.
 * Su API es síncrona, por eso se abre y se usa siempre en el hilo de E/S.
 */
class SharedPreferencesSecretStore(open: () -> SharedPreferences) : SecretStore {
    private val preferences by lazy(open)

    override suspend fun save(key: String, value: String) = withContext(Dispatchers.IO) {
        // commit() en lugar de apply() para saber si realmente se escribió en disco.
        check(preferences.edit().putString(key, value).commit()) { "No se pudo escribir en disco" }
    }

    override suspend fun read(key: String): String? = withContext(Dispatchers.IO) {
        preferences.getString(key, null)
    }
}

class DataStoreSecretStore(private val dataStore: DataStore<Preferences>) : SecretStore {
    override suspend fun save(key: String, value: String) {
        dataStore.edit { it[stringPreferencesKey(key)] = value }
    }

    override suspend fun read(key: String): String? = dataStore.data.first()[stringPreferencesKey(key)]
}

fun createAndroidSecretStores(context: Context): Map<SecretStorage, SecretStore> = mapOf(
    SecretStorage.SHARED_PREFERENCES to SharedPreferencesSecretStore {
        context.getSharedPreferences(PLAIN_FILE, Context.MODE_PRIVATE)
    },
    SecretStorage.DATASTORE to DataStoreSecretStore(context.configDataStore),
    SecretStorage.ENCRYPTED_SHARED_PREFERENCES to SharedPreferencesSecretStore { encryptedPreferences(context) }
)

// security-crypto está marcada como obsoleta por Google, pero es el mecanismo que pide el taller.
@Suppress("DEPRECATION")
private fun encryptedPreferences(context: Context): SharedPreferences =
    EncryptedSharedPreferences.create(
        context,
        ENCRYPTED_FILE,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
