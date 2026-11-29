// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;
import android.util.Log;
import java.util.List;

/** Opens only the system assistant in normal use. No microphone, query injection or reflection. */
final class ExternalAssistant {
    private final MainActivity a;
    ExternalAssistant(MainActivity a){this.a=a;}

    void open(){openWithReport();}
    String openWithReport(){
        StringBuilder trace=new StringBuilder();
        String pkg=systemPackage();
        trace.append("System package: ").append(pkg==null?"unknown / none":pkg).append('\n');
        if(pkg!=null){
            for(String action:AssistantLaunchPolicy.actions()){
                if(trySystemAction(action,pkg,trace))return trace.toString();
            }
            // The standalone Google Assistant app is optional. Never override another provider.
            if(AssistantLaunchPolicy.googleClassicFamily(pkg)){
                Intent launch=googleAppIntent();
                if(launch!=null&&start(launch,"Google Assistant app",trace))return trace.toString();
                if(launch==null)note(trace,"Google Assistant app: not available");
            }
        }
        a.message(a.getString(R.string.ui_assistant_unavailable_9b3ad5),a.getString(R.string.system_assistant_help));
        return trace.toString();
    }

    private boolean trySystemAction(String action,String pkg,StringBuilder trace){
        Intent intent=new Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).setPackage(pkg);
        try{
            PackageManager pm=a.getPackageManager();
            List<ResolveInfo> candidates=pm.queryIntentActivities(intent,PackageManager.MATCH_DEFAULT_ONLY);
            ComponentName preferred=realPreferred(intent,candidates);
            if(!AssistantLaunchPolicy.mayTryPackage(pkg!=null,candidates.size(),preferred!=null)){
                note(trace,action+": ambiguous package handlers");return false;
            }
            if(preferred!=null)intent.setComponent(preferred);
            else if(candidates.size()==1){ComponentName only=component(candidates.get(0));if(only!=null)intent.setComponent(only);}
        }catch(RuntimeException e){
            // Visibility queries may be restricted. The launch itself is authoritative.
            note(trace,action+": query "+e.getClass().getSimpleName());
        }
        return start(intent,action,trace);
    }
    private void note(StringBuilder trace,String text){trace.append(text).append('\n');Log.d("EssentiaAssistant",text);}
    private boolean start(Intent intent,String label,StringBuilder trace){
        try{a.startActivity(intent);note(trace,label+": accepted; listening unverified");return true;}
        catch(RuntimeException e){note(trace,label+": "+e.getClass().getSimpleName());return false;}
    }
    private static ComponentName component(ResolveInfo info){return info==null||info.activityInfo==null?null:new ComponentName(info.activityInfo.packageName,info.activityInfo.name);}
    private ComponentName realPreferred(Intent intent,List<ResolveInfo> candidates){
        ComponentName target=component(a.getPackageManager().resolveActivity(intent,PackageManager.MATCH_DEFAULT_ONLY));
        if(target!=null)for(ResolveInfo candidate:candidates)if(target.equals(component(candidate)))return target;
        return null; // ResolverActivity is not a real provider.
    }
    String systemPackage(){
        // Secure settings may be inaccessible on some devices. Never change them.
        for(String key:new String[]{"assistant","voice_interaction_service"})try{
            String value=Settings.Secure.getString(a.getContentResolver(),key);
            ComponentName target=value==null?null:ComponentName.unflattenFromString(value);
            if(target!=null)return target.getPackageName();
            if("assistant".equals(key)&&"".equals(value))return null; // explicitly disabled
        }catch(RuntimeException ignored){}
        // Only a genuine resolved ASSIST activity, never an arbitrary VOICE_COMMAND handler.
        try{Intent i=new Intent(Intent.ACTION_ASSIST);ComponentName target=realPreferred(i,a.getPackageManager().queryIntentActivities(i,PackageManager.MATCH_DEFAULT_ONLY));return target==null?null:target.getPackageName();}catch(RuntimeException e){return null;}
    }
    Intent googleAppIntent(){try{return a.getPackageManager().getLaunchIntentForPackage(AssistantLaunchPolicy.GOOGLE_ASSISTANT);}catch(RuntimeException e){return null;}}
    boolean hasMapping(String key){return a.prefs.contains("assistant_shortcut_id:"+key);}
    void run(String key,String question){if(hasMapping(key)){if(!a.shortcuts.launchNative(a.prefs.getString("assistant_shortcut_package:"+key,""),a.prefs.getString("assistant_shortcut_id:"+key,"")))a.shortcuts.unavailableShortcut();}else freeQuery(question);}
    void freeQuery(String question){a.dialog().setTitle(a.getString(R.string.ui_assistant_4bd9b3)).setMessage(question).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_assistant_4bd9b3),(d,w)->open()).show();}
    void remove(String key){a.prefs.edit().remove("assistant_shortcut_package:"+key).remove("assistant_shortcut_id:"+key).remove("assistant_shortcut_label:"+key).apply();}
}
