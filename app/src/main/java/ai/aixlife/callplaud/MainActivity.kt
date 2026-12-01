package ai.aixlife.callplaud

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast

/**
 * 지난 통화 목록. 올린 것/안 올린 것, 골라서·한꺼번에 올리기, 자동 업로드 키워드.
 * 화면 규칙은 Ui.kt (unslop 기준) 참고.
 */
class MainActivity : Activity() {

    private lateinit var store: Store
    private lateinit var listView: ListView
    private lateinit var summary: TextView
    private lateinit var tabNot: TextView
    private lateinit var tabAll: TextView
    private lateinit var uploadBtn: TextView
    private lateinit var clearBtn: TextView
    private lateinit var permBox: LinearLayout
    private lateinit var kwEdit: EditText
    private lateinit var targetValue: TextView

    private var showAll = false
    private var all: List<CallItem> = emptyList()
    private var shown: List<CallItem> = emptyList()
    private val checked = LinkedHashSet<Long>()

    private fun dp(v: Int) = Ui.dp(this, v)
    private val mono: Typeface = Typeface.create(Typeface.MONOSPACE, 400, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        Ui.apply(this, store.themeMode)
        Notifier.ensureChannels(this)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        // 밝은 화면이면 상태바 글자를 어둡게
        val light = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
            android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        window.decorView.post {
            window.insetsController?.setSystemBarsAppearance(if (Ui.isDark) 0 else light, light)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Ui.BG)
        }
        root.setOnApplyWindowInsetsListener { v, insets ->
            val b = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            v.setPadding(b.left, b.top, b.right, b.bottom)
            insets
        }

