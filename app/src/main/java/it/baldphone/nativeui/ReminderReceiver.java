// SPDX-License-Identifier: Apache-2.0
// Independent native reimplementation inspired by BaldPhone; see NOTICE and README.
package it.baldphone.nativeui;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    
    @Override
    public void onReceive(Context c, Intent intent) {
        ReminderStore.Item item = ReminderStore.find(c, intent.getIntExtra("id", -1));
        if (item == null) return;
        ReminderStore.schedule(c, item);
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager manager = c.getSystemService(NotificationManager.class);
        if (manager == null || !manager.areNotificationsEnabled()) return;
        String channel = "daily_reminders";
        NotificationChannel ch = new NotificationChannel(channel, "Promemoria giornalieri", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Avvisi locali impostati dall\'utente");
        manager.createNotificationChannel(ch);
        Intent open = new Intent(c, MainActivity.class).putExtra("screen", "pill").addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent content = PendingIntent.getActivity(c, item.id, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(c, channel).setSmallIcon(R.drawable.ic_notification).setContentTitle("\u00c8 ora del promemoria").setContentText(item.label).setStyle(new Notification.BigTextStyle().bigText(item.label)).setVisibility(Notification.VISIBILITY_PRIVATE).setCategory(Notification.CATEGORY_REMINDER).setAutoCancel(true).setContentIntent(content).build();
        try {
            manager.notify(item.id, notification);
        } catch (SecurityException ignored) {
        }
    }
}
