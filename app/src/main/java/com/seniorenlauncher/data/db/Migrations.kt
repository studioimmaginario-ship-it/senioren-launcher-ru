package com.seniorenlauncher.data.db

import androidx.room.migration.Migration

/**
 * The database version. Room writes the schema of every version to `app/schemas/` (commit that file).
 *
 * Changing an entity (a field, a table, an index) needs all three, in the same change:
 * 1. raise [DB_VERSION] by one;
 * 2. add a [Migration] from the old to the new version to [DB_MIGRATIONS], keeping the rows
 *    (e.g. `ALTER TABLE contacts ADD COLUMN x INTEGER NOT NULL DEFAULT 0`);
 * 3. commit the new `app/schemas/.../<version>.json`.
 *
 * There is no "delete everything" fallback for upgrades any more: phones update themselves, and a wiped
 * database means the senior's contacts, SOS contacts, medications and alarms are gone without a word.
 * A missing migration now crashes on the first start instead, which the test phone shows at once, and
 * `DatabaseSchemaTest` and CI catch it before that.
 */
const val DB_VERSION = 9

/** Every migration, oldest first. Version 9 is the first exported schema (all installs of this fork). */
val DB_MIGRATIONS: Array<Migration> = arrayOf()
