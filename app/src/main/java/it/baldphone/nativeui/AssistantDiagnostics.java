// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

/** Temporary developer screen; no background activity, persistence or network access. */
final class AssistantDiagnostics {
    private final MainActivity a;
    private final StringBuilder results=new StringBuilder();
    private TextView report;
    private String last="";
    AssistantDiagnostics(MainActivity a){this.a=a;}
    void detach(){report=null;}
    void show(){
        a.start("assistant_diagnostics",a.getString(R.string.assistant_diagnostics));
        a.info(a.getString(R.string.assistant_diagnostics_help));
        a.primary(a.getString(R.string.assistant_diagnostics_normal),()->{last="Normal Home route";append(last+":\n"+a.assistant.openWithReport());});
        for(String action:AssistantLaunchPolicy.actions()){
            String label=action.substring(action.lastIndexOf('.')+1);
            a.action(label,()->test(label,new Intent(action)));
            a.action(label+" · system",()->{String pkg=a.assistant.systemPackage();if(pkg==null){last=label+" · system";append(last+": no system package");}else test(label+" · system",new Intent(action).setPackage(pkg));});
        }
        a.action("VOICE_ASSIST · Google",()->test("VOICE_ASSIST · Google",new Intent(AssistantLaunchPolicy.VOICE_ASSIST).setPackage(AssistantLaunchPolicy.GOOGLE)));
        a.action("ASSIST · Google",()->test("ASSIST · Google",new Intent(Intent.ACTION_ASSIST).setPackage(AssistantLaunchPolicy.GOOGLE)));
        a.action("Google Assistant · app",()->test("Google Assistant · app",a.assistant.googleAppIntent()));
        a.action("Google · OpaActivity (experimental)",()->test("OpaActivity",new Intent(Intent.ACTION_VIEW).setClassName(AssistantLaunchPolicy.GOOGLE,"com.google.android.apps.gsa.staticplugins.opa.OpaActivity")));
        a.action(a.getString(R.string.assistant_diagnostics_listening),()->observe("LISTENING"));
        a.action(a.getString(R.string.assistant_diagnostics_not_listening),()->observe("NO LISTENING / NO UI"));
        a.action(a.getString(R.string.assistant_diagnostics_chooser),()->observe("CHOOSER"));
        a.action(a.getString(R.string.assistant_diagnostics_copy),()->{
            ClipboardManager clipboard=a.getSystemService(ClipboardManager.class);
            if(clipboard!=null){clipboard.setPrimaryClip(ClipData.newPlainText("Essentia Assistant",fullReport()));Toast.makeText(a,a.getString(R.string.ui_ok_1896db),Toast.LENGTH_SHORT).show();}
        });
        report=a.text(fullReport(),Typography.SECONDARY,a.ink,false);report.setTextIsSelectable(false);a.add(a.body,report,8);
        a.restoreScroll();
    }
    private String fullReport(){String pkg=a.assistant.systemPackage();return "Android "+Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")\nSystem assistant: "+(pkg==null?"unknown / none":pkg)+"\n\n"+results;}
    private void append(String s){results.append(s).append('\n');if(results.length()>16000)results.delete(0,results.length()-12000);if(report!=null)report.setText(fullReport());}
    private void observe(String outcome){if(!last.isEmpty())append(last+": observed "+outcome);}
    private void test(String label,Intent intent){
        last=label;
        if(intent==null){append(label+": no launch intent");return;}
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        String resolution="";
        try{PackageManager pm=a.getPackageManager();List<ResolveInfo> handlers=pm.queryIntentActivities(intent,PackageManager.MATCH_DEFAULT_ONLY);resolution="; visible handlers="+handlers.size();}catch(RuntimeException e){resolution="; query="+e.getClass().getSimpleName();}
        try{a.startActivity(intent);append(label+": Android accepted launch; listening unverified"+resolution);}
        catch(RuntimeException e){append(label+": "+e.getClass().getSimpleName()+resolution);}
    }
}
