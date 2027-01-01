// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.Manifest;
import android.app.NotificationManager;
import android.os.Vibrator;
import android.content.*;
import android.hardware.camera2.*;
import android.media.*;
import android.net.Uri;
import android.os.Build;
import android.os.BatteryManager;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;

final class ControlsModule {
    private final MainActivity a;
    private boolean torch=false;
    private TextView batteryInfo;
    private long batteryRequest;
    void refreshBattery(Intent b){
        if(batteryInfo==null)return;
        String label=a.batteryLabel(b);batteryInfo.setText(label);long request=++batteryRequest;
        if(b==null||Build.VERSION.SDK_INT<28||b.getIntExtra(BatteryManager.EXTRA_STATUS,0)!=BatteryManager.BATTERY_STATUS_CHARGING)return;
        a.loadRead("battery-estimate",a::batteryEstimate,ms->{if(a.isResumed()&&request==batteryRequest&&batteryInfo!=null&&batteryInfo.isAttachedToWindow())batteryInfo.setText(a.batteryEstimateLabel(label,ms));});
    }
    private boolean brightnessAsked;private Integer pendingBrightness;
    private Button ringerButton;
    private final java.util.List<Runnable> valueReaders=new java.util.ArrayList<>();
    ControlsModule(MainActivity activity){a=activity;}
    private CameraManager manager;private String flashId;private boolean available,waitingInitial;
    private Boolean requestedTorch;
    private final android.os.Handler torchHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable torchTimeout=this::onTorchTimeout;
    private void onTorchTimeout(){if(waitingInitial||requestedTorch!=null){waitingInitial=false;requestedTorch=null;a.unavailable();}}
    private void clearTorchRequest(){waitingInitial=false;requestedTorch=null;torchHandler.removeCallbacks(torchTimeout);}
    private void armTorchTimeout(){torchHandler.removeCallbacks(torchTimeout);torchHandler.postDelayed(torchTimeout,1500);}
    private final CameraManager.TorchCallback callback=new CameraManager.TorchCallback(){
        @Override public void onTorchModeChanged(String id,boolean enabled){if(manager!=null&&id.equals(flashId)){available=true;torch=enabled;if(waitingInitial){clearTorchRequest();applyTorch();}else if(requestedTorch!=null&&requestedTorch==enabled)clearTorchRequest();}}
        @Override public void onTorchModeUnavailable(String id){if(manager!=null&&id.equals(flashId)){available=false;boolean pending=waitingInitial||requestedTorch!=null;clearTorchRequest();if(pending)a.unavailable();}}
    };
    void connect(){if(manager!=null||a.checkSelfPermission(Manifest.permission.CAMERA)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;try{CameraManager cm=a.getSystemService(CameraManager.class);if(cm==null)return;String fallback=null,rear=null;for(String id:cm.getCameraIdList()){try{CameraCharacteristics c=cm.getCameraCharacteristics(id);if(!Boolean.TRUE.equals(c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE)))continue;if(fallback==null)fallback=id;if(Integer.valueOf(CameraCharacteristics.LENS_FACING_BACK).equals(c.get(CameraCharacteristics.LENS_FACING))){rear=id;break;}}catch(CameraAccessException|RuntimeException ignored){}}flashId=rear!=null?rear:fallback;if(flashId==null)return;manager=cm;cm.registerTorchCallback(callback,new android.os.Handler(android.os.Looper.getMainLooper()));}catch(CameraAccessException|RuntimeException ignored){manager=null;}}
    void disconnect(){batteryRequest++;clearTorchRequest();if(manager!=null){try{manager.unregisterTorchCallback(callback);}catch(RuntimeException ignored){}manager=null;}available=false;}
    void toggleTorch(){if(!a.getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_FLASH)){a.unavailable();return;}if(!a.permit(Manifest.permission.CAMERA,205))return;connect();if(manager==null){Toast.makeText(a,a.getString(R.string.ui_flashlight_unavailable_089310),Toast.LENGTH_SHORT).show();return;}if(waitingInitial||requestedTorch!=null)return;if(!available){waitingInitial=true;armTorchTimeout();return;}applyTorch();}
    private void applyTorch(){if(manager==null||!available)return;requestedTorch=!torch;armTorchTimeout();try{manager.setTorchMode(flashId,requestedTorch);}catch(CameraAccessException|RuntimeException e){clearTorchRequest();a.unavailable();}}
    private TextToSpeech speech;
    private final DialSpeechState speechState = new DialSpeechState();
    private final android.os.Handler speechHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable speechTimeout = this::onSpeechTimeout;
    private long utteranceId;

    private boolean voiceAllowed() {
        if (!a.isResumed() || !"phone".equals(a.screen) ||
                !a.prefs.getBoolean("dial_sound", true) || !a.prefs.getBoolean("dial_voice", false)) return false;
        AudioManager audio = a.getSystemService(AudioManager.class);
        android.view.accessibility.AccessibilityManager access =
                a.getSystemService(android.view.accessibility.AccessibilityManager.class);
        return audio != null && audio.getRingerMode() == AudioManager.RINGER_MODE_NORMAL &&
                (access == null || !access.isTouchExplorationEnabled());
    }

    void prepareDialSpeech() {
        if (!voiceAllowed() || speechState.phase() != DialSpeechState.Phase.IDLE) return;
        final int generation = speechState.begin();
        try {
            // Always post: a failed OnInit can run before the constructor returns.
            speech = new TextToSpeech(a, status ->
                    speechHandler.post(() -> onSpeechInitialized(generation, status)));
            speechHandler.postDelayed(speechTimeout, 5000);
        } catch (RuntimeException ignored) {
            failSpeech(null);
        }
    }

    private void onSpeechInitialized(int generation, int status) {
        if (!speechState.isInitializing(generation)) return;
        speechHandler.removeCallbacks(speechTimeout);
        if (!voiceAllowed()) { stopSpeech(); return; }
        boolean ready = false;
        if (status == TextToSpeech.SUCCESS && speech != null) {
            try {
                ready = selectOfflineVoice();
            } catch (RuntimeException ignored) { }
        }
        speechState.complete(generation, ready);
        if (!ready) { failSpeech(null); return; }
        String digit;
        while ((digit = speechState.poll()) != null) {
            if (!voiceAllowed()) { stopSpeech(); return; }
            if (!speakDigit(digit)) { failSpeech(digit); return; }
        }
    }

    private static boolean usableVoice(Voice voice, java.util.Locale locale) {
        if (voice == null || voice.isNetworkConnectionRequired() ||
                !voice.getLocale().getLanguage().equals(locale.getLanguage())) return false;
        java.util.Set<String> features = voice.getFeatures();
        return features == null || !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED);
    }

    private boolean selectOfflineVoice() {
        java.util.Locale locale = a.locale();
        Voice current = speech.getVoice();
        if (usableVoice(current, locale)) return true;
        // Don't call setLanguage on an unavailable voice: Android may start a data download.
        java.util.Set<Voice> voices = speech.getVoices();
        Voice best = null;
        if (voices != null) for (Voice voice : voices) {
            if (!usableVoice(voice, locale)) continue;
            boolean exact = locale.equals(voice.getLocale());
            boolean bestExact = best != null && locale.equals(best.getLocale());
            if (best == null || (exact && !bestExact) ||
                    (exact == bestExact && voice.getName().compareTo(best.getName()) < 0)) best = voice;
        }
        return best != null && speech.setVoice(best) == TextToSpeech.SUCCESS &&
                usableVoice(speech.getVoice(), locale);
    }

    private void onSpeechTimeout() {
        if (speechState.phase() != DialSpeechState.Phase.INITIALIZING) return;
        if (voiceAllowed()) failSpeech(null); else stopSpeech();
    }

    private boolean speakDigit(String digit) {
        try {
            // Do not flush an initial digit when another digit arrives quickly.
            return speech != null && speech.speak(digit, TextToSpeech.QUEUE_ADD, null,
                    "digit-" + (++utteranceId)) == TextToSpeech.SUCCESS;
        } catch (RuntimeException ignored) { return false; }
    }

    private void releaseSpeech() {
        speechHandler.removeCallbacks(speechTimeout);
        TextToSpeech old = speech;
        speech = null;
        if (old != null) {
            try { old.stop(); } catch (RuntimeException ignored) { }
            try { old.shutdown(); } catch (RuntimeException ignored) { }
        }
    }

    private void failSpeech(String digit) {
        String fallback = speechState.fail(digit);
        releaseSpeech();
        if (fallback != null && voiceAllowed()) dialTone(fallback);
    }

    void stopSpeech() {
        speechState.reset();
        releaseSpeech();
    }

    void dialFeedback(String key) {
        if (!a.prefs.getBoolean("dial_sound", true)) { stopSpeech(); return; }
        if (!a.prefs.getBoolean("dial_voice", false)) { stopSpeech(); dialTone(key); return; }
        if (!voiceAllowed()) { stopSpeech(); return; }
        if (key.length() != 1 || !"0123456789".contains(key)) { dialTone(key); return; }
        prepareDialSpeech();
        switch (speechState.phase()) {
            case INITIALIZING: speechState.enqueue(key); break;
            case READY: if (!speakDigit(key)) failSpeech(key); break;
            case FAILED: dialTone(key); break;
            default: break;
        }
    }
    void dialTone(String key){int index="0123456789*#".indexOf(key);if(index<0)return;AudioManager audio=a.getSystemService(AudioManager.class);if(audio==null||audio.getRingerMode()!=AudioManager.RINGER_MODE_NORMAL)return;try{ToneGenerator t=new ToneGenerator(AudioManager.STREAM_DTMF,45);t.startTone(index,100);a.getWindow().getDecorView().postDelayed(t::release,180);}catch(RuntimeException ignored){}}
    int ringerMode(){AudioManager am=a.getSystemService(AudioManager.class);return am==null?AudioManager.RINGER_MODE_NORMAL:am.getRingerMode();}
    String ringerLabel(){return ringerLabel(ringerMode());}
    String ringerLabel(int mode){
        return a.getString(mode==AudioManager.RINGER_MODE_SILENT?R.string.ui_silent_9e59d6:
                mode==AudioManager.RINGER_MODE_VIBRATE?R.string.ui_vibration_5f261d:R.string.ui_ringtone_on_3fed78);
    }
    private boolean hasVibrator(){
        Vibrator vibrator=a.getSystemService(Vibrator.class);
        return vibrator!=null&&vibrator.hasVibrator();
    }
    private boolean hasPolicyAccess(){
        NotificationManager nm=a.getSystemService(NotificationManager.class);
        return nm!=null&&nm.isNotificationPolicyAccessGranted();
    }
    void cycleRinger(){
        try{
            AudioManager am=a.getSystemService(AudioManager.class);
            if(am==null||am.isVolumeFixed()){a.unavailable();return;}
            requestRinger(am,RingerCycle.next(am.getRingerMode(),hasVibrator()),true);
        }catch(RuntimeException e){a.unavailable();}
    }
    private final android.os.Handler audioHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private boolean watchingAudio;
    private final Runnable audioRefresh=this::runAudioRefresh;
    private void runAudioRefresh(){if(a.isResumed())refreshAudioState();}
    private final android.database.ContentObserver audioObserver=new android.database.ContentObserver(audioHandler){
        @Override public void onChange(boolean self,Uri uri){scheduleAudioRefresh();}
    };
    void scheduleAudioRefresh(){
        if(!a.isResumed()||!("controls".equals(a.screen)||"home".equals(a.screen)))return;
        audioHandler.removeCallbacks(audioRefresh);audioHandler.postDelayed(audioRefresh,150);
    }
    void startAudioWatch(){
        if(!a.isResumed()||!"controls".equals(a.screen)){stopAudioWatch();return;}
        if(watchingAudio)return;
        try{a.getContentResolver().registerContentObserver(Settings.System.CONTENT_URI,true,audioObserver);watchingAudio=true;}catch(RuntimeException ignored){}
    }
    void stopAudioWatch(){
        audioHandler.removeCallbacks(audioRefresh);
        if(watchingAudio){try{a.getContentResolver().unregisterContentObserver(audioObserver);}catch(RuntimeException ignored){}watchingAudio=false;}
    }
    private void refreshAudioState(){
        if("home".equals(a.screen))a.refreshAudio();
        else refreshValues();
    }
    private void requestRinger(AudioManager am,int requested,boolean offerAlternative){
        try{
            if(am.isVolumeFixed()){a.unavailable();return;}
            if(am.getRingerMode()!=requested){
                // Named framework constants also satisfy AudioManager's IntDef contract.
                switch(requested){
                    case AudioManager.RINGER_MODE_SILENT:am.setRingerMode(AudioManager.RINGER_MODE_SILENT);break;
                    case AudioManager.RINGER_MODE_VIBRATE:am.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);break;
                    case AudioManager.RINGER_MODE_NORMAL:am.setRingerMode(AudioManager.RINGER_MODE_NORMAL);break;
                    default:return;
                }
            }
        }catch(SecurityException denied){
            // Android can reject a transition affecting Do Not Disturb. Never bypass it.
        }catch(RuntimeException e){a.unavailable();return;}
        int actual=am.getRingerMode();
        refreshAudioState();scheduleAudioRefresh();
        if(actual==requested){
            Toast.makeText(a,ringerLabel(actual),Toast.LENGTH_SHORT).show();
        }else{
            showRingerRecovery(am,actual,requested,offerAlternative);
        }
    }
    private void showRingerRecovery(AudioManager am,int actual,int requested,boolean offerAlternative){
        if(a.isFinishing()||a.isDestroyed())return;
        if(hasPolicyAccess()){
            // Access is not a guarantee: OEM, fixed-volume or other policy can still refuse.
            a.dialog().setTitle(R.string.ui_change_not_allowed_2c57aa)
                    .setNegativeButton(R.string.ui_close_a3be8a,null)
                    .setPositiveButton(R.string.ui_sound_settings_14ca65,(d,w)->openSoundSettings()).show();
            return;
        }
        int alternative=offerAlternative?RingerCycle.alternative(actual,requested,hasVibrator()):-1;
        LinearLayout panel=a.vertical();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),0);
        android.app.AlertDialog dialog=a.dialog().setTitle(ringerLabel(requested)).setView(panel)
                .setNegativeButton(R.string.ui_close_a3be8a,null).create();
        addChoice(panel,a.getString(R.string.ess_dnd_access),R.drawable.ic_shield,()->{
            dialog.dismiss();
            if(!a.launch(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)))openSoundSettings();
        });
        if(alternative>=0){
            int altIcon=alternative==AudioManager.RINGER_MODE_SILENT?R.drawable.ic_silent:alternative==AudioManager.RINGER_MODE_VIBRATE?R.drawable.ic_vibrate:R.drawable.ic_sound;
            addChoice(panel,ringerLabel(alternative),altIcon,()->{
                dialog.dismiss();
                try{requestRinger(am,alternative,false);}catch(RuntimeException e){a.unavailable();}
            });
        }
        addChoice(panel,a.getString(R.string.ui_sound_settings_14ca65),R.drawable.ic_sliders,()->{
            dialog.dismiss();
            openSoundSettings();
        });
        // Explicit choice: never turn sound on automatically after a rejected silent request.
        dialog.show();
    }
    private void addChoice(LinearLayout panel,String label,int icon,Runnable action){
        Button b=a.button(label,a.surface,a.ink,action);
        b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        b.setPadding(a.dp(14),a.dp(10),a.dp(14),a.dp(10));
        b.setCompoundDrawablePadding(a.dp(12));
        a.design.icon(b,icon,a.ink);
        a.add(panel,b,8);
    }
    private void openSoundSettings(){a.external(new Intent(Settings.ACTION_SOUND_SETTINGS));}
    void leaveScreen(){batteryRequest++;disconnect();valueReaders.clear();batteryInfo=null;ringerButton=null;}
    void show(){
        brightnessAsked=false;pendingBrightness=null;valueReaders.clear();
        a.start("controls",a.getString(R.string.ui_quick_controls_68ffef));
        batteryInfo=a.text("",Typography.LABEL,a.ink,true);
        batteryInfo.setPadding(a.dp(16),a.dp(12),a.dp(16),a.dp(12));
        batteryInfo.setBackground(a.design.shape(a.surface,a.highContrast()?a.line:0,16));
        a.add(a.body,batteryInfo,12);
        refreshBattery(a.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));
        LinearLayout connections=a.horizontal();
        if(a.getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_WIFI)){
            Button wifi=a.button(R.string.ui_wi_fi_780ff7,a.surface,a.ink,()->a.external(new Intent(Build.VERSION.SDK_INT>=29?Settings.Panel.ACTION_WIFI:Settings.ACTION_WIFI_SETTINGS)));
            a.addNav(connections,wifi,0);
        }
        if(a.getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_BLUETOOTH)){
            Button bluetooth=a.button(R.string.ui_bluetooth_c3b414,a.surface,a.ink,()->a.external(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
            a.addNav(connections,bluetooth,connections.getChildCount()==0?0:8);
        }
        if(connections.getChildCount()>0)a.add(a.body,connections,12);
        AudioManager am=a.getSystemService(AudioManager.class);
        ringerButton=null;
        if(am!=null&&!am.isVolumeFixed()){
            ringerButton=a.button(ringerLabel(),a.surface,a.ink,this::cycleRinger);
            a.add(a.body,ringerButton,12);refreshRinger();
        }
        a.heading(a.getString(R.string.ui_brightness_bcb582));
        TextView localOnly=a.text(a.getString(R.string.ui_this_changes_brightness_only_in_essentia_t_5dafc4),Typography.SECONDARY,a.muted,false);a.add(a.body,localOnly,8);valueReaders.add(()->localOnly.setVisibility(Settings.System.canWrite(a)?android.view.View.GONE:android.view.View.VISIBLE));
        slider(a.getString(R.string.ui_brightness_bcb582),255,this::currentBrightness,n->previewBrightness(Math.max(10,n)),this::finishBrightness);
        Button automatic=a.button(R.string.ui_automatic_brightness_11b580,a.surface,a.ink,()->{previewBrightness(-1);finishBrightness();refreshValues();});
        a.add(a.body,automatic,12);
        valueReaders.add(()->{
            boolean auto=pendingBrightness!=null?pendingBrightness<0:Settings.System.getInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,0)==Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC;
            automatic.setText((auto?"✓  ":"")+a.getString(R.string.ui_automatic_brightness_11b580));
            automatic.setSelected(auto);
        });
        if(am!=null&&!am.isVolumeFixed()){
            volume(am,a.getString(R.string.ui_media_82dabd),AudioManager.STREAM_MUSIC);
            volume(am,a.getString(R.string.ui_ringtone_13951e),AudioManager.STREAM_RING);
            volume(am,a.getString(R.string.ui_alarms_2d4937),AudioManager.STREAM_ALARM);
        }
        refreshValues();
    }
    private void refreshRinger(){
        if(ringerButton==null)return;
        int mode=ringerMode();
        ringerButton.setText(ringerLabel(mode));
        a.design.icon(ringerButton,mode==AudioManager.RINGER_MODE_SILENT?R.drawable.ic_silent:mode==AudioManager.RINGER_MODE_VIBRATE?R.drawable.ic_vibrate:R.drawable.ic_sound,a.ink);
    }
    void refreshValues(){
        if(!"controls".equals(a.screen))return;
        try{refreshRinger();}catch(RuntimeException ignored){}
        for(Runnable reader:valueReaders)try{reader.run();}catch(RuntimeException ignored){}
    }
    private int currentBrightness(){
        float value=a.getWindow().getAttributes().screenBrightness;
        return value>=0?Math.round(value*255):Settings.System.getInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,128);
    }
    private void previewBrightness(int value){
        WindowManager.LayoutParams p=a.getWindow().getAttributes();p.screenBrightness=value<0?-1:value/255f;a.getWindow().setAttributes(p);
        pendingBrightness=value;
    }
    private void finishBrightness(){
        if(pendingBrightness==null)return;
        if(Settings.System.canWrite(a)){
            int value=pendingBrightness;
            try{
                boolean ok=Settings.System.putInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,value<0?Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC:Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
                if(ok&&value>=0)ok=Settings.System.putInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,value);
                if(ok)pendingBrightness=null;else a.unavailable();
            }catch(RuntimeException e){a.unavailable();}
        }else if(!brightnessAsked){brightnessAsked=true;a.external(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+a.getPackageName())));}
    }
    void resumeBrightness(){if(pendingBrightness!=null&&Settings.System.canWrite(a))finishBrightness();}
    private void volume(AudioManager am,String name,int stream){
        int max=am.getStreamMaxVolume(stream);if(max<=0)return;
        a.heading(name);
        slider(name,max,()->am.getStreamVolume(stream),n->{try{am.setStreamVolume(stream,n,0);}catch(RuntimeException e){Toast.makeText(a,a.getString(R.string.ui_adjustment_not_allowed_9523c7),Toast.LENGTH_SHORT).show();}},()->{});
    }
    interface Change{void set(int n);}
    private void slider(String name,int max,java.util.function.IntSupplier read,Change change,Runnable finished){
        LinearLayout panel=a.vertical();panel.setPadding(a.dp(12),a.dp(8),a.dp(12),a.dp(8));panel.setBackground(a.design.shape(a.surface,a.highContrast()?a.line:0,16));
        TextView label=a.text("",Typography.LABEL,a.ink,true);label.setGravity(android.view.Gravity.CENTER);
        java.text.NumberFormat percent=java.text.NumberFormat.getPercentInstance(a.locale());
        java.util.function.IntConsumer show=n->label.setText(percent.format(Math.max(0,Math.min(max,n))/(double)max));
        int value=Math.max(0,Math.min(max,read.getAsInt()));show.accept(value);
        if(a.prefs.getInt("hold_ms",0)>0){
            LinearLayout row=a.horizontal();int step=Math.max(1,max/10);
            Button minus=a.button("−",a.surface,a.ink,()->{change.set(Math.max(0,read.getAsInt()-step));finished.run();refreshValues();scheduleAudioRefresh();});
            minus.setContentDescription(name+" −");a.addNav(row,minus,0);
            label.setMinHeight(a.dp(48));label.setGravity(android.view.Gravity.CENTER);
            LinearLayout.LayoutParams valueParams=new LinearLayout.LayoutParams(0,-2,1);valueParams.setMarginStart(a.dp(8));row.addView(label,valueParams);
            Button plus=a.button("+",a.surface,a.ink,()->{change.set(Math.min(max,read.getAsInt()+step));finished.run();refreshValues();scheduleAudioRefresh();});
            plus.setContentDescription(name+" +");a.addNav(row,plus,8);
            a.add(panel,row,0);valueReaders.add(()->show.accept(read.getAsInt()));
        }else{
            a.add(panel,label,0);
            SeekBar bar=new SeekBar(a);bar.setContentDescription(name);bar.setMax(max);bar.setProgress(value);bar.setMinimumHeight(a.dp(60));
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(a.accent));bar.setThumbTintList(android.content.res.ColorStateList.valueOf(a.accent));
            boolean[] tracking={false};
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(SeekBar b,int n,boolean user){if(user){change.set(n);show.accept(read.getAsInt());if(!tracking[0]){finished.run();b.post(()->refreshValues());scheduleAudioRefresh();}}}
                public void onStartTrackingTouch(SeekBar b){tracking[0]=true;}
                public void onStopTrackingTouch(SeekBar b){tracking[0]=false;finished.run();refreshValues();scheduleAudioRefresh();}
            });
            valueReaders.add(()->{if(!tracking[0]){int n=read.getAsInt();bar.setProgress(n);show.accept(n);}});a.add(panel,bar,0);
        }
        a.add(a.body,panel,12);
    }
}
