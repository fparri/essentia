// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.content.*;
import android.Manifest;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.widget.EditText;
/** Subscriptions are owned by the visible Activity; no permanent background service. */
final class DataEvents {
    private final MainActivity a;private final Handler h=new Handler(Looper.getMainLooper());private boolean active,packages;
    private final ContentObserver contacts,media,calls;
    DataEvents(MainActivity a){this.a=a;packageRefresh=()->{if(!active)return;if("home".equals(a.screen))a.home();else if("apps".equals(a.screen)&&!(a.getCurrentFocus() instanceof EditText))a.apps();};contacts=observer(()->{a.people.clearPhotos();if("home".equals(a.screen)&&!a.people.homeFavorites().isEmpty())a.home();else if("contacts".equals(a.screen))a.people.refreshIfIdle();});media=observer(()->{if("photo".equals(a.screen))a.gallery.refreshIfIdle();else a.gallery.markChanged();});calls=observer(()->{if("home".equals(a.screen)||"more".equals(a.screen))a.people.refreshMissed();else if("recent".equals(a.screen)||"contact_history".equals(a.screen))a.people.refreshRecent();});}
    private ContentObserver observer(Runnable task){return new ContentObserver(h){final Runnable run=()->{if(active&&!a.isFinishing()&&!a.isDestroyed())task.run();};@Override public void onChange(boolean self,Uri uri){h.removeCallbacks(run);h.postDelayed(run,750);}};}
    private final BroadcastReceiver packageReceiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){h.removeCallbacks(packageRefresh);h.postDelayed(packageRefresh,500);}};
    private final Runnable packageRefresh;
    private void register(Uri uri,ContentObserver observer){try{a.getContentResolver().registerContentObserver(uri,true,observer);}catch(RuntimeException ignored){}}
    private boolean granted(String permission){return a.checkSelfPermission(permission)==PackageManager.PERMISSION_GRANTED;}
    void start(){stop();active=true;if(granted(Manifest.permission.READ_CONTACTS)){register(ContactsContract.Contacts.CONTENT_URI,contacts);register(ContactsContract.Data.CONTENT_URI,contacts);}if(granted(Manifest.permission.READ_CALL_LOG))register(CallLog.Calls.CONTENT_URI,calls);if(a.gallery.allowed()){register(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,media);register(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,media);}IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_PACKAGE_ADDED);f.addAction(Intent.ACTION_PACKAGE_REMOVED);f.addAction(Intent.ACTION_PACKAGE_REPLACED);f.addDataScheme("package");try{if(Build.VERSION.SDK_INT>=33)a.registerReceiver(packageReceiver,f,Context.RECEIVER_EXPORTED);else a.registerReceiver(packageReceiver,f);packages=true;}catch(RuntimeException ignored){}}
    void stop(){active=false;h.removeCallbacksAndMessages(null);for(ContentObserver o:new ContentObserver[]{contacts,media,calls})try{a.getContentResolver().unregisterContentObserver(o);}catch(RuntimeException ignored){}if(packages){try{a.unregisterReceiver(packageReceiver);}catch(RuntimeException ignored){}packages=false;}}
}