        // 머리: 앱 이름 + 한 줄 요약
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(12))
        }
        val titleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        titleRow.addView(Ui.text(this, getString(R.string.app_name), 24f, Ui.TEXT, medium = true),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        titleRow.addView(Ui.textButton(this, "화면 " + themeLabel(store.themeMode), Ui.TEXT_2).apply {
            textSize = 13f
            setOnClickListener { chooseTheme() }
        })
        header.addView(titleRow)
        summary = Ui.text(this, "", 13f, Ui.TEXT_2).apply { setPadding(0, dp(8), 0, 0) }
        header.addView(summary)
        root.addView(header)

        permBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), 0, dp(20), 0)
        }
        root.addView(permBox)

        root.addView(targetCard())
        root.addView(keywordCard())
        root.addView(tabsRow())
        root.addView(View(this).apply { setBackgroundColor(Ui.HAIRLINE) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)))

        listView = ListView(this).apply {
            adapter = this@MainActivity.adapter
            divider = null
            selector = android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
            setBackgroundColor(Ui.BG)
            clipToPadding = false
            setPadding(0, dp(4), 0, dp(8))
        }
        listView.setOnItemClickListener { _, _, pos, _ ->
            val id = shown[pos].id
            if (!checked.add(id)) checked.remove(id)
            refreshButtons(); adapter.notifyDataSetChanged()
        }
        listView.setOnItemLongClickListener { _, _, pos, _ -> toggleUploadedMark(shown[pos]); true }
        root.addView(listView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        root.addView(bottomBar())
        setContentView(root)
        // 목록을 불러오기 전에도 탭·버튼이 빈칸으로 보이지 않게 첫 상태를 그린다
        refreshList()
    }

    private fun themeLabel(m: Int) = when (m) { Ui.MODE_LIGHT -> "밝게"; Ui.MODE_DARK -> "어둡게"; else -> "자동" }

    /** 자동(폰 설정 따름) / 밝게 / 어둡게 */
    private fun chooseTheme() {
        val modes = intArrayOf(Ui.MODE_SYSTEM, Ui.MODE_LIGHT, Ui.MODE_DARK)
        val labels = arrayOf("자동 (폰 설정 따름)", "밝게", "어둡게")
        AlertDialog.Builder(this, dialogTheme())
            .setTitle("화면 밝기")
            .setSingleChoiceItems(labels, modes.indexOf(store.themeMode)) { d, which ->
                store.themeMode = modes[which]
                d.dismiss()
                recreate()
            }
            .setNegativeButton("닫기", null)
            .show()
    }

    private fun dialogTheme() =
        if (Ui.isDark) android.R.style.Theme_DeviceDefault_Dialog_Alert
        else android.R.style.Theme_DeviceDefault_Light_Dialog_Alert

    /** 보낼 곳: 플라우드 / 클로바노트 / 둘 다 */
    private fun targetCard(): View {
        val wrap = FrameLayout(this).apply { setPadding(dp(20), 0, dp(20), dp(12)) }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = Ui.rounded(this@MainActivity, Ui.SURFACE, 12, Ui.HAIRLINE)
            setPadding(dp(16), dp(8), dp(8), dp(8))
        }
        card.addView(Ui.text(this, "보낼 곳", 13f, Ui.TEXT_2).apply { setPadding(0, 0, dp(12), 0) })
        targetValue = Ui.text(this, Target.label(store.targets), 16f, Ui.TEXT, medium = true)
        card.addView(targetValue, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        card.addView(Ui.textButton(this, "바꾸기").apply { setOnClickListener { chooseTarget() } })
        wrap.addView(card)
        return wrap
    }

    private fun chooseTarget() {
        val options = listOf(listOf(Target.PLAUD), listOf(Target.CLOVA), listOf(Target.PLAUD, Target.CLOVA))
        val labels = options.map { ts ->
            val name = if (ts.size > 1) "둘 다 (플라우드·클로바노트)" else ts[0].label
            val missing = ts.filter { !Uploader.installed(this, it) }
            if (missing.isEmpty()) name else "$name · ${missing.joinToString("·") { it.label }} 앱 없음"
        }.toTypedArray()
        AlertDialog.Builder(this, dialogTheme())
            .setTitle("통화를 보낼 곳")
            .setSingleChoiceItems(labels, options.indexOf(store.targets)) { d, which ->
                store.targets = options[which]
                targetValue.text = Target.label(store.targets)
                d.dismiss()
                renderPermissions(); refreshButtons()
            }
            .setNegativeButton("닫기", null)
            .show()
    }

    private fun keywordCard(): View {
        val wrap = FrameLayout(this).apply { setPadding(dp(20), 0, dp(20), dp(16)) }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = Ui.rounded(this@MainActivity, Ui.SURFACE, 12, Ui.HAIRLINE)
            setPadding(dp(16), dp(12), dp(8), dp(12))
        }
        card.addView(Ui.text(this, "자동 업로드 키워드", 13f, Ui.TEXT_2))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        kwEdit = EditText(this).apply {
            setText(store.keywords.joinToString(", "))
            textSize = 16f; setTextColor(Ui.TEXT); setHintTextColor(Ui.TEXT_3)
            typeface = Ui.REGULAR
            hint = "예: 고객, 상담"
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_DONE
            background = null
            setPadding(0, dp(8), 0, dp(8))
            setOnEditorActionListener { _, a, _ -> if (a == EditorInfo.IME_ACTION_DONE) { saveKeywords(); true } else false }
        }
        row.addView(kwEdit, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(Ui.textButton(this, "저장").apply { setOnClickListener { saveKeywords() } })
        card.addView(row)
        card.addView(Ui.text(this, "연락처 이름에 들어간 통화는 끝나면 바로 올립니다 · 쉼표로 여러 개", 12f, Ui.TEXT_3))
        wrap.addView(card)
        return wrap
    }

    private fun saveKeywords() {
        store.keywords = kwEdit.text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        kwEdit.setText(store.keywords.joinToString(", "))
        kwEdit.clearFocus()
        getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(kwEdit.windowToken, 0)
        Toast.makeText(this, "키워드를 저장했습니다", Toast.LENGTH_SHORT).show()
        refreshList()
    }

    /** 체크박스 대신 두 칸 탭. 지금 보는 쪽이 분명히 보이게. */
    private fun tabsRow(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), 0, dp(16), 0)
        }
        fun tab() = Ui.text(this, "", 15f, Ui.TEXT_2, medium = true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            minHeight = dp(48)
        }
        tabNot = tab().apply { setOnClickListener { showAll = false; refreshList() } }
        tabAll = tab().apply { setOnClickListener { showAll = true; refreshList() } }
        row.addView(tabNot); row.addView(tabAll)
        return row
    }

    private fun bottomBar(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Ui.SURFACE)
            setPadding(dp(20), dp(12), dp(20), dp(12))
        }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        clearBtn = Ui.textButton(this, "선택 해제", Ui.TEXT_2).apply {
            setOnClickListener { checked.clear(); refreshButtons(); adapter.notifyDataSetChanged() }
        }
        row.addView(clearBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(8) })
        uploadBtn = Ui.text(this, "", 16f, Ui.ON_ACCENT, medium = true).apply {
            gravity = Gravity.CENTER
            minHeight = dp(52)
            setPadding(dp(16), 0, dp(16), 0)
            setOnClickListener { uploadChecked() }
        }
        row.addView(uploadBtn, LinearLayout.LayoutParams(0, dp(52), 1f))
        bar.addView(row)
        bar.addView(Ui.text(this, "눌러서 고르기 · 길게 눌러 '올림' 표시 바꾸기", 12f, Ui.TEXT_3).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(8), 0, 0)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return bar
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); loadAll() }

    override fun onResume() {
        super.onResume()
        renderPermissions()
        loadAll()
    }

    private fun hasAudioPerm() = checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED
    private fun hasNotifPerm() = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    private fun ignoresBattery() = getSystemService(android.os.PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)

    /**
     * 처음 설정 안내. 끝나지 않은 단계가 하나라도 있으면 맨 위에 체크리스트로 보인다.
     * 1 받는 앱(플라우드·클로바노트)  2 녹음 읽기·알림  3 다른 앱 위에 표시  4 배터리 제한 없음. 모두 끝나면 사라진다.
     */
    private fun renderPermissions() {
        permBox.removeAllViews()
        val steps = listOf(
            Triple("${Target.label(store.targets)} 앱 설치·로그인", "올린 통화를 받아서 받아쓰기해 줄 앱입니다. 보낼 곳은 위에서 바꿀 수 있어요",
                store.targets.all { Uploader.installed(this, it) }) to {
                val missing = store.targets.firstOrNull { !Uploader.installed(this, it) }
                if (missing != null) runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${missing.pkg}"))) }
                Unit
            },
            Triple("녹음 읽기·알림 허용", "통화 녹음을 찾고, 통화가 끝나면 알림을 띄웁니다", hasAudioPerm() && hasNotifPerm()) to {
                requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS), 1)
            },
            Triple("다른 앱 위에 표시 허용", "키워드 통화를 알아서 올리거나, 클로바노트에 여러 개를 차례로 보낼 때 필요합니다. 목록에서 '콜업'을 켜 주세요", Settings.canDrawOverlays(this)) to {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            },
            // 오래 안 쓰면 폰이 앱을 대기 버킷 RARE로 내리고, 새 녹음 감지 작업이 할당량에 막혀 앱을 열 때까지 미뤄진다.
            // 배터리 최적화 예외 앱은 EXEMPTED 버킷이라 할당량을 받지 않는다.
            Triple("배터리 사용 제한 없음", "폰을 한참 안 쓰다가 통화해도 끝나자마자 알림이 오게 합니다. 뜨는 창에서 '확인'을 눌러 주세요", ignoresBattery()) to {
                runCatching {
                    startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
                }.onFailure { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                Unit
            },
        )
        val left = steps.count { !it.first.third }
        if (left == 0) return

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = Ui.rounded(this@MainActivity, Ui.SURFACE, 12, Ui.HAIRLINE)
            setPadding(dp(16), dp(16), dp(16), dp(8))
        }
        card.addView(Ui.text(this, "처음 설정 · ${left}단계 남음", 15f, Ui.TEXT, medium = true))
        card.addView(Ui.text(this, "전화 앱(삼성 전화·T전화·에이닷) 설정에서 '통화 자동 녹음'도 켜져 있어야 합니다", 13f, Ui.TEXT_2).apply { setPadding(0, dp(4), 0, dp(8)) })
        steps.forEachIndexed { i, (info, action) ->
            val (title, desc, done) = info
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(8), 0, dp(8))
                minimumHeight = dp(56)
                if (!done) { background = Ui.pressable(this@MainActivity, Ui.rounded(this@MainActivity, Color.TRANSPARENT, 8)); isClickable = true; setOnClickListener { action() } }
            }
            val mark = ImageView(this).apply {
                setPadding(dp(2), dp(2), dp(2), dp(2))
                if (done) { background = Ui.rounded(this@MainActivity, Ui.OK, 11); setImageResource(R.drawable.ic_check) }
                else background = Ui.rounded(this@MainActivity, Color.TRANSPARENT, 11, Ui.TEXT_3)
            }
            row.addView(mark, LinearLayout.LayoutParams(dp(22), dp(22)).apply { marginEnd = dp(12) })
            val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            texts.addView(Ui.text(this, "${i + 1}. $title", 15f, if (done) Ui.TEXT_3 else Ui.TEXT, medium = !done))
            if (!done) texts.addView(Ui.text(this, desc, 13f, Ui.TEXT_2).apply { setPadding(0, dp(4), 0, 0) })
            row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            if (!done) row.addView(Ui.text(this, "설정", 14f, Ui.ACCENT_TEXT, medium = true).apply { setPadding(dp(12), 0, 0, 0) })
            card.addView(row)
        }
        permBox.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(16) })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        renderPermissions(); loadAll()
    }

    private fun loadAll() {
        if (!hasAudioPerm()) { summary.text = "녹음 읽기 권한이 필요합니다"; return }
        CallWatchJob.scheduleAll(this)
        Thread {
            // 감지를 처음 켜는 순간을 기준으로, 그 뒤 통화만 알림 대상으로 삼는다
            if (store.watchSinceSec == 0L) store.watchSinceSec = System.currentTimeMillis() / 1000
            val items = Calls.list(this, 0, 300)
            runOnUiThread { all = items; refreshList() }
        }.start()
    }

    private fun refreshList() {
        val up = store.uploaded
        shown = if (showAll) all else all.filter { it.id !in up }
        checked.retainAll(shown.map { it.id }.toSet())
        val notUp = all.count { it.id !in up }
        val kws = store.keywords.joinToString(", ").ifEmpty { "없음" }
        summary.text = "최근 통화 ${all.size}개 중 ${all.size - notUp}개 올림 · 자동: $kws"
        styleTab(tabNot, "안 올린 통화 $notUp", !showAll)
        styleTab(tabAll, "전체 ${all.size}", showAll)
        adapter.notifyDataSetChanged()
        refreshButtons()
    }

    private fun styleTab(t: TextView, label: String, active: Boolean) {
        t.text = label
        t.setTextColor(if (active) Ui.TEXT else Ui.TEXT_3)
        t.background = if (active) Ui.rounded(this, Ui.RAISED, 8) else null
    }

    private fun refreshButtons() {
        val n = checked.size
        uploadBtn.isEnabled = n > 0
        uploadBtn.text = if (n == 0) "올릴 통화를 고르세요" else "${n}개 ${Target.label(store.targets)}로 올리기"
        uploadBtn.setTextColor(if (n > 0) Ui.ON_ACCENT else Ui.TEXT_3)
        uploadBtn.background = if (n > 0) Ui.pressable(this, Ui.rounded(this, Ui.ACCENT, 10))
        else Ui.rounded(this, Ui.RAISED, 10)
        clearBtn.visibility = if (n > 0) View.VISIBLE else View.GONE
    }

    /** 길게 누르기는 스크롤하다 잘못 눌리기 쉬워서(2026-11-22 실사례) 한 번 묻고 바꾼다. 앱 안 표시만 바뀐다. */
    private fun toggleUploadedMark(item: CallItem) {
        val isUp = item.id in store.uploaded
        AlertDialog.Builder(this, dialogTheme())
            .setTitle(if (isUp) "'올림' 표시를 끌까요?" else "'올림'으로 표시할까요?")
            .setMessage("${item.contact} · ${item.whenLabel}\n이미 올라간 파일은 바뀌지 않고 이 앱의 표시만 바뀝니다")
            .setPositiveButton(if (isUp) "표시 끄기" else "올림으로 표시") { _, _ ->
                val up = store.uploaded
                store.uploaded = if (isUp) up - item.id else up + item.id
                refreshList()
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun uploadChecked() {
        val items = all.filter { it.id in checked }
        if (items.isEmpty()) return
        val total = items.sumOf { it.durationMs } / 60000
        AlertDialog.Builder(this, dialogTheme())
            .setTitle("${items.size}개 올리기")
            .setMessage(items.joinToString("\n") { "${it.whenLabel}  ${it.contact}  ${it.durationLabel}" } + "\n\n총 ${total}분")
            .setPositiveButton("올리기") { _, _ -> doUpload(items) }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun doUpload(items: List<CallItem>) {
        uploadBtn.isEnabled = false
        uploadBtn.text = "준비 중 · ${items.size}개"
        Thread {
            val r = runCatching { Uploader.send(this, Uploader.prepare(this, items), fromBackground = false,
                back = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)) }
                .getOrDefault(Uploader.Result.FAILED)
            if (r == Uploader.Result.OK) store.markUploaded(items.map { it.id })
            runOnUiThread {
                if (r == Uploader.Result.OK) { checked.clear(); refreshList() }
                else { Toast.makeText(this, Uploader.message(r, Target.label(store.targets)), Toast.LENGTH_LONG).show(); refreshButtons() }
            }
        }.start()
    }

    /** 한 줄: [선택 원] 이름 / 날짜 · 키워드 ……… 통화 시간(고정폭) + 올림 표시 */
    private val adapter = object : BaseAdapter() {
        override fun getCount() = shown.size
        override fun getItem(position: Int) = shown[position]
        override fun getItemId(position: Int) = shown[position].id

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = (convertView as? LinearLayout) ?: buildRow()
            val item = shown[position]
            val sel = item.id in checked
            val up = item.id in store.uploaded

            row.background = Ui.rounded(this@MainActivity, if (sel) Ui.SURFACE_SEL else Color.TRANSPARENT, 10)
            val mark = row.getChildAt(0) as ImageView
            if (sel) {
                mark.background = Ui.rounded(this@MainActivity, Ui.ACCENT, 11)
                mark.setImageResource(R.drawable.ic_check)
            } else {
                mark.background = Ui.rounded(this@MainActivity, Color.TRANSPARENT, 11, Ui.TEXT_3)
                mark.setImageDrawable(null)
            }
            val texts = row.getChildAt(1) as LinearLayout
            (texts.getChildAt(0) as TextView).text = item.contact
            val meta = StringBuilder(item.whenLabel)
            if (item.isTPhone) meta.append(" · T전화")
            if (store.matchesKeyword(item)) meta.append(" · 키워드")
            if (up) meta.append(" · 올림")
            (texts.getChildAt(1) as TextView).apply {
                text = meta
                setTextColor(if (up) Ui.OK else Ui.TEXT_2)
            }
            (row.getChildAt(2) as TextView).text = item.durationLabel
            return row
        }

        private fun buildRow(): LinearLayout = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            addView(ImageView(context).apply { setPadding(dp(2), dp(2), dp(2), dp(2)) },
                LinearLayout.LayoutParams(dp(22), dp(22)).apply { marginEnd = dp(16) })
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(Ui.text(context, "", 16f, Ui.TEXT).apply { isSingleLine = true; ellipsize = android.text.TextUtils.TruncateAt.END })
                addView(Ui.text(context, "", 13f, Ui.TEXT_2).apply { setPadding(0, dp(4), 0, 0) })
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(Ui.text(context, "", 13f, Ui.TEXT_2).apply {
                typeface = mono
                fontFeatureSettings = "tnum"
                gravity = Gravity.END
                setPadding(dp(12), 0, 0, 0)
            })
        }
    }
}
