// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.LauncherApps;
import android.content.pm.ShortcutInfo;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import java.util.List;

/** Activity-owned subscriptions. While paused, invalidate data but do not render views. */
final class DataEvents {
    private final MainActivity a;
    private final Handler h = new Handler(Looper.getMainLooper());
    private boolean active, packages, contactsWatched, appsChanged;
    private boolean lastContacts, lastCalls, lastMedia, lastRole;
    private LauncherApps launcher;
    private final ContentObserver contacts, media, calls;
    private final Runnable homeRefresh, appsRefresh;

    DataEvents(MainActivity a) {
        this.a = a;
        homeRefresh = () -> { if (visible() && "home".equals(a.screen) && a.homeNeedsRefresh()) a.home(); };
        appsRefresh = () -> { if (visible() && "apps".equals(a.screen) && appsChanged && !(a.getCurrentFocus() instanceof android.widget.EditText)) a.apps(); };
        contacts = observer(() -> {
            if (!active) return;
            if (!a.people.homeFavorites().isEmpty()) dirtyHome();
            if (visible() && "contacts".equals(a.screen)) a.people.refreshIfIdle();
            else if(visible() && "favorites".equals(a.screen))a.people.showFavorites();
            else if(visible() && "phone".equals(a.screen))a.refreshDialContacts();
        }, () -> {
            a.people.invalidateContacts();
            if(!a.people.homeFavorites().isEmpty())a.invalidateHome();
            a.people.cancelContactReads();
            a.invalidateDialContacts();
        });
        media = observer(() -> {
            if (visible() && "photo".equals(a.screen)) a.gallery.refreshIfIdle();
            else a.gallery.markChanged();
        });
        calls = observer(() -> {
            if (!visible()) return;
            if ("home".equals(a.screen) || "more".equals(a.screen)) a.people.refreshMissed();
            else if ("recent".equals(a.screen) || "contact_history".equals(a.screen)) a.people.refreshRecent();
        });
    }

