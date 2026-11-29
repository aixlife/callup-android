package ai.aixlife.callplaud

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** 재부팅·앱 업데이트 뒤 감지 잡을 다시 건다(미디어 트리거 잡은 재부팅 시 사라진다). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // 시스템이 보내는 두 알림에만 반응한다
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        CallWatchJob.scheduleAll(context)
    }
}
