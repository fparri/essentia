// SPDX-License-Identifier: Apache-2.0
// Independent native reimplementation inspired by BaldPhone; see NOTICE and README.
package it.baldphone.nativeui;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Stores reminders locally and schedules each next occurrence using the platform. 
 */
final class ReminderStore {
    
    static final class Item {
        final int id;
        final int hour;
        final int minute;
        final String label;
        
        Item(int id, String label, int hour, int minute) {
            this.id = id;
            this.label = label;
            this.hour = hour;
            this.minute = minute;
        }
    }
    
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("reminders", Context.MODE_PRIVATE);
    }
    
    static synchronized int newId(Context c) {
        int id = prefs(c).getInt("next", 1);
        prefs(c).edit().putInt("next", id + 1).commit();
        return id;
    }
    
    static synchronized ArrayList<Item> load(Context c) {
        ArrayList<Item> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(prefs(c).getString("items", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                out.add(new Item(o.getInt("id"), o.getString("label"), o.getInt("hour"), o.getInt("minute")));
            }
        } catch (org.json.JSONException e) {
            android.util.Log.e("BaldPhone", "Cannot read reminders", e);
        }
        out.sort(Comparator.comparingInt((Item i)->i.hour * 60 + i.minute));
        return out;
    }
    
    private static void persist(Context c, ArrayList<Item> list) {
        JSONArray a = new JSONArray();
        try {
            for (Item i : list) {
                JSONObject o = new JSONObject();
                o.put("id", i.id);
                o.put("label", i.label);
                o.put("hour", i.hour);
                o.put("minute", i.minute);
                a.put(o);
            }
        } catch (org.json.JSONException e) {
            throw new IllegalStateException(e);
        }
        prefs(c).edit().putString("items", a.toString()).commit();
    }
    
    static synchronized void save(Context c, Item i) {
        ArrayList<Item> items = load(c);
        items.removeIf((x)->x.id == i.id);
        items.add(i);
        persist(c, items);
        schedule(c, i);
    }
    
    static synchronized void remove(Context c, int id) {
        ArrayList<Item> items = load(c);
        items.removeIf((x)->x.id == id);
        persist(c, items);
        AlarmManager m = c.getSystemService(AlarmManager.class);
        PendingIntent p = pending(c, id, PendingIntent.FLAG_NO_CREATE);
        if (m != null && p != null) {
            m.cancel(p);
            p.cancel();
        }
        android.app.NotificationManager n = c.getSystemService(android.app.NotificationManager.class);
        if (n != null) n.cancel(id);
    }
    
    static Item find(Context c, int id) {
        for (Item i : load(c)) if (i.id == id) return i;
        return null;
    }
    
    static boolean canExact(Context c) {
        AlarmManager m = c.getSystemService(AlarmManager.class);
        return m != null && (Build.VERSION.SDK_INT < 31 || m.canScheduleExactAlarms());
    }
    
    private static PendingIntent pending(Context c, int id, int flags) {
        return PendingIntent.getBroadcast(c, id, new Intent(c, ReminderReceiver.class).putExtra("id", id), PendingIntent.FLAG_IMMUTABLE | flags);
    }
    
    static void schedule(Context c, Item i) {
        AlarmManager m = c.getSystemService(AlarmManager.class);
        if (m == null) return;
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, i.hour);
        next.set(Calendar.MINUTE, i.minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis() + 1000) next.add(Calendar.DATE, 1);
        PendingIntent p = pending(c, i.id, PendingIntent.FLAG_UPDATE_CURRENT);
        long when = next.getTimeInMillis();
        try {
            if (canExact(c)) m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p); else m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
        } catch (SecurityException e) {
            m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, p);
        }
    }
    
    static void reschedule(Context c) {
        for (Item i : load(c)) schedule(c, i);
    }
}
