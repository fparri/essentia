// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.telephony.*;
import android.os.Build;
/** Cellular status of the default voice SIM, independent of data transport. */
final class NetworkStatus {
    private final MainActivity a;private TelephonyManager tm;private PhoneStateListener listener;private Object callback;private int signal=-1, service=-1, sub=-999, voiceSub=-999;
    NetworkStatus(MainActivity a){this.a=a;}
    void start(){stop();try{tm=a.getSystemService(TelephonyManager.class);if(tm==null)return;voiceSub=SubscriptionManager.getDefaultVoiceSubscriptionId();sub=voiceSub;if(!SubscriptionManager.isValidSubscriptionId(sub))try{SubscriptionManager manager=a.getSystemService(SubscriptionManager.class);java.util.List<SubscriptionInfo> active=manager==null?null:manager.getActiveSubscriptionInfoList();if(active!=null&&!active.isEmpty())sub=active.get(0).getSubscriptionId();}catch(RuntimeException ignored){}if(SubscriptionManager.isValidSubscriptionId(sub))tm=tm.createForSubscriptionId(sub);if(Build.VERSION.SDK_INT>=28){SignalStrength s=tm.getSignalStrength();if(s!=null)signal=s.getLevel();}try{ServiceState state=tm.getServiceState();if(state!=null)service=state.getState();}catch(RuntimeException ignored){}if(Build.VERSION.SDK_INT>=31){try{callback=new Modern();tm.registerTelephonyCallback(a.getMainExecutor(),(TelephonyCallback)callback);return;}catch(RuntimeException ignored){callback=null;}}listener=new PhoneStateListener(){@Override public void onSignalStrengthsChanged(SignalStrength strength){signal=strength==null?-1:strength.getLevel();a.refreshNetwork();}@Override public void onServiceStateChanged(ServiceState state){service=state==null?-1:state.getState();a.refreshNetwork();}};try{tm.listen(listener,PhoneStateListener.LISTEN_SIGNAL_STRENGTHS|PhoneStateListener.LISTEN_SERVICE_STATE);}catch(RuntimeException ignored){tm.listen(listener,PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);}}catch(RuntimeException ignored){}}
    private final class Modern extends TelephonyCallback implements TelephonyCallback.SignalStrengthsListener,TelephonyCallback.ServiceStateListener {public void onSignalStrengthsChanged(SignalStrength s){signal=s==null?-1:s.getLevel();a.refreshNetwork();}public void onServiceStateChanged(ServiceState s){service=s==null?-1:s.getState();a.refreshNetwork();}}
    void stop(){if(tm!=null){if(listener!=null)try{tm.listen(listener,PhoneStateListener.LISTEN_NONE);}catch(RuntimeException ignored){}if(Build.VERSION.SDK_INT>=31&&callback!=null)try{tm.unregisterTelephonyCallback((TelephonyCallback)callback);}catch(RuntimeException ignored){}}tm=null;listener=null;callback=null;signal=-1;service=-1;}
    void ensureStarted(){if(tm==null)start();}
    void checkSubscription(){if(voiceSub!=SubscriptionManager.getDefaultVoiceSubscriptionId())start();}
    void poll(){if(voiceSub!=SubscriptionManager.getDefaultVoiceSubscriptionId()){start();return;}if(tm!=null&&Build.VERSION.SDK_INT>=28)try{SignalStrength s=tm.getSignalStrength();if(s!=null)signal=s.getLevel();}catch(RuntimeException ignored){}}
    int level(){return service==ServiceState.STATE_OUT_OF_SERVICE||service==ServiceState.STATE_POWER_OFF||service==ServiceState.STATE_EMERGENCY_ONLY?-2:signal;}
    String label(){return level()==-2?a.getString(R.string.ess_no_service):a.getString(R.string.ess_signal)+": "+(level()<0?"?":level()+"/4");}
}
