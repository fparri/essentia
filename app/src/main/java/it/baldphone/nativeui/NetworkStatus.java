// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.content.*;
import android.net.*;
import android.telephony.*;
import android.os.Build;
/** Foreground status only. No location, internet or dangerous phone-state permission. */
final class NetworkStatus {
    private final MainActivity a;private TelephonyManager tm;private PhoneStateListener listener;private int signal=-1;
    NetworkStatus(MainActivity a){this.a=a;}
    void start(){stop();try{tm=a.getSystemService(TelephonyManager.class);if(tm==null)return;listener=new PhoneStateListener(){@Override public void onSignalStrengthsChanged(SignalStrength strength){signal=strength==null?-1:strength.getLevel();a.refreshNetwork();}};tm.listen(listener,PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);if(Build.VERSION.SDK_INT>=28){SignalStrength s=tm.getSignalStrength();if(s!=null)signal=s.getLevel();}}catch(RuntimeException ignored){signal=-1;}}
    void stop(){if(tm!=null&&listener!=null)try{tm.listen(listener,PhoneStateListener.LISTEN_NONE);}catch(RuntimeException ignored){}tm=null;listener=null;signal=-1;}
    int level(){return signal;}
    String compact(){String label=label();int i=label.indexOf(" · ");String net=i<0?label:label.substring(i+3);return net.equals(a.getString(R.string.ui_mobile_data_cd32d0))?a.getString(R.string.ui_mobile_b1d702):net;}
    String label(){String net=a.getString(R.string.ui_network_ddb12c);try{ConnectivityManager cm=a.getSystemService(ConnectivityManager.class);Network active=cm==null?null:cm.getActiveNetwork();NetworkCapabilities c=active==null?null:cm.getNetworkCapabilities(active);if(cm!=null&&active==null)net=a.getString(R.string.ui_offline_e01fa7);else if(c!=null){if(c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))net=a.getString(R.string.ui_wi_fi_780ff7);else if(c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))net=a.getString(R.string.ui_mobile_data_cd32d0);else if(c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))net=a.getString(R.string.ui_ethernet_23946c);else net=a.getString(R.string.ui_network_e82f8a);}}catch(RuntimeException ignored){}return (signal<0?a.getString(R.string.ui_signal_b005e4):a.getString(R.string.ui_signal_118fe6)+signal+"/4")+" · "+net;}
}
