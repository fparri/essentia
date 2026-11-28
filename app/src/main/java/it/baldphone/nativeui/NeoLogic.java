// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.util.*;
/** Pure logic for optional touch protection, notification priority and shortcuts. */
final class NeoLogic {
    static final class TouchWindow {
        private final ArrayDeque<Long> taps=new ArrayDeque<>();
        void reset(){taps.clear();}
        boolean record(long now){while(!taps.isEmpty()&&now-taps.peekFirst()>3000)taps.removeFirst();taps.addLast(now);if(taps.size()>=4){reset();return true;}return false;}
    }
    static boolean dialer(String pkg,String defaultDialer){return pkg!=null&&(pkg.equals(defaultDialer)||Arrays.asList("com.android.server.telecom","com.google.android.dialer","com.android.phone","com.android.dialer","com.samsung.android.dialer","com.samsung.android.incallui","com.miui.dialer","com.android.incallui","com.huawei.contacts","com.android.contacts").contains(pkg));}
    static boolean missed(String pkg,String def,String category,String channel,int type,int count,boolean ongoing){return !ongoing&&dialer(pkg,def)&&(type==3||count>0||"missed_call".equals(category)||Arrays.asList("phone_missed_call","missed_call","call_missed","TelecomMissedCalls").contains(channel==null?"":channel));}
    static int priority(String category,boolean missed){if(missed||"call".equals(category))return 0;if("alarm".equals(category))return 1;if("msg".equals(category))return 2;return 3;}
    static List<String> keys(String saved,String[] builtins,Collection<String> custom){Set<String> known=new HashSet<>(Arrays.asList(builtins));known.addAll(custom);return NativeLogic.orderedKeys(saved,known.toArray(new String[0]));}
}
