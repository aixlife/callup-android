package ai.aixlife.callplaud

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

/** 알림 버튼이 여는 투명 화면: 복사 → 고른 앱으로 넘김 → 닫힘. */
class UploadActivity : Activity() {
    companion object {
        const val EXTRA_IDS = "ids"
        const val EXTRA_NOTIF_ID = "notif"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ids = intent.getLongArrayExtra(EXTRA_IDS)?.toList().orEmpty()
        val notif = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        if (notif != -1) Notifier.cancel(this, notif)
        if (ids.isEmpty()) { finish(); return }
        val label = Uploader.label(this)
        if (Uploader.ready(this).isEmpty()) {
            Toast.makeText(this, "$label 앱이 없습니다", Toast.LENGTH_LONG).show(); finish(); return
        }
        Toast.makeText(this, "${label}로 보내는 중…", Toast.LENGTH_SHORT).show()
        val app = applicationContext
        Thread {
            val store = Store(app)
            val items = Calls.byIds(app, ids)
            val r = runCatching { Uploader.send(app, Uploader.prepare(app, items), fromBackground = false) }
                .getOrDefault(Uploader.Result.FAILED)
            if (r == Uploader.Result.OK) {
                store.markUploaded(items.map { it.id })
                store.pendingAuto = store.pendingAuto - items.map { it.id }.toSet()
            }
            // 넘길 때까지 이 (투명) 화면이 떠 있어야 다른 앱 화면을 열 수 있다
            runOnUiThread {
                if (r != Uploader.Result.OK) Toast.makeText(app, Uploader.message(r, label), Toast.LENGTH_LONG).show()
                finish()
            }
        }.start()
    }
}
