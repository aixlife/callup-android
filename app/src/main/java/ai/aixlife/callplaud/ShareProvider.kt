package ai.aixlife.callplaud

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File

/**
 * 앱 캐시의 share/ 폴더 파일만 읽기 전용으로 내준다.
 * 플라우드는 주소 끝(lastPathSegment)에서 확장자를 보고 형식을 판단하므로
 * 주소를 content://<authority>/f/<파일명>.<원래 확장자> 꼴로 만든다(2026-11-22 실측).
 */
class ShareProvider : ContentProvider() {

    override fun onCreate() = true

    private fun fileFor(uri: Uri): File {
        val ctx = context ?: throw IllegalStateException("no context")
        val dir = Uploader.shareDir(ctx)
        val name = uri.lastPathSegment ?: throw SecurityException("bad uri")
        val f = File(dir, name)
        if (f.canonicalFile.parentFile != dir.canonicalFile) throw SecurityException("outside share dir")
        return f
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (mode != "r") throw SecurityException("read only")
        return ParcelFileDescriptor.open(fileFor(uri), ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor {
        val f = fileFor(uri)
        val cols = projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        val row = cols.map<String, Any?> { c ->
            when (c) {
                OpenableColumns.DISPLAY_NAME -> f.name
                OpenableColumns.SIZE -> f.length()
                else -> null
            }
        }.toTypedArray()
        return MatrixCursor(cols).apply { addRow(row) }
    }

    override fun getType(uri: Uri) = Uploader.mimeOf(uri.lastPathSegment ?: "")
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
}
