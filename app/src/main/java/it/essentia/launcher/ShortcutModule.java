// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.Drawable;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.text.*;
import android.widget.*;
import android.os.Process;
import java.util.*;
final class ShortcutModule {
    private final MainActivity a;private boolean waitingForRole;
    ShortcutModule(MainActivity a){this.a=a;}
    Set<String> keys(){Set<String> out=new LinkedHashSet<>(a.prefs.getStringSet("custom_apps",Collections.emptySet()));out=NativeLogic.preferredKeys(out,a.prefs.getString("tiles",""));Set<String> seen=new HashSet<>();out.removeIf(k->duplicate(k)||(k.startsWith("app:")&&pkg(k)!=null&&!seen.add(pkg(k))));return out;}
    private boolean duplicate(String key){if(!key.startsWith("app:"))return false;String pkg=pkg(key);if(pkg==null)return false;if(pkg.equals("com.whatsapp")||pkg.equals("com.whatsapp.w4b"))return true;String sms=android.provider.Telephony.Sms.getDefaultSmsPackage(a);if(pkg.equals(sms))return true;for(Intent i:new Intent[]{new Intent(Intent.ACTION_DIAL,android.net.Uri.parse("tel:")),new Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)}){ResolveInfo r=a.getPackageManager().resolveActivity(i,0);if(r!=null&&pkg.equals(r.activityInfo.packageName)&&!pkg.equals("android"))return true;}return false;}
    static ComponentName component(String key){return key!=null&&key.startsWith("app:")?ComponentName.unflattenFromString(key.substring(4)):null;}
    private boolean appAvailable(String key){ComponentName c=component(key);if(c==null)return true;try{return a.getPackageManager().getActivityInfo(c,0).enabled&&a.getPackageManager().getApplicationInfo(c.getPackageName(),0).enabled;}catch(PackageManager.NameNotFoundException|RuntimeException e){return false;}}
    String label(String key){String name=savedLabel(key);return appAvailable(key)?name:name+" — "+a.getString(R.string.ui_app_unavailable_d1ace4);}
    private String savedLabel(String key){String custom=a.prefs.getString("label:"+key,"");if(!custom.isEmpty())return custom;ComponentName c=component(key);if(c!=null)try{return a.getPackageManager().getActivityInfo(c,0).loadLabel(a.getPackageManager()).toString();}catch(PackageManager.NameNotFoundException|SecurityException ignored){}return a.prefs.getString("label:"+key,a.getString(R.string.ui_app_unavailable_d1ace4));}
    private final android.util.LruCache<String,Bitmap> icons=new android.util.LruCache<String,Bitmap>(2*1024*1024){
        @Override protected int sizeOf(String key,Bitmap value){return value.getByteCount();}
    };
    private final android.util.LruCache<String,Integer> derivedColors=new android.util.LruCache<>(64);
    private long iconGeneration;
    synchronized void clearIcons(){iconGeneration++;icons.evictAll();derivedColors.evictAll();}
    Drawable activityIcon(ResolveInfo info){
        int size=Math.min(192,Math.max(1,a.dp(36)));
        String key=info.activityInfo.packageName+"/"+info.activityInfo.name+"@"+size+"@"+a.getResources().getDisplayMetrics().densityDpi;
        long generation;
        Bitmap cached;
        synchronized(this){generation=iconGeneration;cached=icons.get(key);}
        if(cached==null){
            Drawable source=info.loadIcon(a.getPackageManager());
            if(source==null)return null;
            Bitmap bitmap=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
            source.setBounds(0,0,size,size);
            source.draw(new Canvas(bitmap));
            synchronized(this){if(generation!=iconGeneration)return null;icons.put(key,bitmap);}
            cached=bitmap;
        }
        return new android.graphics.drawable.BitmapDrawable(a.getResources(),cached);
    }
    String sourcePackage(String key){return key.startsWith("shortcut:")?nativePackage(key):pkg(key);}
    String pkg(String key){ComponentName c=component(key);return c==null?null:c.getPackageName();}
    void launch(String key){if(key.startsWith("shortcut:")){if(!launchNative(nativePackage(key),nativeId(key)))unavailableShortcut();return;}if(key.startsWith("site:")){String url=BigLogic.webUrl(a.prefs.getString("url:"+key,""));if(url==null){a.message(a.getString(R.string.ui_shortcut_unavailable_900611),a.getString(R.string.ui_edit_the_shortcut_in_settings_aed922));return;}a.external(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)));return;}ComponentName c=component(key);if(c==null||!a.launch(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(c).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)))a.message(a.getString(R.string.ui_app_unavailable_d1ace4),a.getString(R.string.ui_you_can_replace_this_button_in_home_settin_a93f1c));}
    Drawable icon(String key){if(key.startsWith("shortcut:")){int override=a.prefs.getInt("shortcut_icon:"+key,-1);if(override>=0&&override<SYMBOLS.length)return ColorfulArt.icon(a,SYMBOLS[override],a.accent);try{LauncherApps l=launcher();if(l!=null&&l.hasShortcutHostPermission()){List<ShortcutInfo> list=l.getShortcuts(query().setPackage(nativePackage(key)).setShortcutIds(Collections.singletonList(nativeId(key))),Process.myUserHandle());if(list!=null&&!list.isEmpty()){Drawable d=l.getShortcutIconDrawable(list.get(0),a.getResources().getDisplayMetrics().densityDpi);if(d!=null)return new OpticalDrawable(d.mutate());}}}catch(RuntimeException ignored){}Drawable fallback=original(key);return fallback==null?ColorfulArt.command(a,R.drawable.ic_shortcut,a.accent):new OpticalDrawable(fallback);}if(key.startsWith("site:")){Drawable icon=a.getDrawable(R.drawable.ic_web).mutate();icon.setTint(a.accent);return icon;}try{ComponentName c=component(key);if(c!=null)return new OpticalDrawable(a.getPackageManager().getActivityIcon(c).mutate());}catch(PackageManager.NameNotFoundException|SecurityException ignored){}Drawable d=a.getDrawable(R.drawable.ic_apps).mutate();d.setTint(a.accent);return d;}
    List<ResolveInfo> launcherActivities(){
        List<ResolveInfo> found=a.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
        List<ResolveInfo> result=new ArrayList<>();
        if(found!=null)for(ResolveInfo r:found)if(r!=null&&r.activityInfo!=null&&!a.getPackageName().equals(r.activityInfo.packageName))result.add(r);
        return result;
    }
    String activityLabel(ResolveInfo r){
        CharSequence label=r.loadLabel(a.getPackageManager());
        return label==null||label.length()==0?r.activityInfo.packageName:label.toString();
    }
    void choose(){
        a.start("shortcut_picker",a.getString(R.string.ui_add_an_app_34a9e9));
        EditText search=new EditText(a);search.setHint(R.string.ui_search_apps_aabaa0);search.setSingleLine(true);a.styleInput(search);a.add(a.body,search,8);
        NativeList list=new NativeList(a,a.body);
        list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.ui_loading_apps_ceeda5),a.muted,null)),0,0);
        a.loadRead(()->{
            List<ResolveInfo> rows=launcherActivities();rows.sort(new ResolveInfo.DisplayNameComparator(a.getPackageManager()));
            Set<String> configured=keys();List<ResolveInfo> filtered=new ArrayList<>();
            for(ResolveInfo r:rows){String key="app:"+new ComponentName(r.activityInfo.packageName,r.activityInfo.name).flattenToString();if(!duplicate(key)&&!configured.contains(key))filtered.add(r);}
            return filtered;
        },apps->{
            List<NativeList.Row> candidates=new ArrayList<>();
            for(ResolveInfo r:apps){String name=activityLabel(r),key="app:"+new ComponentName(r.activityInfo.packageName,r.activityInfo.name).flattenToString();candidates.add(new NativeList.Row(name,a.ink,()->add(key,name),()->activityIcon(r),40));}
            Runnable refresh=()->{
                String q=ContactMatch.normalize(search.getText().toString());List<NativeList.Row> matches=new ArrayList<>();
                for(NativeList.Row row:candidates)if(row.searchKey().contains(q))matches.add(row);
                if(matches.isEmpty())matches.add(new NativeList.Row(a.getString(R.string.ui_no_apps_found_987d1c),a.muted,null));
                list.setRows(matches,0,0);
            };
            search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});
            refresh.run();
        });
    }
    private void add(String key,String label){Set<String> custom=keys();custom.add(key);List<String> ordered=a.homeKeys();if(!ordered.contains(key))ordered.add(key);a.prefs.edit().putStringSet("custom_apps",custom).putString("label:"+key,label).putString("tiles",String.join(",",ordered)).putInt("tile_auto:"+key,automatic(key)).apply();manage();}
    private void chooseSite(){a.start("site_picker",a.getString(R.string.ui_add_website_ea91e7));EditText name=new EditText(a);name.setHint(a.getString(R.string.ui_website_name_f83d88));name.setSingleLine(true);a.styleInput(name);a.add(a.body,name,8);EditText url=new EditText(a);url.setHint("https://esempio.it");url.setSingleLine(true);url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);a.styleInput(url);a.add(a.body,url,8);a.primary(R.string.ui_save_shortcut_de0ebb,()->{String safe=BigLogic.webUrl(url.getText().toString());String label=name.getText().toString().trim();if(safe==null||label.isEmpty()){a.message(a.getString(R.string.ui_check_the_details_8b876b),a.getString(R.string.ui_enter_a_name_and_a_valid_http_or_https_web_483601));return;}String key="site:"+UUID.randomUUID();a.prefs.edit().putString("url:"+key,safe).apply();add(key,label);});}
    void manage(){
        a.start("shortcut_manage",a.getString(R.string.ui_home_apps_bc1ae5));
        a.action(R.string.native_shortcuts,this::chooseNative);
        a.primary(R.string.ui_add_an_app_34a9e9,this::choose);
        a.action(R.string.ui_add_website_ea91e7,this::chooseSite);
        for(String key:keys())a.action(label(key),()->{
            if(key.startsWith("shortcut:")){editNative(key);return;}
            String pkg=sourcePackage(key);boolean info=pkg!=null&&appAvailable(key);
            List<String> options=new ArrayList<>(Arrays.asList(a.getString(R.string.ui_name_13030d),a.getString(R.string.ess_tile_color),a.getString(R.string.ui_remove_9b4acd)));
            if(info)options.add(a.getString(R.string.ess_application_info));
            a.dialog().setTitle(label(key)).setItems(options.toArray(new String[0]),(d,w)->{
                if(w==0)rename(key);else if(w==1)chooseColor(key);else if(w==3&&info)appInfo(pkg);
                else if(w==2)a.dialog().setTitle(a.getString(R.string.ui_remove_shortcut_da70b7)).setMessage(a.getString(R.string.ui_remove_only_the_shortcut_not_the_app_or_we_21d3c6)).setNegativeButton(a.getString(R.string.ui_keep_08be33),null).setPositiveButton(a.getString(R.string.ui_remove_9b4acd),(dd,ww)->{removeTile(key);manage();}).show();
            }).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).show();
        });
    }
    private void appInfo(String pkg){a.external(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.fromParts("package",pkg,null)));}
    private void removeTile(String key){
        Set<String> custom=new LinkedHashSet<>(a.prefs.getStringSet("custom_apps",Collections.emptySet()));
        List<String> order=a.homeKeys();order.remove(key);custom.remove(key);
        SharedPreferences.Editor e=a.prefs.edit().putStringSet("custom_apps",custom).putString("tiles",String.join(",",order));
        for(String prefix:new String[]{"label:","url:","shortcut_pkg:","shortcut_id:","shortcut_icon:","shortcut_color:","tile_color:","tile_auto:"})e.remove(prefix+key);
        e.apply();
    }
    private void rename(String key){EditText e=new EditText(a);e.setSingleLine(true);e.setText(savedLabel(key));a.styleInput(e);a.dialog().setTitle(a.getString(R.string.ui_name_13030d)).setView(e).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_save_c5965d),(d,w)->{String n=e.getText().toString().trim();if(!n.isEmpty())a.prefs.edit().putString("label:"+key,n).apply();manage();}).show();}
    private static final int[] COLORS={R.drawable.ic_apps,R.drawable.ic_phone,R.drawable.ic_contacts,R.drawable.ic_voice,R.drawable.ic_photo,R.drawable.ic_notification};
    private Drawable original(String key){try{if(key.startsWith("shortcut:")){LauncherApps l=launcher();if(l!=null&&l.hasShortcutHostPermission()){List<ShortcutInfo> rows=l.getShortcuts(query().setPackage(nativePackage(key)).setShortcutIds(Collections.singletonList(nativeId(key))),Process.myUserHandle());if(rows!=null&&!rows.isEmpty()){Drawable d=l.getShortcutIconDrawable(rows.get(0),a.getResources().getDisplayMetrics().densityDpi);if(d!=null)return d.mutate();}}return a.getPackageManager().getApplicationIcon(nativePackage(key)).mutate();}ComponentName c=component(key);if(c!=null)return a.getPackageManager().getActivityIcon(c).mutate();}catch(PackageManager.NameNotFoundException|RuntimeException ignored){}return null;}
    private int automatic(String key){Drawable d=original(key);if(d==null)return IconColor.FALLBACK;Bitmap b=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888);try{d.setBounds(0,0,32,32);d.draw(new Canvas(b));int[] pixels=new int[1024];b.getPixels(pixels,0,32,0,0,32,32);return IconColor.choose(pixels);}catch(RuntimeException e){return IconColor.FALLBACK;}finally{b.recycle();}}
    private int autoColor(String key){Object saved=a.prefs.getAll().get("tile_auto:"+key);if(saved instanceof Integer&&IconColor.valid((Integer)saved))return (Integer)saved;Integer cached=derivedColors.get(key);if(cached!=null)return cached;int color=automatic(key);derivedColors.put(key,color);return color;}
    void styleCustom(Button b,String key){if(a.highContrast()||a.classicIcons())return;Object manual=a.prefs.getAll().get("tile_color:"+key);if(manual instanceof Integer&&IconColor.valid((Integer)manual)){a.design.customColor(b,(Integer)manual);return;}if(key.startsWith("shortcut:")&&a.prefs.contains("shortcut_color:"+key)){Object old=a.prefs.getAll().get("shortcut_color:"+key);int index=old instanceof Integer?(Integer)old:0;int color=IconColor.darken(ColorfulArt.colors(COLORS[Math.max(0,Math.min(COLORS.length-1,index))])[0]);a.design.customColor(b,color);return;}a.design.customColor(b,autoColor(key));}
    private void chooseColor(String key){LinearLayout panel=a.vertical();android.app.AlertDialog picker=a.dialog().setTitle(a.getString(R.string.ess_tile_color)).setView(panel).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).create();boolean isAuto=!a.prefs.contains("tile_color:"+key)&&!a.prefs.contains("shortcut_color:"+key);Button auto=a.button((isAuto?"✓  ":"")+a.getString(R.string.ess_auto_color),a.surface,a.ink,()->{a.prefs.edit().remove("tile_color:"+key).remove("shortcut_color:"+key).putInt("tile_auto:"+key,automatic(key)).apply();picker.dismiss();manage();});int autoPreview=autoColor(key);auto.setBackground(a.design.shape(autoPreview,a.line,18));auto.setTextColor(IconColor.text(autoPreview));a.add(panel,auto,4);for(int i=0;i<IconColor.MANUAL.length;i+=3){LinearLayout row=a.horizontal();for(int n=i;n<Math.min(i+3,IconColor.MANUAL.length);n++){int color=IconColor.MANUAL[n];Button b=a.button((!isAuto&&a.prefs.getAll().get("tile_color:"+key) instanceof Integer&&(Integer)a.prefs.getAll().get("tile_color:"+key)==color?"✓ ":"")+(n+1),a.surface,a.ink,()->{a.prefs.edit().remove("shortcut_color:"+key).putInt("tile_color:"+key,color).apply();picker.dismiss();manage();});b.setBackground(a.design.shape(color,a.line,18));b.setTextColor(IconColor.text(color));row.addView(b,a.navParams(n==i?0:4));}a.add(panel,row,4);}picker.show();}
    private static final int[] SYMBOLS={R.drawable.ic_shortcut,R.drawable.ic_phone,R.drawable.ic_contacts,R.drawable.ic_pin,R.drawable.ic_chat,R.drawable.ic_clock,R.drawable.ic_web,R.drawable.ic_star};
    private LauncherApps launcher(){return a.getSystemService(LauncherApps.class);}
    private LauncherApps.ShortcutQuery query(){return new LauncherApps.ShortcutQuery().setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC|LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST|LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);}
    private String nativePackage(String k){return a.prefs.getString("shortcut_pkg:"+k,"");}
    private String nativeId(String k){return a.prefs.getString("shortcut_id:"+k,"");}
    boolean launchNative(String pkg,String id){try{LauncherApps l=launcher();if(l==null||!l.hasShortcutHostPermission()||pkg.isEmpty()||id.isEmpty())return false;l.startShortcut(pkg,id,null,null,Process.myUserHandle());return true;}catch(RuntimeException e){return false;}}
    void unavailableShortcut(){a.message(a.getString(R.string.ui_shortcut_unavailable_900611),a.getString(R.string.assistant_shortcut_help));}
    private String existing(String pkg,String id){for(String k:keys())if(k.startsWith("shortcut:")&&pkg.equals(nativePackage(k))&&id.equals(nativeId(k)))return k;return null;}
    private String appName(String pkg){try{return a.getPackageManager().getApplicationLabel(a.getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(RuntimeException|PackageManager.NameNotFoundException e){return pkg;}}
    private static String name(ShortcutInfo i){CharSequence label=i.getShortLabel();return label==null?i.getId():label.toString();}
    private static final class Entry{final ShortcutInfo info;final String app,label,search;Entry(ShortcutInfo i,String a){info=i;app=a;label=name(i);search=ContactMatch.normalize(a+" "+label+" "+Objects.toString(i.getLongLabel(),""));}}
    private List<Entry> entries(){LauncherApps l=launcher();if(l==null||!l.hasShortcutHostPermission())return Collections.emptyList();try{List<ShortcutInfo> found=l.getShortcuts(query(),Process.myUserHandle());List<Entry> out=new ArrayList<>();Map<String,String> names=new HashMap<>();Set<String> seen=new HashSet<>();if(found!=null)for(ShortcutInfo i:found)if(i.isEnabled()&&!a.getPackageName().equals(i.getPackage())&&seen.add(i.getPackage()+"\n"+i.getId()))out.add(new Entry(i,names.computeIfAbsent(i.getPackage(),this::appName)));out.sort(Comparator.comparing((Entry e)->e.app,String.CASE_INSENSITIVE_ORDER).thenComparing(e->e.label,String.CASE_INSENSITIVE_ORDER));return out;}catch(RuntimeException e){return Collections.emptyList();}}
    void resumeRole(){
        if(!waitingForRole)return;
        waitingForRole=false;
        LauncherApps host=launcher();
        try{if("shortcut_manage".equals(a.screen)&&host!=null&&host.hasShortcutHostPermission())chooseNative();}catch(RuntimeException ignored){}
    }
    void chooseNative(){LauncherApps host=launcher();if(host==null){a.unavailable();return;}if(!host.hasShortcutHostPermission()){waitingForRole=true;a.setDefaultHome();return;}a.start("native_shortcuts",a.getString(R.string.native_shortcuts));EditText search=new EditText(a);search.setSingleLine(true);search.setHint(a.getString(R.string.shortcut_search));a.styleInput(search);a.add(a.body,search,4);NativeList list=new NativeList(a,a.body);list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.ui_loading_apps_ceeda5),a.muted,null)),0,0);a.loadRead(this::entries,entries->{if(entries.isEmpty()){list.setRows(Collections.singletonList(new NativeList.Row(a.getString(R.string.assistant_shortcut_help),a.muted,null)),0,0);return;}Set<String> added=new HashSet<>();for(String k:keys())if(k.startsWith("shortcut:"))added.add(nativePackage(k)+"\n"+nativeId(k));Runnable refresh=()->{List<NativeList.Row> rows=new ArrayList<>();String q=ContactMatch.normalize(search.getText().toString());String group=null;for(Entry e:entries){if(!ShortcutSearchLogic.matches(e.search,q))continue;if(!e.app.equals(group)){group=e.app;rows.add(new NativeList.Row(group,a.muted,null));}boolean already=added.contains(e.info.getPackage()+"\n"+e.info.getId());rows.add(new NativeList.Row((already?"✓  ":"")+e.label+"\n"+e.app,a.ink,()->{String key=existing(e.info.getPackage(),e.info.getId());if(key==null)configure(e.info);else editNative(key);},()->{LauncherApps l=launcher();try{return l==null?null:l.getShortcutIconDrawable(e.info,a.getResources().getDisplayMetrics().densityDpi);}catch(RuntimeException ex){return null;}},36));}if(rows.isEmpty())rows.add(new NativeList.Row(a.getString(R.string.ui_no_apps_found_987d1c),a.muted,null));list.setRows(rows,0,0);};search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int b,int c){refresh.run();}public void afterTextChanged(Editable e){}});refresh.run();});}
    private boolean pin(ShortcutInfo info){try{LauncherApps l=launcher();if(l==null||!l.hasShortcutHostPermission())return false;List<ShortcutInfo> pinned=l.getShortcuts(new LauncherApps.ShortcutQuery().setPackage(info.getPackage()).setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED),Process.myUserHandle());Set<String> ids=new LinkedHashSet<>();if(pinned!=null)for(ShortcutInfo i:pinned)ids.add(i.getId());ids.add(info.getId());l.pinShortcuts(info.getPackage(),new ArrayList<>(ids),Process.myUserHandle());return true;}catch(RuntimeException e){return false;}}
    private void configure(ShortcutInfo info){a.dialog().setTitle(name(info)).setItems(new String[]{a.getString(R.string.ui_save_shortcut_de0ebb),a.getString(R.string.shortcut_test)},(d,w)->{if(w==1){if(!launchNative(info.getPackage(),info.getId()))unavailableShortcut();}else if(pin(info))saveNative(info);else unavailableShortcut();}).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).show();}
    private void saveNative(ShortcutInfo info){String existing=existing(info.getPackage(),info.getId());if(existing!=null){editNative(existing);return;}String key="shortcut:"+UUID.randomUUID();a.prefs.edit().putString("shortcut_pkg:"+key,info.getPackage()).putString("shortcut_id:"+key,info.getId()).apply();add(key,name(info));}
    private void editNative(String key){a.dialog().setTitle(label(key)).setItems(new String[]{a.getString(R.string.shortcut_test),a.getString(R.string.ui_name_13030d),a.getString(R.string.senior_icon_style),a.getString(R.string.ess_place_home),a.getString(R.string.ess_place_more),a.getString(R.string.ui_remove_9b4acd),a.getString(R.string.ess_tile_color),a.getString(R.string.ess_application_info)},(d,w)->{if(w==7){appInfo(nativePackage(key));return;}if(w==0){launch(key);return;}if(w==6){chooseColor(key);return;}if(w==1){EditText e=new EditText(a);e.setSingleLine(true);e.setText(savedLabel(key));a.styleInput(e);a.dialog().setTitle(a.getString(R.string.ui_name_13030d)).setView(e).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_save_c5965d),(dd,ww)->{String n=e.getText().toString().trim();if(!n.isEmpty())a.prefs.edit().putString("label:"+key,n).apply();manage();}).show();return;}if(w==2){LinearLayout panel=a.vertical();android.app.AlertDialog picker=a.dialog().setTitle(a.getString(R.string.senior_icon_style)).setView(panel).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).create();for(int i=0;i<SYMBOLS.length;i+=2){LinearLayout row=a.horizontal();for(int n=i;n<Math.min(i+2,SYMBOLS.length);n++){int index=n;Button b=a.button("",a.surface,a.ink,()->{a.prefs.edit().putInt("shortcut_icon:"+key,index).apply();picker.dismiss();manage();});a.compactControl(b,SYMBOLS[n],a.getString(R.string.senior_icon_style)+" "+(n+1),false);row.addView(b,a.navParams(n==i?0:4));}a.add(panel,row,4);}picker.show();return;}List<String> order=a.homeKeys();order.remove(key);if(w==3)order.add(key);if(w==5)removeTile(key);else a.prefs.edit().putString("tiles",String.join(",",order)).apply();manage();}).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).show();}
    void receivePin(Intent i){if(i==null||!LauncherApps.ACTION_CONFIRM_PIN_SHORTCUT.equals(i.getAction()))return;try{LauncherApps l=launcher();LauncherApps.PinItemRequest request=l==null?null:l.getPinItemRequest(i);if(request==null||!request.isValid()||request.getRequestType()!=LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT)return;ShortcutInfo info=request.getShortcutInfo();if(info==null||!Process.myUserHandle().equals(info.getUserHandle()))return;a.dialog().setTitle(name(info)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_save_c5965d),(d,w)->{try{if(request.isValid()&&request.accept())saveNative(info);else unavailableShortcut();}catch(RuntimeException e){unavailableShortcut();}}).show();}catch(RuntimeException e){unavailableShortcut();}}
}
