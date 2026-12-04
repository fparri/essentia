// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/** Stores only hashed identities of currently active, seen notifications, not content. */
public final class NoticeService extends NotificationListenerService {
    static volatile NoticeService connected;
    private static final AtomicLong version=new AtomicLong();
    private static volatile Runnable observer;
    static void observe(Runnable callback){observer=callback;}
    static void unobserve(Runnable callback){if(observer==callback)observer=null;}
    private static void changed(){version.incrementAndGet();Runnable callback=observer;if(callback!=null)callback.run();}
    private final Set<String> seen=java.util.concurrent.ConcurrentHashMap.newKeySet();
    static long revision(){return version.get();}
    private String identity(StatusBarNotification n){try{return android.util.Base64.encodeToString(java.security.MessageDigest.getInstance("SHA-256").digest((n.getKey()+":"+n.getPostTime()).getBytes(java.nio.charset.StandardCharsets.UTF_8)),android.util.Base64.NO_WRAP);}catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
    private synchronized void persist(){getSharedPreferences("notification_state",MODE_PRIVATE).edit().putStringSet("seen",new HashSet<>(seen)).apply();}
    @Override public void onListenerConnected(){seen.clear();seen.addAll(getSharedPreferences("notification_state",MODE_PRIVATE).getStringSet("seen",Collections.emptySet()));connected=this;Set<String> active=new HashSet<>();for(StatusBarNotification n:snapshot())active.add(identity(n));seen.retainAll(active);persist();changed();}
    @Override public void onListenerDisconnected(){if(connected==this)connected=null;changed();}
    @Override public void onDestroy(){if(connected==this)connected=null;changed();super.onDestroy();}
    static StatusBarNotification[] snapshot(){NoticeService s=connected;if(s!=null)try{StatusBarNotification[] rows=s.getActiveNotifications();return rows==null?new StatusBarNotification[0]:NotificationRules.visible(rows);}catch(RuntimeException ignored){}return new StatusBarNotification[0];}
    @Override public void onNotificationPosted(StatusBarNotification n){if(!seen.isEmpty()){Set<String> active=new HashSet<>();for(StatusBarNotification row:snapshot())active.add(identity(row));if(seen.retainAll(active))persist();}changed();}
    @Override public void onNotificationRemoved(StatusBarNotification n){if(seen.remove(identity(n)))persist();changed();}
    static void markSeen(StatusBarNotification[] notifications){NoticeService s=connected;if(s!=null){boolean changed=false;for(StatusBarNotification n:notifications)changed|=s.seen.add(s.identity(n));if(changed){s.persist();changed();}}}
    static final class BadgeCounts {
        final int total,missed;private final Map<String,Integer> byPackage;
        BadgeCounts(int total,int missed,Map<String,Integer> byPackage){this.total=total;this.missed=missed;this.byPackage=byPackage;}
        static BadgeCounts empty(){return new BadgeCounts(0,0,Collections.emptyMap());}
        int forPackage(String pkg){return byPackage.getOrDefault(pkg,0);}
    }
    static BadgeCounts counts(){
        NoticeService s=connected;if(s==null)return BadgeCounts.empty();
        Map<String,Integer> packages=new HashMap<>();int total=0,missed=0;
        for(StatusBarNotification n:snapshot())if(!s.seen.contains(s.identity(n))){total++;packages.merge(n.getPackageName(),1,Integer::sum);if(NotificationRules.missed(s,n))missed++;}
        return new BadgeCounts(total,missed,packages);
    }
    /** Explicit local diagnostic: never changes seen state, counters or notifications. */
    static String diagnosticReport(android.content.Context context){
        StringBuilder out=new StringBuilder("Android ").append(android.os.Build.VERSION.RELEASE).append(" (API ").append(android.os.Build.VERSION.SDK_INT).append(")\n");
        android.app.NotificationManager manager=context.getSystemService(android.app.NotificationManager.class);
        String access="unknown";
        try{
            android.content.ComponentName component=new android.content.ComponentName(context,NoticeService.class);
            if(android.os.Build.VERSION.SDK_INT>=27)access=Boolean.toString(manager!=null&&manager.isNotificationListenerAccessGranted(component));
            else {String enabled=android.provider.Settings.Secure.getString(context.getContentResolver(),"enabled_notification_listeners");boolean granted=false;if(enabled!=null)for(String item:enabled.split(":"))if(component.equals(android.content.ComponentName.unflattenFromString(item))){granted=true;break;}access=Boolean.toString(granted);}
        }catch(RuntimeException ignored){}
        NoticeService service=connected;out.append("Listener access: ").append(access).append("\nListener connected: ").append(service!=null).append("\nRevision: ").append(revision()).append('\n');
        if(service==null)return out.toString();
        try{
            StatusBarNotification[] raw=service.getActiveNotifications();if(raw==null)raw=new StatusBarNotification[0];
            StatusBarNotification[] visible=NotificationRules.visible(raw);
            Set<String> seenSnapshot=new HashSet<>(service.seen);
            Map<String,int[]> packages=new TreeMap<>();int unread=0,missed=0,clearable=0,summaries=0;
            for(StatusBarNotification n:raw){packages.computeIfAbsent(n.getPackageName(),k->new int[5])[0]++;if((n.getNotification().flags&android.app.Notification.FLAG_GROUP_SUMMARY)!=0)summaries++;}
            for(StatusBarNotification n:visible){int[] row=packages.get(n.getPackageName());row[1]++;if(n.isClearable()){clearable++;row[4]++;}if(!seenSnapshot.contains(service.identity(n))){unread++;row[2]++;if(NotificationRules.missed(service,n)){missed++;row[3]++;}}}
            out.append("Raw active: ").append(raw.length).append("\nGroup summaries (raw): ").append(summaries).append("\nHidden by existing filter: ").append(raw.length-visible.length).append("\nVisible: ").append(visible.length).append("\nSeen active: ").append(visible.length-unread).append("\nUnread: ").append(unread).append("\nMissed (unread): ").append(missed).append("\nClearable visible: ").append(clearable).append("\n\nPackage | raw / visible / unread / missed / clearable\n");
            for(Map.Entry<String,int[]> e:packages.entrySet()){int[] n=e.getValue();out.append(e.getKey()).append(" | ").append(n[0]).append(" / ").append(n[1]).append(" / ").append(n[2]).append(" / ").append(n[3]).append(" / ").append(n[4]).append('\n');}
        }catch(RuntimeException e){out.append("Snapshot error: ").append(e.getClass().getSimpleName()).append('\n');}
        return out.toString();
    }
    static int unreadCount(){return counts().total;}
    static int unreadCount(String pkg){return pkg==null?unreadCount():counts().forPackage(pkg);}
    static int missedCount(){return counts().missed;}
}
