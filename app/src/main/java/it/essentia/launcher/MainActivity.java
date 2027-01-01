// SPDX-License-Identifier: Apache-2.0
// Independent native reimplementation inspired by BaldPhone; see NOTICE and README.
package it.essentia.launcher;

import android.Manifest;
import android.app.*;
import android.app.role.RoleManager;
import android.content.*;
import android.content.pm.*;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.Editable;
import java.text.DateFormat;
import java.util.*;

/**
 * Native reimplementation of the accessible BaldPhone interaction model. 
 */
public class MainActivity extends Activity {
    SharedPreferences prefs;
    final NativeDesign design=new NativeDesign(this);
    private final NetworkStatus network=new NetworkStatus(this);
    private TextView networkStatus;private int drawnSignal=-99;
    private int morePage;
    private boolean edgeBlocked;
    private boolean multiBlocked;
    String dialMatchReturn="";private EditText dialField;private String restoredDial="";
    private ScrollView scrollHost;
    private final Map<String,Integer> scrollPositions=new HashMap<>();
    private LinearLayout root;
    LinearLayout bottomNav;
    final ExternalAssistant assistant=new ExternalAssistant(this);
    private final java.util.concurrent.ThreadPoolExecutor worker=new java.util.concurrent.ThreadPoolExecutor(2,2,30,java.util.concurrent.TimeUnit.SECONDS,new java.util.concurrent.LinkedBlockingQueue<>());
    private boolean resumed; private boolean firstResume=true;
    private boolean homeDirty=true, fullyDrawn;
    boolean isResumed(){return resumed;}
    void invalidateHome(){homeDirty=true;}
    boolean homeNeedsRefresh(){return homeDirty;}
    boolean hasCustomHome(){return !prefs.getStringSet("custom_apps",Collections.emptySet()).isEmpty();} private int permissionStamp=-1;
    private int permissionStamp(){int value=0;String[] permissions={Manifest.permission.READ_CONTACTS,Manifest.permission.READ_CALL_LOG,Manifest.permission.READ_EXTERNAL_STORAGE,"android.permission.READ_MEDIA_IMAGES","android.permission.READ_MEDIA_VIDEO","android.permission.READ_MEDIA_VISUAL_USER_SELECTED",Manifest.permission.READ_PHONE_STATE};for(int i=0;i<permissions.length;i++)if(checkSelfPermission(permissions[i])==PackageManager.PERMISSION_GRANTED)value|=1<<i;return value;}
    private final java.util.concurrent.ThreadPoolExecutor photoWorker=new java.util.concurrent.ThreadPoolExecutor(2,2,30,java.util.concurrent.TimeUnit.SECONDS,new java.util.concurrent.ArrayBlockingQueue<>(160),new java.util.concurrent.ThreadPoolExecutor.DiscardOldestPolicy());
    
    private final ScreenReads screenReads = new ScreenReads();
    private final ThreadLocal<CancellationSignal> readCancellation = new ThreadLocal<>();
    CancellationSignal readSignal(){return readCancellation.get();}
    void checkRead(){CancellationSignal signal=readSignal();if(signal!=null)signal.throwIfCanceled();}
    // Writes must never be dropped just because a view was replaced.
    <T> void load(java.util.concurrent.Callable<T> task, java.util.function.Consumer<T> done) {submit(task,done,true,null);}
    <T> void loadRead(java.util.concurrent.Callable<T> task, java.util.function.Consumer<T> done) {loadRead(null,task,done);}
    <T> void loadRead(String key,java.util.concurrent.Callable<T> task,java.util.function.Consumer<T> done){
        ScreenReads.Ticket ticket=screenReads.ticket(key);
        if(key!=null)pruneObsoleteReads();
        submit(task,done,true,ticket);
    }
    <T> void loadQuiet(java.util.concurrent.Callable<T> task,java.util.function.Consumer<T> done){loadQuiet(null,task,done);}
    <T> void loadQuiet(String key,java.util.concurrent.Callable<T> task,java.util.function.Consumer<T> done){
        ScreenReads.Ticket ticket=screenReads.ticket(key);
        if(key!=null)pruneObsoleteReads();
        submit(task,done,false,ticket);
    }
    void cancelRead(String key){screenReads.cancel(key);pruneObsoleteReads();}
    private void pruneObsoleteReads(){worker.getQueue().removeIf(ScreenReads::obsolete);photoWorker.getQueue().removeIf(ScreenReads::obsolete);}
    private boolean resultCurrent(LinearLayout target,ScreenReads.Ticket ticket){return !isDestroyed()&&!isFinishing()&&body==target&&(ticket==null||ticket.valid());}
    private <T> void submit(java.util.concurrent.Callable<T> task,java.util.function.Consumer<T> done,boolean report,ScreenReads.Ticket ticket){
        LinearLayout target=body;
        java.util.concurrent.ExecutorService executor=ScreenReads.optionalPreview(report,ticket)?photoWorker:worker;
        if(executor.isShutdown())return;
        Runnable action=()->{
            CancellationSignal signal=ticket!=null?new CancellationSignal():null;
            Runnable cancel=signal==null?null:signal::cancel;
            if(signal!=null){if(!ticket.attach(cancel))return;readCancellation.set(signal);}
            try{
            T result=task.call();
            if(ticket==null||ticket.valid())runOnUiThread(()->{if(resultCurrent(target,ticket))done.accept(result);});
        }catch(Exception e){if(report&&(ticket==null||ticket.valid()))runOnUiThread(()->{if(resultCurrent(target,ticket)){
            if("home".equals(screen))Toast.makeText(this,getString(R.string.ui_operation_failed_try_again_ca1d91),Toast.LENGTH_SHORT).show();
            else message(getString(R.string.ui_operation_failed_try_again_ca1d91),getString(R.string.ui_operation_failed_try_again_or_check_permis_35b56a));
        }}); }finally{if(signal!=null){readCancellation.remove();ticket.detach(cancel);}}};
        try{executor.execute(ticket==null?action:new ScreenReads.Task(ticket,action));}catch(java.util.concurrent.RejectedExecutionException ignored){}
    }
    AlertDialog.Builder dialog(){return new ProtectedDialog(this, "contrast".equals(prefs.getString("theme","dark"))?R.style.ContrastDialog:isDark()?R.style.DarkDialog:R.style.LightDialog);}
    void missedLabel(){if(!"home".equals(screen)&&!"more".equals(screen))return;if(recentTile!=null){TileBadge.update(recentTile,missedCount());if(highContrast())recentTile.setTextColor(missedCount()>0?danger:ink);recentTile.setContentDescription(missedCount()>0?getResources().getQuantityString(R.plurals.missed_calls_count,missedCount(),missedCount()):getString(R.string.ui_recent_calls_7b4daf));}updateOverflowBadge();}
    private int missedCount(){return NativeLogic.reliableMissed(checkSelfPermission(Manifest.permission.READ_CALL_LOG)==PackageManager.PERMISSION_GRANTED?people.missed:-1,badgeCounts.missed);}
    private Button recentTile;
    private Button moreButton;
    private boolean returnToMore;

