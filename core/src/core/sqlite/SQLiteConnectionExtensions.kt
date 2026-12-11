package com.maksimowiczm.core.sqlite

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement

class DatabaseRecord(private val stmt: SQLiteStatement) {
    private val columns: Map<String, Int> =
        (0 until stmt.getColumnCount()).associateBy { stmt.getColumnName(it) }

    private fun index(name: String) = columns.getValue(name)

    fun long(name: String): Long = stmt.getLong(index(name))

    fun int(name: String): Int = long(name).toInt()

    fun text(name: String): String = stmt.getText(index(name))
}

fun <T> SQLiteConnection.query(
    tableName: String,
    sql: String,
    rowIdentifier: (DatabaseRecord.() -> String)? = null,
    map: DatabaseRecord.() -> T,
): Sequence<T> = sequence {
    val stmt =
        try {
            prepare(sql)
        } catch (e: Exception) {
            throw IllegalStateException(
                "Failed to query table $tableName: ${e.message ?: e}",
                e,
            )
        }

    stmt.use {
        var rowNumber = 0
        while (true) {
            val hasRow =
                try {
                    stmt.step()
                } catch (e: Exception) {
                    throw IllegalStateException(
                        "Failed to read table $tableName row ${rowNumber + 1}: ${e.message ?: e}",
                        e,
                    )
                }
            if (!hasRow) break

            rowNumber++
            val row = DatabaseRecord(stmt)
            try {
                yield(row.map())
            } catch (e: Exception) {
                throw IllegalStateException(
                    if (rowIdentifier != null)
                        "Failed to read table $tableName ${row.rowIdentifier()}: ${e.message ?: e}"
                    else "Failed to read table $tableName row ${rowNumber + 1}: ${e.message ?: e}",
                    e,
                )
            }
        }
    }
}

fun SQLiteConnection.count(tableName: String, sql: String): Int =
    try {
        prepare(sql).use { if (it.step()) it.getLong(0).toInt() else 0 }
    } catch (e: Exception) {
        throw IllegalStateException(
            "Failed to count rows in table $tableName: ${e.message ?: e}",
            e,
        )
    }
