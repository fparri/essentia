from pathlib import Path
import re, xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
main = root / 'app/src/main'
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(main / 'AndroidManifest.xml').getroot()
permissions = {x.get(ns+'name') for x in manifest.findall('uses-permission')}
assert not permissions.intersection({'android.permission.INTERNET','android.permission.SYSTEM_ALERT_WINDOW','android.permission.REQUEST_INSTALL_PACKAGES','android.permission.SCHEDULE_EXACT_ALARM','android.permission.RECEIVE_BOOT_COMPLETED'})
assert not any('LOCATION' in x for x in permissions)
assert 'android.permission.RECORD_AUDIO' not in permissions
assert 'android.permission.ACCESS_NETWORK_STATE' not in permissions
assert not list(main.rglob('AssistantDiagnostics.java'))
assert not any(re.search(r'AssistantDiagnostics|assistant_diagnostics|openWithReport|EssentiaAssistant|OpaActivity', p.read_text()) for p in main.rglob('*.java'))
assert manifest.find('application').get(ns+'allowBackup') == 'false'
assert re.search(r'dependencies\s*\{\s*\}', (root/'app/build.gradle').read_text())
resources={p.stem for p in (main/'res/drawable').glob('*.xml')}
# Resolve local drawable, mipmap, color, style and string references across qualifiers.
known = {k:set() for k in ('drawable','mipmap','color','style','string','xml')}
for path in (main/'res').rglob('*.xml'):
    node=ET.parse(path).getroot()
    folder=path.parent.name.split('-')[0]
    if folder in known: known[folder].add(path.stem)
    if folder=='values':
        for child in node:
            if child.tag in known and child.get('name'): known[child.tag].add(child.get('name'))
for path in main.rglob('*.xml'):
    ET.parse(path)
    for kind,name in re.findall(r'@(?:\+)?(drawable|mipmap|color|style|string|xml)/([\w.]+)',path.read_text()):
        assert name in known[kind], (path,kind,name)
for p in main.rglob('*.java'):
    content=p.read_text()
    for x in re.findall(r'^import\s+([\w.]+)',content,re.M):
        assert x.startswith(('android.','java.','org.json.')), (p,x)
    if 'Intent.ACTION_CALL' in content: assert p.name == 'MainActivity.java'
    assert not re.search(r'\b(HttpURLConnection|URLConnection|openConnection)\b',content), p
    for x in re.findall(r'\bR\.drawable\.(\w+)',content):
        assert x in resources,(p,x)
    assert p.name not in {'ReminderReceiver.java','ReminderStore.java','RescheduleReceiver.java'}
for component in manifest.find('application'):
    if component.tag in ('activity','receiver','service'):
        name = component.get(ns+'name').split('.')[-1]
        assert list(main.rglob(name+'.java')), name
print('OK: XML, manifest, resource references, component files, no runtime dependencies and privacy policy')

# Colorful UI: verify gradient endpoints (all RGB channels interpolate monotonically).
art=(main/'java/it/essentia/launcher/ColorfulArt.java').read_text()
for a,b in re.findall(r'\{0xff([0-9A-Fa-f]{6}),0xff([0-9A-Fa-f]{6})\}',art):
    def lum(rgb):
        channels=[int(rgb[i:i+2],16)/255 for i in (0,2,4)]
        return sum(w*(v/12.92 if v<=0.04045 else ((v+0.055)/1.055)**2.4) for w,v in zip((.2126,.7152,.0722),channels))
    brightest=''.join(f'{max(int(a[i:i+2],16),int(b[i:i+2],16)):02x}' for i in (0,2,4))
    assert 1.05/(lum(brightest)+.05)>=4.5,(a,b)
base=re.search(r'BASE=\{([^}]+)\}',art).group(1).split(',')
images=re.search(r'ART=\{([^}]+)\}',art).group(1).split(',')
colors=re.search(r'COLORS=\{(.*?)\};',art,re.S).group(1)
assert len(base)==len(images)==len(re.findall(r'\{0xff',colors))
print('OK: illustrated icon mapping and white text contrast >= 4.5:1 on colorful tile gradients')