    LinearLayout body;
    private LinearLayout bar;
    private TextView clock;
    private TextView date;
    private TextView batteryStatus;
    private Button notificationTile;
    private final Map<Button,String> appBadges=new LinkedHashMap<>();
    private NoticeService.BadgeCounts badgeCounts=NoticeService.BadgeCounts.empty();private long badgeRevision=-1;
    private Button soundState;
    final ShortcutModule shortcuts=new ShortcutModule(this);
    final TouchGuard touchGuard=new TouchGuard(this);
    private VideoView activeVideo;
    private FrameLayout videoHost;
    private Button videoControl;
    private Uri videoUri;
    private int videoPosition;
    private final VideoPlaybackState videoState=new VideoPlaybackState();
    private DialSuggestions dialSuggestions;
    void refreshDialContacts(){if(dialSuggestions!=null)dialSuggestions.reload();}
    void invalidateDialContacts(){if(dialSuggestions!=null)dialSuggestions.invalidate();}
    private boolean statusListening;
    private boolean batteryListening;private final BroadcastReceiver batteryReceiver=new BroadcastReceiver(){@Override public void onReceive(Context context,Intent intent){refreshBattery(intent);}};
    private void watchBattery(){if(batteryListening)return;try{IntentFilter filter=new IntentFilter(Intent.ACTION_BATTERY_CHANGED);if(Build.VERSION.SDK_INT>=33)registerReceiver(batteryReceiver,filter,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(batteryReceiver,filter);batteryListening=true;}catch(RuntimeException ignored){}}
    private void unwatchBattery(){if(batteryListening){try{unregisterReceiver(batteryReceiver);}catch(RuntimeException ignored){}batteryListening=false;}}
    String screen = "home";
    int bg;
    int surface;
    int ink;
    int muted;
    int accent;
    int onAccent;
    int line;
    int danger;
    float scale;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable noticeRefresh=()->{if(resumed&&!isDestroyed()&&!isFinishing())refreshNotices();};
    private final Runnable noticeObserver=()->{handler.removeCallbacks(noticeRefresh);handler.postDelayed(noticeRefresh,250);};
    private void refreshNotices(){if("notifications".equals(screen)){notices.refresh();return;}if(!"home".equals(screen)&&!"more".equals(screen))return;long revision=NoticeService.revision();if(badgeRevision!=revision){badgeCounts=NoticeService.counts();badgeRevision=revision;}if("home".equals(screen)||"more".equals(screen))missedLabel();if(notificationTile!=null){int count=badgeCounts.total;TileBadge.update(notificationTile,count);if(highContrast())notificationTile.setTextColor(count>0?danger:ink);notificationTile.setContentDescription(getString(R.string.ui_notifications_4d0418)+(count>0?", "+count+getString(R.string.ui_alerts_to_review_b162f3):""));}for(Map.Entry<Button,String> entry:appBadges.entrySet()){Button b=entry.getKey();if(!b.isAttachedToWindow())continue;String key=entry.getValue();int n=appUnread(key);TileBadge.update(b,n);if(highContrast())b.setTextColor(n>0?danger:ink);b.setContentDescription(tileLabel(key)+(n>0?", "+n+getString(R.string.ui_notifications_to_review_918673):""));}updateOverflowBadge();}
    private int appUnread(String key){if("chat".equals(key))return badgeCounts.forPackage("com.whatsapp")+badgeCounts.forPackage("com.whatsapp.w4b");if("message".equals(key)){String pkg=android.provider.Telephony.Sms.getDefaultSmsPackage(this);return pkg==null?0:badgeCounts.forPackage(pkg);}String pkg=shortcuts.pkg(key);return pkg==null?0:badgeCounts.forPackage(pkg);}
    private void updateOverflowBadge(){
        if(!"home".equals(screen)||moreButton==null)return;
        boolean missed=recentTile==null&&missedCount()>0, notices=notificationTile==null&&badgeCounts.total>0;
        String label=getString(R.string.ui_more_functions_13a8b4);if(!label.contentEquals(moreButton.getText()))moreButton.setText(label);
        moreButton.setTextColor(missed||notices?danger:ink);
        moreButton.setContentDescription(getString(R.string.ui_more_functions_13a8b4)+(missed?getString(R.string.ui_missed_calls_2d9a91):"")+(notices?getString(R.string.ui_notifications_to_review_b801a1):""));
    }
    private final BroadcastReceiver statusReceiver=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){if(!resumed)return;if("controls".equals(screen)){if(android.media.AudioManager.RINGER_MODE_CHANGED_ACTION.equals(i.getAction()))controls.refreshValues();return;}if(!"home".equals(screen))return;if(android.media.AudioManager.RINGER_MODE_CHANGED_ACTION.equals(i.getAction()))refreshAudio();else{refreshClock();if(Intent.ACTION_TIME_TICK.equals(i.getAction())&&prefs.getBoolean("show_network",true))network.checkSubscription();}}};
    private void watchStatus(){if(statusListening)return;IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_TIME_TICK);f.addAction(Intent.ACTION_TIME_CHANGED);f.addAction(Intent.ACTION_TIMEZONE_CHANGED);f.addAction(android.media.AudioManager.RINGER_MODE_CHANGED_ACTION);try{if(Build.VERSION.SDK_INT>=33)registerReceiver(statusReceiver,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(statusReceiver,f);statusListening=true;}catch(RuntimeException ignored){}}
    private void unwatchStatus(){if(statusListening){try{unregisterReceiver(statusReceiver);}catch(RuntimeException ignored){}statusListening=false;}}
    private static final int PICK_FAVORITE = 41;
    private static final int PICK_SOS1 = 42;
    private static final int PICK_SOS2 = 43;
    private static final int PICK_MEDIA = 44;
    private static final String DEFAULT_TILES="phone,contacts,chat,message,recent,notifications,camera,photo";
    private static final String FULL_TILES="phone,contacts,recent,message,chat,notifications,camera,photo,clock,torch,controls,apps,web,maps";
    static final String[] KEYS = {"phone", "contacts", "message", "chat", "camera", "photo", "clock", "web", "maps", "apps", "notifications", "recent", "torch", "controls"};
    private String[] labels() { return new String[]{getString(R.string.ui_phone_398dc6), getString(R.string.ui_contacts_1afd65), getString(R.string.ui_messages_1e554f), getString(R.string.ui_whatsapp_b336fc), getString(R.string.ui_camera_28dd22), getString(R.string.ui_photos_0f5e4f), getString(R.string.ui_clock_abe3a9), getString(R.string.ui_internet_66c06c), getString(R.string.ui_maps_d85c4d), getString(R.string.ui_all_apps_3e2c98), getString(R.string.ui_notifications_4d0418), getString(R.string.ui_recent_calls_7b4daf), getString(R.string.ui_flashlight_7cd933), getString(R.string.ui_controls_f0452e)}; }
    private static final int[] ICONS = {R.drawable.ic_phone, R.drawable.ic_contacts, R.drawable.ic_message, R.drawable.ic_chat, R.drawable.ic_camera, R.drawable.ic_photo, R.drawable.ic_clock, R.drawable.ic_web, R.drawable.ic_pin, R.drawable.ic_apps, R.drawable.ic_notification, R.drawable.ic_recent, R.drawable.ic_torch, R.drawable.ic_sliders};
    
    final PeopleModule people = new PeopleModule(this);
    final GalleryModule gallery = new GalleryModule(this);
    final ControlsModule controls = new ControlsModule(this);
    final NoticeModule notices = new NoticeModule(this);
    final PermissionGate permissions=new PermissionGate(this);
    boolean permit(String permission,int request) {return permissions.request(request,permission);}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(g.length==0){if(r==203)gallery.permissionResult(p);return;} switch(r){case 219: String number=pendingCall;pendingCall=null;if(number!=null){if(g[0]==PackageManager.PERMISSION_GRANTED)dial(number);else systemDial(number);}break;case 220:if(g[0]==PackageManager.PERMISSION_GRANTED)people.confirmClearCalls();else permissionDenied(r,p);break;case 221:if(g[0]==PackageManager.PERMISSION_GRANTED){if("home".equals(screen)&&prefs.getBoolean("show_network",true)){network.start();refreshNetwork();}}else permissionDenied(r,p);break;case 201: if(g[0]==PackageManager.PERMISSION_GRANTED){if("contacts".equals(screen))people.show(false);}else permissionDenied(r,p);break;case 202:if(g[0]==PackageManager.PERMISSION_GRANTED){if("recent".equals(screen)||"contact_history".equals(screen))people.callsPermissionResult();}else permissionDenied(r,p);break;case 203: gallery.permissionResult(p);break;case 205:if(g[0]==PackageManager.PERMISSION_GRANTED)controls.toggleTorch();else permissionDenied(r,p);break;case 213:if(g[0]==PackageManager.PERMISSION_GRANTED)gallery.retryLegacy();else permissionDenied(r,p);break;case 215:people.permissionResult(g[0]==PackageManager.PERMISSION_GRANTED);break;case 218:people.linkPermissionResult(g[0]==PackageManager.PERMISSION_GRANTED);break;case 222:if(g[0]==PackageManager.PERMISSION_GRANTED)people.duplicatesPermissionResult();else permissionDenied(r,p);break;default:break;}}
    private void permissionDenied(int request,String[] requested){permissions.denied(request,requested);}
    private void toggle(String label,String key,boolean def){toggle(label,key,def,0);}
    private void toggle(String label,String key,boolean def,int icon){Switch v=new Switch(this);v.setText(label);v.setTextColor(ink);v.setTextSize(Typography.LABEL*scale);v.setMinHeight(dp(64));v.setPadding(dp(12),dp(8),dp(12),dp(8));background(v,surface,line,14);if(icon!=0){Drawable d=ColorfulArt.command(this,icon,accent);d.setBounds(0,0,dp(24),dp(24));v.setCompoundDrawablesRelative(d,null,null,null);v.setCompoundDrawablePadding(dp(12));}v.setChecked(prefs.getBoolean(key,def));v.setOnCheckedChangeListener((b,c)->{prefs.edit().putBoolean(key,c).apply();if("show_network".equals(key)&&c&&network.supported()&&!permissions.has(Manifest.permission.READ_PHONE_STATE))permit(Manifest.permission.READ_PHONE_STATE,221);if("touch_guard".equals(key))touchGuard.start();});installHold(v);add(body,v,8);}
    void installHold(View b){HoldPress.bind(b,()->prefs.getInt("hold_ms",0),accent);if(b instanceof CompoundButton)HoldPress.setHaptic(b,()->prefs.getBoolean("haptic",true));}
    private void orderTiles(){
        start("home_order",getString(R.string.ui_reorder_home_ca2ffb));
        List<String> keys=new ArrayList<>(homeKeys());
        for(int i=0;i<keys.size();i++){
            final int index=i;
            LinearLayout row=horizontal();
            TextView label=text(tileLabel(keys.get(i)),Typography.LABEL,ink,true);
            row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            for(int direction:new int[]{-1,1}){
                int dest=index+direction;
                Button b=button(direction<0?"↑":"↓",surface,ink,()->{
                    int scroll=scrollHost==null?0:scrollHost.getScrollY();
                    if(dest<0||dest>=keys.size())return;
                    Collections.swap(keys,index,dest);
                    saveTileOrder(String.join(",",keys));
                    orderTiles();restoreScrollAt(scroll);
                });
                b.setContentDescription(getString(direction<0?R.string.ui_move_up_c3c3af:R.string.ui_move_down_ed83b6)+" "+tileLabel(keys.get(i)));
                b.setEnabled(dest>=0&&dest<keys.size());
                row.addView(b,new LinearLayout.LayoutParams(dp(64),dp(64)));
            }
            add(body,row,8);
        }
        primary(R.string.ui_done_226d7e,this::homeSettings);
    }
    @Override
    public void onCreate(Bundle b) {
        prefs = getSharedPreferences("local", MODE_PRIVATE);
        SettingsTransfer.repairScalars(prefs);
        setTheme("contrast".equals(prefs.getString("theme","dark")) ? R.style.AppThemeContrast : isDark() ? R.style.AppThemeDark : R.style.AppTheme);
        super.onCreate(b);
        if(prefs.getBoolean("portrait_lock",false))setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        if((getApplicationInfo().flags&ApplicationInfo.FLAG_DEBUGGABLE)!=0){
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build());
        }
        photoWorker.allowCoreThreadTimeOut(true);worker.allowCoreThreadTimeOut(true);people.refreshPhoneRegion();
        // Android 13+ delivers both button and gesture back through the native dispatcher.
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::navigateBack);
        }
        if(b!=null){previewFromAppearance=b.getBoolean("previewFromAppearance");undoTiles=b.getString("undoTiles");undoExpected=b.getString("undoExpected");people.restoreState(b);notices.restore(b);ArrayList<String> savedKeys=b.getStringArrayList("visibleHomeKeys");if(savedKeys!=null)visibleHomeKeys.addAll(savedKeys);visibleFavorites=Math.max(0,b.getInt("visibleFavorites"));morePage=Math.max(0,b.getInt("morePage"));appQuery=b.getString("appQuery","");appFirst=b.getInt("appFirst");appTop=b.getInt("appTop");switch(b.getString("screen","home")){case "notification_diagnostics":notificationDiagnostics();break;case "more":moreFeatures();break;case "settings":settings();break;case "advanced_settings":advancedSettings();break;case "home_settings":homeSettings();break;case "home_preview":renderPreview();break;case "home_order":orderTiles();break;case "quick_settings":people.configureQuick();break;case "shortcut_manage":case "shortcut_picker":case "site_picker":case "native_shortcuts":shortcuts.manage();break;case "sound_settings":soundSettings();break;case "appearance_settings":appearanceSettings();break;case "protection_settings":protectionSettings();break;case "phone_settings":phoneSettings();break;case "gallery_settings":gallery.settings();break;case "controls":controls.show();break;case "photo":if(gallery.allowed())gallery.restoreGrid(b);else openStart(getIntent());break;case "contacts":people.show(false);break;case "favorites":people.showFavorites();break;case "recent":people.restoreRecent();break;case "apps":apps();break;case "notifications":notices.show();break;case "phone":case "dial_matches":restoredDial=b.getString("dialNumber","");dialer();break;default:openStart(getIntent());}}else openStart(getIntent());
        if(b!=null&&!"home".equals(screen))returnToMore=b.getBoolean("returnToMore");
    }
    @Override protected void onSaveInstanceState(Bundle out){out.putBoolean("previewFromAppearance",previewFromAppearance);out.putString("undoTiles",undoTiles);out.putString("undoExpected",undoExpected);people.saveState(out);notices.save(out);gallery.saveGrid(out);out.putBoolean("returnToMore",returnToMore);out.putStringArrayList("visibleHomeKeys",new ArrayList<>(visibleHomeKeys));out.putInt("visibleFavorites",visibleFavorites);out.putInt("morePage",morePage);if("apps".equals(screen)&&appList!=null&&appsReady){appFirst=appList.first();appTop=appList.top();}out.putString("screen",screen);if("phone".equals(screen)&&dialField!=null)out.putString("dialNumber",dialField.getText().toString());else if("dial_matches".equals(screen))out.putString("dialNumber",dialMatchReturn);out.putString("appQuery",appQuery);out.putInt("appFirst",appFirst);out.putInt("appTop",appTop);super.onSaveInstanceState(out);}

    
    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        openStart(i);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        resumed=true;controls.prepareDialSpeech();controls.startAudioWatch();if(!firstResume)people.refreshPhoneRegion();shortcuts.resumeRole();touchGuard.start(); dataEvents.start(); gallery.recoverPending(); NoticeService.observe(noticeObserver); updateHomeObservers(); if("controls".equals(screen)){controls.disconnect();controls.connect();controls.resumeBrightness();controls.refreshValues();controls.refreshBattery(registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));}
        int now=permissionStamp();boolean gained=permissionStamp>=0&&(now&~permissionStamp)!=0;boolean revoked=permissionStamp>=0&&(permissionStamp&~now&63)!=0;if(permissionStamp>=0&&permissionStamp!=now){invalidateHome();people.invalidateContacts();people.cancelContactReads();invalidateDialContacts();}permissionStamp=now;if(revoked){gallery.invalidateCache();if(Arrays.asList("photo","album","trash","photo_view","video","contact_detail","recent","contact_history","duplicates","contact_editor","dial_matches").contains(screen))home();}
        if(firstResume&&!"home".equals(screen)){firstResume=false;return;}
        if ("home".equals(screen)) {if(!firstResume&&!homeCanReuse())home();else{refreshHomeStatus();}} else if ("notifications".equals(screen)) notices.refresh(); else if("contacts".equals(screen)) people.refreshIfIdle();else if("phone".equals(screen))refreshDialContacts();else if("favorites".equals(screen))people.showFavorites();else if("duplicates".equals(screen)&&gained)people.duplicatesPermissionResult();else if("photo".equals(screen)) gallery.resumeGrid();else if("album".equals(screen)) gallery.markChanged();else if("recent".equals(screen)||"contact_history".equals(screen))people.refreshRecent();else if("apps".equals(screen)&&dataEvents.consumeAppsChanged())apps();firstResume=false; if("more".equals(screen)){people.refreshMissed();refreshNotices();}
    }
    
    @Override
    protected void onPause() {
        controls.stopSpeech();gallery.pauseRequest();resumed=false;controls.stopAudioWatch();unwatchBattery();unwatchStatus();gallery.suspendThumbnails();
        // Only optional, unkeyed visual previews use this queue.
        // Keyed screen data reads must survive a pause; screen replacement cancels them.
        // Keep bounded Home portraits if the same Home is reused.
        if(!"home".equals(screen))photoWorker.getQueue().clear();
        HoldPress.cancelAll();network.stop(); touchGuard.stop(); controls.disconnect();NoticeService.unobserve(noticeObserver);handler.removeCallbacks(noticeRefresh);
        suspendVideo();
        super.onPause();
    }
    
    @Override public boolean dispatchKeyEvent(android.view.KeyEvent event){
        boolean handled=super.dispatchKeyEvent(event);
        if("controls".equals(screen)&&event.getAction()==android.view.KeyEvent.ACTION_UP&&(event.getKeyCode()==android.view.KeyEvent.KEYCODE_VOLUME_UP||event.getKeyCode()==android.view.KeyEvent.KEYCODE_VOLUME_DOWN||event.getKeyCode()==android.view.KeyEvent.KEYCODE_VOLUME_MUTE))controls.scheduleAudioRefresh();
        return handled;
    }
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(!focused)HoldPress.cancelAll();else applySystemBarAppearance();if(focused){gallery.recoverPending();controls.scheduleAudioRefresh();}}
    private void applySystemBarAppearance(){
        if(Build.VERSION.SDK_INT<30)return;
        // A View may have no controller until it is attached; focus is the retry point.
        View decor=getWindow().peekDecorView();
        if(decor==null)return;
        WindowInsetsController controller=decor.getWindowInsetsController();
        if(controller==null)return;
        int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        controller.setSystemBarsAppearance(isDark()?0:mask,mask);
    }
    @Override public boolean dispatchTouchEvent(MotionEvent event){if(event.getActionMasked()==MotionEvent.ACTION_DOWN)multiBlocked=false;if(prefs!=null&&prefs.getInt("hold_ms",0)>0&&event.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN)HoldPress.cancelAll();if(prefs!=null&&prefs.getInt("hold_ms",0)>0&&event.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN&&!Arrays.asList("photo_view","video").contains(screen)){MotionEvent cancel=MotionEvent.obtain(event);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();multiBlocked=true;}if(multiBlocked){if(event.getActionMasked()==MotionEvent.ACTION_UP||event.getActionMasked()==MotionEvent.ACTION_CANCEL)multiBlocked=false;return true;}if(event.getActionMasked()==MotionEvent.ACTION_DOWN){edgeBlocked=false;if(prefs!=null&&prefs.getBoolean("edge_guard",false)&&("home".equals(screen)||"more".equals(screen))&&root!=null){int[] loc=new int[2];root.getLocationOnScreen(loc);edgeBlocked=BigLogic.edge(event.getRawX()-loc[0],event.getRawY()-loc[1],root.getWidth(),root.getHeight(),dp(8));}}if(edgeBlocked){if(event.getActionMasked()==MotionEvent.ACTION_UP||event.getActionMasked()==MotionEvent.ACTION_CANCEL)edgeBlocked=false;return true;}return touchGuard.consume(event)||super.dispatchTouchEvent(event);}
    @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN||(Build.VERSION.SDK_INT<34&&level>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW)){people.invalidateContacts();shortcuts.clearIcons();gallery.trimCache();}}
    @Override public void onLowMemory(){super.onLowMemory();people.invalidateContacts();shortcuts.clearIcons();gallery.trimCache();}
    @Override protected void onDestroy(){controls.stopSpeech();releaseVideo();people.leaveLists();screenReads.reset();handler.removeCallbacksAndMessages(null);NoticeService.unobserve(noticeObserver);network.stop();unwatchBattery();unwatchStatus();HoldPress.cancelAll();dataEvents.stop();touchGuard.stop();worker.getQueue().removeIf(ScreenReads::obsolete);worker.shutdown(); photoWorker.shutdownNow(); gallery.close(); people.invalidateContacts(); controls.stopAudioWatch();controls.disconnect(); super.onDestroy();}
    private void openStart(Intent i) {
        if(!"home".equals(screen)||!homeCanReuse())home();
        else {refreshHomeStatus();}
        shortcuts.receivePin(i);
    }
    
    private void navigateBack() {
        switch(screen){case "photo_view", "video" -> gallery.back();case "photo" -> {if(!gallery.exitSelection()){if(returnToMore)moreFeatures();else home();}}case "album", "trash" -> gallery.backToGallery();case "contact_history" -> people.backFromHistory();case "contact_editor" -> people.backFromEditor();case "contact_detail", "duplicates" -> people.backToList();case "favorites" -> people.show(false);case "native_shortcuts", "shortcut_picker", "site_picker" -> shortcuts.manage();case "home_preview" -> {if(previewFromAppearance)appearanceSettings();else homeSettings();}case "quick_settings" -> people.backFromQuick();case "home_order", "shortcut_manage" -> homeSettings();case "notification_diagnostics" -> advancedSettings();case "advanced_settings", "home_settings", "sound_settings" -> settings();case "gallery_settings", "phone_settings", "appearance_settings", "protection_settings" -> settings();case "dial_matches" -> returnDial(dialMatchReturn);default -> {if (returnToMore&&!"more".equals(screen)) moreFeatures();else if (!"home".equals(screen)) home(); else if (!isTaskRoot()) finish();}}
    }
    
    // Legacy fallback only: Android 13+ uses the native callback registered in onCreate.
    // Native dispatcher is used instead of AndroidX; keep pre-33 navigation.
    @android.annotation.SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        if (Build.VERSION.SDK_INT < 33) navigateBack();
    }
    
    boolean darkStyle(){return isDark();}
    boolean classicIcons(){return "classic".equals(prefs.getString("icon_style","illustrated"));}
    boolean highContrast(){return "contrast".equals(prefs.getString("theme","dark"));}
    private boolean isDark() {
        String mode = prefs.getString("theme", "dark");
        return "contrast".equals(mode) || "dark".equals(mode) || ("system".equals(mode) && (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);
    }
    
    private int c(String s) {
        return Color.parseColor(s);
    }
    
    int dp(float n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
    
    private void palette() {
        boolean dark = isDark();
        bg = c(dark ? "#081D35" : "#F1F6FC");
        surface = c(dark ? "#173553" : "#FFFFFF");
        ink = c(dark ? "#F5F9FF" : "#142C4A");
        muted = c(dark ? "#CADBEF" : "#415D7C");
        accent = c(dark ? "#B8DFFF" : "#12589B");
        onAccent = c(dark ? "#102C4D" : "#FFFFFF");
        line = c(dark ? "#6386AD" : "#B4C9DF");
        danger = c(dark ? "#FFB4AB" : "#B3261E");
        if ("contrast".equals(prefs.getString("theme","dark"))) {bg=Color.BLACK;surface=Color.BLACK;ink=Color.WHITE;muted=Color.WHITE;accent=Color.YELLOW;onAccent=Color.BLACK;line=Color.WHITE;danger=c("#FF9D9D");}
        if(Build.VERSION.SDK_INT>=31&&prefs.getBoolean("dynamic_colors",false)&&!"contrast".equals(prefs.getString("theme","dark"))){int candidate=getColor(dark?android.R.color.system_accent1_200:android.R.color.system_accent1_700),foreground=dark?Color.BLACK:Color.WHITE;if(NativeLogic.contrast(candidate,surface)>=4.5&&NativeLogic.contrast(candidate,foreground)>=4.5){accent=candidate;onAccent=foreground;}}
        scale = prefs.getFloat("scale", 1.0F);
    }
    
    GradientDrawable shape(int fill,int border,int radius){return design.shape(fill,border,radius);}
    private void background(View v,int fill,int border,int radius){design.background(v,fill,border,radius);}
    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    
    LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    
    TextView text(String s,float size,int color,boolean bold){return design.text(s,size,color,bold);}
    void add(LinearLayout parent, View v, int margin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(margin);
        parent.addView(v, p);
    }
    
    void heading(String s) {
        TextView t = text(s, Typography.HEADING, ink, true);
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        add(body, t, 8);
    }
    
    void message(String title,String detail){if(!isFinishing()&&!isDestroyed())dialog().setTitle(title).setMessage(detail).setPositiveButton(getString(R.string.ui_ok_1896db),null).show();}
    LinearLayout loading(String label){LinearLayout panel=horizontal();panel.setPadding(dp(12),dp(12),dp(12),dp(12));ProgressBar progress=new ProgressBar(this);progress.setIndeterminateTintList(ColorStateList.valueOf(accent));panel.addView(progress,new LinearLayout.LayoutParams(dp(28),dp(28)));panel.setGravity(Gravity.CENTER_VERTICAL);progress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);TextView text=text(label,Typography.LABEL,muted,false);text.setPadding(dp(12),0,0,0);panel.addView(text,new LinearLayout.LayoutParams(0,-2,1));add(body,panel,8);return panel;}
    void info(String s) {
        add(body, text(s, Typography.SECONDARY, muted, false), 14);
    }
    
    Button button(String s,int fill,int fg,Runnable run){return design.button(s,fill,fg,run);}
    Button button(int label,int fill,int fg,Runnable run){return design.button(label,fill,fg,run);}
    void action(int label,Runnable run){action(label,0,run);}
    void action(int label,int icon,Runnable run){Button b=button(label,surface,ink,run);if(icon!=0){Drawable d=ColorfulArt.command(this,icon,accent);d.setBounds(0,0,dp(24),dp(24));b.setCompoundDrawablesRelative(d,null,null,null);b.setCompoundDrawablePadding(dp(12));b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);b.setPadding(dp(14),dp(10),dp(14),dp(10));}add(body,b,8);}
    void primary(int label,Runnable run){
        Button b=button(label,accent,onAccent,run);
        if(label==R.string.ui_call_727b37)design.callAction(b);
        add(body,b,12);
    }
    private void setting(int label,String value,Runnable run){setting(label,value,0,run);}
    private void setting(int label,String value,int icon,Runnable run){
        Button b=button(label,surface,ink,run);
        if(icon!=0){Drawable d=ColorfulArt.command(this,icon,accent);d.setBounds(0,0,dp(24),dp(24));b.setCompoundDrawablesRelative(d,null,null,null);}
        if(value!=null&&!value.isEmpty()){
            String name=getString(label), combined=name+"\n"+value;
            android.text.SpannableString text=new android.text.SpannableString(combined);
            text.setSpan(new android.text.style.ForegroundColorSpan(muted),name.length()+1,combined.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new android.text.style.RelativeSizeSpan(0.88f),name.length()+1,combined.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            b.setText(text);b.setContentDescription(name+", "+value);
        }
        design.setting(b);add(body,b,8);
    }
    void styleInput(EditText e){design.input(e);}
    void action(String s, Runnable r) {
        add(body, button(s, surface, ink, r), 10);
    }
    
    void primary(String s, Runnable r) {
        add(body, button(s, accent, onAccent, r), 12);
    }
    
    private void updateHomeObservers(){if(!resumed)return;if("home".equals(screen)){watchBattery();watchStatus();if(network.supported()&&prefs.getBoolean("show_network",true))network.ensureStarted();else network.stop();}else{if("controls".equals(screen)){watchBattery();watchStatus();}else{unwatchBattery();unwatchStatus();}network.stop();}}
    void start(String name, String title) {
        controls.stopSpeech();
        if("apps".equals(screen)&&appList!=null&&appsReady){appFirst=appList.first();appTop=appList.top();}
        appList=null;appsReady=false;
        screenReads.reset();worker.getQueue().removeIf(ScreenReads::obsolete);
        if("controls".equals(screen)&&!"controls".equals(name))controls.leaveScreen();
        HoldPress.cancelAll();gallery.suspendThumbnails();gallery.screenChange(screen,name);dialField=null;dialSuggestions=null;people.rememberLists();people.leaveLists();notices.remember();
        if(scrollHost!=null)scrollPositions.put(screen,scrollHost.getScrollY());
        scrollHost=null;bottomNav=null;
        photoWorker.getQueue().clear();
        releaseVideo();
        screen = name;updateHomeObservers();controls.startAudioWatch();
        clock = null;
        date = null;
        batteryStatus=null;networkStatus=null;drawnSignal=-99;notificationTile=null;recentTile=null;moreButton=null;soundState=null;appBadges.clear();
        palette();
        root = vertical();root.setMotionEventSplittingEnabled(false);
        root.setBackgroundColor(bg);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        // Initialize decor before touching edge-to-edge window state.
        View decor=getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        } else decor.setSystemUiVisibility((isDark()?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (Build.VERSION.SDK_INT>=27?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0)) | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        root.setOnApplyWindowInsetsListener((v,in)->{
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets x = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                android.graphics.Insets y = in.getInsets(WindowInsets.Type.ime());
                v.setPadding(x.left, x.top, x.right, Math.max(x.bottom, y.bottom));
            } else v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(), in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
            return in;
        });
        bar = horizontal();bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp("home".equals(name)||"more".equals(name)?12:16), dp(4), dp("home".equals(name)||"more".equals(name)?12:16), dp(4));
        
        TextView titleView = text(title, Typography.TITLE, ink, true);
        if (Build.VERSION.SDK_INT >= 28) titleView.setAccessibilityHeading(true);
        titleView.setPadding(dp(4), 0, dp(6), 0);
        int titleIcon=0;switch(name){case "phone":case "phone_settings":titleIcon=R.drawable.ic_phone;break;case "contacts":case "favorites":titleIcon=R.drawable.ic_contacts;break;case "recent":case "contact_history":titleIcon=R.drawable.ic_recent;break;case "notifications":case "notification_diagnostics":titleIcon=R.drawable.ic_notification;break;case "more":titleIcon=R.drawable.ic_more_functions;break;case "apps":titleIcon=R.drawable.ic_apps;break;case "clock":titleIcon=R.drawable.ic_clock;break;case "settings":titleIcon=R.drawable.ic_settings;break;case "appearance_settings":titleIcon=R.drawable.ic_palette;break;case "home_settings":titleIcon=R.drawable.ic_home;break;case "protection_settings":titleIcon=R.drawable.ic_shield;break;case "sound_settings":titleIcon=R.drawable.ic_sound;break;case "gallery_settings":case "photo":case "album":titleIcon=R.drawable.ic_photo;break;case "controls":case "advanced_settings":titleIcon=R.drawable.ic_sliders;break;default:break;}
        if("home".equals(name)&&!highContrast()&&!classicIcons()){Drawable leaf=getDrawable(R.drawable.art_leaf).mutate();leaf.setBounds(0,0,dp(30),dp(30));titleView.setCompoundDrawablesRelative(leaf,null,null,null);titleView.setCompoundDrawablePadding(dp(6));}
        if(titleIcon!=0){Drawable symbol=ColorfulArt.icon(this,titleIcon,accent);symbol.setBounds(0,0,dp(32),dp(32));titleView.setCompoundDrawablesRelative(symbol,null,null,null);titleView.setCompoundDrawablePadding(dp(8));}
        bar.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1));
        if ("home".equals(name)) {
            Button settings = button(R.string.ui_settings_8f710a, surface, ink, this::settings);
            compactControl(settings,R.drawable.ic_settings,getString(R.string.ui_settings_8f710a),false);
            Drawable gear=ColorfulArt.icon(this,R.drawable.ic_settings,accent);gear.setBounds(0,0,dp(30),dp(30));settings.setCompoundDrawables(null,gear,null,null);
            settings.setMinWidth(dp(58));
            settings.setMinimumWidth(dp(58));
            bar.addView(settings, new LinearLayout.LayoutParams(-2, -2));
        }
        LinearLayout.LayoutParams barParams=new LinearLayout.LayoutParams(-1,-2);barParams.gravity=Gravity.CENTER_HORIZONTAL;root.addView(bar,barParams);
        boolean fixedHome="home".equals(name);
        boolean fixed=fixedHome||(("photo_view".equals(name)||"video".equals(name))&&getResources().getConfiguration().screenHeightDp>=Math.ceil(570+Math.max(0,scale*getResources().getConfiguration().fontScale-1)*180))||Arrays.asList("more","apps","favorites","notifications","dial_matches","photo","trash","native_shortcuts","shortcut_picker").contains(name)||("contacts".equals(name)&&permissions.has(Manifest.permission.READ_CONTACTS))||(("recent".equals(name)||"contact_history".equals(name))&&permissions.has(Manifest.permission.READ_CALL_LOG));
        body = vertical();
        boolean mediaGrid="photo".equals(name)||"trash".equals(name);
        body.setPadding(dp(mediaGrid?8:fixedHome?12:16), dp(4), dp(mediaGrid?8:fixedHome?12:16), dp(mediaGrid?4:fixedHome?4:16));
        FrameLayout centered=new FrameLayout(this);
        int contentWidth=NativeLogic.contentWidth(getResources().getConfiguration().screenWidthDp,fixedHome);
        FrameLayout.LayoutParams contentParams=new FrameLayout.LayoutParams(contentWidth==0?-1:dp(contentWidth),fixed?-1:-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        centered.addView(body,contentParams);
        if(contentWidth>0){barParams.width=dp(contentWidth);bar.setLayoutParams(barParams);}
        if(fixed){root.addView(centered,new LinearLayout.LayoutParams(-1,0,1));}
        else {
            ScrollView scroll = new ScrollView(this);scrollHost=scroll;scroll.setFillViewport(true);scroll.addView(centered,new ScrollView.LayoutParams(-1,-2));
            if(name.equals("settings")||name.endsWith("_settings")) ScrollButtons.add(this,root,scroll);
            else root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        }
        if(!fixedHome&&!"more".equals(name)){
            LinearLayout nav=horizontal();bottomNav=nav;nav.setPadding(dp(16),dp(8),dp(16),dp(4));
            nav.addView(navButton(R.string.ui_back_83c968,R.drawable.ic_back,false,this::navigateBack),navParams(0));
            nav.addView(navButton(R.string.ui_home_70f8bb,R.drawable.ic_home,true,this::home),navParams(6));
            LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(contentWidth==0?-1:dp(contentWidth),-2);np.gravity=Gravity.CENTER_HORIZONTAL;root.addView(nav,np);
            root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(Build.VERSION.SDK_INT>=30&&v.getRootWindowInsets()!=null){boolean ime=v.getRootWindowInsets().isVisible(WindowInsets.Type.ime());int visibility=ime?View.GONE:View.VISIBLE;if(nav.getVisibility()!=visibility)nav.setVisibility(visibility);}});
        }
        setContentView(root);
        applySystemBarAppearance();
        root.requestApplyInsets();
    }
    
    LinearLayout.LayoutParams navParams(int margin){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMarginStart(dp(NativeLogic.controlGap(margin)));return p;}
    Button navButton(int label,int icon,boolean home,Runnable action){Button b=button(getString(label),surface,ink,action);design.navigation(b,home);compactControl(b,icon,getString(label),prefs.getBoolean("nav_labels",false));return b;}
    void compactControl(Button b,int icon,String label,boolean showLabel){b.setContentDescription(label);b.setText(showLabel?label:"");b.setMinLines(0);b.setMaxLines(2);b.setTextSize(showLabel?Typography.LABEL*scale:0);b.setIncludeFontPadding(showLabel);b.setMinHeight(dp(52));b.setMinimumHeight(dp(52));b.setMinWidth(dp(48));b.setMinimumWidth(dp(48));b.setPadding(dp(4),dp(5),dp(4),dp(5));b.setGravity(Gravity.CENTER);Drawable d=ColorfulArt.command(this,icon,b.getCurrentTextColor());if(b instanceof TileButton)((TileButton)b).tile=true;d.setBounds(0,0,dp(28),dp(28));b.setCompoundDrawablesRelative(null,null,null,null);b.setCompoundDrawables(null,d,null,null);b.setCompoundDrawablePadding(showLabel?dp(2):0);}
    void mediaNavigation(Runnable previous,Runnable next){if(bottomNav==null)return;Button p=navButton(R.string.ui_previous_4dfefd,R.drawable.ic_chevron_left,false,previous==null?()->{}:previous);Button n=navButton(R.string.ui_next_07f968,R.drawable.ic_chevron_right,false,next==null?()->{}:next);p.setEnabled(previous!=null);n.setEnabled(next!=null);p.setVisibility(previous!=null?View.VISIBLE:View.INVISIBLE);n.setVisibility(next!=null?View.VISIBLE:View.INVISIBLE);bottomNav.addView(p,1,navParams(6));bottomNav.addView(n,2,navParams(6));}
    void addNav(LinearLayout row,Button button,int margin){
        button.setPadding(dp(6),dp(8),dp(6),dp(8));button.setMinHeight(dp(56));button.setMinimumHeight(dp(56));
        button.setTextSize(Typography.LABEL*scale);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMarginStart(dp(NativeLogic.controlGap(margin)));row.addView(button,p);
    }
    private void refreshClock() {
        if(clock!=null){String time=android.text.format.DateFormat.getTimeFormat(this).format(new Date());if(!time.contentEquals(clock.getText()))clock.setText(time);}
        if(date!=null){String day=new java.text.SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(locale(),"EEEE MMMM d"),locale()).format(new Date());if(!day.contentEquals(date.getText()))date.setText(day);}
    }
    
    String networkLabel(){return network.label();}
    private static int batteryPercent(Intent b){if(b==null)return -1;int n=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),max=b.getIntExtra(BatteryManager.EXTRA_SCALE,0);return n<0||max<=0?-1:(int)Math.min(100,100L*n/max);}
    private String batteryState(Intent b,int percent){int status=b.getIntExtra(BatteryManager.EXTRA_STATUS,BatteryManager.BATTERY_STATUS_UNKNOWN);if(status==BatteryManager.BATTERY_STATUS_FULL)return getString(R.string.ess_battery_full);if(status==BatteryManager.BATTERY_STATUS_CHARGING)return getString(R.string.ui_charging_dfc82a);if(b.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)!=0)return getString(R.string.ess_battery_plugged);return percent<=15?getString(R.string.ui_low_connect_a_charger_11a2cc):"";}
    String batteryLabel(Intent b){int percent=batteryPercent(b);if(percent<0)return getString(R.string.ui_battery_information_unavailable_491b2a);String label=getString(R.string.ui_battery_a1c868)+java.text.NumberFormat.getPercentInstance(locale()).format(percent/100.0)+batteryState(b,percent);return label;}
    String batteryEstimateLabel(String label,long ms){if(ms<=0)return label;long minutes=NativeLogic.chargeMinutes(ms);android.icu.text.MeasureFormat format=android.icu.text.MeasureFormat.getInstance(locale(),android.icu.text.MeasureFormat.FormatWidth.SHORT);String duration=minutes>=60?format.formatMeasures(new android.icu.util.Measure(minutes/60,android.icu.util.MeasureUnit.HOUR),new android.icu.util.Measure(minutes%60,android.icu.util.MeasureUnit.MINUTE)):format.formatMeasures(new android.icu.util.Measure(minutes,android.icu.util.MeasureUnit.MINUTE));return label+"\n"+getString(R.string.ess_battery_remaining,duration);}
    long batteryEstimate(){if(Build.VERSION.SDK_INT<28)return -1;try{BatteryManager bm=getSystemService(BatteryManager.class);return bm==null?-1:bm.computeChargeTimeRemaining();}catch(RuntimeException ignored){return -1;}}
    void refreshNetwork(){if(networkStatus!=null){if(networkStatus.length()!=0)networkStatus.setText("");networkStatus.setContentDescription(network.label());if(drawnSignal!=network.level()){drawnSignal=network.level();int color=highContrast()?Color.WHITE:drawnSignal>=3?c("#91F0A6"):drawnSignal==2?c("#FFD166"):drawnSignal>=0?c("#FFB36B"):drawnSignal==-2?c("#FFB4AB"):Color.WHITE;networkStatus.setCompoundDrawables(new SignalDrawable(drawnSignal,color,dp(32),dp(22)),null,null,null);}}}
    int currentScroll(){return scrollHost==null?0:scrollHost.getScrollY();}
    void restoreScroll(){restoreScrollAt(scrollPositions.getOrDefault(screen,0));}
    void restoreScrollAt(int y){ScrollView target=scrollHost;if(target!=null)target.post(()->{if(scrollHost==target)target.scrollTo(0,y);});}
    void refreshAudio(){
        if(soundState==null)return;
        int actual=controls.ringerMode();String mode=controls.ringerLabel(actual);if(mode.equals(soundState.getTag()))return;soundState.setTag(mode);
        boolean ringing=actual==android.media.AudioManager.RINGER_MODE_NORMAL, vibrate=actual==android.media.AudioManager.RINGER_MODE_VIBRATE;
        int icon=ringing?R.drawable.ic_sound:vibrate?R.drawable.ic_vibrate:R.drawable.ic_silent;
        int color=highContrast()?ink:ringing?(darkStyle()?0xff91F0A6:0xff12652E):vibrate?(darkStyle()?0xffFFD166:0xff825800):danger;
        compactControl(soundState,icon,getString(R.string.ui_sound_mode_1ff7ac)+mode+getString(R.string.ui_tap_to_change_f9652e),false);
        Drawable d=ColorfulArt.command(this,icon,color);d.setBounds(0,0,dp(28),dp(28));soundState.setCompoundDrawables(null,d,null,null);
    }
    private void refreshBattery(){if(batteryStatus!=null)refreshBattery(registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));}
    private void refreshBattery(Intent battery){
        if("controls".equals(screen)){controls.refreshBattery(battery);return;}
        if(batteryStatus==null||battery==null)return;
        int percent=batteryPercent(battery);if(percent<0)return;int status=battery.getIntExtra(BatteryManager.EXTRA_STATUS,BatteryManager.BATTERY_STATUS_UNKNOWN);boolean plugged=battery.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)!=0,charging=status==BatteryManager.BATTERY_STATUS_CHARGING,low=percent<=20;
        int color=highContrast()?ink:NativeLogic.batteryColor(percent);
        String state=percent+":"+plugged+":"+status+":"+color;if(state.equals(batteryStatus.getTag()))return;batteryStatus.setTag(state);
        batteryStatus.setTextColor(color);String batteryText=java.text.NumberFormat.getPercentInstance(getResources().getConfiguration().getLocales().get(0)).format(percent/100.0);batteryStatus.setText(low&&!plugged?getString(R.string.ess_low_battery_percent,batteryText):batteryText);
        batteryStatus.setContentDescription(getString(R.string.ui_battery_530c1c)+batteryText+batteryState(battery,percent)+(low&&!plugged&&percent>15?getString(R.string.ui_low_68a8af):""));
        batteryStatus.setCompoundDrawables(new BatteryDrawable(percent,color,dp(32),dp(20),charging),null,null,null);batteryStatus.setCompoundDrawablePadding(dp(6));
    }
    List<String> homeKeys(){Set<String> available=new LinkedHashSet<>(shortcuts.keys());return NeoLogic.keys(prefs.getString("tiles",DEFAULT_TILES),KEYS,available);}
    private String tileLabel(String key){int i=Arrays.asList(KEYS).indexOf(key);return i<0?shortcuts.label(key):labels()[i];}
    private Button tileFor(String key){int i=Arrays.asList(KEYS).indexOf(key);if(i>=0)return tile(i);Button b=button(shortcuts.label(key),surface,ink,()->{if(prefs.getInt("hold_ms",0)==0&&prefs.getBoolean("confirm_tiles",false))dialog().setTitle(getString(R.string.ui_open_65c3dd)+shortcuts.label(key)+"?").setNegativeButton(getString(R.string.ui_stay_here_48a9a8),null).setPositiveButton(getString(R.string.ui_open_fbb92f),(d,w)->shortcuts.launch(key)).show();else shortcuts.launch(key);});styleHomeTile(b,shortcuts.icon(key));design.colorful(b,R.drawable.ic_apps);shortcuts.styleCustom(b,key);applyAppLabelPreference(b);if(key.startsWith("app:"))appBadges.put(b,key);return b;}
    private final Set<String> visibleHomeKeys=new LinkedHashSet<>();
    private int visibleFavorites;
    private Map<String,?> homePrefs;
    private List<String> homeKeySnapshot=Collections.emptyList();
    private Configuration homeConfig;
    private Map<String,?> homePreferences(){
        Map<String,Object> snapshot=new HashMap<>(prefs.getAll());
        // Gallery journals and derived automatic colors do not affect the existing Home.
        snapshot.keySet().removeIf(k->k.startsWith("gallery_")||k.startsWith("tile_auto:"));
        return snapshot;
    }
    private void refreshHomeStatus(){refreshClock();refreshBattery();refreshNetwork();refreshAudio();refreshNotices();people.refreshMissed();}
    private boolean homeCanReuse(){
        return !homeDirty&&root!=null&&root.isAttachedToWindow()&&homePrefs!=null
                &&homePrefs.equals(homePreferences())&&homeKeySnapshot.equals(homeKeys())&&homeConfig!=null
                &&homeConfig.equals(getResources().getConfiguration())
                &&!prefs.getBoolean("dynamic_colors",false);
    }
    boolean homeUsesPackage(String pkg){
        if(pkg==null)return true;
        for(String key:homeKeySnapshot)if(pkg.equals(shortcuts.sourcePackage(key)))return true;
        for(String key:prefs.getStringSet("custom_apps",Collections.emptySet()))if(pkg.equals(shortcuts.sourcePackage(key))&&Arrays.asList(prefs.getString("tiles",DEFAULT_TILES).split(",")).contains(key))return true;
        return false;
    }
    void home() {
        start("home", getString(R.string.app_name));
        returnToMore=false;morePage=0;visibleHomeKeys.clear();visibleFavorites=0;
        Configuration config=getResources().getConfiguration();
        homeConfig=new Configuration(config);homePrefs=homePreferences();homeDirty=false;
        boolean shortScreen=config.screenHeightDp<480;boolean tiny=config.screenHeightDp<360;
        LinearLayout hero=vertical();hero.setPadding(dp(12),dp(4),dp(12),dp(6));design.hero(hero);
        clock=text("",shortScreen||config.screenWidthDp<350?32:Typography.CLOCK,highContrast()?ink:Color.WHITE,true);
        date=text("",Typography.SECONDARY,highContrast()?muted:Color.WHITE,false);batteryStatus=text("",Typography.STATUS,highContrast()?muted:Color.WHITE,false);
        LinearLayout status=horizontal();status.setGravity(Gravity.CENTER_VERTICAL);status.setBackground(design.shape(highContrast()?surface:0xff102C4D,0,12));status.setPadding(dp(6),dp(2),dp(6),dp(2));status.addView(batteryStatus,new LinearLayout.LayoutParams(0,-2,1));
        if(network.supported()&&prefs.getBoolean("show_network",true)){networkStatus=text("",Typography.STATUS,muted,false);networkStatus.setGravity(Gravity.CENTER_VERTICAL);if(!permissions.has(Manifest.permission.READ_PHONE_STATE)){networkStatus.setOnClickListener(v->{if(!permissions.has(Manifest.permission.READ_PHONE_STATE))permit(Manifest.permission.READ_PHONE_STATE,221);});installHold(networkStatus);}status.addView(networkStatus,new LinearLayout.LayoutParams(0,-2,1));refreshNetwork();}
        if(prefs.getBoolean("show_audio_mode",true)){
            soundState=button(R.string.ui_ringtone_13951e,surface,ink,controls::cycleRinger);
            
            refreshAudio();
            LinearLayout.LayoutParams audioParams=new LinearLayout.LayoutParams(0,-2,1);audioParams.setMarginStart(dp(4));status.addView(soundState,audioParams);
        }
        LinearLayout top=horizontal();top.setGravity(Gravity.CENTER_VERTICAL);LinearLayout timeBlock=vertical();
        boolean sideDate=shortScreen&&config.screenWidthDp>=500&&config.fontScale*scale<=1.4f;
        if(sideDate){top.addView(clock,new LinearLayout.LayoutParams(0,-2,1));add(timeBlock,date,0);}
        else{add(timeBlock,clock,0);add(timeBlock,date,0);}
        top.addView(timeBlock,new LinearLayout.LayoutParams(0,-2,1));
        Button mic=button("",surface,ink,assistant::open);compactControl(mic,R.drawable.ic_voice,getString(R.string.ui_assistant_4bd9b3),false);design.colorful(mic,R.drawable.ic_voice);Drawable microphone=ColorfulArt.icon(this,R.drawable.ic_voice,Color.WHITE);microphone.setBounds(0,0,dp(tiny?30:44),dp(tiny?30:44));mic.setCompoundDrawables(null,microphone,null,null);mic.setMinHeight(dp(56));mic.setMinimumHeight(dp(56));LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(dp(tiny?52:68),dp(tiny?56:68));fp.setMarginStart(dp(8));top.addView(mic,fp);
        if(top.getParent()==null)add(hero,top,tiny?0:shortScreen?4:8);add(hero,status,0);if(tiny){date.setVisibility(View.GONE);clock.setTextSize(24*scale);hero.setPadding(dp(6),0,dp(6),0);}add(body,hero,6);refreshBattery();refreshClock();
        LinearLayout grid=vertical();body.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        List<String> keys=homeKeys();homeKeySnapshot=new ArrayList<>(keys);
        List<PeopleModule.Person> favorites=people.homeFavorites();
        LinearLayout footer=horizontal();footer.setGravity(Gravity.BOTTOM);
        Button more=button(R.string.ui_more_functions_13a8b4,surface,ink,this::moreFeatures);
        moreButton=more;more.setMaxLines(2);if(tiny){more.setMinHeight(dp(48));more.setMinimumHeight(dp(48));}more.setEllipsize(android.text.TextUtils.TruncateAt.END);
        addNav(footer,more,0);
        LinearLayout.LayoutParams footerParams=new LinearLayout.LayoutParams(-1,-2);footerParams.topMargin=dp(8);body.addView(footer,footerParams);
        if(prefs.getBoolean("show_sos",false)){
            Button sos=button("",surface,danger,this::sos);compactControl(sos,R.drawable.ic_sos,getString(R.string.ui_sos_help_b82a5c),false);design.emergency(sos);
            sos.setMinHeight(dp(56));sos.setMinimumHeight(dp(56));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(4);body.addView(sos,sp);
        }
        LinearLayout host=body;
        int[] lastSize={-1,-1};
        grid.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if(body!=host||!"home".equals(screen)||(r-l)==0||(b-t)<0)return;
            if((r-l)==lastSize[0]&&(b-t)==lastSize[1])return;lastSize[0]=r-l;lastSize[1]=b-t;
            grid.post(()->{if(body==host&&"home".equals(screen)&&grid.isAttachedToWindow()&&!isFinishing()&&!isDestroyed())renderHomeGrid(grid,keys,favorites);});
        });
        people.refreshMissed();
    }
    private boolean previewFromAppearance;
    private void previewHomeFromAppearance(){previewFromAppearance=true;renderPreview();}
    private void previewHome(){previewFromAppearance=false;renderPreview();}
    private void renderPreview(){
        start("home_preview",getString(R.string.senior_preview));
        setting(R.string.ui_home_columns_c6ec13,columnLabel(),()->chooseColumns(this::renderPreview));
        setting(R.string.ui_text_size_516474,scaleNames()[scaleIndex()],()->chooseScale(this::renderPreview));
        Switch labels=new Switch(this);labels.setText(R.string.show_app_labels);labels.setTextColor(ink);labels.setTextSize(Typography.LABEL*scale);labels.setMinHeight(dp(64));labels.setPadding(dp(16),dp(8),dp(16),dp(8));background(labels,surface,line,12);labels.setChecked(prefs.getBoolean("show_app_labels",true));labels.setOnCheckedChangeListener((b,on)->{prefs.edit().putBoolean("show_app_labels",on).apply();invalidateHome();renderPreview();});installHold(labels);add(body,labels,8);
        List<String> keys=homeKeys();List<PeopleModule.Person> favorites=people.homeFavorites();
        ArrayList<Button> tiles=new ArrayList<>(), portraits=new ArrayList<>();for(String key:keys)tiles.add(tileFor(key));
        int pos=NativeLogic.favoriteStart(tiles.size(),prefs.getBoolean("favorite_first",false));
        for(PeopleModule.Person person:favorites){Button tile=people.homeFavoriteButton(person);tiles.add(pos++,tile);portraits.add(tile);}
        int width=Math.max(48,Math.min(getResources().getConfiguration().screenWidthDp,700)-36),cols=homeColumns(width),gap=dp(8);
        int cw=Math.max(1,(dp(width)-gap*(cols-1))/cols);
        for(int i=0;i<tiles.size();i+=cols){
            int height=dp(84);LinearLayout row=horizontal();
            for(int k=i;k<Math.min(tiles.size(),i+cols);k++)height=Math.max(height,design.measureTileHeight(tiles.get(k),cw));
            for(int k=0;k<cols;k++){
                LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,height,1);cell.setMarginStart(k==0?0:gap);
                if(i+k>=tiles.size()){row.addView(new View(this),cell);continue;}
                Button tile=tiles.get(i+k);HoldPress.cancel(tile);tile.setOnTouchListener(null);tile.setOnClickListener(null);tile.setClickable(false);tile.setLongClickable(false);tile.setFocusable(false);design.fitIconOnly(tile,cw,height);row.addView(tile,cell);
            }
            add(body,row,8);
        }
        people.fillHomePhotos(favorites,portraits);appBadges.clear();recentTile=null;notificationTile=null;
    }
    private int homeColumns(int widthDp){
        TextView probe=text("MMMMM",Typography.LABEL,ink,true);
        int textDp=(int)Math.ceil(probe.getPaint().measureText("MMMMM")/getResources().getDisplayMetrics().density)+12;
        return NativeLogic.adaptiveColumns(prefs.getInt("columns",2),widthDp,prefs.getBoolean("show_app_labels",true)?textDp:48);
    }
    private void renderHomeGrid(LinearLayout grid,List<String> keys,List<PeopleModule.Person> favorites){
        grid.removeAllViews();appBadges.clear();visibleHomeKeys.clear();visibleFavorites=0;notificationTile=null;recentTile=null;
        int width=grid.getWidth(),height=grid.getHeight();if(width<=0||height<=0){updateOverflowBadge();return;}
        int cols=homeColumns(Math.round(width/getResources().getDisplayMetrics().density));
        // Account for actual measured text, font scaling and system insets, rather than assuming a screen height.
        int gap=dp(8),cellWidth=Math.max(1,(width-gap*(cols-1))/cols);
        ArrayList<Button> candidates=new ArrayList<>();
        for(String key:keys)candidates.add(tileFor(key));
        int favoriteStart=NativeLogic.favoriteStart(candidates.size(),prefs.getBoolean("favorite_first",false));
        int favoriteEnd=favoriteStart+favorites.size();
        for(int i=0;i<favorites.size();i++)candidates.add(favoriteStart+i,people.homeFavoriteButton(favorites.get(i)));
        int[] heights=new int[candidates.size()];
        for(int i=0;i<candidates.size();i++){
            Button b=candidates.get(i);heights[i]=Math.max(dp(84),design.measureTileHeight(b,cellWidth));
        }
        int count=NativeLogic.fittingPrefix(height,cols,gap,heights);
        if(count<Math.min(candidates.size(),cols)&&height>=dp(48)){for(int i=0;i<candidates.size();i++){Button b=candidates.get(i);design.compactTile(b);heights[i]=Math.max(dp(48),design.measureTileHeight(b,cellWidth));}count=NativeLogic.fittingPrefix(height,cols,gap,heights);}
        int[] rowHeights=NativeLogic.rowHeights(height,cols,gap,dp(40),heights,count);
        notificationTile=null;recentTile=null;
        for(int i=0;i<count;i+=cols){
            LinearLayout row=horizontal();row.setGravity(Gravity.FILL_VERTICAL);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,rowHeights[i/cols]);rp.bottomMargin=i+cols<count?gap:0;grid.addView(row,rp);
            for(int k=0;k<cols;k++){
                int pos=i+k;LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-1,1);cp.setMarginStart(k==0?0:gap);
                if(pos>=count){row.addView(new View(this),cp);continue;}
                Button b=candidates.get(pos);design.fitIconOnly(b,cellWidth,rowHeights[i/cols]);row.addView(b,cp);
                if(pos>=favoriteStart&&pos<favoriteEnd)visibleFavorites++;
                else{String key=keys.get(NativeLogic.functionIndex(pos,favoriteStart,favorites.size()));visibleHomeKeys.add(key);if("recent".equals(key))recentTile=b;if("notifications".equals(key))notificationTile=b;}
            }
        }
        appBadges.entrySet().removeIf(entry->!entry.getKey().isAttachedToWindow());
        if(visibleFavorites>0)people.fillHomePhotos(favorites.subList(0,visibleFavorites),candidates.subList(favoriteStart,favoriteStart+visibleFavorites));
        missedLabel();refreshNotices();
        if(!fullyDrawn){
            ViewTreeObserver observer=grid.getViewTreeObserver();
            observer.addOnDrawListener(new ViewTreeObserver.OnDrawListener(){
                private boolean posted;
                @Override public void onDraw(){
                    if(posted)return;
                    posted=true;
                    handler.post(()->{
                        if(observer.isAlive())observer.removeOnDrawListener(this);
                        if(!fullyDrawn&&"home".equals(screen)&&grid.isAttachedToWindow()&&!isFinishing()&&!isDestroyed()){
                            fullyDrawn=true;
                            reportFullyDrawn();
                        }
                    });
                }
            });
        }
    }
    private void moreFeatures(){
        returnToMore=false;start("more",getString(R.string.ui_more_functions_13a8b4));people.refreshMissed();
        ArrayList<Button> tiles=new ArrayList<>();Map<String,Button> keyed=new LinkedHashMap<>();
        LinkedHashSet<String> order=new LinkedHashSet<>();for(String key:homeKeys())if(!visibleHomeKeys.contains(key))order.add(key);for(String key:KEYS)if(!visibleHomeKeys.contains(key))order.add(key);for(String key:shortcuts.keys())if(!visibleHomeKeys.contains(key))order.add(key);
        for(String key:order){Button b=tileFor(key);keyed.put(key,b);tiles.add(b);}
        List<PeopleModule.Person> fav=people.homeFavorites();List<PeopleModule.Person> remaining=new ArrayList<>(fav.subList(Math.min(visibleFavorites,fav.size()),fav.size()));List<Button> favoriteButtons=new ArrayList<>();for(PeopleModule.Person p:remaining){Button b=people.homeFavoriteButton(p);tiles.add(b);favoriteButtons.add(b);}
        new NativePager(this,body,tiles,morePage,this::home,n->morePage=n,()->{recentTile=keyed.get("recent");notificationTile=keyed.get("notifications");refreshNotices();people.fillHomePhotos(remaining,favoriteButtons);});
    }
    void styleHomeTile(Button b,Drawable icon){
        b.setMinHeight(dp(84));b.setMinimumHeight(dp(84));b.setTextSize(Typography.LABEL*scale);b.setPadding(dp(6),dp(5),dp(6),dp(5));
        b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));b.setMinLines(2);b.setMaxLines(2);b.setEllipsize(android.text.TextUtils.TruncateAt.END);b.setGravity(Gravity.CENTER);if(b instanceof TileButton)((TileButton)b).tile=true;icon.setBounds(0,0,dp(44),dp(44));b.setCompoundDrawables(null,icon,null,null);b.setCompoundDrawablePadding(dp(4));
    }
    private void applyAppLabelPreference(Button b){
        if(prefs.getBoolean("show_app_labels",true))return;
        b.setContentDescription(b.getText());b.setText("");b.setMinLines(0);b.setTextSize(0);b.setIncludeFontPadding(false);b.setCompoundDrawablePadding(0);
        design.prepareIconOnly(b,dp(84));
    }
    private Button tile(int i) {
        String key=KEYS[i];String label=key.equals("notifications")?getString(R.string.ui_notifications_4d0418):key.equals("recent")?getString(R.string.ui_calls_822820):labels()[i];
        Button b=button(label,surface,ink,()->{boolean fromMore="more".equals(screen);if(prefs.getInt("hold_ms",0)==0&&prefs.getBoolean("confirm_tiles",false))dialog().setTitle(getString(R.string.ui_open_65c3dd)+labels()[i]+"?").setNegativeButton(getString(R.string.ui_stay_here_48a9a8),null).setPositiveButton(getString(R.string.ui_open_fbb92f),(d,w)->{returnToMore=fromMore;openFeature(key);}).show();else{ returnToMore=fromMore;openFeature(key); }});
        Drawable d=ColorfulArt.icon(this,ICONS[i],accent);styleHomeTile(b,d);design.colorful(b,ICONS[i]);applyAppLabelPreference(b);
        if(key.equals("torch")&&!getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)){b.setEnabled(false);b.setContentDescription(label+" — "+getString(R.string.ui_flashlight_unavailable_089310));}
        if(key.equals("chat")||key.equals("message"))appBadges.put(b,key);
        if(key.equals("recent"))b.setContentDescription(getString(R.string.ui_recent_calls_7b4daf)+(missedCount()>0?", "+missedCount()+getString(R.string.ui_missed_6c7447):""));
        return b;
    }

    boolean launch(Intent i) {
        try {
            startActivity(i);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
    
    void unavailable() {
        dialog().setIcon(R.drawable.art_shield).setTitle(getString(R.string.ui_function_unavailable_2a6404)).setMessage(getString(R.string.ui_your_phone_cannot_open_this_function_you_c_96a89f)).setPositiveButton(getString(R.string.ui_ok_1896db), null).show();
    }
    
    void external(Intent i) {
        if (!launch(i)) unavailable();
    }
    
    private void packageApp(String... names) {
        for (String n : names) {
            Intent i = getPackageManager().getLaunchIntentForPackage(n);
            if (i != null && launch(i)) return;
        }
        unavailable();
    }
    
    /** Open the SMS app as from Home, not an empty compose intent. */
    private void openMessages() {
        try {
            String sms = Telephony.Sms.getDefaultSmsPackage(this);
            if (sms != null) {
                Intent main = getPackageManager().getLaunchIntentForPackage(sms);
                if (main != null && launch(main)) return;
            }
        } catch (RuntimeException ignored) {
            // OEM/package availability may change between lookup and launch.
        }
        // Public Android messaging category; no SMS permission or compose fallback.
        external(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    void openFeature(String key) {
        switch (key) {
        case "phone":
            dialer();
            break;
        
        case "contacts":
            contacts();
            break;
        
        case "message":
            openMessages();
            break;
        
        case "chat":
            packageApp("com.whatsapp", "com.whatsapp.w4b");
            break;
        
        case "camera":
            external(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));
            break;
        
        case "photo":
            media();
            break;
        
        case "clock":
            alarms();
            break;
        
        case "torch": controls.toggleTorch(); break;
        case "controls": controls.show(); break;
        
        case "web":
            external(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/")));
            break;
        
        case "maps":
            external(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")));
            break;
        
        case "apps":
            apps();
            break;
        
        case "notifications":
            notifications();
            break;
        
        case "recent":
            if(missedCount()>0)people.recentMissed();else people.recent();
            break;
        
        }
    }
    
    void openSystemCalls(){if(!launch(new Intent(Intent.ACTION_VIEW,CallLog.Calls.CONTENT_URI)))systemDial("");}
    void dial(String number) {
        String digits=BigLogic.dialDigits(number); boolean normal=NativeLogic.validPhone(number)&&digits.matches("\\+?[0-9]+");
        try{android.telephony.TelephonyManager tm=getSystemService(android.telephony.TelephonyManager.class);if(tm!=null){if(Build.VERSION.SDK_INT>=29){if(tm.isEmergencyNumber(digits))normal=false;}else if(android.telephony.PhoneNumberUtils.isEmergencyNumber(digits))normal=false;}else normal=false;}catch(RuntimeException e){normal=false;}
        if(digits.equals("112")||digits.equals("911"))normal=false;
        if(!normal){systemDial(number);return;}
        if(checkSelfPermission(Manifest.permission.CALL_PHONE)!=PackageManager.PERMISSION_GRANTED){pendingCall=number;try{requestPermissions(new String[]{Manifest.permission.CALL_PHONE},219);}catch(RuntimeException e){pendingCall=null;systemDial(number);}return;}
        if(!launch(new Intent(Intent.ACTION_CALL,Uri.fromParts("tel",digits,null))))systemDial(number);
    }
    private String pendingCall;
    void systemDial(String number){external(new Intent(Intent.ACTION_DIAL,Uri.fromParts("tel",number,null)));
    }
    
    private void dialer() {
        start("phone", getString(R.string.ui_phone_398dc6));
        final ScrollView viewport=scrollHost;
        LinearLayout core=vertical();
        add(body,core,0);
        EditText n=new EditText(this);dialField=n;
        n.setInputType(InputType.TYPE_CLASS_PHONE);
        n.setSingleLine(true);
        n.setShowSoftInputOnFocus(false);
        styleInput(n);
        n.setTextSize(Typography.NUMBER*scale);
        n.setHint(getString(R.string.ui_phone_number_13d97f));
        // The native editable node supplies both text and its localized hint to accessibility.
        n.setTextDirection(View.TEXT_DIRECTION_LTR);
        n.setGravity(Gravity.CENTER);
        // Keep the native single-line editor, horizontal scrolling and selection handles.
        n.setHorizontallyScrolling(true);
        if(!restoredDial.isEmpty()){n.setText(restoredDial);n.setSelection(n.length());restoredDial="";}
        add(core,n,12);

        LinearLayout keypad=vertical();
        // Telephone digit positions stay conventional in RTL locales.
        keypad.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        add(core,keypad,12);
        List<Button> digitButtons=new ArrayList<>(12);
        String[] keys={"1","2","3","4","5","6","7","8","9","*","0","#"};
        for(int i=0;i<4;i++){
            LinearLayout row=horizontal();
            for(int j=0;j<3;j++){
                String key=keys[i*3+j];
                Button digit=button(key,surface,ink,()->{
                    replaceDialSelection(n,key);
                    controls.dialFeedback(key);
                });
                design.keypad(digit);
                digit.setSoundEffectsEnabled(false);
                // sp, not scaledDensity or geometry-driven pixel text resizing.
                digit.setTextSize(Typography.DIGIT*scale);
                digit.setMinHeight(dp(56));digit.setMinimumHeight(dp(56));
                digit.setMinWidth(0);digit.setMinimumWidth(0);
                digit.setPadding(dp(6),dp(6),dp(6),dp(6));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
                lp.setMarginStart(j==0?0:dp(8));
                row.addView(digit,lp);
                digitButtons.add(digit);
            }
            add(keypad,row,i==3?0:8);
        }

        LinearLayout editRow=horizontal();
        Button plus=button("+",surface,ink,()->{if(n.getText().toString().indexOf('+')<0)n.getText().insert(0,"+");});
        plus.setContentDescription(getString(R.string.ui_enter_international_prefix_125c95));
        addNav(editRow,plus,0);
        plus.setTextSize(Typography.DIGIT*scale);
        Button erase=button(R.string.ui_delete_digit_cbd489,surface,ink,()->{
            int s=n.getSelectionStart(),e=n.getSelectionEnd();
            if(s<0||e<0)return;
            int from=Math.min(s,e),to=Math.max(s,e);
            if(from<to)n.getText().delete(from,to);
            else if(from>0){int index=from-1;while(index>0&&"0123456789+*#".indexOf(n.getText().charAt(index))<0)index--;n.getText().delete(index,from);}
        });
        addNav(editRow,erase,8);
        compactControl(erase,R.drawable.ic_erase,getString(R.string.ui_delete_digit_cbd489),false);
        erase.setMinHeight(dp(56));erase.setMinimumHeight(dp(56));
        plus.getLayoutParams().height=ViewGroup.LayoutParams.MATCH_PARENT;
        erase.getLayoutParams().height=ViewGroup.LayoutParams.MATCH_PARENT;
        add(core,editRow,12);
        n.addTextChangedListener(new TextWatcher(){boolean busy;public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int count){}public void afterTextChanged(Editable e){if(busy||!e.toString().matches("[+0-9 ()*#-]*"))return;String raw=BigLogic.dialDigits(e.toString());if(!raw.matches("\\+?[0-9]+"))return;String formatted=android.telephony.PhoneNumberUtils.formatNumber(raw,phoneRegion());if(formatted!=null&&!formatted.equals(e.toString())){int count=BigLogic.dialDigits(e.subSequence(0,Math.min(e.length(),Math.max(0,n.getSelectionStart()))).toString()).length();busy=true;e.replace(0,e.length(),formatted);n.setSelection(BigLogic.cursorAfterDigits(formatted,count));busy=false;}}});
        Button callButton=button(R.string.ui_call_727b37,design.callFill(),design.callInk(),()->{
            String num=n.getText().toString().trim();
            if(NativeLogic.validDialInput(num))dial(num);
            else message(getString(R.string.ui_check_number_1d216a),getString(R.string.ui_enter_a_phone_number_before_calling_3b46c4));
        });
        design.callAction(callButton);
        add(core,callButton,12);

        // Suggestions and optional save action only follow the stable dialing controls.
        // No invisible placeholder rows. On a small viewport, scroll to the results.
        dialSuggestions=new DialSuggestions(this,n);
        Button save=button(R.string.ui_save_contact_921501,surface,ink,()->{
            String number=n.getText().toString().trim();
            if(!NativeLogic.validPhone(number))return;
            PeopleModule.Person existing=dialSuggestions.exactMatch();
            if(existing!=null){
                external(new Intent(Intent.ACTION_EDIT,ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI,existing.id())));
                return;
            }
            Intent edit=new Intent(Intent.ACTION_INSERT_OR_EDIT);
            edit.setType(ContactsContract.Contacts.CONTENT_ITEM_TYPE);
            edit.putExtra(ContactsContract.Intents.Insert.PHONE,number);
            external(edit);
        });
        add(body,save,8);
        Runnable saveVisibility=()->{
            boolean valid=NativeLogic.validPhone(n.getText().toString());
            save.setVisibility(valid?View.VISIBLE:View.GONE);
            if(valid)save.setText(dialSuggestions.exactMatch()!=null?R.string.ui_edit_contact_06cfca:R.string.ui_save_contact_921501);
        };
        n.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int af){}
            public void onTextChanged(CharSequence s,int st,int before,int count){}
            public void afterTextChanged(Editable e){saveVisibility.run();}
        });
        saveVisibility.run();

        // The size budget is independent of the number of matches and their loading.
        // Use the actually laid-out viewport and minimum native button height; large
        // text can expand wrap_content rows and fall back to scrolling.
        Runnable fitKeys=()->{
            if(dialField!=n||viewport==null||viewport.getHeight()<=0||core.getHeight()<=0)return;
            int suggestionBudget=dialSuggestions.visible()?dp(72):0;
            int saveSpace=save.getVisibility()==View.VISIBLE?save.getHeight()+dp(8):0;
            int nonKeys=core.getHeight()-keypad.getHeight()+3*dp(8)+saveSpace+body.getPaddingTop()+body.getPaddingBottom();
            int height=NativeLogic.dialKeyHeight(viewport.getHeight(),nonKeys,suggestionBudget,dp(56),dp(128));
            for(Button key:digitButtons)if(key.getMinimumHeight()!=height){key.setMinHeight(height);key.setMinimumHeight(height);}
        };
        dialSuggestions.setOnUpdate(()->{saveVisibility.run();if(viewport!=null)viewport.post(fitKeys);});
        if(viewport!=null){
            viewport.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->fitKeys.run());
            // The body can resize independently of the viewport when the save
            // action appears, including when dial suggestions are disabled.
            body.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
                if (b-t != ob-ot) viewport.post(fitKeys);
            });
            viewport.post(fitKeys);
        }
        controls.prepareDialSpeech();
    }

    private void replaceDialSelection(EditText field,String value){
        int a=field.getSelectionStart(),b=field.getSelectionEnd();
        int start=a<0||b<0?field.length():Math.min(a,b);
        int end=a<0||b<0?field.length():Math.max(a,b);
        field.getText().replace(start,end,value);
    }

    void pick(int code) {
        try {
            startActivityForResult(new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI), code);
        } catch (ActivityNotFoundException e) {
            unavailable();
        }
    }
    
    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if(SettingsTransfer.handle(this,request,result,data))return;
        if(request==PeopleModule.CONTACT_PHOTO){people.photoResult(result,data);return;}
        if (gallery.result(request,result)) return;
        if (request == PICK_MEDIA && result == RESULT_OK && data != null && data.getData() != null) {
            gallery.resetAlbum();showMedia(data.getData());
            return;
        }
        if (result != RESULT_OK || data == null || data.getData() == null || request < PICK_FAVORITE || request > PICK_SOS2) return;
        try (Cursor cursor = getContentResolver().query(data.getData(), new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER}, null, null, null);) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                String number = cursor.getString(1);
                if (request == PICK_FAVORITE) {
                    people.addFavorite(name,number);
                    if("quick_settings".equals(screen))people.configureQuick();else people.showFavorites();
                } else {
                    String k = request == PICK_SOS1 ? "sos1" : "sos2";
                    SharedPreferences.Editor edit=prefs.edit();
                    if(request==PICK_SOS1&&prefs.getString("sos1","").isEmpty()&&!prefs.getString("sos2","").isEmpty()){
                        edit.putString("sos1",prefs.getString("sos2","")).putString("sos2",name+"\n"+number);
                    }else edit.putString(k,name+"\n"+number);
                    edit.apply();
                    sos();
                }
            }
        } catch (Exception e) {
            unavailable();
        }
    }
    
    void contacts() { people.show(); }

    Locale locale(){return getResources().getConfiguration().getLocales().get(0);}
    // A locale fallback is only for visual dial formatting, never for contact identity or WhatsApp.
    String phoneRegion(){String region=people.phoneRegion();if(!region.isEmpty())return region;Locale systemLocale=Build.VERSION.SDK_INT>=33?getSystemService(LocaleManager.class).getSystemLocales().get(0):android.content.res.Resources.getSystem().getConfiguration().getLocales().get(0);String c=systemLocale.getCountry();return c.isEmpty()?"ZZ":c;}
    private String verifiedEmergencyNumber(){
        if(Build.VERSION.SDK_INT>=29)try{android.telephony.TelephonyManager tm=getSystemService(android.telephony.TelephonyManager.class);if(tm!=null&&UsabilityLogic.general112(tm.getNetworkCountryIso())&&tm.isEmergencyNumber("112"))return "112";}catch(RuntimeException ignored){}
        return "";
    }
    void sos() {
        start("sos", getString(R.string.ui_help_3df4de));
        info(getString(R.string.ui_enter_the_local_emergency_number_in_the_sy_3bc1da));
        String emergency=verifiedEmergencyNumber();
        Button b = button((emergency.isEmpty()?"":emergency+" · ")+getString(R.string.ui_emergency_calls_7d1d8d), surface, danger, ()->dialog().setTitle(getString(R.string.ui_open_the_phone_app_7cbeb8)).setMessage(getString(R.string.ui_enter_the_local_emergency_number_in_the_sy_3bc1da)).setNegativeButton(getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(getString(R.string.ui_open_phone_5f3bbc),(d,w)->systemDial(verifiedEmergencyNumber())).show());
        background(b, surface, danger, 18);
        add(body, b, 18);
        action(R.string.ui_open_maps_to_share_your_location_b9f632,()->external(new Intent(Intent.ACTION_VIEW,Uri.parse("geo:0,0?q="))));
        heading(getString(R.string.ui_trusted_people_00e246));
        for (int i = 1; i <= 2; i++) {
            final int index = i;
            String k = "sos" + i;
            String[] x = prefs.getString(k, "").split("\n", 2);
            if (x.length == 2) {
                primary(getString(R.string.ui_call_4ca746) + x[0], ()->dial(x[1]));
                action(getString(R.string.ui_edit_or_remove_contact_eb4b04) + i, ()->dialog().setItems(new String[]{getString(R.string.ui_choose_from_contacts_ea530f), getString(R.string.ui_remove_9b4acd)}, (d,w)->{
                    if (w == 0) pick(index == 1 ? PICK_SOS1 : PICK_SOS2); else {
                        SharedPreferences.Editor edit=prefs.edit();
                        String next=prefs.getString("sos2","");
                        if(index==1&&!next.isEmpty())edit.putString("sos1",next).remove("sos2");else edit.remove(k);
                        edit.apply();sos();
                    }
                }).show());
            } else action(getString(R.string.ui_set_contact_d3ce8f) + i, ()->pick(index == 1 ? PICK_SOS1 : PICK_SOS2));
        }
    }
    
    void media() {
        gallery.open();
    }
    
    void pickMedia(String type){pickMedia(type,PICK_MEDIA);}
    void pickMedia(String type,int request) {
        try {
            Intent i;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    && android.os.ext.SdkExtensions.getExtensionVersion(Build.VERSION_CODES.R) >= 2)) {
                try {
                    startActivityForResult(new Intent(MediaStore.ACTION_PICK_IMAGES).setType(type),request);
                    return;
                } catch (ActivityNotFoundException | SecurityException ignored) {
                }
            }
            i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type);
            startActivityForResult(i, request);
        } catch (ActivityNotFoundException | SecurityException e) {
            unavailable();
        }
    }
    
    Button mediaControl(LinearLayout row,int label,int symbol,Runnable action){Button b=button(getString(label),surface,ink,action);compactControl(b,symbol,getString(label),false);row.addView(b,navParams(row.getChildCount()==0?0:4));return b;}
    private void openVideo(VideoView view){
        long token=videoState.open();
        view.setOnPreparedListener(player->{
            if(view!=activeVideo||!videoState.prepared(token))return;
            try{
                if(videoPosition>0)view.seekTo(videoPosition);
                if(videoState.requested()&&resumed)view.start();else view.pause();
                updateVideoControl();
            }catch(RuntimeException e){suspendVideo();if(resumed)info(getString(R.string.ui_cannot_play_this_video_049057));}
        });
        view.setOnCompletionListener(player->{if(view==activeVideo&&videoState.current(token)){videoState.completed(token);videoPosition=0;updateVideoControl();}});
        view.setOnErrorListener((player,what,extra)->{
            if(view==activeVideo&&videoState.current(token)){suspendVideo();videoPosition=0;if(resumed)info(getString(R.string.ui_cannot_play_this_video_049057));}
            return true;
        });
        try{view.setVideoURI(videoUri);}catch(RuntimeException e){suspendVideo();if(resumed)info(getString(R.string.ui_cannot_play_this_video_049057));}
    }
    private void updateVideoControl(){
        if(videoControl!=null)compactControl(videoControl,
                videoState.requested()?R.drawable.ic_pause:R.drawable.ic_play,
                getString(R.string.ui_play_pause_577a66),false);
    }
    private void createVideo(){
        if(videoHost==null)return;
        VideoView view=new VideoView(this);
        activeVideo=view;
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER);
        videoHost.addView(view,lp);
        openVideo(view);
    }
    private void toggleVideo(){
        if(videoHost==null||!resumed)return;
        boolean play=videoState.toggle();
        if(!videoState.opened()){if(play)createVideo();}
        else if(videoState.ready()&&activeVideo!=null){
            try{if(play)activeVideo.start();else activeVideo.pause();}
            catch(RuntimeException e){suspendVideo();info(getString(R.string.ui_cannot_play_this_video_049057));}
        }
        updateVideoControl();
    }
    private void suspendVideo(){
        VideoView view=activeVideo;
        boolean ready=videoState.ready()&&!videoState.finished();
        videoState.suspend();
        activeVideo=null;
        updateVideoControl();
        if(view==null)return;
        if(ready)try{videoPosition=view.getCurrentPosition();}catch(RuntimeException ignored){}
        view.setOnPreparedListener(null);view.setOnCompletionListener(null);view.setOnErrorListener(null);
        try{view.stopPlayback();}catch(RuntimeException ignored){}
        if(videoHost!=null)videoHost.removeView(view);
    }
    private void releaseVideo(){
        suspendVideo();videoHost=null;videoControl=null;videoUri=null;videoPosition=0;
    }
    void showMedia(Uri uri) {
        String mime;try{mime=getContentResolver().getType(uri);}catch(RuntimeException e){unavailable();return;}
        if (mime != null && mime.startsWith("video/")) {
            start("video", getString(R.string.ui_videos_bc17c1));
            videoHost=new FrameLayout(this);videoUri=uri;videoPosition=0;
            body.addView(videoHost,scrollHost==null?new LinearLayout.LayoutParams(-1,0,1):new LinearLayout.LayoutParams(-1,dp(Math.min(480,Math.max(240,getResources().getConfiguration().screenHeightDp/2)))));
            LinearLayout tools=horizontal();videoControl=mediaControl(tools,R.string.ui_play_pause_577a66,R.drawable.ic_play,this::toggleVideo);gallery.actions(uri,tools);add(body,tools,4);
            createVideo();
            gallery.navigation(uri);
        
            return;
        }
        start("photo_view", getString(R.string.ui_photo_f0a439));
        ZoomImageView v = new ZoomImageView(this);
        v.setContentDescription(getString(R.string.ui_photo_selected_2c5e43));
        v.setSwipeListener(direction->gallery.move(uri,direction));v.setDoubleTapEnabled(prefs.getInt("hold_ms",0)==0);
        v.setBackgroundColor(bg);
        body.addView(v,scrollHost==null?new LinearLayout.LayoutParams(-1,0,1):new LinearLayout.LayoutParams(-1,dp(Math.min(560,Math.max(280,getResources().getConfiguration().screenHeightDp/2)))));
        final int decodeLimit=Math.min(4096,Math.max(1600,2*Math.max(getResources().getDisplayMetrics().widthPixels,getResources().getDisplayMetrics().heightPixels)));
        LinearLayout loading=loading(getString(R.string.ui_loading_photo_a3490d));
        loadRead(()->{
            try{if (Build.VERSION.SDK_INT >= 28) {
                android.graphics.ImageDecoder.Source source = android.graphics.ImageDecoder.createSource(getContentResolver(), uri);
                return android.graphics.ImageDecoder.decodeDrawable(source, (decoder,info,src)->{
                    int w = info.getSize().getWidth();
                    int h = info.getSize().getHeight();
                    int max = Math.max(w, h);
                    if (max > decodeLimit) decoder.setTargetSize(Math.max(1, decodeLimit * w / max), Math.max(1, decodeLimit * h / max));
                });
            } else {
                android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                try (java.io.InputStream in = getContentResolver().openInputStream(uri);) {
                    android.graphics.BitmapFactory.decodeStream(in, null, options);
                }
                options.inSampleSize = 1;
                while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > decodeLimit) options.inSampleSize *= 2;
                options.inJustDecodeBounds = false;
                try (java.io.InputStream in = getContentResolver().openInputStream(uri);) {
                    android.graphics.Bitmap bmp=android.graphics.BitmapFactory.decodeStream(in,null,options);return bmp==null?null:new BitmapDrawable(getResources(),MediaOrientation.apply(this,uri,bmp));
                }
            }
        }catch(Exception ex){return null;}
        }, drawable->{loading.setVisibility(View.GONE);if(drawable==null){message(getString(R.string.ui_photo_unavailable_471f3c),getString(R.string.ui_the_file_is_inaccessible_or_not_a_supporte_a6a703));return;}v.setImageDrawable(drawable);v.reset();});
        LinearLayout zoom=horizontal();mediaControl(zoom,R.string.ui_zoom_out_bde111,R.drawable.ic_zoom_out,()->v.zoomBy(1f/1.5f));mediaControl(zoom,R.string.ui_zoom_in_216c73,R.drawable.ic_zoom_in,()->v.zoomBy(1.5f));mediaControl(zoom,R.string.ui_fit_to_screen_f69733,R.drawable.ic_fit,v::reset);gallery.actions(uri,zoom);add(body,zoom,4);
        gallery.navigation(uri);
        
    }
    
    private void alarms() {
        start("clock", getString(R.string.ui_alarms_2d4937));
        LinearLayout row1=horizontal();
        row1.addView(alarmTile(R.string.ui_set_alarm_c9ffb5,R.drawable.ic_clock,true,()->external(new Intent(AlarmClock.ACTION_SET_ALARM))),navParams(0));
        row1.addView(alarmTile(R.string.ui_set_timer_f74eb8,R.drawable.ic_recent,false,()->external(new Intent(AlarmClock.ACTION_SET_TIMER))),navParams(8));
        add(body,row1,12);
        LinearLayout row2=horizontal();
        row2.addView(alarmTile(R.string.ui_show_alarms_95be32,R.drawable.ic_notification,false,()->external(new Intent(AlarmClock.ACTION_SHOW_ALARMS))),navParams(0));
        row2.addView(alarmTile(R.string.ui_open_clock_and_stopwatch_e54d2b,R.drawable.ic_more_functions,false,this::openClockApp),navParams(8));
        add(body,row2,12);
    }
    private Button alarmTile(int label,int icon,boolean primary,Runnable task){
        Button b=button(label,primary?accent:surface,primary?onAccent:ink,task);
        Drawable d=ColorfulArt.icon(this,icon,primary?onAccent:accent);
        d.setBounds(0,0,dp(36),dp(36));
        b.setCompoundDrawables(null,d,null,null);
        b.setCompoundDrawablePadding(dp(10));
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(120));b.setMinimumHeight(dp(120));
        b.setPadding(dp(12),dp(16),dp(12),dp(16));
        return b;
    }
    
    // Use the public alarm intent to identify the clock app, then open its main screen
    // if visible. Otherwise delegate to the supported alarm screen intent.
    private void openClockApp() {
        Intent alarmsIntent = new Intent(AlarmClock.ACTION_SHOW_ALARMS);
        try {
            PackageManager pm = getPackageManager();
            ResolveInfo clock = pm.resolveActivity(alarmsIntent, PackageManager.MATCH_DEFAULT_ONLY);
            if (clock != null && clock.activityInfo != null) {
                String pkg = clock.activityInfo.packageName;
                if (!"android".equals(pkg) && !getPackageName().equals(pkg)) {
                    Intent main = pm.getLaunchIntentForPackage(pkg);
                    if (main != null && launch(main)) return;
                }
            }
        } catch (RuntimeException ignored) {
            // The system intent still works when package visibility prevents discovery.
        }
        external(alarmsIntent);
    }

    private String appQuery="";private NativeList appList;private int appFirst,appTop;private boolean appsReady;
    private final Map<String,Integer> appSections=new LinkedHashMap<>();
    void apps(){
        if("apps".equals(screen)&&appList!=null&&appsReady){appFirst=appList.first();appTop=appList.top();}
        dataEvents.consumeAppsChanged();
        start("apps",getString(R.string.ui_all_apps_3e2c98));appSections.clear();appsReady=false;
        EditText search=new EditText(this);search.setSingleLine(true);search.setHint(getString(R.string.ui_search_apps_aabaa0));styleInput(search);search.setText(appQuery);
        LocaleContactIndex index=new LocaleContactIndex(locale());
        LinearLayout searchRow=horizontal();searchRow.addView(search,new LinearLayout.LayoutParams(0,-2,1));
        Button az=button(R.string.ui_az_20ec7e,surface,accent,()->{});az.setContentDescription(getString(R.string.ui_choose_a_letter_7b69ab));az.setEnabled(false);
        LinearLayout.LayoutParams azp=new LinearLayout.LayoutParams(-2,-2);azp.setMarginStart(dp(8));searchRow.addView(az,azp);add(body,searchRow,8);
        NativeList listView=new NativeList(this,body);appList=listView;
        Runnable alphabet=()->{if(!"apps".equals(screen)||appList!=listView||!appsReady||appSections.isEmpty())return;
            AlphabetPicker.show(this,search,index.labels(),new LinkedHashMap<>(appSections),null,", "+getString(R.string.ui_no_apps_found_987d1c),letter->{Integer at=appSections.get(letter);if(appList==listView&&appsReady&&at!=null)listView.jump(at);});};
        design.bind(az,alphabet);
        listView.setRows(Collections.singletonList(new NativeList.Row(getString(R.string.ui_loading_apps_ceeda5),muted,null)),0,0);
        loadRead(()->{
            List<ResolveInfo> rows=shortcuts.launcherActivities();
            ArrayList<NativeList.Row> result=new ArrayList<>();for(ResolveInfo ri:rows){String label=shortcuts.activityLabel(ri);result.add(new NativeList.Row(label,ink,()->external(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(ri.activityInfo.packageName,ri.activityInfo.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)),()->shortcuts.activityIcon(ri),36));}index.sort(result,row->row.label);return result;
        },rows->{
            Runnable update=()->{String q=ContactMatch.normalize(search.getText().toString());ArrayList<NativeList.Row> filtered=new ArrayList<>();appSections.clear();
                for(NativeList.Row row:rows)if(row.searchKey().contains(q)){String letter=index.section(row.label);if(!appSections.containsKey(letter)){appSections.put(letter,filtered.size());filtered.add(new NativeList.Row(letter+"   ·   "+getString(R.string.ui_az_20ec7e),accent,alphabet));}filtered.add(row);}
                az.setEnabled(!appSections.isEmpty());if(filtered.isEmpty())filtered.add(new NativeList.Row(getString(R.string.ui_no_apps_found_987d1c),muted,null));listView.setRows(filtered,appFirst,appTop);appsReady=true;};
            search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int b,int c){appQuery=s.toString();appFirst=appTop=0;update.run();}public void afterTextChanged(Editable e){}});
            if(!appQuery.contentEquals(search.getText())){appQuery=search.getText().toString();appFirst=appTop=0;}update.run();
        });
    }

    final DataEvents dataEvents=new DataEvents(this);
    void notifications() { notices.open(); }

    private void settings() {
        start("settings",getString(R.string.ui_settings_8f710a));
        setting(R.string.ui_appearance_2e7c5b,null,R.drawable.ic_palette,this::appearanceSettings);
        setting(R.string.ui_home_buttons_b667b2,null,R.drawable.ic_home,this::homeSettings);
        setting(R.string.ui_protection_and_accessibility_a8ec37,null,R.drawable.ic_shield,this::protectionSettings);
        setting(R.string.ui_sounds_and_vibration_eee0c5,null,R.drawable.ic_sound,this::soundSettings);
        setting(R.string.ui_phone_398dc6,null,R.drawable.ic_phone,this::phoneSettings);
        setting(R.string.ui_photos_and_videos_501fcb,null,R.drawable.ic_photo,gallery::settings);
        setting(R.string.ess_backup_restore,null,R.drawable.ic_restore,()->new SettingsTransfer(this).show());
        setting(R.string.ui_advanced_settings_17abc6,null,R.drawable.ic_sliders,this::advancedSettings);
        restoreScroll();
    }
    private String undoTiles,undoExpected;
    private void saveTileOrder(String next){
        String old=prefs.getString("tiles",DEFAULT_TILES);
        if(old.equals(next))return;
        undoTiles=old;undoExpected=next;
        prefs.edit().putString("tiles",next).apply();
        invalidateHome();
    }
    private boolean canUndoTiles(){return undoTiles!=null&&Objects.equals(undoExpected,prefs.getString("tiles",DEFAULT_TILES));}
    private void undoTileOrder(){
        if(!canUndoTiles())return;
        List<String> valid=new ArrayList<>(Arrays.asList(KEYS));valid.addAll(shortcuts.keys());
        ArrayList<String> restored=new ArrayList<>();
        for(String k:undoTiles.split(","))if(valid.contains(k)&&!restored.contains(k))restored.add(k);
        if(restored.isEmpty())restored.add("apps");
        prefs.edit().putString("tiles",String.join(",",restored)).apply();undoTiles=undoExpected=null;invalidateHome();homeSettings();
    }
    private void confirmTilePreset(int label,String next){
        dialog().setTitle(getString(label)).setMessage(getString(R.string.ess_confirm_home_layout))
            .setNegativeButton(R.string.ui_cancel_6c3de5,null)
            .setPositiveButton(R.string.ui_save_c5965d,(d,w)->{saveTileOrder(next);homeSettings();}).show();
    }
    private String[] columnNames(){return new String[]{getString(R.string.ui_one_column_55fe57),getString(R.string.ui_two_columns_91e60d),getString(R.string.ui_three_columns_708c4b)};}
    private String columnLabel(){return columnNames()[Math.max(0,Math.min(2,prefs.getInt("columns",2)-1))];}
    private void chooseColumns(Runnable done){chooseOption(R.string.ui_home_columns_c6ec13,columnNames(),Math.max(0,Math.min(2,prefs.getInt("columns",2)-1)),w->{prefs.edit().putInt("columns",w+1).apply();invalidateHome();done.run();});}
    private void chooseOption(int title,String[] names,int selected,java.util.function.IntConsumer apply){dialog().setTitle(title).setSingleChoiceItems(names,selected,(d,w)->{d.dismiss();apply.accept(w);}).setNegativeButton(R.string.ui_cancel_6c3de5,null).show();}
    private void chooseVisual(int title,String[] names,int[] icons,int selected,java.util.function.IntConsumer apply){
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),0);
        android.app.AlertDialog d=dialog().setTitle(title).setView(panel).setNegativeButton(R.string.ui_cancel_6c3de5,null).create();
        for(int i=0;i<names.length;i++){
            final int index=i;
            boolean active=i==selected;
            Button b=button(names[i],active?accent:surface,active?onAccent:ink,()->{d.dismiss();apply.accept(index);});
            Drawable icon=ColorfulArt.command(this,icons[i],active?onAccent:accent);
            icon.setBounds(0,0,dp(24),dp(24));
            b.setCompoundDrawablesRelative(icon,null,null,null);
            b.setCompoundDrawablePadding(dp(12));
            b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            b.setPadding(dp(14),dp(10),dp(14),dp(10));
            add(panel,b,8);
        }
        d.show();
    }
    void homeSettings(){
        start("home_settings",getString(R.string.ui_home_buttons_b667b2));
        setting(R.string.senior_preview,null,R.drawable.ic_home,this::previewHome);
        toggle(getString(R.string.show_app_labels),"show_app_labels",true,R.drawable.ic_text);
        setting(R.string.ui_home_columns_c6ec13,columnLabel(),R.drawable.ic_apps,()->chooseColumns(this::homeSettings));
        setting(R.string.ui_choose_home_functions_c74fc7,null,R.drawable.ic_more_functions,this::editTiles);
        setting(R.string.ui_custom_home_apps_1437b5,null,R.drawable.ic_shortcut,shortcuts::manage);
        setting(R.string.ui_reorder_home_buttons_9a11c2,null,R.drawable.ic_sort,this::orderTiles);
        setting(R.string.ui_quick_contacts_on_home_9852ef,null,R.drawable.ic_contacts,people::configureQuick);
        toggle(getString(R.string.senior_fav_first),"favorite_first",false,R.drawable.ic_star);
        toggle(getString(R.string.ui_show_sos_on_home_68a578),"show_sos",false,R.drawable.ic_sos);
        toggle(getString(R.string.ui_show_ringtone_mode_on_home_af89b4),"show_audio_mode",true,R.drawable.ic_sound);
        if(network.supported())toggle(getString(R.string.ess_signal),"show_network",true,R.drawable.ic_wifi);
        if(prefs.getInt("hold_ms",0)==0)toggle(getString(R.string.confirm_tiles),"confirm_tiles",false,R.drawable.ic_shield);
        setting(R.string.ui_essential_home_8_functions_ca03f0,null,R.drawable.ic_home,()->confirmTilePreset(R.string.ui_essential_home_8_functions_ca03f0,DEFAULT_TILES));
        setting(R.string.ui_restore_full_home_23a73c,null,R.drawable.ic_restore,()->confirmTilePreset(R.string.ui_restore_full_home_23a73c,FULL_TILES));
        if(canUndoTiles())action(R.string.ess_undo_home_layout,R.drawable.ic_back,this::undoTileOrder);
    }
    private void phoneSettings(){start("phone_settings",getString(R.string.ui_phone_398dc6));toggle(getString(R.string.dial_suggestions),"dial_suggestions",true,R.drawable.ic_contacts);
        String[] modes={getString(R.string.ui_off_7cb66d),getString(R.string.ess_dial_tones),getString(R.string.ess_dial_voice)};
        int[] icons={R.drawable.ic_silent,R.drawable.ic_sound,R.drawable.ic_voice};
        int selected=prefs.getBoolean("dial_voice",false)?2:prefs.getBoolean("dial_sound",true)?1:0;
        setting(R.string.ui_dial_pad_sound_dc01c4,modes[selected],R.drawable.ic_sound,()->chooseVisual(R.string.ui_dial_pad_sound_dc01c4,modes,icons,selected,w->{prefs.edit().putBoolean("dial_sound",w!=0).putBoolean("dial_voice",w==2).apply();phoneSettings();}));
    }
    void returnDial(String number){restoredDial=number;dialer();}
    private void soundSettings(){start("sound_settings",getString(R.string.ui_sounds_and_vibration_eee0c5));
        toggle(getString(R.string.ui_button_vibration_266025),"haptic",true,R.drawable.ic_vibrate);
        toggle(getString(R.string.ui_button_sound_37d2cd),"sound",false,R.drawable.ic_sound);

    }

    private int scaleIndex(){return scale>1.2f?2:scale>1.05f?1:0;}
    private String[] scaleNames(){return new String[]{getString(R.string.ui_large_0b6d3b),getString(R.string.ui_very_large_e22f70),getString(R.string.ui_extra_large_22dc66)};}
    private void chooseScale(Runnable done){chooseOption(R.string.ui_text_size_516474,scaleNames(),scaleIndex(),w->{prefs.edit().putFloat("scale",new float[]{1f,1.15f,1.3f}[w]).apply();invalidateHome();done.run();});}
    private void appearanceSettings(){
        start("appearance_settings",getString(R.string.ui_appearance_2e7c5b));
        setting(R.string.ui_theme_6ae1bc,themeLabel(),R.drawable.ic_palette,()->choose(getString(R.string.ui_theme_6ae1bc),new String[]{getString(R.string.ui_system_c00416),getString(R.string.ui_light_0e54e6),getString(R.string.ui_dark_396cdd),getString(R.string.ui_high_contrast_2c657a)},new String[]{"system","light","dark","contrast"},"theme","dark",true));
        setting(R.string.senior_icon_style,getString(classicIcons()?R.string.senior_classic:R.string.senior_illustrated),R.drawable.ic_apps,()->choose(getString(R.string.senior_icon_style),new String[]{getString(R.string.senior_illustrated),getString(R.string.senior_classic)},new String[]{"illustrated","classic"},"icon_style","illustrated",false));
        setting(R.string.ui_text_size_516474,scaleNames()[scaleIndex()],R.drawable.ic_text,()->chooseScale(this::appearanceSettings));
        String[] photoNames={getString(R.string.ui_standard_2dfa66),getString(R.string.ui_large_4e81c7),getString(R.string.ui_very_large_5a16c2)};
        int photoSize=prefs.getInt("contact_photo_size",48),photoIndex=photoSize>=80?2:photoSize>=64?1:0;
        setting(R.string.ui_contact_photo_size_2a4a48,photoNames[photoIndex],R.drawable.ic_photo,()->dialog().setTitle(getString(R.string.ui_contact_photos_b0f1ac)).setSingleChoiceItems(photoNames,photoIndex,(d,w)->{prefs.edit().putInt("contact_photo_size",new int[]{48,64,80}[w]).apply();d.dismiss();appearanceSettings();}).setNegativeButton(R.string.ui_cancel_6c3de5,null).show());
        if(Build.VERSION.SDK_INT>=31&&!highContrast())toggle(getString(R.string.ui_android_dynamic_colors_caced9),"dynamic_colors",false,R.drawable.ic_palette);
        toggle(getString(R.string.nav_labels),"nav_labels",false,R.drawable.ic_back);
        setting(R.string.ess_portrait_lock,getString(prefs.getBoolean("portrait_lock",false)?R.string.ess_portrait_lock:R.string.ui_system_c00416),R.drawable.ic_phone,()->chooseOption(R.string.ess_portrait_lock,new String[]{getString(R.string.ui_system_c00416),getString(R.string.ess_portrait_lock)},prefs.getBoolean("portrait_lock",false)?1:0,w->{prefs.edit().putBoolean("portrait_lock",w==1).apply();setRequestedOrientation(w==1?android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT:android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);appearanceSettings();}));
        setting(R.string.senior_preview,null,R.drawable.ic_home,this::previewHomeFromAppearance);
    }
    private void protectionSettings(){
        start("protection_settings",getString(R.string.ui_protection_and_accessibility_a8ec37));
        String[] names={getString(R.string.ui_off_7cb66d),getString(R.string.ui_0_5_seconds_c1b640),getString(R.string.ui_1_second_4bd971),getString(R.string.ui_1_5_seconds_07055e)};
        int selected=Math.max(0,Math.min(3,prefs.getInt("hold_ms",0)/500));
        setting(R.string.ui_hold_buttons_to_activate_e76353,names[selected],R.drawable.ic_shield,()->dialog().setTitle(getString(R.string.ui_hold_duration_a0ee71)).setSingleChoiceItems(names,selected,(d,w)->{prefs.edit().putInt("hold_ms",new int[]{0,500,1000,1500}[w]).apply();d.dismiss();protectionSettings();}).setNegativeButton(R.string.ui_cancel_6c3de5,null).show());
        android.hardware.SensorManager sensors=getSystemService(android.hardware.SensorManager.class);
        if(sensors!=null&&sensors.getDefaultSensor(android.hardware.Sensor.TYPE_PROXIMITY)!=null)toggle(getString(R.string.ui_smart_touch_protection_home_75574e),"touch_guard",false,R.drawable.ic_shield);
        toggle(getString(R.string.ui_protect_home_edges_5b2c1f),"edge_guard",false,R.drawable.ic_home);
        toggle(getString(R.string.scroll_buttons),"scroll_buttons",false,R.drawable.ic_chevron_down);
    }
    private void advancedSettings(){start("advanced_settings",getString(R.string.ui_advanced_settings_17abc6));
        heading(getString(R.string.ui_system_c00416));
        action(R.string.ui_set_as_home_screen_68f796, R.drawable.ic_home, this::setDefaultHome);
        action(R.string.ui_general_android_settings_8aada8, R.drawable.ic_settings, ()->external(new Intent(Settings.ACTION_SETTINGS)));
        action(R.string.ui_android_accessibility_settings_4db01a, R.drawable.ic_shield, ()->external(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        action(R.string.notification_diagnostics, R.drawable.ic_notification, this::notificationDiagnostics);
        heading(getString(R.string.ui_privacy_cf0148));
        info(getString(R.string.ui_no_telemetry_no_accounts_no_direct_interne_40be84));
        action(R.string.ui_about_and_license_4c2dd2, R.drawable.ic_text, ()->dialog().setTitle(getString(R.string.app_name)+" "+installedVersion()).setMessage(getString(R.string.ui_independent_reimplementation_inspired_by_b_9e331b)+"\n\nEssentia — Fabio Parri\nBaldPhone Neo — Damian Kuzmiak").setPositiveButton(getString(R.string.ui_close_a3be8a), null).setNeutralButton("Apache 2.0",(d,w)->showLicense()).show());
    }
    
    private void notificationDiagnostics(){
        start("notification_diagnostics",getString(R.string.notification_diagnostics));
        info(getString(R.string.notification_diagnostics_help));
        TextView report=text("",Typography.SECONDARY,ink,false);
        Runnable refresh=()->report.setText(NoticeService.diagnosticReport(this));
        action(R.string.notification_diagnostics_refresh,refresh);
        action(R.string.notification_diagnostics_copy,()->{ClipboardManager clipboard=getSystemService(ClipboardManager.class);if(clipboard!=null){ClipData clip=ClipData.newPlainText("Essentia notification diagnostics",report.getText());if(Build.VERSION.SDK_INT>=33){android.os.PersistableBundle extras=new android.os.PersistableBundle();extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE,true);clip.getDescription().setExtras(extras);}clipboard.setPrimaryClip(clip);Toast.makeText(this,getString(R.string.ui_ok_1896db),Toast.LENGTH_SHORT).show();}});
        add(body,report,8);refresh.run();
    }

    private String installedVersion(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(PackageManager.NameNotFoundException e){return "";}}
    private void showLicense(){
        StringBuilder content=new StringBuilder();
        for(String name:new String[]{"NOTICE","LICENSE"})try(java.io.InputStream in=getAssets().open(name);java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)bytes.write(b,0,n);content.append(bytes.toString("UTF-8")).append("\n\n");}catch(java.io.IOException ignored){}
        dialog().setTitle("Apache 2.0").setMessage(content.toString()).setPositiveButton(android.R.string.ok,null).show();
    }

    private String themeLabel() {
        String s = prefs.getString("theme", "dark");
        return s.equals("contrast") ? getString(R.string.ui_high_contrast_2c657a) : s.equals("dark") ? getString(R.string.ui_dark_396cdd) : s.equals("light") ? getString(R.string.ui_light_0e54e6) : getString(R.string.ui_system_c00416);
    }
    
    private void choose(String title, String[] names, String[] values, String key, String def, boolean recreate) {
        dialog().setTitle(title).setSingleChoiceItems(names, Arrays.asList(values).indexOf(prefs.getString(key, def)), (d,w)->{
            prefs.edit().putString(key, values[w]).apply();
            d.dismiss();
            if (recreate) recreate(); else if("appearance_settings".equals(screen))appearanceSettings();else settings();
        }).setNegativeButton(getString(R.string.ui_cancel_6c3de5), null).show();
    }
    
    private void editTiles() {
        Set<String> selected = new HashSet<>(homeKeys());
        ArrayList<String> options=new ArrayList<>(Arrays.asList(KEYS));options.addAll(shortcuts.keys());
        String[] labels=new String[options.size()];boolean[] checks=new boolean[options.size()];
        for(int i=0;i<options.size();i++){labels[i]=tileLabel(options.get(i));checks[i]=selected.contains(options.get(i));}
        dialog().setTitle(getString(R.string.ui_home_functions_781a08)).setMultiChoiceItems(labels,checks,(d,w,v)->checks[w]=v).setNegativeButton(getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(getString(R.string.ui_save_c5965d),(d,w)->{
            ArrayList<String> chosen=new ArrayList<>();
            for(String k:homeKeys()){int i=options.indexOf(k);if(i>=0&&checks[i])chosen.add(k);}
            for(int i=0;i<options.size();i++)if(checks[i]&&!chosen.contains(options.get(i)))chosen.add(options.get(i));
            if(chosen.isEmpty())chosen.add("apps");
            saveTileOrder(String.join(",",chosen));
            homeSettings();
        }).show();
    }
    
    void setDefaultHome() {
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager r = getSystemService(RoleManager.class);
            try {
                if(r!=null&&r.isRoleAvailable(RoleManager.ROLE_HOME)&&!r.isRoleHeld(RoleManager.ROLE_HOME)){
                    startActivityForResult(r.createRequestRoleIntent(RoleManager.ROLE_HOME),100);
                    return;
                }
            } catch(RuntimeException ignored) { }
        }
        external(new Intent(Settings.ACTION_HOME_SETTINGS));
    }
}
