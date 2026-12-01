package ai.aixlife.callplaud

import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import java.io.File
import java.io.InputStream

/** 녹음을 받아서 전사해 줄 앱. 둘 다 공유받는 즉시 가져가서 전사를 시작한다(2026-11-22 실측). */
enum class Target(val pkg: String, val activity: String, val label: String, val multi: Boolean) {
    PLAUD("ai.plaud.android.plaud", "ai.plaud.android.plaud.MainActivity", "플라우드", true),
    // 클로바노트는 한 번에 1개만 받는다(SEND_MULTIPLE 입구 없음). 여러 개면 하나씩 차례로 넘긴다.
    CLOVA("com.naver.clova.minute", "ai.clova.note.appscheme.AppSchemeActivity", "클로바노트", false);

    companion object {
        fun label(ts: Collection<Target>) = values().filter { it in ts }.joinToString("·") { it.label }
    }
}

/**
 * 넘길 녹음 한 건의 두 주소.
 * - copy: 앱 캐시 share/ 사본. 플라우드는 주소 끝의 확장자로 형식을 보므로 이걸 쓴다.
 * - media: 폰 미디어 저장소 주소(content://media/...). 클로바노트는 이 주소만 받는다.
 *   콜업 사본 주소를 주면 열어 보지도 않고 '파일 업로드' 화면으로 넘어간다(2026-11-23 실측).
 */
data class Shared(val copy: Uri, val media: Uri?)

/** 녹음을 고른 앱(플라우드·클로바노트)에 넘긴다. 원본 녹음은 읽기만 하고 바꾸지 않는다. */
object Uploader {
    private const val KEEP_MS = 24 * 3600 * 1000L
    /** 클로바노트에 연달아 넘길 때 앞의 것을 받아 갈 시간 */
    private const val GAP_MS = 4_000L
    /**
     * 플라우드를 연 뒤 원래 화면으로 돌아가기까지 기다리는 시간.
     * 플라우드는 화면이 열리고 1초 안에 파일을 자기 폴더로 복사하고, 그 뒤 변환·업로드는 뒤에서 이어간다
     * (2026-12-01 실측: 41분 통화, 연 지 7초 만에 홈으로 나갔는데 서버 도착·전사 완료).
     * 4초 만에 다른 앱 화면이 덮였을 때는 끊긴 적이 있어(11-23) 넉넉히 둔다.
     */
    private const val LEAVE_MS = 8_000L

    /** 홈 화면 */
    fun homeIntent(): Intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun shareDir(ctx: Context): File = File(ctx.cacheDir, "share").apply { mkdirs() }

    fun installed(ctx: Context, t: Target): Boolean =
        runCatching { ctx.packageManager.getPackageInfo(t.pkg, 0); true }.getOrDefault(false)

    /** 고른 앱 중 폰에 깔려 있는 것 */
    fun ready(ctx: Context): List<Target> = Store(ctx).targets.filter { installed(ctx, it) }

    /** 고른 앱 이름. 알림·버튼 문구에 쓴다. */
    fun label(ctx: Context): String = Target.label(Store(ctx).targets)

    /** 받는 앱이 다 가져갈 시간을 넉넉히 두고, 하루 지난 사본만 지운다. */
    private fun cleanOld(ctx: Context) {
        val now = System.currentTimeMillis()
        shareDir(ctx).listFiles()?.forEach { if (now - it.lastModified() > KEEP_MS) it.delete() }
    }

    private fun safeName(name: String): String {
        val n = name.replace(Regex("[/\\\\:*?\"<>|]"), "_")
        return if (n.contains('.')) n else "$n.m4a"
    }

    fun mimeOf(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "m4a", "mp4", "aac" -> "audio/mp4"
        "amr" -> "audio/amr"
        "mp3" -> "audio/mpeg"
        "wav" -> "audio/wav"
        "3gp" -> "audio/3gpp"
        "ogg" -> "audio/ogg"
        else -> "audio/*"
    }

    /** 무거운 복사. 메인 스레드에서 부르지 말 것. */
    fun prepare(ctx: Context, items: List<CallItem>): List<Shared> =
        items.map { item -> Shared(copyIn(ctx, item.displayName) { ctx.contentResolver.openInputStream(item.uri)!! }, item.uri) }

