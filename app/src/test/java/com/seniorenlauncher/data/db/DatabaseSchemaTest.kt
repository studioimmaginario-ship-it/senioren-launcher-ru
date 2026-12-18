package com.seniorenlauncher.data.db

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the senior's data across self-updates: the current schema is exported, and every exported older
 * version has a chain of migrations up to [DB_VERSION] (there is no "delete everything" fallback).
 */
class DatabaseSchemaTest {

    /** Unit tests run in the module folder (app/). */
    private val schemaDir = File("schemas/com.seniorenlauncher.data.db.LauncherDatabase")

    private fun exportedVersions(): List<Int> =
        schemaDir.listFiles()?.mapNotNull { it.name.removeSuffix(".json").toIntOrNull() }?.sorted().orEmpty()

    @Test
    fun currentSchemaIsExported() {
        assertTrue(
            "app/schemas has no $DB_VERSION.json: build once and commit the file Room writes there",
            File(schemaDir, "$DB_VERSION.json").isFile
        )
    }

    @Test
    fun everyOlderVersionMigratesToTheCurrentOne() {
        for (start in exportedVersions().filter { it < DB_VERSION }) {
            var v = start
            while (v < DB_VERSION) {
                val next = DB_MIGRATIONS.filter { it.startVersion == v && it.endVersion > v }.maxOfOrNull { it.endVersion }
                    ?: throw AssertionError("no migration from database version $v (needed to get from $start to $DB_VERSION): add one to DB_MIGRATIONS")
                v = next
            }
            assertTrue("migrations from $start go past $DB_VERSION", v == DB_VERSION)
        }
    }

    @Test
    fun noMigrationGoesPastTheCurrentVersion() {
        DB_MIGRATIONS.forEach {
            assertTrue("migration ${it.startVersion}->${it.endVersion} is past DB_VERSION $DB_VERSION", it.endVersion <= DB_VERSION)
        }
    }
}