# Current emulator flow must not depend on the removed assistant diagnostic page.
smoke=(root/'scripts/smoke_device.py').read_text()
assert "tap('Assistant diagnostics')" not in smoke
assert "tap('Notification diagnostics')" in smoke
assert "tap('Refresh report')" in smoke
print('OK: current smoke diagnostic flow')

# LocaleConfig must match actual language catalogs, including the regional overlays.
locale_map = {'in':'id', 'b+id':'id', 'b+zh+Hant':'zh-Hant', 'b+es+419':'es-419', 'es-rUS':'es-US', 'pt-rPT':'pt-PT'}
expected = {'en'} | {locale_map.get(f.parent.name[7:],f.parent.name[7:]) for f in (main/'res').glob('values-*/strings.xml')}
locale_file=ET.parse(main/'res/xml/locales_config.xml').getroot()
assert {x.get(ns+'name') for x in locale_file.findall('locale')} == expected
assert len(locale_file.findall('locale')) == len(expected)
assert manifest.find('application').get(ns+'localeConfig') == '@xml/locales_config'
print(f'OK: {len(expected)} system locale tags match resource catalogs')

# Less is More regression guards. Keep Android's normal input methods, but no Essentia IME.
assert not list(main.rglob('ItalianKeyboardService.java'))
assert not list(main.rglob('input_method.xml'))
assert not any(c.get(ns+'permission')=='android.permission.BIND_INPUT_METHOD' for c in manifest.find('application'))
activity=(main/'java/it/essentia/launcher/MainActivity.java').read_text()
assert 'void keyboardSettings(' not in activity and 'void permissionsSettings(' not in activity
assert 'R.string.ess_backup_restore' in activity
assert 'shortcuts.styleCustom(b,key)' in activity
transfer=(main/'java/it/essentia/launcher/SettingsTransfer.java').read_text()
assert 'tile_auto:' in transfer and 'tile_color:' in transfer and 'IconColor.valid(n)' in transfer
print('OK: no IME or preventive permission page; unified backup and custom color keys')

# Cold-start regression: initialize decor before edge-to-edge; use the attached View controller.
assert 'getWindow().getInsetsController()' not in activity
start = activity.split('void start(String name, String title)', 1)[1].split('LinearLayout.LayoutParams navParams', 1)[0]
assert start.index('getWindow().getDecorView()') < start.index('setDecorFitsSystemWindows(false)') < start.index('setContentView(root)') < start.index('applySystemBarAppearance()')
assert 'decor.getWindowInsetsController()' in activity and 'if(controller==null)return;' in activity
assert 'else applySystemBarAppearance();' in activity
assert all(re.search(r'^package it\.essentia\.launcher;', p.read_text(), re.M) for p in main.rglob('*.java'))
assert "namespace 'it.essentia.launcher'" in (root/'app/build.gradle').read_text()
assert "applicationId 'it.essentia.launcher'" in (root/'app/build.gradle').read_text()
print('OK: startup decor ordering and independent application identity')

assert all('it.essentia.launcher' in p.read_text() for p in (root/'tests').glob('*.java'))

# Network status must remain optional, permission-aware and API 26 compatible.
network=(main/'java/it/essentia/launcher/NetworkStatus.java').read_text()
assert network.index('checkSelfPermission(Manifest.permission.READ_PHONE_STATE)') < network.index('manager.getActiveSubscriptionInfoList()')
assert 'Build.VERSION.SDK_INT>=29 ? SubscriptionManager.isValidSubscriptionId(id) : id>=0' in network
assert 'tm.getServiceState(' not in network
assert 'catch(SecurityException' in network
print('OK: network permission guard, API 26 fallback and no direct location-gated service state query')

# Native Back routing and API-scoped telephony listener (no AndroidX).
assert 'android:enableOnBackInvokedCallback="true"' in (main/'AndroidManifest.xml').read_text()
assert re.search(r'if\s*\(Build\.VERSION\.SDK_INT\s*>=\s*33\)\s*\{\s*getOnBackInvokedDispatcher\(\)\.registerOnBackInvokedCallback\(', activity)
assert re.search(r'@android\.annotation\.SuppressLint\("GestureBackNavigation"\)\s+@Override\s+public void onBackPressed\(\)\s*\{\s*if\s*\(Build\.VERSION\.SDK_INT\s*<\s*33\) navigateBack\(\);\s*\}', activity)
assert re.search(r'@android\.annotation\.TargetApi\(31\)\s+private final class Modern extends TelephonyCallback', network)
assert re.search(r'if\s*\(Build\.VERSION\.SDK_INT\s*>=\s*31\)\s*\{\s*try\s*\{\s*callback=new Modern\(\);', network)
assert network.count('new Modern()') == 1
assert 'Build.VERSION.SDK_INT>=31&&callback!=null' in network
print('OK: native Back dispatcher and guarded API 31 telephony callback')

