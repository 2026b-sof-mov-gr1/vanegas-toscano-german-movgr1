package com.example.holamundokmp.secrets

/** Compartimento del sistema operativo donde se guarda o busca un dato. */
enum class SecretStorage(val label: String, val description: String) {
    SHARED_PREFERENCES("SharedPreferences", "Clave-valor simple en XML. Para configuración no sensible."),
    DATASTORE("DataStore", "Clave-valor simple y asíncrono. Para preferencias no sensibles."),
    ENCRYPTED_SHARED_PREFERENCES(
        "EncryptedSharedPreferences",
        "Cifra llaves y valores antes de escribirlos. Para tokens y llaves de API."
    )
}

/** A propósito no ofrece listar llaves: solo se accede a un dato si se conoce su llave. */
interface SecretStore {
    suspend fun save(key: String, value: String)

    /** Devuelve el valor o null si la llave no existe. */
    suspend fun read(key: String): String?
}

/** Implementación volátil para iOS, vistas previas y pruebas. */
class InMemorySecretStore : SecretStore {
    private val values = mutableMapOf<String, String>()

    override suspend fun save(key: String, value: String) {
        values[key] = value
    }

    override suspend fun read(key: String) = values[key]
}
