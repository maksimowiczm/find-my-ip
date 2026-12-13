package com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip4

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.path

internal sealed class OpenFindMyIp4FilePickerException(cause: Throwable?) : Exception(cause) {

    class InvalidSqliteDatabase(cause: Throwable? = null) : OpenFindMyIp4FilePickerException(cause)

    class InvalidDatabase(val actualHash: String? = null, cause: Throwable? = null) :
        OpenFindMyIp4FilePickerException(cause)
}

private const val FINDMYIP4_IDENTITY_HASH = "51dee664028815f85c92382409b69eeb"

internal fun PlatformFile.verifyFindMyIp4Hash() {
    val connection =
        try {
            BundledSQLiteDriver().open(path, SQLITE_OPEN_READONLY)
        } catch (e: Throwable) {
            throw OpenFindMyIp4FilePickerException.InvalidSqliteDatabase(e)
        }

    return try {
        connection.use { conn ->
            conn.prepare("SELECT identity_hash FROM room_master_table WHERE id = 42").use {
                statement ->
                if (!statement.step()) {
                    throw OpenFindMyIp4FilePickerException.InvalidDatabase(
                        actualHash = null,
                        cause = null,
                    )
                }
                val hash = statement.getText(0)
                if (hash != FINDMYIP4_IDENTITY_HASH) {
                    throw OpenFindMyIp4FilePickerException.InvalidDatabase(
                        actualHash = hash,
                        cause = null,
                    )
                }
            }
        }
    } catch (e: Throwable) {
        throw OpenFindMyIp4FilePickerException.InvalidDatabase(
            actualHash = null,
            cause = e,
        )
    }
}
