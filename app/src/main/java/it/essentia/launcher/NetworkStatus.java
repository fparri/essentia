// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.*;
import java.util.List;

/** Cellular status of the default voice SIM, independent of data transport. */
final class NetworkStatus {
    private final MainActivity a;
    private TelephonyManager tm;
    private PhoneStateListener listener;
    private Object callback;
    private int signal=-1, service=-1, voiceSub=-999;

    NetworkStatus(MainActivity a){this.a=a;}

    private static boolean validSubscription(int id){
        return Build.VERSION.SDK_INT>=29 ? SubscriptionManager.isValidSubscriptionId(id) : id>=0;
    }

    boolean supported(){return a.getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY);}

    void start(){
        stop();
        // Never prompt here: the user can request access from the signal indicator.
        if(!supported())return;
        if(a.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED)return;
        try{
            tm=a.getSystemService(TelephonyManager.class);
            if(tm==null)return;
            voiceSub=SubscriptionManager.getDefaultVoiceSubscriptionId();
            int sub=voiceSub;
            if(!validSubscription(sub)){
                try{
                    SubscriptionManager manager=a.getSystemService(SubscriptionManager.class);
                    List<SubscriptionInfo> active=manager==null?null:manager.getActiveSubscriptionInfoList();
                    if(active!=null&&!active.isEmpty())sub=active.get(0).getSubscriptionId();
                }catch(SecurityException ignored){}catch(RuntimeException ignored){}
            }
            if(validSubscription(sub))tm=tm.createForSubscriptionId(sub);
            else {service=ServiceState.STATE_OUT_OF_SERVICE;return;}
            if(Build.VERSION.SDK_INT>=28){
                SignalStrength s=tm.getSignalStrength();
                if(s!=null)signal=s.getLevel();
            }
            // Service state arrives via listeners. Do not query location-gated getServiceState().
            if(Build.VERSION.SDK_INT>=31){
                try{
                    callback=new Modern();
                    tm.registerTelephonyCallback(a.getMainExecutor(),(TelephonyCallback)callback);
                    return;
                }catch(SecurityException ignored){callback=null;}catch(RuntimeException ignored){callback=null;}
            }
            listener=new PhoneStateListener(){
                @Override public void onSignalStrengthsChanged(SignalStrength strength){signal=strength==null?-1:strength.getLevel();a.refreshNetwork();}
                @Override public void onServiceStateChanged(ServiceState state){service=state==null?-1:state.getState();a.refreshNetwork();}
            };
            try{
                tm.listen(listener,PhoneStateListener.LISTEN_SIGNAL_STRENGTHS|PhoneStateListener.LISTEN_SERVICE_STATE);
            }catch(SecurityException denied){
                tm.listen(listener,PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
            }catch(RuntimeException unavailable){
                tm.listen(listener,PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
            }
        }catch(SecurityException denied){stop();}catch(RuntimeException unavailable){stop();}
    }

    // Instantiated only inside the SDK >= 31 branch in start().
    @android.annotation.TargetApi(31)
    private final class Modern extends TelephonyCallback implements TelephonyCallback.SignalStrengthsListener,TelephonyCallback.ServiceStateListener {
        public void onSignalStrengthsChanged(SignalStrength s){signal=s==null?-1:s.getLevel();a.refreshNetwork();}
        public void onServiceStateChanged(ServiceState s){service=s==null?-1:s.getState();a.refreshNetwork();}
    }

    void stop(){
        if(tm!=null){
            if(listener!=null)try{tm.listen(listener,PhoneStateListener.LISTEN_NONE);}catch(SecurityException ignored){}catch(RuntimeException ignored){}
            if(Build.VERSION.SDK_INT>=31&&callback!=null)try{tm.unregisterTelephonyCallback((TelephonyCallback)callback);}catch(SecurityException ignored){}catch(RuntimeException ignored){}
        }
        tm=null;listener=null;callback=null;signal=-1;service=-1;
    }
    void ensureStarted(){if(a.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED){stop();return;}if(tm==null)start();}
    void checkSubscription(){
        if(tm==null)return;
        if(a.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED){stop();a.refreshNetwork();return;}
        try{if(voiceSub!=SubscriptionManager.getDefaultVoiceSubscriptionId())start();}
        catch(RuntimeException ignored){stop();}
    }
    int level(){return service==ServiceState.STATE_OUT_OF_SERVICE||service==ServiceState.STATE_POWER_OFF||service==ServiceState.STATE_EMERGENCY_ONLY?-2:signal;}
    String label(){return level()==-2?a.getString(R.string.ess_no_service):a.getString(R.string.ess_signal)+": "+(level()<0?"?":level()+"/4");}
}
