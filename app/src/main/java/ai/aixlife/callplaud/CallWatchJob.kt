package ai.aixlife.callplaud

import android.app.KeyguardManager
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.provider.MediaStore
import android.util.Log

/**
 * 새 통화 녹음 감지. 상주 서비스 없이 JobScheduler 의 '미디어 변경' 트리거로 깨어난다.
 * 트리거 잡은 한 번 돌면 끝나므로 매번 다시 등록한다. 놓친 경우를 위해 15분 주기 잡도 둔다.
 */
class CallWatchJob : JobService() {

    override fun onStartJob(params: JobParameters): Boolean {
        Thread {
            try {
                process(applicationContext)
            } catch (e: Exception) {
                Log.e(TAG, "process failed", e)
            } finally {
                if (params.jobId == JOB_TRIGGER) scheduleTrigger(applicationContext)
                jobFinished(params, false)
            }
        }.start()
        return true
    }

    override fun onStopJob(params: JobParameters) = true

    companion object {
        private const val TAG = "CallWatch"
        const val JOB_TRIGGER = 1
        const val JOB_PERIODIC = 2

        fun scheduleAll(ctx: Context) {
            scheduleTrigger(ctx)
            val js = ctx.getSystemService(JobScheduler::class.java)
            if (js.getPendingJob(JOB_PERIODIC) == null) {
                js.schedule(
                    JobInfo.Builder(JOB_PERIODIC, ComponentName(ctx, CallWatchJob::class.java))
                        .setPeriodic(15 * 60 * 1000L)
                        .setPersisted(true)
                        .build()
                )
            }
        }

        fun scheduleTrigger(ctx: Context) {
            val js = ctx.getSystemService(JobScheduler::class.java)
            js.schedule(
                JobInfo.Builder(JOB_TRIGGER, ComponentName(ctx, CallWatchJob::class.java))
                    .addTriggerContentUri(
                        JobInfo.TriggerContentUri(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS,
                        )
                    )
                    .setTriggerContentUpdateDelay(3_000)
                    .setTriggerContentMaxDelay(15_000)
                    .build()
            )
        }

        /** 새 녹음마다: 키워드면 자동으로 넘기고, 아니면 [올리기] 알림. */
        @Synchronized
        fun process(ctx: Context) {
            val store = Store(ctx)
            if (store.watchSinceSec == 0L) store.watchSinceSec = System.currentTimeMillis() / 1000
            val seen = store.seen
            val uploaded = store.uploaded
            // 녹음 중인 파일은 건드리지 않는다(seen 에도 안 넣음). 통화가 끝나 파일이 갱신되면 미디어 변경으로 다시 깨어난다.
            val fresh = Calls.list(ctx, store.watchSinceSec - 1)
                .filter { it.id !in seen && it.id !in uploaded && !it.isRecording() }
                .sortedBy { it.dateAddedSec }

            val alreadyPending = store.pendingAuto
            val autoIds = alreadyPending.toMutableSet()
            for (item in fresh) {
                if (store.matchesKeyword(item) && item.durationMs >= Store.AUTO_MIN_MS) autoIds += item.id
                else Notifier.ask(ctx, item)
            }
            store.seen = seen + fresh.map { it.id }

            autoIds -= store.uploaded
            if (autoIds.isEmpty()) { store.pendingAuto = emptySet(); return }
            val items = Calls.byIds(ctx, autoIds)
            val locked = ctx.getSystemService(KeyguardManager::class.java).isKeyguardLocked
            if (locked || Uploader.ready(ctx).isEmpty()) {
                store.pendingAuto = autoIds
                // 대기 알림은 처음 한 번만. 15분 주기 잡이 돌 때마다 다시 울리지 않게.
                items.filter { it.id !in alreadyPending }.forEach { Notifier.pending(ctx, it) }
                return
            }
            val r = Uploader.send(ctx, Uploader.prepare(ctx, items), fromBackground = true)
            if (r == Uploader.Result.OK) {
                store.markUploaded(items.map { it.id })
                store.pendingAuto = emptySet()
                items.forEach { Notifier.cancel(ctx, it.id.toInt()) }
                Notifier.done(ctx, items)
            } else {
                // '다른 앱 위에 표시' 권한이 없으면 버튼 알림으로 대신한다
                store.pendingAuto = autoIds
                items.filter { it.id !in alreadyPending }.forEach { Notifier.pending(ctx, it) }
            }
        }
    }
}
