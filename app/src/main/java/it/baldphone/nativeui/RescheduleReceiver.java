// SPDX-License-Identifier: Apache-2.0
// Independent native reimplementation inspired by BaldPhone; see NOTICE and README.
package it.baldphone.nativeui;

import android.content.*;

public class RescheduleReceiver extends BroadcastReceiver {
    
    @Override
    public void onReceive(Context c, Intent i) {
        ReminderStore.reschedule(c);
    }
}
