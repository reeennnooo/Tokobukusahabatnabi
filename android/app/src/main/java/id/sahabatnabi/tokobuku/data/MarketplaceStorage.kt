package id.sahabatnabi.tokobuku.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class MarketplaceStorage(context: Context) {
    private val file = File(context.filesDir, "aksara_marketplace_state.json")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    fun load(): PersistedMarketplaceState {
        return try {
            if (!file.exists()) {
                defaultState()
            } else {
                val raw = file.readText()
                if (raw.isBlank()) defaultState()
                else json.decodeFromString<PersistedMarketplaceState>(raw)
            }
        } catch (_: Exception) {
            defaultState()
        }
    }

    fun save(state: PersistedMarketplaceState) {
        try {
            val encoded = json.encodeToString(state)
            val tmp = File(file.parentFile, "aksara_marketplace_state.tmp")
            tmp.writeText(encoded)
            if (!tmp.renameTo(file)) {
                file.writeText(encoded)
                tmp.delete()
            }
        } catch (_: Exception) {
            // Ignore disk write issues on constrained devices
        }
    }

    private fun defaultState(): PersistedMarketplaceState = PersistedMarketplaceState(
        books = CatalogSeed.INITIAL_BOOKS,
        cart = emptyList(),
        wishlist = CatalogSeed.INITIAL_WISHLIST,
        orders = emptyList(),
        users = CatalogSeed.DEFAULT_USERS,
        currentUserId = null
    )
}