# 0.9.25 resource streamlining: weak gesture ownership, trash API guards and native icon resources.
hold=(main/'java/it/essentia/launcher/HoldPress.java').read_text()
assert 'static java.lang.ref.WeakReference<HoldPress> owner=' in hold
assert 'static HoldPress owner' not in hold and 'owner.clear()' in hold
assert 'v::performClick' in hold and 'list.performItemClick(' in hold
assert 'active.removeCallbacks(tick)' in hold
assert not (main/'res/drawable/ic_check.xml').exists()
gallery=(main/'java/it/essentia/launcher/GalleryModule.java').read_text()
for method in ('private List<Item> trackedTrash()','private String mediaIdentity(Uri uri)'):
    body=gallery.split(method,1)[1]
    assert body.index('Build.VERSION.SDK_INT<30') < body.index('MediaStore.QUERY_ARG_MATCH_TRASHED')
assert not (main/'res/mipmap-anydpi-v26').exists()
icon_base=ET.parse(main/'res/mipmap-anydpi/ic_launcher_adaptive.xml').getroot()
icon33=ET.parse(main/'res/mipmap-anydpi-v33/ic_launcher_adaptive.xml').getroot()
assert icon_base.find('monochrome') is None
assert icon33.find('monochrome').get(ns+'drawable')=='@drawable/ic_launcher_monochrome'
assert all(icon_base.find(t).attrib==icon33.find(t).attrib for t in ('foreground','background'))
assert not (main/'res/values-in').exists() and (main/'res/values-b+id/strings.xml').exists()
for locale in ('it','fr','es','pt'):
    catalog=ET.parse(main/f'res/values-{locale}/strings.xml').getroot()
    assert catalog.find("plurals[@name='missed_calls_count']/item[@quantity='many']") is not None
assert 'R.plurals.dial_more' in (main/'java/it/essentia/launcher/DialSuggestions.java').read_text()
print('OK: weak HoldPress ownership, guarded trash queries, plurals and adaptive monochrome icon')

# Deep streamlining: never delete media when disabling trash; preserve native shortcuts.
assert not list(main.rglob('RequestFavorites.java'))
assert not re.search(r'\bRequestFavorites\b|migration_020|migration_0911|migration_0917|migrateLegacy\(',activity)
assert 'void disableTrash()' in gallery
block=gallery.split('private void disableTrash()',1)[1].split('@android.annotation.TargetApi',1)[0]
assert 'createDeleteRequest' not in block and 'remove("gallery_trash_uris")' not in block and 'putBoolean("gallery_trash",false)' in block
assert 'private boolean finishOperation(Set<String> owned)' in gallery and 'if(!finishOperation(owned))' in gallery
assert '"gallery_trash"' in transfer and 'Missing website URL' in transfer and 'Incomplete native shortcut' in transfer
assert 'void removeTile(String key)' in (main/'java/it/essentia/launcher/ShortcutModule.java').read_text()
assert 'Collections.swap(keys,index,dest)' in activity and 'restoreScrollAt(scroll)' in activity
assert 'FEATURE_TELEPHONY' in network
assert 'FEATURE_CAMERA_FLASH' in (main/'java/it/essentia/launcher/ControlsModule.java').read_text()
assert ':app:assembleRelease' in (root/'.github/workflows/smoke.yml').read_text()
print('OK: legacy removed, non-destructive trash switch, backup relationships, direct reorder and release smoke')

# Keep label/icon correspondence after deleting legacy command resources.
design=(main/'java/it/essentia/launcher/NativeDesign.java').read_text()
assert len(re.search(r'COMMAND_LABELS=\{([^}]+)\}',design).group(1).split(','))==len(re.search(r'COMMAND_ICONS=\{([^}]+)\}',design).group(1).split(','))