    /**
     * 다른 앱에서 공유받은 파일. 미디어 저장소 주소면 그대로 쓰고, 아니면(구글 전화 등 앱 안 녹음)
     * 클로바노트를 고른 경우에만 Recordings/Callup/ 에 한 부 저장해서 미디어 주소를 만든다.
     */
    fun fromShared(ctx: Context, name: String, src: Uri): Shared {
        val copy = copyIn(ctx, name) { ctx.contentResolver.openInputStream(src)!! }
        val media = when {
            src.authority == "media" -> src
            Target.CLOVA in ready(ctx) -> publishToMedia(ctx, name, copy)
            else -> null
        }
        return Shared(copy, media)
    }

    private fun publishToMedia(ctx: Context, name: String, copy: Uri): Uri? = runCatching {
        val cr = ctx.contentResolver
        val values = android.content.ContentValues().apply {
            put(android.provider.MediaStore.Audio.Media.DISPLAY_NAME, safeName(name))
            put(android.provider.MediaStore.Audio.Media.MIME_TYPE, mimeOf(safeName(name)))
            put(android.provider.MediaStore.Audio.Media.RELATIVE_PATH, "Recordings/Callup/")
            put(android.provider.MediaStore.Audio.Media.IS_PENDING, 1)
        }
        val coll = android.provider.MediaStore.Audio.Media.getContentUri(android.provider.MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = cr.insert(coll, values)!!
        cr.openOutputStream(uri)!!.use { out -> File(shareDir(ctx), copy.lastPathSegment!!).inputStream().use { it.copyTo(out, 1 shl 16) } }
        cr.update(uri, android.content.ContentValues().apply { put(android.provider.MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
        uri
    }.getOrNull()

    /** 다른 앱이 공유해 준 파일을 share/ 로 복사한다. */
    fun copyIn(ctx: Context, displayName: String, open: () -> InputStream): Uri {
        cleanOld(ctx)
        val out = File(shareDir(ctx), safeName(displayName))
        open().use { input -> out.outputStream().use { input.copyTo(it, 1 shl 16) } }
        out.setLastModified(System.currentTimeMillis())
        return Uri.parse("content://${ctx.packageName}.share/f/" + Uri.encode(out.name))
    }

    private fun intentFor(t: Target, uris: List<Uri>, mime: String? = null): Intent {
        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        }
        intent.type = mime ?: if (uris[0].authority == "media") "audio/mp4" else mimeOf(uris[0].lastPathSegment ?: "")
        intent.component = ComponentName(t.pkg, t.activity)
        intent.clipData = ClipData.newRawUri("", uris[0]).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        // 플라우드가 뒤에 켜져 있으면 기존 화면만 앞으로 오고(시작 결과 코드 2) 넘긴 파일을 가져오지 않는다
        // (2026-11-23 10:23 실측, 알림 [올리기] 눌렀는데 서버 미도착). 플라우드 화면을 새로 열어야 받는다.
        if (t == Target.PLAUD) intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        return intent
    }

    /** 고른 앱마다 넘길 화면 목록. 한 번에 여러 개를 못 받는 앱은 파일마다 하나씩. */
    // 둘 다 보낼 때는 클로바노트를 먼저, 플라우드를 마지막에 연다. 플라우드는 가져오는 도중 다른 앱 화면이
    // 앞으로 오면 가져오기가 끊긴다("오디오가 감지되지 않음", 2026-11-23 실측). 클로바노트는 넘겨받는 즉시 올린다.
    fun intentsFor(targets: List<Target>, files: List<Shared>): List<Intent> = targets.sortedBy { if (it == Target.PLAUD) 1 else 0 }.flatMap { t ->
        val uris = if (t == Target.CLOVA) files.mapNotNull { it.media } else files.map { it.copy }
        when {
            uris.isEmpty() -> emptyList()
            t.multi || uris.size == 1 -> listOf(intentFor(t, uris))
            else -> uris.map { intentFor(t, listOf(it)) }
        }
    }

    enum class Result { OK, NO_TARGET, NEED_OVERLAY, FAILED }

    /**
     * 넘기기. 작업 스레드에서 부른다(끝날 때까지 기다린다).
     * - 화면을 보고 있고 넘길 화면이 하나면 그냥 연다.
     * - 뒤에서 열거나(통화 종료 감지) 여러 번 연달아 열어야 하면(클로바노트 여러 개·둘 다)
     *   안드로이드가 뒤에서 다른 앱 화면 여는 걸 막으므로, '다른 앱 위에 표시' 권한으로
     *   1px 창을 띄운 채 차례로 연다(로그: BAL_ALLOW_NON_APP_VISIBLE_WINDOW).
     */
    fun send(ctx: Context, files: List<Shared>, fromBackground: Boolean, back: Intent? = homeIntent()): Result {
        val targets = ready(ctx)
        if (targets.isEmpty() || files.isEmpty()) return Result.NO_TARGET
        val intents = intentsFor(targets, files)
        if (intents.isEmpty()) return Result.FAILED
        // 화면에 붙는 읽기 권한은 받는 앱 화면이 닫히면 끝난다. 플라우드는 받다 만 파일을 기억했다가
        // 다음에 열릴 때 다시 읽는데, 그때 권한이 없어 '가져오기 실패'가 뜬다(2026-11-23 로그 실측:
        // Permission Denial ... ShareProvider). 앱에 직접 권한을 줘 두면 다시 읽어도 된다.
        intents.forEach { intent ->
            val pkg = intent.component?.packageName ?: return@forEach
            val clip = intent.clipData ?: return@forEach
            for (i in 0 until clip.itemCount) {
                runCatching { ctx.applicationContext.grantUriPermission(pkg, clip.getItemAt(i).uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            }
        }
        val app = ctx.applicationContext
        val main = Handler(Looper.getMainLooper())
        val latch = java.util.concurrent.CountDownLatch(1)
        var launched = 0

        if (!fromBackground && intents.size == 1) {
            main.post {
                if (runCatching { app.startActivity(intents[0]) }.isSuccess) launched = 1
                latch.countDown()
            }
            latch.await(5, java.util.concurrent.TimeUnit.SECONDS)
            if (launched == 1) leavePlaud(app, intents, back)
            return if (launched == 1) Result.OK else Result.FAILED
        }
        if (!Settings.canDrawOverlays(ctx)) return Result.NEED_OVERLAY

        main.post {
            val wm = app.getSystemService(WindowManager::class.java)
            val v = View(app)
            val lp = WindowManager.LayoutParams(
                1, 1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT,
            )
            try {
                wm.addView(v, lp)
            } catch (e: Exception) {
                latch.countDown(); return@post
            }
            intents.forEachIndexed { i, intent ->
                main.postDelayed({
                    if (runCatching { app.startActivity(intent) }.isSuccess) launched++
                    if (i == intents.lastIndex) {
                        main.postDelayed({ runCatching { wm.removeView(v) } }, 3000)
                        latch.countDown()
                    }
                }, 300 + i * GAP_MS)
            }
        }
        latch.await(10 + intents.size * GAP_MS / 1000 + 5, java.util.concurrent.TimeUnit.SECONDS)
        if (launched == intents.size) leavePlaud(app, intents, back)
        return if (launched == intents.size) Result.OK else Result.FAILED
    }

    /**
     * 플라우드는 화면을 열어야만 파일을 받는다(공개 업로드 문이 없음). 받아 간 뒤에는 화면이 떠 있을 필요가
     * 없으므로 잠시 뒤 원래 있던 곳(홈 또는 콜업)으로 돌려보낸다. 작업 스레드에서 부른다.
     * 통화 중이면 통화 화면을 가리지 않게 건너뛴다.
     */
    private fun leavePlaud(app: Context, intents: List<Intent>, back: Intent?) {
        if (back == null || intents.lastOrNull()?.component?.packageName != Target.PLAUD.pkg) return
        if (!Settings.canDrawOverlays(app)) return
        Thread.sleep(LEAVE_MS)
        val mode = app.getSystemService(android.media.AudioManager::class.java).mode
        if (mode == android.media.AudioManager.MODE_IN_CALL || mode == android.media.AudioManager.MODE_IN_COMMUNICATION ||
            mode == android.media.AudioManager.MODE_RINGTONE) return
        val main = Handler(Looper.getMainLooper())
        val done = java.util.concurrent.CountDownLatch(1)
        main.post {
            // 뒤에서 다른 화면을 열려면 콜업 창이 하나 떠 있어야 한다(send 와 같은 방식)
            val wm = app.getSystemService(WindowManager::class.java)
            val v = View(app)
            val lp = WindowManager.LayoutParams(
                1, 1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT,
            )
            val added = runCatching { wm.addView(v, lp) }.isSuccess
            main.postDelayed({
                runCatching { app.startActivity(back) }
                if (added) main.postDelayed({ runCatching { wm.removeView(v) } }, 1500)
                done.countDown()
            }, 200)
        }
        done.await(5, java.util.concurrent.TimeUnit.SECONDS)
    }

    fun message(r: Result, label: String): String = when (r) {
        Result.OK -> "${label}로 보냈습니다"
        Result.NO_TARGET -> "${label} 앱이 없습니다"
        Result.NEED_OVERLAY -> "여러 개를 차례로 보내려면 '다른 앱 위에 표시'를 허용해 주세요"
        Result.FAILED -> "보내지 못했습니다"
    }
}
