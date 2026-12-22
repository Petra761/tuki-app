package bo.tuki.app.core.offline

// Estado visual de la "luz" de sincronización en cabecera y en la pestaña Más.
enum class SyncLight {
    ONLINE,
    OFFLINE,
    PENDING,
    SYNCING,
    SESSION_EXPIRED,
    ERROR,
}

data class SyncUiState(
    val light: SyncLight = SyncLight.ONLINE,
    val isOnline: Boolean = true,
    val pendingCount: Int = 0,
    val isSyncing: Boolean = false,
    val sessionExpired: Boolean = false,
    val lastSyncedAtMillis: Long? = null,
    val lastError: String? = null,
    val rejectedCount: Int = 0,
) {
    val canSyncNow: Boolean get() = isOnline && !isSyncing && !sessionExpired
}
