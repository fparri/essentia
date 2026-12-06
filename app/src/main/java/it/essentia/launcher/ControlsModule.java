// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.Manifest;
import android.content.*;
import android.hardware.camera2.*;
import android.media.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.*;

final class ControlsModule {
    private final MainActivity a;
    private boolean torch=false;
    private TextView batteryInfo;
    void refreshBattery(Intent b){if(batteryInfo!=null&&batteryInfo.isAttachedToWindow())batteryInfo.setText(a.batteryLabel(b));}
    private boolean brightnessAsked;private Integer pendingBrightness;
    ControlsModule(MainActivity activity){a=activity;}
    private CameraManager manager;private String flashId;private Button torchButton;private boolean available,pendingTorch;
    private final CameraManager.TorchCallback callback=new CameraManager.TorchCallback(){@Override public void onTorchModeChanged(String id,boolean enabled){if(manager!=null&&id.equals(flashId)){available=true;torch=enabled;refreshTorch();if(pendingTorch){pendingTorch=false;applyTorch();}}}@Override public void onTorchModeUnavailable(String id){if(manager!=null&&id.equals(flashId)){available=false;pendingTorch=false;refreshTorch();}}};
    private void refreshTorch(){if(torchButton!=null&&torchButton.isAttachedToWindow()){torchButton.setText(torch?a.getString(R.string.ui_turn_off_flashlight_1735ae):a.getString(R.string.ui_turn_on_flashlight_cd24e3));torchButton.setEnabled(available||a.checkSelfPermission(Manifest.permission.CAMERA)!=android.content.pm.PackageManager.PERMISSION_GRANTED);}}
    void connect(){if(manager!=null||a.checkSelfPermission(Manifest.permission.CAMERA)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;try{CameraManager cm=a.getSystemService(CameraManager.class);if(cm==null)return;String fallback=null,rear=null;for(String id:cm.getCameraIdList()){try{CameraCharacteristics c=cm.getCameraCharacteristics(id);if(!Boolean.TRUE.equals(c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE)))continue;if(fallback==null)fallback=id;if(Integer.valueOf(CameraCharacteristics.LENS_FACING_BACK).equals(c.get(CameraCharacteristics.LENS_FACING))){rear=id;break;}}catch(CameraAccessException|RuntimeException ignored){}}flashId=rear!=null?rear:fallback;if(flashId==null)return;manager=cm;cm.registerTorchCallback(callback,new android.os.Handler(android.os.Looper.getMainLooper()));}catch(CameraAccessException|RuntimeException ignored){manager=null;}}
    void disconnect(){if(manager!=null){try{manager.unregisterTorchCallback(callback);}catch(RuntimeException ignored){}manager=null;}available=false;pendingTorch=false;}
    void toggleTorch(){if(!a.getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_FLASH)){a.unavailable();return;}if(!a.permit(Manifest.permission.CAMERA,205))return;connect();if(manager==null){Toast.makeText(a,a.getString(R.string.ui_flashlight_unavailable_089310),Toast.LENGTH_SHORT).show();return;}if(!available){pendingTorch=true;new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{if(pendingTorch){pendingTorch=false;Toast.makeText(a,a.getString(R.string.ui_flashlight_unavailable_try_again_1d5d7d),Toast.LENGTH_SHORT).show();}},1500);return;}applyTorch();}
    private void applyTorch(){if(manager==null||!available)return;try{manager.setTorchMode(flashId,!torch);}catch(Exception e){a.unavailable();}}
    void dialTone(String key){int index="0123456789*#".indexOf(key);if(index<0)return;AudioManager audio=a.getSystemService(AudioManager.class);if(audio==null||audio.getRingerMode()!=AudioManager.RINGER_MODE_NORMAL)return;try{ToneGenerator t=new ToneGenerator(AudioManager.STREAM_DTMF,45);t.startTone(index,100);a.getWindow().getDecorView().postDelayed(t::release,180);}catch(RuntimeException ignored){}}
    boolean isRinging(){AudioManager am=a.getSystemService(AudioManager.class);return am==null||am.getRingerMode()==AudioManager.RINGER_MODE_NORMAL;}
    String ringerLabel(){AudioManager am=a.getSystemService(AudioManager.class);int mode=am==null?AudioManager.RINGER_MODE_NORMAL:am.getRingerMode();return mode==AudioManager.RINGER_MODE_SILENT?a.getString(R.string.ui_silent_9e59d6):mode==AudioManager.RINGER_MODE_VIBRATE?a.getString(R.string.ui_vibration_5f261d):a.getString(R.string.ui_ringtone_on_3fed78);}
    void cycleRinger(){
        try{
            AudioManager am=a.getSystemService(AudioManager.class);if(am==null){a.unavailable();return;}
            int next=RingerCycle.next(am.getRingerMode());am.setRingerMode(next);
            if(am.getRingerMode()!=next){a.unavailable();return;}
            Toast.makeText(a,ringerLabel(),Toast.LENGTH_SHORT).show();
            if("home".equals(a.screen))a.refreshAudio();else show();
        }catch(SecurityException e){a.dialog().setTitle(a.getString(R.string.ui_change_not_allowed_2c57aa)).setMessage(a.getString(R.string.ui_android_may_require_do_not_disturb_access_15e511)).setNegativeButton(a.getString(R.string.ui_close_a3be8a),null).setPositiveButton(a.getString(R.string.ui_sound_settings_14ca65),(dd,ww)->a.external(new Intent(Settings.ACTION_SOUND_SETTINGS))).show();}
        catch(RuntimeException e){a.unavailable();}
    }
    void show(){brightnessAsked=false;pendingBrightness=null;a.start("controls",a.getString(R.string.ui_quick_controls_68ffef));batteryInfo=a.text(a.batteryLabel(),16,a.muted,false);a.add(a.body,batteryInfo,14);LinearLayout connections=a.horizontal();Button wifi=a.button(a.getString(R.string.ui_wi_fi_780ff7),a.surface,a.ink,()->a.external(new Intent(Build.VERSION.SDK_INT>=29?Settings.Panel.ACTION_WIFI:Settings.ACTION_WIFI_SETTINGS)));Button bt=a.button(a.getString(R.string.ui_bluetooth_c3b414),a.surface,a.ink,()->a.external(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));a.styleHomeTile(wifi,(a.highContrast()||a.classicIcons())?ColorfulArt.icon(a,R.drawable.ic_wifi,a.ink):a.getDrawable(R.drawable.art_wifi).mutate());a.styleHomeTile(bt,(a.highContrast()||a.classicIcons())?ColorfulArt.icon(a,R.drawable.ic_bluetooth,a.ink):a.getDrawable(R.drawable.art_bluetooth).mutate());a.addNav(connections,wifi,0);a.addNav(connections,bt,8);a.add(a.body,connections,10);a.action(ringerLabel(),this::cycleRinger);a.heading(a.getString(R.string.ui_brightness_bcb582));if(!Settings.System.canWrite(a)){a.info(a.getString(R.string.ui_this_changes_brightness_only_in_essentia_t_5dafc4));}
        int current=Settings.System.getInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,128);slider(current,255,n->brightness(Math.max(10,n)),this::requestBrightness);
        a.action(a.getString(R.string.ui_automatic_brightness_11b580),()->{brightness(-1);requestBrightness();});
        AudioManager am=a.getSystemService(AudioManager.class);if(am==null)return;volume(am,a.getString(R.string.ui_media_82dabd),AudioManager.STREAM_MUSIC);volume(am,a.getString(R.string.ui_ringtone_13951e),AudioManager.STREAM_RING);volume(am,a.getString(R.string.ui_alarms_2d4937),AudioManager.STREAM_ALARM);}
    private void brightness(int value){WindowManager.LayoutParams p=a.getWindow().getAttributes();p.screenBrightness=value<0?-1:value/255f;a.getWindow().setAttributes(p);if(Settings.System.canWrite(a)){pendingBrightness=null;try{Settings.System.putInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,value<0?Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC:Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);if(value>=0)Settings.System.putInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,value);}catch(RuntimeException ignored){}}else pendingBrightness=value;}
    private void requestBrightness(){if(pendingBrightness!=null&&!brightnessAsked&&!Settings.System.canWrite(a)){brightnessAsked=true;a.external(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+a.getPackageName())));}}
    void resumeBrightness(){if(pendingBrightness!=null&&Settings.System.canWrite(a))brightness(pendingBrightness);}
    private void volume(AudioManager am,String name,int stream){a.heading(name);slider(am.getStreamVolume(stream),am.getStreamMaxVolume(stream),n->{try{am.setStreamVolume(stream,n,0);}catch(RuntimeException e){Toast.makeText(a,a.getString(R.string.ui_adjustment_not_allowed_9523c7),Toast.LENGTH_SHORT).show();}});}
    interface Change{void set(int n);}
    private void slider(int value,int max,Change change){slider(value,max,change,()->{});}
    private void slider(int value,int max,Change change,Runnable finished){if(a.prefs.getInt("hold_ms",0)>0){int[] current={value};LinearLayout row=a.horizontal();TextView label=a.text(a.getString(R.string.ess_number_ratio,value,max),18,a.ink,true);label.setGravity(android.view.Gravity.CENTER);int step=Math.max(1,max/10);a.addNav(row,a.button("−",a.surface,a.ink,()->{current[0]=Math.max(0,current[0]-step);change.set(current[0]);label.setText(a.getString(R.string.ess_number_ratio,current[0],max));finished.run();}),0);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));a.addNav(row,a.button("+",a.surface,a.ink,()->{current[0]=Math.min(max,current[0]+step);change.set(current[0]);label.setText(a.getString(R.string.ess_number_ratio,current[0],max));finished.run();}),0);a.add(a.body,row,8);return;}SeekBar bar=new SeekBar(a);bar.setMax(max);bar.setProgress(value);bar.setMinimumHeight(a.dp(60));bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){private boolean tracking;public void onProgressChanged(SeekBar b,int n,boolean user){if(user){change.set(n);if(!tracking)finished.run();}}public void onStartTrackingTouch(SeekBar b){tracking=true;}public void onStopTrackingTouch(SeekBar b){tracking=false;finished.run();}});a.add(a.body,bar,12);}
}
