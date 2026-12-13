package com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip5

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.path

internal sealed class OpenFindMyIp5FilePickerException(cause: Throwable?) : Exception(cause) {

    class InvalidSqliteDatabase(cause: Throwable? = null) : OpenFindMyIp5FilePickerException(cause)

    class InvalidDatabase(val actualHash: String? = null, cause: Throwable? = null) :
        OpenFindMyIp5FilePickerException(cause)
}

private const val FINDMYIP5_IDENTITY_HASH = "ba4026d6b13962c88b4c1b18cf788b90"

internal fun PlatformFile.verifyFindMyIp5Hash() {
    val connection =
        try {
            BundledSQLiteDriver().open(path, SQLITE_OPEN_READONLY)
        } catch (e: Throwable) {
            throw OpenFindMyIp5FilePickerException.InvalidSqliteDatabase(e)
        }

    return try {
        connection.use { conn ->
            conn.prepare("SELECT identity_hash FROM room_master_table WHERE id = 42").use {
                statement ->
                if (!statement.step()) {
                    throw OpenFindMyIp5FilePickerException.InvalidDatabase(
                        actualHash = null,
                        cause = null,
                    )
                }
                val hash = statement.getText(0)
                if (hash != FINDMYIP5_IDENTITY_HASH) {
                    throw OpenFindMyIp5FilePickerException.InvalidDatabase(
                        actualHash = hash,
                        cause = null,
                    )
                }
            }
        }
    } catch (e: Throwable) {
        throw OpenFindMyIp5FilePickerException.InvalidDatabase(
            actualHash = null,
            cause = e,
        )
    }
}
