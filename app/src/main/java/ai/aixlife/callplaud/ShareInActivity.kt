package ai.aixlife.callplaud

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast

/**
 * 다른 앱에서 [공유 → 콜업]으로 받은 녹음을 고른 앱으로 넘긴다.
 * 녹음을 앱 안에만 두는 전화 앱(구글 전화 등)이나 따로 받은 음성 파일용.
 */
class ShareInActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val srcs: List<Uri> = when (intent?.action) {
            android.content.Intent.ACTION_SEND ->
                listOfNotNull(intent.getParcelableExtra(android.content.Intent.EXTRA_STREAM, Uri::class.java))
            android.content.Intent.ACTION_SEND_MULTIPLE ->
                intent.getParcelableArrayListExtra(android.content.Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
            else -> emptyList()
        }
        val label = Uploader.label(this)
        if (srcs.isEmpty()) { finish(); return }
        if (Uploader.ready(this).isEmpty()) {
            Toast.makeText(this, "$label 앱이 없습니다. 콜업에서 보낼 곳을 확인해 주세요", Toast.LENGTH_LONG).show(); finish(); return
        }
        Toast.makeText(this, "${label}로 보내는 중…", Toast.LENGTH_SHORT).show()
        // 공유받은 읽기 권한은 이 화면이 살아 있는 동안만 확실하므로 복사까지 마친 뒤 닫는다
        val app = applicationContext
        Thread {
            val r = runCatching {
                val uris = srcs.mapIndexed { i, src ->
                    val name = displayName(src) ?: "공유받은 녹음_${System.currentTimeMillis()}_$i.m4a"
                    Uploader.fromShared(app, name, src)
                }
                Uploader.send(app, uris, fromBackground = srcs.size > 1)
            }.getOrDefault(Uploader.Result.FAILED)
            runOnUiThread {
                if (r != Uploader.Result.OK) Toast.makeText(app, Uploader.message(r, label), Toast.LENGTH_LONG).show()
                finish()
            }
        }.start()
    }

    private fun displayName(u: Uri): String? = runCatching {
        contentResolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()?.takeIf { it.isNotBlank() }
}