# Native refinement: bounded call pages and native-only hardware, without touching notification policy.
people=(main/'java/it/essentia/launcher/PeopleModule.java').read_text()
assert 'CALL_PAGE_SIZE=50' in people and 'CallLog.Calls.LIMIT_PARAM_KEY' in people
assert 'CallLog.Calls.DATE+" DESC, "+CallLog.Calls._ID+" DESC"' in people
assert 'displayNumbers(matches)' in people and 'ContactSnapshot<>(MAX_CACHED_CONTACT_ROWS)' in people and 'setLazyRows(result.items.size()' in people
assert 'PhoneNumberUtils::formatNumberToE164' in people
assert 'PhoneIdentity.region(tm.getSimCountryIso(),tm.getNetworkCountryIso())' in people
assert 'if(Build.VERSION.SDK_INT<28)return -1' in activity
assert 'computeChargeTimeRemaining()' in activity
assert 'a.loadRead("battery-estimate",a::batteryEstimate' in (main/'java/it/essentia/launcher/ControlsModule.java').read_text()
assert 'dp(20),charging)' in activity
controls=(main/'java/it/essentia/launcher/ControlsModule.java').read_text()
assert 'CameraCharacteristics.LENS_FACING_BACK' in controls and 'flashId=rear!=null?rear:fallback' in controls
notice=(main/'java/it/essentia/launcher/NoticeModule.java').read_text()
assert 'Build.VERSION.SDK_INT>=30&&n.extras!=null' in notice and 'getMessagesFromBundleArray(bundles)' in notice
assert 'NoticeService.markSeen(rows)' in notice and 'service.cancelAllNotifications()' in notice
callbacks=(main/'java/it/essentia/launcher/DataEvents.java').read_text()
assert re.search(r'service.registerCallback\(launcherCallback,\s*h\);\s*launcher\s*=\s*service;\s*return;',callbacks)
assert 'launcher.unregisterCallback(launcherCallback)' in callbacks
assert 'HoldPress.feedback(a.getWindow().getDecorView(),android.view.HapticFeedbackConstants.REJECT)' in (main/'java/it/essentia/launcher/TouchGuard.java').read_text()
print('OK: native battery and torch, bounded call log, notification presentation, exclusive launcher subscriptions and TouchGuard feedback')

# Native efficiency regressions: keep release identity and notification policy; bounded refresh and recovery.
assert 'homeKeySnapshot.equals(homeKeys())' in activity and '!homeDirty' in activity
assert 'dataEvents.stop()' not in activity.split('protected void onPause()',1)[1].split('onWindowFocusChanged',1)[0]
assert 'reportFullyDrawn()' in activity and 'addOnDrawListener' in activity
assert 'retainedCallCount' in people and 'preserveThrough' in people and 'visibleCallIds' in people
assert 'PhoneIdentity.Normalizer' in people
recovery=gallery.split('private Set<String> reconcilePending',1)[1].split('private void journalError',1)[0]
assert 'createDeleteRequest' not in recovery and '.delete(' not in recovery
assert 'TrashIdentity.reconcileObserved' in recovery and 'getExternalVolumeNames' in recovery
assert '2*1024*1024' in (main/'java/it/essentia/launcher/ShortcutModule.java').read_text()
assert 'EXPECTED_APK_CERT_SHA256' in (root/'.github/workflows/android.yml').read_text()
print('OK: Home reuse, bounded call refresh, observed trash recovery, local caches, startup timing and certificate guard')

# Keep both build paths on the verified SDK baseline.
app_gradle = (root / 'app/build.gradle').read_text()
assert re.search(r'(?m)^\s*compileSdk\s+36\s*$', app_gradle)
assert re.search(r'(?m)^\s*targetSdk\s+36\s*$', app_gradle)
for workflow_name in ('android.yml', 'smoke.yml'):
    workflow_text = (root / '.github/workflows' / workflow_name).read_text()
    assert 'platforms;android-36' in workflow_text
    assert 'android-37' not in workflow_text and 'essentiaTarget37' not in workflow_text
print('OK: compile/target SDK 36 aligned with both workflows')

