// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.content.Intent;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;
import android.util.Log;
import java.util.List;
/** System voice command only, following the original BaldPhone contract. */
final class ExternalAssistant {
    private final MainActivity a;
    ExternalAssistant(MainActivity a){this.a=a;}
    void open(){
        String pkg=systemPackage();
        for(String action:new String[]{Intent.ACTION_VOICE_COMMAND,Intent.ACTION_ASSIST}){
            Intent intent=new Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if(pkg!=null)intent.setPackage(pkg);
            try{
                PackageManager pm=a.getPackageManager();List<ResolveInfo> candidates=pm.queryIntentActivities(intent,PackageManager.MATCH_DEFAULT_ONLY);
                ResolveInfo preferred=pm.resolveActivity(intent,PackageManager.MATCH_DEFAULT_ONLY);
                ComponentName target=null;
                if(preferred!=null&&preferred.activityInfo!=null){
                    ComponentName resolved=new ComponentName(preferred.activityInfo.packageName,preferred.activityInfo.name);
                    for(ResolveInfo item:candidates)if(item.activityInfo!=null&&resolved.equals(new ComponentName(item.activityInfo.packageName,item.activityInfo.name))){target=resolved;break;}
                }
                if(target==null&&candidates.size()==1&&candidates.get(0).activityInfo!=null){ResolveInfo item=candidates.get(0);target=new ComponentName(item.activityInfo.packageName,item.activityInfo.name);}
                if(target==null){Log.d("EssentiaAssistant",action+": no unambiguous activity");continue;}
                if(a.launch(intent.setComponent(target)))return;
                Log.d("EssentiaAssistant",action+": launch rejected");
            }catch(RuntimeException e){Log.d("EssentiaAssistant",action+": unavailable ("+e.getClass().getSimpleName()+")");}
        }
        a.message(a.getString(R.string.ui_assistant_unavailable_9b3ad5),a.getString(R.string.system_assistant_help));
    }
    private String systemPackage(){
        // Secure settings may be unavailable on some OEM versions. Never change them.
        for(String key:new String[]{"assistant","voice_interaction_service"})try{
            String value=Settings.Secure.getString(a.getContentResolver(),key);
            ComponentName component=value==null?null:ComponentName.unflattenFromString(value);
            if(component!=null)return component.getPackageName();
        }catch(RuntimeException ignored){}
        return null;
    }
    boolean hasMapping(String key){return a.prefs.contains("assistant_shortcut_id:"+key);}
    void run(String key,String question){if(hasMapping(key)){if(!a.shortcuts.launchNative(a.prefs.getString("assistant_shortcut_package:"+key,""),a.prefs.getString("assistant_shortcut_id:"+key,"")))a.shortcuts.unavailableShortcut();}else freeQuery(question);}
    void freeQuery(String question){a.dialog().setTitle(a.getString(R.string.ui_assistant_4bd9b3)).setMessage(question).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_assistant_4bd9b3),(d,w)->open()).show();}
    void remove(String key){a.prefs.edit().remove("assistant_shortcut_package:"+key).remove("assistant_shortcut_id:"+key).remove("assistant_shortcut_label:"+key).apply();}
}
