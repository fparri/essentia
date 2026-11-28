// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.hardware.*;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.Toast;
/** Foreground only; never blocks the system or the emergency screen. */
final class TouchGuard implements SensorEventListener {
    private final MainActivity a; private SensorManager manager; private boolean near,blocked;
    private long until; private final NeoLogic.TouchWindow taps=new NeoLogic.TouchWindow();
    TouchGuard(MainActivity a){this.a=a;}
    void start(){stop();if(!a.prefs.getBoolean("touch_guard",false))return;manager=a.getSystemService(SensorManager.class);if(manager==null)return;Sensor sensor=manager.getDefaultSensor(Sensor.TYPE_PROXIMITY);if(sensor!=null)manager.registerListener(this,sensor,SensorManager.SENSOR_DELAY_NORMAL);}
    void stop(){if(manager!=null)manager.unregisterListener(this);manager=null;near=false;blocked=false;until=0;taps.reset();}
    public void onSensorChanged(SensorEvent e){near=e.values[0]<e.sensor.getMaximumRange();if(!near){until=0;taps.reset();}}
    public void onAccuracyChanged(Sensor s,int accuracy){}
    boolean consume(MotionEvent e){if(!a.prefs.getBoolean("touch_guard",false)||!"home".equals(a.screen)){blocked=false;return false;}int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){long now=SystemClock.elapsedRealtime();blocked=near&&(now<until||taps.record(now));if(blocked&&now>=until){until=now+2000;Toast.makeText(a,a.getString(R.string.ui_uncover_the_top_of_the_screen_and_try_agai_cfa4ef),Toast.LENGTH_SHORT).show();}}boolean result=blocked;if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)blocked=false;return result;}
}
