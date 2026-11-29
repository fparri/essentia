// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.content.Intent;
/** System voice command only, following the original BaldPhone contract. */
final class ExternalAssistant {
    private final MainActivity a;
    ExternalAssistant(MainActivity a){this.a=a;}
    void open(){if(!a.launch(new Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)))a.message(a.getString(R.string.ui_assistant_unavailable_9b3ad5),a.getString(R.string.system_assistant_help));}
    boolean hasMapping(String key){return a.prefs.contains("assistant_shortcut_id:"+key);}
    void run(String key,String question){if(hasMapping(key)){if(!a.shortcuts.launchNative(a.prefs.getString("assistant_shortcut_package:"+key,""),a.prefs.getString("assistant_shortcut_id:"+key,"")))a.shortcuts.unavailableShortcut();}else freeQuery(question);}
    void freeQuery(String question){a.dialog().setTitle(a.getString(R.string.ui_assistant_4bd9b3)).setMessage(question).setNegativeButton(a.getString(R.string.ui_cancel_6c3de5),null).setPositiveButton(a.getString(R.string.ui_assistant_4bd9b3),(d,w)->open()).show();}
    void remove(String key){a.prefs.edit().remove("assistant_shortcut_package:"+key).remove("assistant_shortcut_id:"+key).remove("assistant_shortcut_label:"+key).apply();}
    void receivePin(Intent i){a.shortcuts.receivePin(i);}
}
