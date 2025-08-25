package com.example.mystatistic.data.backup

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mystatistic.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import android.database.sqlite.SQLiteDatabase // только для констант CONFLICT_*

class BackupManager(private val context: Context) {
    private val dbName = "tracker.db"
    private val dbFile: File get() = context.getDatabasePath(dbName)
    private val walFile: File get() = File(dbFile.path + "-wal")
    private val shmFile: File get() = File(dbFile.path + "-shm")

    private val TAG = "BackupManager"

    data class ImportReport(
        val inserted: Map<String, Int> = emptyMap(),
        val error: String? = null
    ) { val success: Boolean get() = error == null }

    // ---------- EXPORT ----------
    suspend fun exportTo(targetUri: Uri): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "exportTo: wal checkpoint…")
            AppDatabase.get(context).openHelper.writableDatabase
                .query("PRAGMA wal_checkpoint(FULL)").close()
            Log.d(TAG, "exportTo: copying $dbFile → $targetUri")
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                FileInputStream(dbFile).use { it.copyTo(out) }
            } ?: return@withContext false
            true
        } catch (t: Throwable) {
            Log.e(TAG, "exportTo: failed", t); false
        }
    }

    // ---------- IMPORT (row-by-row, без SELECT в execSQL) ----------
    suspend fun importFrom(sourceUri: Uri): Boolean = importWithReport(sourceUri).success

    suspend fun importWithReport(sourceUri: Uri): ImportReport = withContext(Dispatchers.IO) {
        val tmp = File.createTempFile("import-", ".db", context.cacheDir)
        try {
            Log.d(TAG, "import: copying to temp $tmp")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(tmp).use { output -> input.copyTo(output) }
            } ?: return@withContext ImportReport(error = "Не удалось открыть выбранный файл")
            return@withContext mergeAllTablesRowByRow(tmp)
        } catch (t: Throwable) {
            Log.e(TAG, "import: unexpected error", t)
            ImportReport(error = "Неожиданная ошибка: ${t.message}")
        } finally { tmp.delete() }
    }

    private fun mergeAllTablesRowByRow(file: File): ImportReport {
        val live = AppDatabase.get(context).openHelper.writableDatabase
        val legacyPath = file.path.replace("'", "''")

        val counts = linkedMapOf<String, Int>()
        var error: String? = null

        // ATTACH — вне транзакции
        Log.d(TAG, "merge: ATTACH legacy='$legacyPath'")
        try { live.query("PRAGMA busy_timeout=3000").close() } catch (_: Throwable) { /* ignore */ }
        live.execSQL("ATTACH DATABASE '$legacyPath' AS legacy")
        try { live.query("PRAGMA legacy.busy_timeout=3000").close() } catch (_: Throwable) { /* ignore */ }

        try {
            live.beginTransaction()
            try {
                for (table in listOf("authors", "books", "games")) {
                    val c = mergeOneTableRowByRow(live, table)
                    if (c >= 0) {
                        counts[table] = c
                        Log.d(TAG, "merge: table='$table' inserted=$c")
                    } else {
                        Log.d(TAG, "merge: table='$table' skipped (not found)")
                    }
                }
                live.setTransactionSuccessful()
            } catch (t: Throwable) {
                Log.e(TAG, "merge: transaction failed", t)
                error = "Ошибка во время слияния: ${t.message}"
            } finally {
                live.endTransaction()
            }
        } finally {
            try {
                Log.d(TAG, "merge: DETACH legacy")
                live.execSQL("DETACH DATABASE legacy")
            } catch (t: Throwable) {
                Log.e(TAG, "merge: detach failed", t)
                if (error == null) error = "Не удалось отсоединить legacy: ${t.message}"
            }
        }

        return ImportReport(inserted = counts.filterValues { it > 0 }, error = error)
    }

    // ---------- helpers ----------

    private data class ColInfo(
        val name: String,
        val type: String,    // "INTEGER" | "TEXT" | …
        val notNull: Boolean,
        val dflt: String?,
        val pk: Boolean
    )

    private fun readTableInfo(db: SupportSQLiteDatabase, table: String): List<ColInfo> {
        val list = ArrayList<ColInfo>()
        db.query("PRAGMA table_info($table)").use { c ->
            val iName = c.getColumnIndex("name")
            val iType = c.getColumnIndex("type")
            val iNN   = c.getColumnIndex("notnull")
            val iDef  = c.getColumnIndex("dflt_value")
            val iPk   = c.getColumnIndex("pk")
            while (c.moveToNext()) {
                list.add(
                    ColInfo(
                        name    = c.getString(iName),
                        type    = (c.getString(iType) ?: "").uppercase(),
                        notNull = c.getInt(iNN) == 1,
                        dflt    = c.getString(iDef),
                        pk      = c.getInt(iPk) == 1
                    )
                )
            }
        }
        return list
    }

    private fun readLegacyColumnsSet(db: SupportSQLiteDatabase, table: String): Set<String> {
        val set = LinkedHashSet<String>()
        db.query("PRAGMA legacy.table_info($table)").use { c ->
            val idx = c.getColumnIndex("name")
            while (c.moveToNext()) set.add(c.getString(idx))
        }
        return set
    }

    private fun legacyHasTable(db: SupportSQLiteDatabase, table: String): Boolean {
        val safe = table.replace("'", "''")
        db.query("SELECT 1 FROM legacy.sqlite_master WHERE type='table' AND name='$safe' LIMIT 1").use { c ->
            return c.moveToFirst()
        }
    }

    private fun isDateLike(name: String) =
        name.contains("date", ignoreCase = true) || name.endsWith("At", ignoreCase = true)

    /**
     * Сливает одну таблицу по строкам, возвращает кол-во вставок, либо -1 если таблицы нет.
     */
    private fun mergeOneTableRowByRow(db: SupportSQLiteDatabase, table: String): Int {
        if (!legacyHasTable(db, table)) return -1

        val liveInfo   = readTableInfo(db, table)
        val legacyCols = readLegacyColumnsSet(db, table)
        val pkName     = liveInfo.firstOrNull { it.pk }?.name

        var inserted = 0
        // читаем все строки из legacy и вставляем по одной в живую БД
        db.query("SELECT * FROM legacy.`$table`").use { cur ->
            // кэш индексов
            val idxMap = HashMap<String, Int>(legacyCols.size)
            for (col in legacyCols) idxMap[col] = cur.getColumnIndex(col)

            while (cur.moveToNext()) {
                val values = ContentValues()
                for (ci in liveInfo) {
                    val name = ci.name
                    if (name == pkName) continue // PK автоинкремент

                    val has = legacyCols.contains(name)
                    if (!has) {
                        putDefault(values, ci)
                        continue
                    }
                    val idx = idxMap[name] ?: -1
                    if (idx < 0 || cur.isNull(idx)) {
                        if (ci.notNull) putDefault(values, ci) else values.putNull(name)
                        continue
                    }

                    // есть значение в legacy
                    when {
                        ci.type.contains("INT") -> {
                            if (isDateLike(name)) {
                                // "yyyy-MM-dd" → epochDay
                                val v = when (cur.getType(idx)) {
                                    android.database.Cursor.FIELD_TYPE_STRING ->
                                        runCatching { java.time.LocalDate.parse(cur.getString(idx)).toEpochDay() }.getOrNull()
                                    android.database.Cursor.FIELD_TYPE_INTEGER -> cur.getLong(idx)
                                    else -> null
                                }
                                if (v == null) putDefault(values, ci) else values.put(name, v)
                            } else {
                                val v = when (cur.getType(idx)) {
                                    android.database.Cursor.FIELD_TYPE_INTEGER -> cur.getLong(idx)
                                    android.database.Cursor.FIELD_TYPE_STRING -> cur.getString(idx).toLongOrNull()
                                    android.database.Cursor.FIELD_TYPE_FLOAT -> cur.getDouble(idx).toLong()
                                    else -> null
                                }
                                if (v == null) putDefault(values, ci) else values.put(name, v)
                            }
                        }
                        ci.type.contains("REAL") || ci.type.contains("FLOA") || ci.type.contains("DOUB") -> {
                            val v = when (cur.getType(idx)) {
                                android.database.Cursor.FIELD_TYPE_FLOAT -> cur.getDouble(idx)
                                android.database.Cursor.FIELD_TYPE_INTEGER -> cur.getLong(idx).toDouble()
                                android.database.Cursor.FIELD_TYPE_STRING -> cur.getString(idx).toDoubleOrNull()
                                else -> null
                            }
                            if (v == null) putDefault(values, ci) else values.put(name, v)
                        }
                        ci.type.contains("BLOB") -> {
                            values.put(name, cur.getBlob(idx))
                        }
                        else -> { // TEXT/прочее
                            values.put(name, cur.getString(idx))
                        }
                    }
                }

                val rowId = db.insert(table, SQLiteDatabase.CONFLICT_NONE, values)
                if (rowId != -1L) inserted++
            }
        }
        return inserted
    }

    private fun putDefault(cv: ContentValues, ci: ColInfo) {
        val name = ci.name
        when {
            !ci.notNull -> cv.putNull(name)
            ci.type.contains("INT") -> cv.put(name, 0L)
            ci.type.contains("REAL") || ci.type.contains("FLOA") || ci.type.contains("DOUB") -> cv.put(name, 0.0)
            ci.type.contains("BLOB") -> cv.put(name, ByteArray(0))
            else -> cv.put(name, "")
        }
    }
}