# Native UX: explicit command IDs, safe layout undo, and one shared media picker.
design = (main/'java/it/essentia/launcher/NativeDesign.java').read_text()
people = (main/'java/it/essentia/launcher/PeopleModule.java').read_text()
shortcuts = (main/'java/it/essentia/launcher/ShortcutModule.java').read_text()
controls = (main/'java/it/essentia/launcher/ControlsModule.java').read_text()
gallery = (main/'java/it/essentia/launcher/GalleryModule.java').read_text()
assert 'iconFor(int label)' in design and 'iconFor(String' not in design and 'iconByLabel' not in design
assert 'RippleDrawable' in design and 'design.colorful(b,ICONS[i])' in activity
assert 'saveTileOrder(next);homeSettings();' in activity and 'canUndoTiles()' in activity
assert 'case "native_shortcuts", "shortcut_picker", "site_picker" -> shortcuts.manage()' in activity
assert 'void pickMedia(String type,int request)' in activity and 'a.pickMedia("image/*",CONTACT_PHOTO)' in people
assert 'NativeList list=new NativeList(a,a.body)' in shortcuts.split('void choose(){',1)[1].split('private void add(',1)[0]
assert 'ACTION_APPLICATION_DETAILS_SETTINGS' in shortcuts
assert 'previewBrightness' in controls and 'finishBrightness' in controls and 'else refreshValues();' in controls
assert 'trashFirst' in gallery and 'void backToGallery(){reload();}' in gallery
print('OK: native UX, explicit icons, reversible Home layout, separate selectors, shared Photo Picker, in-place controls, gallery navigation')

# Contact avatars use a single proportional circular renderer, including placeholders.
portrait = (main/'java/it/essentia/launcher/PortraitDrawable.java').read_text()
dial_suggestions = (main/'java/it/essentia/launcher/DialSuggestions.java').read_text()
assert 'BitmapDrawable' not in people
assert 'bindAvatar(button, contactAvatar(bitmap)' in people
assert '()->contactAvatar(p),photoSize()' in people
assert 'Drawable portrait=contactAvatar(bitmap)' in people
assert 'Drawable icon=contactPlaceholder()' in people
assert 'a.people.contactPlaceholder()' in dial_suggestions
assert 'a.people.contactAvatar(bmp)' in dial_suggestions and '()->a.people.contactAvatar(p)' in dial_suggestions
assert 'matrix.setScale(scale, scale)' in portrait
assert '2 * radius / Math.min(bitmap.getWidth(), bitmap.getHeight())' in portrait
assert 'Math.min(bounds.width(), bounds.height()) / 2f' in portrait
assert 'canvas.drawCircle(centerX, centerY, radius, paint)' in portrait
print('OK: shared circular center-crop avatars and native placeholders')

# Ringer permission is special access, requested only after an explicit blocked transition.
assert 'android.permission.ACCESS_NOTIFICATION_POLICY' in permissions
controls=(main/'java/it/essentia/launcher/ControlsModule.java').read_text()
assert 'isNotificationPolicyAccessGranted()' in controls
assert 'Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS' in controls
assert 'RingerCycle.alternative(actual,requested,hasVibrator())' in controls
assert 'requestRinger(am,alternative,false)' in controls
for forbidden in ('setInterruptionFilter(', 'setNotificationPolicy(', 'addAutomaticZenRule(', 'updateAutomaticZenRule(', 'removeAutomaticZenRule('):
    assert forbidden not in controls, forbidden
assert 'ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS' not in activity
print('OK: contextual ringer policy access, explicit alternate, no direct DND rule changes')

# Native consolidation wiring (not a device or provider test).
assert 'contacts.publish(token,rows)' in people and 'a.cancelRead("contacts")' in people
assert 'void cancel(String key)' in (main/'java/it/essentia/launcher/ScreenReads.java').read_text()
assert 'a.people.invalidateContacts()' in callbacks and 'a.people.cancelContactReads()' in callbacks
assert 'videoState.suspend()' in activity and 'view.stopPlayback()' in activity and 'videoHost.removeView(view)' in activity
assert 'suspendVideo();' in activity.split('protected void onPause()',1)[1].split('super.onPause()',1)[0]
assert 'ImageDecoder.decodeBitmap' in gallery and 'MediaOrientation.apply(a,item.uri(),bitmap)' in gallery
assert 'MediaOrientation.apply(a,uri,bitmap)' in people
assert 'Settings.System.CONTENT_URI' in controls and 'unregisterContentObserver(audioObserver)' in controls
assert 'android.media.VOLUME_CHANGED_ACTION' not in controls
print('OK: shared contact snapshot, cancellable query, lazy rows, video lifecycle, orientation and audio wiring')

