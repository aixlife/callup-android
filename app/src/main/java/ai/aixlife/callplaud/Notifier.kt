package ai.aixlife.callplaud

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

object Notifier {
    private const val CH_ASK = "ask"
    private const val CH_DONE = "done"

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_ASK, "통화 끝 - 올릴지 묻기", NotificationManager.IMPORTANCE_HIGH))
        nm.createNotificationChannel(NotificationChannel(CH_DONE, "자동 업로드 결과", NotificationManager.IMPORTANCE_DEFAULT))
    }

    private fun openApp(ctx: Context) = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE,
    )

    /**
     * 접혀 있어도 버튼이 보이는 본문. 갤럭시는 알림을 접어서 보여 주는데, 접힌 상태에서는
     * 기본 버튼(addAction)이 숨는다(실사용 피드백). 버튼을 본문에 직접 넣는다.
     */
    private fun body(ctx: Context, title: String, text: String, button: String, onClick: PendingIntent) =
        RemoteViews(ctx.packageName, R.layout.notif_ask).apply {
            setTextViewText(R.id.n_title, title)
            setTextViewText(R.id.n_text, text)
            setTextViewText(R.id.n_button, button)
            setOnClickPendingIntent(R.id.n_button, onClick)
        }

    /** 통화 끝: [<보낼 곳>로 올리기] 버튼. 안 누르면 앱 목록에 '안 올림'으로 남는다. */
    fun ask(ctx: Context, item: CallItem) {
        ensureChannels(ctx)
        val up = PendingIntent.getActivity(
            ctx, item.id.toInt(),
            Intent(ctx, UploadActivity::class.java)
                .putExtra(UploadActivity.EXTRA_IDS, longArrayOf(item.id))
                .putExtra(UploadActivity.EXTRA_NOTIF_ID, item.id.toInt())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val title = "${item.contact} 통화 (${item.durationLabel})"
        val text = "${Uploader.label(ctx)}에 올릴까요?"
        val v = body(ctx, title, text, "올리기", up)
        val n = Notification.Builder(ctx, CH_ASK)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.DecoratedCustomViewStyle())
            .setCustomContentView(v)
            .setCustomBigContentView(v)
            .setCustomHeadsUpContentView(v)
            .setContentIntent(openApp(ctx))
            .setAutoCancel(true)
            .build()
        ctx.getSystemService(NotificationManager::class.java).notify(item.id.toInt(), n)
    }

    fun done(ctx: Context, items: List<CallItem>) {
        ensureChannels(ctx)
        val title = if (items.size == 1) "${items[0].contact} 통화를 ${Uploader.label(ctx)}에 올렸어요"
        else "통화 ${items.size}개를 ${Uploader.label(ctx)}에 올렸어요"
        val n = Notification.Builder(ctx, CH_DONE)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(title)
            .setContentText("키워드 자동 업로드 · 전사는 ${Uploader.label(ctx)}에서 이어집니다")
            .setContentIntent(openApp(ctx))
            .setAutoCancel(true)
            .build()
        ctx.getSystemService(NotificationManager::class.java).notify((items[0].id + 1_000_000).toInt(), n)
    }

    /** 키워드 통화인데 잠금 등으로 바로 못 넘겼을 때. */
    fun pending(ctx: Context, item: CallItem) {
        ensureChannels(ctx)
        val up = PendingIntent.getActivity(
            ctx, item.id.toInt(),
            Intent(ctx, UploadActivity::class.java)
                .putExtra(UploadActivity.EXTRA_IDS, longArrayOf(item.id))
                .putExtra(UploadActivity.EXTRA_NOTIF_ID, item.id.toInt())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val title = "${item.contact} 통화 자동 업로드 대기"
        val text = "잠금이 풀리면 올립니다"
        val v = body(ctx, title, text, "지금 올리기", up)
        val n = Notification.Builder(ctx, CH_ASK)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.DecoratedCustomViewStyle())
            .setCustomContentView(v)
            .setCustomBigContentView(v)
            .setCustomHeadsUpContentView(v)
            .setContentIntent(openApp(ctx))
            .setAutoCancel(true)
            .build()
        ctx.getSystemService(NotificationManager::class.java).notify(item.id.toInt(), n)
    }

    fun cancel(ctx: Context, id: Int) = ctx.getSystemService(NotificationManager::class.java).cancel(id)
}
