// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.app.Notification;
import android.content.Context;
import android.os.Bundle;
import android.service.notification.StatusBarNotification;
import android.telecom.TelecomManager;
import java.util.*;
final class NotificationRules {
    static StatusBarNotification[] visible(StatusBarNotification[] all){Set<String> children=new HashSet<>();for(StatusBarNotification s:all)if((s.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)==0)children.add(s.getGroupKey());List<StatusBarNotification> rows=new ArrayList<>();for(StatusBarNotification s:all)if((s.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)==0||!children.contains(s.getGroupKey()))rows.add(s);return rows.toArray(new StatusBarNotification[0]);}
    static boolean missed(Context c,StatusBarNotification s){Notification n=s.getNotification();Bundle b=n.extras;String def=null;try{TelecomManager t=c.getSystemService(TelecomManager.class);if(t!=null)def=t.getDefaultDialerPackage();}catch(RuntimeException ignored){}return NeoLogic.missed(s.getPackageName(),def,n.category,n.getChannelId(),b==null?-1:b.getInt("android.callType",-1),b==null?0:b.getInt("android.telecom.extra.MISSED_CALL_COUNT",0),(n.flags&Notification.FLAG_ONGOING_EVENT)!=0);}
    static int priority(Context c,StatusBarNotification s){return NeoLogic.priority(s.getNotification().category,missed(c,s));}
    static String group(Context a,int p){return p==0?a.getString(R.string.ui_calls_822820):p==1?a.getString(R.string.ui_alarms_2d4937):p==2?a.getString(R.string.ui_messages_1e554f):a.getString(R.string.ui_other_notifications_f1c9f6);}
}