# Native User Experience: distinguish status rows, retain list context and native input focus.
ux_root = Path(__file__).resolve().parents[1] / "app/src/main/java/it/essentia/launcher"
ux_list = (ux_root / "NativeList.java").read_text()
ux_main = (ux_root / "MainActivity.java").read_text()
ux_people = (ux_root / "PeopleModule.java").read_text()
ux_shortcuts = (ux_root / "ShortcutModule.java").read_text()
assert "getViewTypeCount(){return 2;}" in ux_list
assert "return rows.get(i).action!=null;" in ux_list
assert re.search(r"if\s*\(row\.action==null\)\s*\{\s*TextView status=", ux_list)
assert "replaceRows(new AbstractList<Row>()" in ux_list
assert "row.searchKey().contains(q)" in ux_main and "row.searchKey().contains(q)" in ux_shortcuts
assert "appList=null;appsReady=false;" in ux_main
assert "ui_try_again_f36077,()->a.permit(Manifest.permission.READ_CONTACTS,201)" in ux_people
assert "state_focused" in (ux_root / "NativeDesign.java").read_text()
print("OK: native UX status rows, search reuse, list context, explicit permission retry and input focus")

# Compile-hotfix wiring guard (not a substitute for Android javac).
import re
assert len(re.findall(r"\bboolean\s+isResumed\s*\(\s*\)", ux_main)) == 1
assert "void loadQuiet(String key," in ux_main
assert "void cancelRead(String key){screenReads.cancel(key);pruneObsoleteReads();}" in ux_main
assert "photoWorker.getQueue().removeIf(ScreenReads::obsolete)" in ux_main
print("OK: compile-hotfix method signatures and cancellation wiring")

# Distribution naming and optional native scroll controls.
assert all(p.name == p.name.lower() for p in list(root.glob('*.md')) + list((root/'docs').rglob('*.md')))
scroll_source=(main/'java/it/essentia/launcher/ScrollButtons.java').read_text()
assert re.search(r'getBoolean\("scroll_buttons",\s*false\)', scroll_source)
assert 'canScrollVertically(-1)' in scroll_source and 'canScrollVertically(1)' in scroll_source
assert 'smoothScrollBy' in scroll_source and 'View.INVISIBLE' in scroll_source
assert '"scroll_buttons"' in (main/'java/it/essentia/launcher/SettingsTransfer.java').read_text()
print('OK: lowercase documentation and native scroll wiring')

# 0.9.36: scheduling policy, current row binding and native scroll/permission wiring.
assert "ScreenReads.optionalPreview(report,ticket)?photoWorker:worker" in ux_main
assert "return !report && ticket != null && ticket.parent == null;" in (ux_root / "ScreenReads.java").read_text()
assert "new ColorDrawable(Color.TRANSPARENT)" in ux_list and "b.getTag()==tag" in ux_list
assert "child.setTag(null);" in ux_list and "resetScrollControls.run();" in ux_list
assert re.search(r"if\s*\(!before && !after\)\s*\{[^}]*up\.setVisibility\(View\.GONE\);[^}]*down\.setVisibility\(View\.GONE\);",scroll_source)
dial_source=(ux_root / "DialSuggestions.java").read_text()
assert 'if(!a.prefs.getBoolean("dial_suggestions",true))return;' in dial_source
assert 'if(!a.people.canRead()){panel.setVisibility(View.GONE);return;}' in dial_source
assert 'panel.setVisibility(results.isEmpty()?View.GONE:View.VISIBLE)' in dial_source
print("OK: keyed reads survive preview queue clearing; stable icon and scroll slots; contextual dial permissions (source wiring)")

