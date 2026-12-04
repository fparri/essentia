// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.app.*;
import android.content.*;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import java.util.*;

final class NoticeModule {
    private final MainActivity a;private NativeList list;private boolean dialogOpen;private long rendered=-1;private int first,top;private List<String> keys=Collections.emptyList();
    NoticeModule(MainActivity activity){a=activity;}
    void remember(){if("notifications".equals(a.screen)&&list!=null){first=list.first();top=list.top();}}
    void save(android.os.Bundle b){remember();b.putInt("noticeFirst",first);b.putInt("noticeTop",top);}
    void restore(android.os.Bundle b){first=b.getInt("noticeFirst");top=b.getInt("noticeTop");}
    private boolean granted(){try{android.content.ComponentName self=new android.content.ComponentName(a,NoticeService.class);if(android.os.Build.VERSION.SDK_INT>=27)return a.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(self);String value=Settings.Secure.getString(a.getContentResolver(),"enabled_notification_listeners");if(value!=null)for(String name:value.split(":"))if(self.equals(android.content.ComponentName.unflattenFromString(name)))return true;}catch(RuntimeException ignored){}return false;}
    void open(){show();if(!granted())a.external(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}
    void show(){remember();a.start("notifications",a.getString(R.string.ui_notifications_4d0418));a.action(a.getString(R.string.ess_clear_notices),this::clearAll);list=new NativeList(a,a.body);keys=Collections.emptyList();rendered=-1;refresh();}
    void refresh(){if(list==null||dialogOpen||!"notifications".equals(a.screen)||rendered==NoticeService.revision())return;
        if(rendered!=-1)remember();String anchor=first<keys.size()&&first>=0?keys.get(first):null;
        ArrayList<NativeList.Row> items=new ArrayList<>();ArrayList<String> newKeys=new ArrayList<>();
        if(NoticeService.connected==null){items.add(new NativeList.Row(a.getString(granted()?R.string.ui_access_unavailable_639379:R.string.ui_allow_notification_access_2fd097),a.muted,null));newKeys.add("permission");}
        else {StatusBarNotification[] rows=NoticeService.snapshot();NoticeService.markSeen(rows);Arrays.sort(rows,Comparator.comparingInt((StatusBarNotification row)->NotificationRules.priority(a,row)).thenComparing(StatusBarNotification::getPackageName).thenComparing(Comparator.comparingLong(StatusBarNotification::getPostTime).reversed()));
          Map<String,String> names=new HashMap<>();for(StatusBarNotification row:rows){String pkg=row.getPackageName();String name=names.get(pkg);if(name==null){name=pkg;try{name=a.getPackageManager().getApplicationLabel(a.getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception ignored){}names.put(pkg,name);}int priority=NotificationRules.priority(a,row);Notification n=row.getNotification();CharSequence title=n.extras==null?null:n.extras.getCharSequence(Notification.EXTRA_TITLE),body=n.extras==null?null:n.extras.getCharSequence(Notification.EXTRA_TEXT);String label=NotificationRules.group(a,priority)+" · "+name+"\n"+(title==null?a.getString(R.string.ui_notification_2def34):title.toString())+(body==null?"":"\n"+body);items.add(new NativeList.Row(label,priority==0?a.danger:a.ink,()->open(row,title,body),()->{try{return a.getPackageManager().getApplicationIcon(pkg);}catch(Exception ignored){return ColorfulArt.icon(a,R.drawable.ic_notification,a.accent);}},36));newKeys.add(row.getKey());}
          if(items.isEmpty()){items.add(new NativeList.Row(a.getString(R.string.ui_no_notifications_to_display_b5b903),a.muted,()->{}));newKeys.add("empty");}}
        int at=anchor==null?-1:newKeys.indexOf(anchor);if(at>=0)first=at;keys=newKeys;rendered=NoticeService.revision();list.setRows(items,first,top);
    }
    private void clearAll(){NoticeService service=NoticeService.connected;if(service==null){a.external(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));return;}a.dialog().setTitle(a.getString(R.string.ess_clear_notices)).setMessage(a.getString(R.string.ess_clear_notices_confirm)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ess_clear_notices),(d,w)->{try{service.cancelAllNotifications();}catch(RuntimeException e){a.unavailable();}}).show();}
    private void open(StatusBarNotification row,CharSequence title,CharSequence body){dialogOpen=true;Notification n=row.getNotification();AlertDialog.Builder b=a.dialog().setTitle(title==null?a.getString(R.string.ui_notification_2def34):title).setMessage(body).setNegativeButton(a.getString(R.string.ui_close_a3be8a),null);if(n.contentIntent!=null)b.setPositiveButton(a.getString(R.string.ui_open_fbb92f),(d,w)->{try{n.contentIntent.send();}catch(PendingIntent.CanceledException e){a.unavailable();}});if(!row.isClearable()) b.setMessage((body==null?"":body+"\n\n")+a.getString(R.string.ui_this_notification_must_stay_visible_and_ca_7cd2b8));AlertDialog dialog=b.create();dialog.setOnDismissListener(d->{dialogOpen=false;refresh();});dialog.show();}
}
