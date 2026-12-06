// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.hardware.*;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.Toast;
/** Foreground only; never blocks the system or the emergency screen. */
final class TouchGuard implements SensorEventListener {
    private final MainActivity a; private SensorManager manager; private boolean near,blocked;
    private long until;private Toast feedback; private final NeoLogic.TouchWindow taps=new NeoLogic.TouchWindow();
    TouchGuard(MainActivity a){this.a=a;}
    void start(){stop();if(!a.prefs.getBoolean("touch_guard",false))return;manager=a.getSystemService(SensorManager.class);if(manager==null)return;Sensor sensor=manager.getDefaultSensor(Sensor.TYPE_PROXIMITY);if(sensor!=null)manager.registerListener(this,sensor,SensorManager.SENSOR_DELAY_NORMAL);}
    void stop(){clearFeedback();if(manager!=null)manager.unregisterListener(this);manager=null;near=false;blocked=false;until=0;taps.reset();}
    public void onSensorChanged(SensorEvent e){near=e.values[0]<e.sensor.getMaximumRange();if(!near){until=0;taps.reset();clearFeedback();}}
    private void clearFeedback(){if(feedback!=null){feedback.cancel();feedback=null;}}
    public void onAccuracyChanged(Sensor s,int accuracy){}
    boolean consume(MotionEvent e){if(!a.prefs.getBoolean("touch_guard",false)||!"home".equals(a.screen)){blocked=false;clearFeedback();return false;}int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){long now=SystemClock.elapsedRealtime();blocked=near&&(now<until||taps.record(now));if(blocked&&now>=until){until=now+2000;HoldPress.cancelAll();clearFeedback();feedback=Toast.makeText(a,a.getString(R.string.ui_uncover_the_top_of_the_screen_and_try_agai_cfa4ef),Toast.LENGTH_LONG);feedback.show();if(android.os.Build.VERSION.SDK_INT>=30&&a.prefs.getBoolean("haptic",true))a.getWindow().getDecorView().performHapticFeedback(android.view.HapticFeedbackConstants.REJECT);}}boolean result=blocked;if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)blocked=false;return result;}
}