# 0.9.38 TTS hotfix: source wiring only; engine behavior needs a device.
assert "speechHandler.post(() -> onSpeechInitialized(generation, status))" in controls
assert "speechState.isInitializing(generation)" in controls
assert "case INITIALIZING: speechState.enqueue(key); break;" in controls
assert "TextToSpeech.QUEUE_ADD" in controls and "TextToSpeech.QUEUE_FLUSH" not in controls
assert "isNetworkConnectionRequired()" in controls and "KEY_FEATURE_NOT_INSTALLED" in controls
assert "isTouchExplorationEnabled()" in controls and "old.shutdown()" in controls
assert "speechHandler.removeCallbacks(speechTimeout)" in controls
assert "controls.prepareDialSpeech()" in ux_main.split("private void dialer()", 1)[1].split("void pick(", 1)[0]
assert "controls.prepareDialSpeech()" in ux_main.split("protected void onResume()", 1)[1].split("protected void onPause()", 1)[0]
for method in ("protected void onPause()", "protected void onDestroy()", "void start(String name, String title)"):
    assert "controls.stopSpeech()" in ux_main.split(method, 1)[1][:150]
assert "android.permission.INTERNET" not in permissions
assert "torchTimeout=this::onTorchTimeout" in controls
print("OK: offline TTS initialization, pending digits, lifecycle and preserved torch hotfix (source wiring)")

# 0.9.40: source wiring for stable keypad and shared spacing; not a UI runtime test.
dial=ux_main.split("private void dialer()",1)[1].split("void pick(",1)[0]
assert dial.index("add(core,callButton,12)")<dial.index("dialSuggestions=new DialSuggestions(this,n)")
assert "add(keypad,row,i==3?0:8)" in dial and "lp.setMarginStart(j==0?0:dp(8))" in dial
assert "NativeLogic.dialKeyHeight(viewport.getHeight()" in dial
assert "keypad.setLayoutDirection(View.LAYOUT_DIRECTION_LTR)" in dial
assert "n.setTextDirection(View.TEXT_DIRECTION_LTR)" in dial
assert "scaledDensity" not in re.sub(r"//[^\n]*","",dial)
assert "TextToSpeech" not in dial and "controls.dialFeedback(key)" in dial
assert "Intent.ACTION_INSERT_OR_EDIT" in dial and "ContactsContract.Intents.Insert.PHONE" in dial
assert "for(int i=0;i<Math.min(2,results.size());i++)" in dial_source
assert "new View(a)" not in dial_source
assert "NativeLogic.controlGap(margin)" in ux_main
assert "view.setDividerHeight(a.dp(8))" in ux_list
assert "NativeLogic.KEY_FILL" in design and "void callAction(Button b)" in design
assert "bar.setContentDescription(name)" in controls
print("OK: adaptive keypad, no placeholder suggestions, native contact editor and shared spacing (source wiring)")

# Home messages must launch the messaging app, while contact SMS still composes.
messages=ux_main.split("private void openMessages()",1)[1].split("void openFeature",1)[0]
assert "Telephony.Sms.getDefaultSmsPackage(this)" in messages
assert "getLaunchIntentForPackage(sms)" in messages
assert "Intent.CATEGORY_APP_MESSAGING" in messages
assert "ACTION_SENDTO" not in messages and "smsto:" not in messages
assert re.search(r'case "message":\s*openMessages\(\);',ux_main)
assert any(i.find("action") is not None and
           i.find("action").get(ns+"name") == "android.provider.Telephony.SMS_DELIVER"
           for i in manifest.find("queries").findall("intent"))
assert 'Intent.ACTION_SENDTO,Uri.fromParts("smsto",p.number(),null)' in (main/'java/it/essentia/launcher/PeopleModule.java').read_text()
assert "body.addOnLayoutChangeListener" in dial and "3*dp(8)" in dial
print("OK: default messaging entry, recipient-specific SMS and keypad relayout (source wiring)")

# Destruction must cancel provider thumbnail loads and invalidate cached generations.
gallery_source=(main/'java/it/essentia/launcher/GalleryModule.java').read_text()
close=gallery_source.split("void close(){",1)[1].split("}",1)[0]
assert close.index("suspendThumbnails()") < close.index("thumbnails.shutdownNow()") < close.index("markChanged()")
assert "generation!=cacheGeneration" in gallery_source
print("OK: gallery shutdown cancels outstanding thumbnail bindings and invalidates cache (source wiring)")
