package ai.aixlife.callplaud

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore

/**
 * 전화 앱 자동 녹음 한 건.
 * - 삼성 전화: Recordings/Call/ , "통화 <연락처명 또는 번호>_YYMMDD_HHMMSS.m4a"
 * - T전화·에이닷 전화(갤럭시): TPhoneCallRecords/ 폴더(내장 저장공간 바로 아래, 또는 Recording·Music 아래).
 *   파일 이름 규칙은 실물 미확인이라 숫자 덩어리(날짜·시각·번호)를 걷어내고 남은 글자를 이름으로 본다.
 */
data class CallItem(
    val id: Long,
    val displayName: String,
    val durationMs: Long,
    val dateAddedSec: Long,
    val relativePath: String = Calls.SAMSUNG_DIR,
    val dateModifiedSec: Long = 0,
) {
    /**
     * 아직 녹음 중인 파일. 삼성 전화는 통화가 시작될 때 녹음 파일을 미디어 목록에 먼저 올리고(IS_PENDING=0),
     * 통화가 끝나면 내용·길이·수정 시각을 채운다(실측: 43분 통화, 생성 10:29 / 수정 11:12).
     * 생성 직후엔 수정 시각이 생성 시각과 같다. 이때 처리하면 길이 1분 미만으로 보여 자동 업로드가 빠진다.
     * 다른 데서 복사해 온 파일은 수정 시각이 생성보다 이르므로 완성본으로 본다. 6시간 넘게 그대로면 완성본으로 본다.
     */
    fun isRecording(nowSec: Long = System.currentTimeMillis() / 1000): Boolean {
        if (nowSec - dateAddedSec > 6 * 3600) return false
        return durationMs <= 0 || (dateModifiedSec in dateAddedSec - 1..dateAddedSec + 1)
    }

    val uri: Uri get() = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)

    val isTPhone: Boolean get() = relativePath.contains("TPhoneCallRecords", ignoreCase = true)

    /** "통화 홍길동 고객_261118_120016.m4a" -> "홍길동 고객" */
    val contact: String
        get() {
            val base = displayName.substringBeforeLast('.').removePrefix("통화 ").trim()
            val kept = base.split('_').filter { !it.trim().matches(Regex("\\d{6,}")) }
            return kept.joinToString(" ").trim().ifEmpty { base }
        }

    /** 파일명 속 통화 시각. 없으면 미디어 등록 시각을 쓴다. */
    val whenLabel: String
        get() {
            Regex("_(\\d{2})(\\d{2})(\\d{2})_(\\d{2})(\\d{2})\\d{2}(\\.|$)").find(displayName)?.let {
                val (_, mo, d, h, mi) = it.destructured
                return "$mo/$d $h:$mi"
            }
            Regex("(?:^|\\D)20\\d{2}(\\d{2})(\\d{2})[_ -]?(\\d{2})(\\d{2})\\d{2}(?:\\D|$)").find(displayName)?.let {
                val (mo, d, h, mi) = it.destructured
                return "$mo/$d $h:$mi"
            }
            return java.text.SimpleDateFormat("MM/dd HH:mm", java.util.Locale.KOREA)
                .format(java.util.Date(dateAddedSec * 1000))
        }

    val durationLabel: String
        get() {
            val s = durationMs / 1000
            return if (s >= 3600) "%d시간 %d분".format(s / 3600, (s % 3600) / 60)
            else if (s >= 60) "%d분".format(s / 60) else "%d초".format(s)
        }
}

object Calls {
    const val SAMSUNG_DIR = "Recordings/Call/"
    private const val TPHONE_LIKE = "%TPhoneCallRecords/"

    fun list(ctx: Context, afterDateAddedSec: Long = 0, limit: Int = 300): List<CallItem> {
        val out = ArrayList<CallItem>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.RELATIVE_PATH,
            MediaStore.Audio.Media.DATE_MODIFIED,
        )
        val p = MediaStore.Audio.Media.RELATIVE_PATH
        val sel = "($p = ? OR $p LIKE ?) AND ${MediaStore.Audio.Media.DATE_ADDED} > ? AND ${MediaStore.Audio.Media.IS_PENDING} = 0"
        val args = arrayOf(SAMSUNG_DIR, TPHONE_LIKE, afterDateAddedSec.toString())
        ctx.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection, sel, args,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC",
        )?.use { c ->
            while (c.moveToNext() && out.size < limit) {
                out += CallItem(c.getLong(0), c.getString(1) ?: "", c.getLong(2), c.getLong(3), c.getString(4) ?: SAMSUNG_DIR, c.getLong(5))
            }
        }
        return out
    }

    fun byIds(ctx: Context, ids: Collection<Long>): List<CallItem> {
        if (ids.isEmpty()) return emptyList()
        val set = ids.toSet()
        return list(ctx, 0, 5000).filter { it.id in set }
    }
}
