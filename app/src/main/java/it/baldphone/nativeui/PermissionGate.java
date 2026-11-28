// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.content.pm.PackageManager;
import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import java.util.*;
/** One place to request optional runtime permissions. Special system access stays in Settings. */
final class PermissionGate {
    private final MainActivity a;
    PermissionGate(MainActivity a){this.a=a;}
    boolean has(String permission){return a.checkSelfPermission(permission)==PackageManager.PERMISSION_GRANTED;}
    String shortName(String p){if(Manifest.permission.READ_CONTACTS.equals(p))return a.getString(R.string.ui_contacts_1afd65);if(Manifest.permission.CALL_PHONE.equals(p))return a.getString(R.string.ui_phone_398dc6);if(Manifest.permission.READ_CALL_LOG.equals(p))return a.getString(R.string.ui_recent_calls_7b4daf);if(Manifest.permission.WRITE_CALL_LOG.equals(p))return a.getString(R.string.ess_clear_calls);if(Manifest.permission.READ_PHONE_STATE.equals(p))return a.getString(R.string.ess_signal);return a.getString(R.string.ui_assistant_4bd9b3);}
    private String purpose(String permission){
        if(Manifest.permission.READ_CONTACTS.equals(permission))return a.getString(R.string.ui_to_display_contacts_and_search_for_numbers_a874c8);
        if(Manifest.permission.WRITE_CALL_LOG.equals(permission))return a.getString(R.string.ess_clear_calls_confirm);
        if(Manifest.permission.READ_PHONE_STATE.equals(permission))return a.getString(R.string.ess_signal);
        if(Manifest.permission.READ_CALL_LOG.equals(permission))return a.getString(R.string.ui_to_show_recent_and_missed_calls_you_can_st_3048cb);
        if(Manifest.permission.RECORD_AUDIO.equals(permission))return a.getString(R.string.ui_to_listen_to_the_voice_commands_you_choose_db722c);
        if(Manifest.permission.CAMERA.equals(permission))return a.getString(R.string.ui_to_turn_the_flashlight_on_or_off_082921);
        if(Manifest.permission.WRITE_EXTERNAL_STORAGE.equals(permission))return a.getString(R.string.ui_to_delete_the_photo_or_video_you_selected_54eb57);
        if(Manifest.permission.WRITE_CONTACTS.equals(permission))return a.getString(R.string.ui_to_save_or_link_only_the_contacts_you_choo_2f6c71);
        if(Manifest.permission.READ_EXTERNAL_STORAGE.equals(permission)||permission.startsWith("android.permission.READ_MEDIA_"))return a.getString(R.string.ui_to_show_photos_and_videos_that_android_all_2126f8);
        return a.getString(R.string.ui_allow_the_requested_access_to_use_this_fun_795743);
    }
    void denied(int code,String[] requested){
        String permission=requested.length==0?"":requested[0];boolean retry=false;
        for(String p:requested)if(a.shouldShowRequestPermissionRationale(p))retry=true;
        android.app.AlertDialog.Builder d=a.dialog().setIcon(R.drawable.art_shield).setTitle(a.getString(R.string.ui_access_denied_ac924d)).setMessage(purpose(permission)+a.getString(R.string.ui_other_functions_remain_available_b35a7b)).setNegativeButton(a.getString(R.string.ui_continue_without_3108bd),null);
        if(retry)d.setPositiveButton(a.getString(R.string.ui_try_again_f36077),(dialog,which)->request(code,requested));
        else d.setPositiveButton(a.getString(R.string.ui_open_settings_797195),(dialog,which)->a.external(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+a.getPackageName()))));
        d.show();
    }
    boolean request(int code,String... permissions){List<String> missing=new ArrayList<>();for(String p:permissions)if(!has(p))missing.add(p);if(missing.isEmpty())return true;try{a.requestPermissions(missing.toArray(new String[0]),code);}catch(RuntimeException e){a.message(a.getString(R.string.ui_access_unavailable_639379),a.getString(R.string.ui_your_phone_does_not_allow_this_permission_df94ae));}return false;}
}
