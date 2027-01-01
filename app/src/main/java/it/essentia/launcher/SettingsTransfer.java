// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.widget.Toast;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** User-selected JSON file, never automatic cloud backup; validate before replacing settings. */
final class SettingsTransfer {
    private static final int EXPORT=601,IMPORT=602,MAX=512*1024;
    private static final Set<String> FLAGS=new HashSet<>(Arrays.asList("confirm_tiles","dial_voice","portrait_lock","dial_sound","dynamic_colors","edge_guard","haptic","nav_labels","scroll_buttons","show_audio_mode","show_network","show_sos","sound","touch_guard","favorite_first","show_app_labels","dial_suggestions","gallery_trash"));
    private static final Set<String> STRINGS=new HashSet<>(Arrays.asList("tiles","fav_order","sos1","sos2"));
    private final MainActivity a;SettingsTransfer(MainActivity a){this.a=a;}
    void show(){
        android.widget.LinearLayout panel=a.vertical();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),0);
        android.app.AlertDialog dialog=a.dialog().setTitle(a.getString(R.string.ess_backup_restore)).setView(panel).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).create();
        addChoice(panel,a.getString(R.string.senior_backup),R.drawable.ic_save,()->{dialog.dismiss();exportFile();});
        addChoice(panel,a.getString(R.string.senior_restore),R.drawable.ic_restore,()->{dialog.dismiss();importFile();});
        dialog.show();
    }
    private void addChoice(android.widget.LinearLayout panel,String label,int icon,Runnable action){
        android.widget.Button b=a.button(label,a.surface,a.ink,action);
        b.setGravity(android.view.Gravity.START|android.view.Gravity.CENTER_VERTICAL);
        b.setPadding(a.dp(14),a.dp(10),a.dp(14),a.dp(10));
        b.setCompoundDrawablePadding(a.dp(12));
        a.design.icon(b,icon,a.ink);
        a.add(panel,b,8);
    }
    void exportFile(){a.dialog().setTitle(a.getString(R.string.senior_backup)).setIcon(R.drawable.art_shield).setMessage(a.getString(R.string.senior_backup_warning)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_save_c5965d),(d,w)->pick(true)).show();}
    void importFile(){pick(false);}
    private void pick(boolean write){Intent i=new Intent(write?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE);if(write)i.putExtra(Intent.EXTRA_TITLE,"essentia-settings.json");try{a.startActivityForResult(i,write?EXPORT:IMPORT);}catch(RuntimeException e){a.unavailable();}}
    static boolean handle(MainActivity a,int request,int result,Intent data){if(request!=EXPORT&&request!=IMPORT)return false;if(result!=Activity.RESULT_OK||data==null||data.getData()==null)return true;Uri uri=data.getData();new SettingsTransfer(a).transfer(uri,request==EXPORT);return true;}
    private static boolean uuid(String s){try{return UUID.fromString(s).toString().equals(s);}catch(RuntimeException e){return false;}}
    private static boolean custom(String s){return s.startsWith("shortcut:")&&uuid(s.substring(9))||s.startsWith("site:")&&uuid(s.substring(5))||s.startsWith("app:")&&ShortcutModule.component(s)!=null&&s.length()<512;}
    private static boolean key(String k){if(FLAGS.contains(k)||STRINGS.contains(k)||Arrays.asList("theme","icon_style","scale","columns","hold_ms","quick_count","contact_photo_size","custom_apps").contains(k))return true;if(k.startsWith("tile_color:")||k.startsWith("tile_auto:"))return custom(k.substring(k.indexOf(':')+1));if(k.startsWith("shortcut_pkg:")||k.startsWith("shortcut_id:")||k.startsWith("shortcut_icon:")||k.startsWith("shortcut_color:"))return custom(k.substring(k.indexOf(':')+1))&&k.substring(k.indexOf(':')+1).startsWith("shortcut:");if(k.startsWith("fav_"))return uuid(k.substring(4));int n=k.indexOf(':');if(n<0)return false;String prefix=k.substring(0,n),suffix=k.substring(n+1);return (prefix.equals("label")&&custom(suffix))||(prefix.equals("url")&&suffix.startsWith("site:")&&custom(suffix));}
    private static boolean legacy(String k){return k.equals("request_order")||k.startsWith("request_text:")||k.startsWith("request_assistant:")||k.startsWith("request_icon:")||k.startsWith("label:request:")||k.startsWith("assistant_shortcut_");}
    private static Object value(String k,Object v)throws JSONException{
        if(FLAGS.contains(k)){if(v instanceof Boolean)return v;}
        else if(k.startsWith("tile_color:")||k.startsWith("tile_auto:")){if(v instanceof Number){int n=((Number)v).intValue();if(((Number)v).doubleValue()==n&&IconColor.valid(n))return n;}}
        else if(k.equals("scale")){if(v instanceof Number){double n=((Number)v).doubleValue();if(n>=1&&n<=1.5)return (float)n;}}
        else if(Arrays.asList("columns","hold_ms","quick_count","contact_photo_size").contains(k)||k.startsWith("shortcut_icon:")||k.startsWith("shortcut_color:")){if(v instanceof Number){double d=((Number)v).doubleValue();int n=((Number)v).intValue();if(d==n&&(k.equals("columns")&&n>=1&&n<=3||k.equals("hold_ms")&&(n==0||n==500||n==1000||n==1500)||k.equals("quick_count")&&n>=0&&n<=6||k.equals("contact_photo_size")&&n>=48&&n<=80||k.startsWith("shortcut_icon:")&&n>=0&&n<=7||k.startsWith("shortcut_color:")&&n>=0&&n<=5))return n;}}
        else if(k.equals("custom_apps")){if(v instanceof JSONArray){JSONArray array=(JSONArray)v;Set<String> set=new LinkedHashSet<>();if(array.length()<=300){for(int i=0;i<array.length();i++){Object item=array.get(i);if(!(item instanceof String)||!custom((String)item))throw new JSONException("Invalid shortcut");set.add((String)item);}return set;}}}
        else if(v instanceof String){String s=(String)v;if(s.length()<=16000){if(k.equals("theme")&&!Arrays.asList("dark","light","system","contrast").contains(s))throw new JSONException("Invalid theme");if(k.equals("icon_style")&&!Arrays.asList("classic","illustrated").contains(s))throw new JSONException("Invalid icon style");if(k.startsWith("url:")&&BigLogic.webUrl(s)==null)throw new JSONException("Invalid URL");if((k.startsWith("fav_")&&!k.equals("fav_order")||k.equals("sos1")||k.equals("sos2"))){String[] parts=s.split("\n",2);if(parts.length!=2||!NativeLogic.validPhone(parts[1]))throw new JSONException("Invalid contact");}return s;}}
        throw new JSONException("Invalid value: "+k);
    }
    static void repairScalars(SharedPreferences prefs){
        SharedPreferences.Editor editor=prefs.edit();boolean changed=false;
        for(Map.Entry<String,?> entry:prefs.getAll().entrySet()){
            String k=entry.getKey();Object v=entry.getValue();
            if(!FLAGS.contains(k)&&!k.startsWith("tile_color:")&&!k.startsWith("tile_auto:")&&!Arrays.asList("theme","icon_style","scale","columns","hold_ms","quick_count","contact_photo_size").contains(k))continue;
            try{Object checked=value(k,v);if(!checked.getClass().equals(v.getClass()))throw new JSONException("Invalid type");}
            catch(JSONException ex){editor.remove(k);changed=true;}
        }
        if(changed)editor.apply();
    }
    private JSONObject snapshot()throws JSONException{JSONObject config=new JSONObject();for(Map.Entry<String,?> entry:a.prefs.getAll().entrySet()){String k=entry.getKey();if(!key(k))continue;Object v=entry.getValue();if(v instanceof Set){List<String> sorted=new ArrayList<>();for(Object item:(Set<?>)v){if(!(item instanceof String))throw new JSONException("Invalid set");sorted.add((String)item);}Collections.sort(sorted);v=new JSONArray(sorted);}value(k,v);config.put(k,v);}JSONObject root=new JSONObject().put("format","essentia-settings").put("version",1).put("settings",config);
        // Export the effective Home order, not references to deleted legacy requests.
        if(config.has("tiles"))config.put("tiles",String.join(",",NeoLogic.keys(config.getString("tiles"),MainActivity.KEYS,config.has("custom_apps")?stringList(config.getJSONArray("custom_apps")):Collections.emptyList())));
        return root;}
    private static Map<String,Object> parse(byte[] bytes)throws JSONException,java.nio.charset.CharacterCodingException{String text=StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();JSONTokener tokener=new JSONTokener(text);Object document=tokener.nextValue();if(!(document instanceof JSONObject)||tokener.nextClean()!=0)throw new JSONException("Invalid document");JSONObject root=(JSONObject)document;if(!"essentia-settings".equals(root.optString("format"))||!(root.opt("version") instanceof Integer)||root.getInt("version")!=1)throw new JSONException("Unknown format");JSONObject config=root.getJSONObject("settings");if(config.length()>2000)throw new JSONException("Too many keys");Map<String,Object> out=new LinkedHashMap<>();Iterator<String> it=config.keys();while(it.hasNext()){String k=it.next();if(legacy(k)||k.equals("keyboard_sound")||k.equals("keyboard_haptic")||k.equals("reduce_motion")||k.equals("show_weather")||k.equals("list_page_buttons"))continue;if(!key(k))throw new JSONException("Unknown setting");out.put(k,value(k,config.get(k)));}
        Set<?> custom=out.get("custom_apps") instanceof Set?(Set<?>)out.get("custom_apps"):Collections.emptySet();
        for(Object item:custom){String k=(String)item;if(k.startsWith("site:")&&!out.containsKey("url:"+k))throw new JSONException("Missing website URL");if(k.startsWith("shortcut:")&&(!nonEmpty(out.get("shortcut_pkg:"+k))||!nonEmpty(out.get("shortcut_id:"+k))))throw new JSONException("Incomplete native shortcut");}
        if(out.get("tiles") instanceof String){
            List<String> tiles=NeoLogic.keys((String)out.get("tiles"),MainActivity.KEYS,custom.stream().map(Object::toString).collect(java.util.stream.Collectors.toList()));
            out.put("tiles",String.join(",",tiles));
        }
        if(out.get("fav_order") instanceof String){Set<String> order=new LinkedHashSet<>();for(String k:((String)out.get("fav_order")).split(","))if(k.startsWith("fav_")&&!k.equals("fav_order")&&out.containsKey(k))order.add(k);out.put("fav_order",String.join(",",order));}
        out.keySet().removeIf(k->{int colon=k.indexOf(':');return colon>=0&&!custom.contains(k.substring(colon+1));});
        return out;}
    private static List<String> stringList(JSONArray array)throws JSONException{List<String> result=new ArrayList<>();for(int i=0;i<array.length();i++)result.add(array.getString(i));return result;}
    private static boolean nonEmpty(Object v){return v instanceof String&&!((String)v).trim().isEmpty();}
    private static byte[] read(InputStream in)throws IOException{if(in==null)throw new IOException("No stream");ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>MAX)throw new IOException("File too large");out.write(b,0,n);}return out.toByteArray();}
    private void transfer(Uri uri,boolean write){new Thread(()->{try{if(write){byte[] bytes=snapshot().toString(2).getBytes(StandardCharsets.UTF_8);if(bytes.length>MAX)throw new IOException("File too large");try(OutputStream out=a.getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException("No stream");out.write(bytes);}a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())Toast.makeText(a,a.getString(R.string.senior_saved),Toast.LENGTH_SHORT).show();});}else{Map<String,Object> config;try(InputStream in=a.getContentResolver().openInputStream(uri)){config=parse(read(in));}a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())confirm(config);});}}catch(Exception e){a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())a.message(a.getString(R.string.ui_operation_failed_try_again_ca1d91),a.getString(R.string.senior_file_error));});}},"Essentia-settings").start();}
    @SuppressWarnings("unchecked") private void confirm(Map<String,Object> config){a.dialog().setTitle(a.getString(R.string.senior_restore)).setIcon(R.drawable.art_shield).setMessage(a.getString(R.string.senior_restore_warning)).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_restore_2f4de6),(d,w)->{SharedPreferences.Editor e=a.prefs.edit();for(String k:a.prefs.getAll().keySet())if(key(k)||legacy(k))e.remove(k);for(Map.Entry<String,Object> entry:config.entrySet()){String k=entry.getKey();Object v=entry.getValue();if(v instanceof Boolean)e.putBoolean(k,(Boolean)v);else if(v instanceof Integer)e.putInt(k,(Integer)v);else if(v instanceof Float)e.putFloat(k,(Float)v);else if(v instanceof String)e.putString(k,(String)v);else if(v instanceof Set)e.putStringSet(k,(Set<String>)v);}e.apply();a.recreate();}).show();}
}
