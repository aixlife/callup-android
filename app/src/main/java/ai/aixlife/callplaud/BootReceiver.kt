package ai.aixlife.callplaud

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** 재부팅·앱 업데이트 뒤 감지 잡을 다시 건다(미디어 트리거 잡은 재부팅 시 사라진다). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        CallWatchJob.scheduleAll(context)
    }
}
