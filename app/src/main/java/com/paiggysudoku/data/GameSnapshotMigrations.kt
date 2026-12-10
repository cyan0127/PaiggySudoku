package com.paiggysudoku.data

/**
 * Version-to-version upgrades for persisted [GameSnapshot]s.
 *
 * Load path: read raw → [migrateToCurrent] → structural validate → use.
 * Save path always writes [GameSnapshotStore.SCHEMA_VERSION].
 *
 * To add a new layout:
 * 1. Bump [GameSnapshotStore.SCHEMA_VERSION].
 * 2. Add a `migrateNtoN1` step and wire it in [stepForward].
 * 3. Extend unit tests for the new step.
 */
object GameSnapshotMigrations {

    /**
     * Brings [snapshot] up to [GameSnapshotStore.SCHEMA_VERSION], or returns null
     * when the version is below the supported minimum or from an unsupported future.
     */
    fun migrateToCurrent(snapshot: GameSnapshot): GameSnapshot? {
        if (snapshot.schemaVersion > GameSnapshotStore.SCHEMA_VERSION) return null
        if (snapshot.schemaVersion < GameSnapshotValidator.MIN_SUPPORTED_SCHEMA) return null

        var current = snapshot
        while (current.schemaVersion < GameSnapshotStore.SCHEMA_VERSION) {
            current = stepForward(current) ?: return null
        }
        return current
    }

    /**
     * Single hop from [snapshot.schemaVersion] to schemaVersion + 1.
     * Currently unused while SCHEMA_VERSION == 1; kept as the extension point.
     */
    internal fun stepForward(snapshot: GameSnapshot): GameSnapshot? = when (snapshot.schemaVersion) {
        // Example when introducing v2:
        // 1 -> migrateV1ToV2(snapshot)
        else -> null
    }
}
