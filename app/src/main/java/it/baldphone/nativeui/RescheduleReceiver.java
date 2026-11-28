// SPDX-License-Identifier: Apache-2.0
// Independent native reimplementation inspired by BaldPhone; see NOTICE and README.
package it.baldphone.nativeui;

import android.content.*;

public class RescheduleReceiver extends BroadcastReceiver {
    
    @Override
    public void onReceive(Context c, Intent i) {
        if (i == null) return;
        String action = i.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(action)) {
            ReminderStore.reschedule(c);
        }
    }
}
