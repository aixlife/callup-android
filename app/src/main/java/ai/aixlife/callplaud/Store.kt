package ai.aixlife.callplaud

import android.content.Context

/** 앱 상태. 양이 작아서 SharedPreferences 하나로 충분하다. */
class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("state", Context.MODE_PRIVATE)

    /** 받는 앱으로 넘긴 통화(미디어 id). 같은 통화가 두 번 올라가지 않게 막는다. */
    var uploaded: Set<Long>
        get() = p.getStringSet("uploaded", emptySet())!!.mapNotNull { it.toLongOrNull() }.toSet()
        set(v) = p.edit().putStringSet("uploaded", v.map { it.toString() }.toSet()).apply()

    fun markUploaded(ids: Collection<Long>) { uploaded = uploaded + ids }

    /** 이미 알림을 띄웠거나 처리한 통화. 감지가 여러 번 불려도 알림은 한 번만. */
    var seen: Set<Long>
        get() = p.getStringSet("seen", emptySet())!!.mapNotNull { it.toLongOrNull() }.toSet()
        set(v) = p.edit().putStringSet("seen", v.map { it.toString() }.toSet()).apply()

    /** 이 시각(초) 이후 등록된 녹음만 새 통화로 본다. 설치 전 통화 4천여 건이 알림으로 쏟아지지 않게. */
    var watchSinceSec: Long
        get() = p.getLong("watchSince", 0L)
        set(v) = p.edit().putLong("watchSince", v).apply()

    /** 키워드 통화인데 화면이 잠겨 있어 아직 못 넘긴 것. */
    var pendingAuto: Set<Long>
        get() = p.getStringSet("pendingAuto", emptySet())!!.mapNotNull { it.toLongOrNull() }.toSet()
        set(v) = p.edit().putStringSet("pendingAuto", v.map { it.toString() }.toSet()).apply()

    /** 연락처 이름에 이 글자가 들어간 통화는 자동 업로드. 쉼표로 구분. */
    var keywords: List<String>
        get() = (p.getString("keywords", "") ?: "").split(",").map { it.trim() }.filter { it.isNotEmpty() }
        set(v) = p.edit().putString("keywords", v.joinToString(",")).apply()

    /** 녹음을 보낼 앱. 기본 플라우드. "PLAUD", "CLOVA", "PLAUD,CLOVA" */
    var targets: List<Target>
        get() = (p.getString("targets", "PLAUD") ?: "PLAUD").split(",")
            .mapNotNull { n -> Target.values().firstOrNull { it.name == n.trim() } }
            .ifEmpty { listOf(Target.PLAUD) }
        set(v) = p.edit().putString("targets", v.joinToString(",") { it.name }).apply()

    /** 화면 밝기: Ui.MODE_SYSTEM(폰 설정 따름) / MODE_LIGHT / MODE_DARK */
    var themeMode: Int
        get() = p.getInt("themeMode", Ui.MODE_SYSTEM)
        set(v) = p.edit().putInt("themeMode", v).apply()

    fun matchesKeyword(item: CallItem): Boolean {
        val name = item.contact.replace(" ", "")
        return keywords.any { k -> name.contains(k.replace(" ", ""), ignoreCase = true) }
    }

    companion object {
        /** 연결만 되고 끊긴 통화가 자동으로 올라가지 않게. 목록·버튼에서는 그대로 올릴 수 있다. */
        const val AUTO_MIN_MS = 60_000L
    }
}