    private boolean visible() { return active && a.isResumed() && !a.isFinishing() && !a.isDestroyed(); }
    private void dirtyHome() {
        a.invalidateHome();
        if (visible()) {
            h.removeCallbacks(homeRefresh);
            h.postDelayed(homeRefresh, 500);
        }
    }
    private ContentObserver observer(Runnable task) { return observer(task, () -> {}); }
    private ContentObserver observer(Runnable task, Runnable invalidate) {
        return new ContentObserver(h) {
            final Runnable run = () -> { if (active && !a.isDestroyed()) task.run(); };
            @Override public void onChange(boolean self, Uri uri) {
                if(!active)return;
                invalidate.run();
                // Record invalidation even when the Activity is paused.
                h.removeCallbacks(run);
                h.postDelayed(run, 250);
            }
        };
    }
    private void packageChanged(String pkg, UserHandle user) {
        if (!android.os.Process.myUserHandle().equals(user)) return;
        queuePackageRefresh(pkg);
    }
    private void queuePackageRefresh(String pkg) {
        if (!active) return;
        a.shortcuts.clearIcons();
        appsChanged = true;
        if (a.homeUsesPackage(pkg)) dirtyHome();
        if (visible()) {
            h.removeCallbacks(appsRefresh);
            h.postDelayed(appsRefresh, 500);
        }
    }
    boolean consumeAppsChanged() {
        boolean changed = appsChanged;
        appsChanged = false;
        return changed;
    }
    private final LauncherApps.Callback launcherCallback = new LauncherApps.Callback() {
        @Override public void onPackageAdded(String pkg, UserHandle user) { packageChanged(pkg, user); }
        @Override public void onPackageRemoved(String pkg, UserHandle user) { packageChanged(pkg, user); }
        @Override public void onPackageChanged(String pkg, UserHandle user) { packageChanged(pkg, user); }
        @Override public void onPackagesAvailable(String[] pkgs, UserHandle user, boolean replacing) { for (String p : pkgs) packageChanged(p, user); }
        @Override public void onPackagesUnavailable(String[] pkgs, UserHandle user, boolean replacing) { for (String p : pkgs) packageChanged(p, user); }
        @Override public void onPackagesSuspended(String[] pkgs, UserHandle user) { for (String p : pkgs) packageChanged(p, user); }
        @Override public void onPackagesUnsuspended(String[] pkgs, UserHandle user) { for (String p : pkgs) packageChanged(p, user); }
        @Override public void onShortcutsChanged(String pkg, List<ShortcutInfo> shortcuts, UserHandle user) { packageChanged(pkg, user); }
    };
    private final BroadcastReceiver packageReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { queuePackageRefresh(i.getData() == null ? null : i.getData().getSchemeSpecificPart()); }
    };
    private boolean register(Uri uri, ContentObserver observer) {
        try { a.getContentResolver().registerContentObserver(uri, true, observer); return true; }
        catch (RuntimeException ignored) { return false; }
    }
    private boolean granted(String permission) { return a.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED; }
    void start() {
        boolean c = granted(Manifest.permission.READ_CONTACTS), r = granted(Manifest.permission.READ_CALL_LOG), m = a.gallery.allowed();
        LauncherApps service = a.getSystemService(LauncherApps.class);
        boolean role = false;
        try { role = service != null && service.hasShortcutHostPermission(); } catch (RuntimeException ignored) { }
        if (active && c == lastContacts && r == lastCalls && m == lastMedia && role == lastRole) {
            if(!contactsWatched&&c){a.people.invalidateContacts();a.people.cancelContactReads();a.invalidateDialContacts();}
            if ((!contactsWatched && c && !a.people.homeFavorites().isEmpty()) || (launcher == null && a.hasCustomHome())) {
                // Broadcast fallback cannot observe every shortcut/suspension change.
                a.invalidateHome();
                a.shortcuts.clearIcons();
                if (launcher == null) appsChanged = true;
            }
            if(launcher==null&&!packages)appsChanged=true;
            return;
        }
        if (active) { a.invalidateHome(); a.shortcuts.clearIcons(); a.people.invalidateContacts();a.people.cancelContactReads();a.invalidateDialContacts(); appsChanged = true; }
        stop();
        active = true;
        lastContacts = c; lastCalls = r; lastMedia = m; lastRole = role;
        if (c) {
            boolean first = register(ContactsContract.Contacts.CONTENT_URI, contacts);
            contactsWatched = register(ContactsContract.Data.CONTENT_URI, contacts) && first;
        }
        if (r) register(CallLog.Calls.CONTENT_URI, calls);
        if (m) { register(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, media); register(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, media); }
        try {
            if (role) { service.registerCallback(launcherCallback, h); launcher = service; return; }
        } catch (RuntimeException ignored) { }
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_PACKAGE_ADDED); f.addAction(Intent.ACTION_PACKAGE_REMOVED); f.addAction(Intent.ACTION_PACKAGE_REPLACED); f.addAction(Intent.ACTION_PACKAGE_CHANGED); f.addDataScheme("package");
        try {
            if (Build.VERSION.SDK_INT >= 33) a.registerReceiver(packageReceiver, f, Context.RECEIVER_EXPORTED);
            else a.registerReceiver(packageReceiver, f);
            packages = true;
        } catch (RuntimeException ignored) { }
    }
    void stop() {
        active = false; contactsWatched = false;
        if (launcher != null) { try { launcher.unregisterCallback(launcherCallback); } catch (RuntimeException ignored) { } launcher = null; }
        h.removeCallbacksAndMessages(null);
        for (ContentObserver o : new ContentObserver[]{contacts, media, calls}) try { a.getContentResolver().unregisterContentObserver(o); } catch (RuntimeException ignored) { }
        if (packages) { try { a.unregisterReceiver(packageReceiver); } catch (RuntimeException ignored) { } packages = false; }
    }
}
