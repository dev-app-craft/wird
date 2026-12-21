package com.wird.app.data

import android.content.Context
import com.wird.app.R
import java.io.File
import java.io.FileOutputStream
import java.util.zip.GZIPInputStream

/**
 * The SDK unpacks `assets/islamic_core.db.gz` itself, but the published AAR ships only the raw
 * database under a different name. We ship the gzipped database as a raw resource and place it at
 * the exact path the SDK expects before `IslamicCore.init` runs.
 */
object DatabaseBootstrap {
    private const val DB_NAME = "islamic_core_v1.db"

    fun ensure(context: Context) {
        val dbFile = context.getDatabasePath(DB_NAME)
        if (dbFile.exists() && dbFile.length() > 0L) return
        dbFile.parentFile?.mkdirs()
        val tmp = File(dbFile.parentFile, "$DB_NAME.tmp")
        context.resources.openRawResource(R.raw.islamic_core_db).use { raw ->
            GZIPInputStream(raw).use { gz ->
                FileOutputStream(tmp).use { out -> gz.copyTo(out, 256 * 1024) }
            }
        }
        if (dbFile.exists()) dbFile.delete()
        if (!tmp.renameTo(dbFile)) {
            tmp.copyTo(dbFile, overwrite = true)
            tmp.delete()
        }
    }
}
