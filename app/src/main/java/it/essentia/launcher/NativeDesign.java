// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
/** Shared visual primitives; no libraries or platform-specific resources. */
final class NativeDesign {
    private final MainActivity a;
    private static final int[] COMMAND_LABELS={R.string.ui_delete_5e9fdf,R.string.ui_delete_6b177b,R.string.ui_delete_selected_eba439,R.string.ui_delete_photo_or_video_1264f0,R.string.ui_delete_permanently_61353e,R.string.ui_refresh_album_6dc843,R.string.ui_share_525fa6,R.string.ui_appearance_2e7c5b,R.string.ui_advanced_settings_17abc6,R.string.ui_settings_8f710a,R.string.ui_phone_398dc6,R.string.ui_contacts_1afd65,R.string.ui_notifications_4d0418,R.string.ui_photos_0f5e4f,R.string.ui_camera_28dd22,R.string.ui_flashlight_7cd933,R.string.ui_clock_abe3a9,R.string.ui_text_size_516474,R.string.ui_wi_fi_780ff7,R.string.ui_bluetooth_c3b414,R.string.ui_brightness_bcb582,R.string.ui_vibration_5f261d,R.string.ui_silent_9e59d6,R.string.ui_ringtone_on_3fed78,R.string.ui_back_83c968,R.string.ui_home_70f8bb,R.string.ui_next_5d6a4e,R.string.ui_next_5f6405,R.string.ui_previous_c4ae4b,R.string.ui_call_727b37,R.string.ui_delete_digit_cbd489,R.string.ess_clear_calls,R.string.ess_clear_notices,R.string.ui_favorites_b6ac34,R.string.ui_more_functions_13a8b4,R.string.ui_sounds_and_vibration_eee0c5,R.string.ui_home_buttons_b667b2,R.string.ui_play_pause_577a66,R.string.ui_hold_buttons_to_activate_e76353,R.string.ui_send_sms_76877a,R.string.ui_open_whatsapp_chat_b05cb2};
    private static final int[] COMMAND_ICONS={R.drawable.ic_delete,R.drawable.ic_delete,R.drawable.ic_delete,R.drawable.ic_delete,R.drawable.ic_delete,R.drawable.ic_photo,R.drawable.ic_share,R.drawable.ic_palette,R.drawable.ic_sliders,R.drawable.ic_settings,R.drawable.ic_phone,R.drawable.ic_contacts,R.drawable.ic_notification,R.drawable.ic_photo,R.drawable.ic_camera,R.drawable.ic_torch,R.drawable.ic_clock,R.drawable.ic_text,R.drawable.ic_wifi,R.drawable.ic_bluetooth,R.drawable.ic_sun,R.drawable.ic_vibrate,R.drawable.ic_silent,R.drawable.ic_sound,R.drawable.ic_back,R.drawable.ic_home,R.drawable.ic_forward,R.drawable.ic_forward,R.drawable.ic_back,R.drawable.ic_phone,R.drawable.ic_erase,R.drawable.ic_delete,R.drawable.ic_delete,R.drawable.ic_star,R.drawable.ic_more_functions,R.drawable.ic_sound,R.drawable.ic_home,R.drawable.ic_play,R.drawable.ic_shield,R.drawable.ic_message,R.drawable.ic_chat};
    NativeDesign(MainActivity activity){a=activity;}
    GradientDrawable shape(int fill,int border,int radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(a.dp(radius));if(border!=0)d.setStroke(a.dp(1),border);return d;}
    private GradientDrawable gradient(int top,int bottom,int border,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});d.setCornerRadius(a.dp(radius));if(border!=0)d.setStroke(a.dp(1),border);return d;}
    private void states(View v,int top,int bottom,int border,int radius){
        StateListDrawable states=new StateListDrawable();states.addState(new int[]{-android.R.attr.state_enabled},gradient(a.surface,a.surface,a.line,radius));
        states.addState(new int[]{android.R.attr.state_pressed},gradient(bottom,top,a.ink,radius));states.addState(new int[]{},gradient(top,bottom,border,radius));v.setBackground(states);
        if(!a.highContrast())v.setElevation(a.dp(2));
    }
    void background(View v,int fill,int border,int radius){
        if(a.highContrast()){StateListDrawable states=new StateListDrawable();states.addState(new int[]{-android.R.attr.state_enabled},shape(a.surface,a.muted,radius));states.addState(new int[]{android.R.attr.state_pressed},shape(fill,a.accent,radius));states.addState(new int[]{android.R.attr.state_focused},shape(fill,fill==a.accent?a.onAccent:a.accent,radius));states.addState(new int[]{},shape(fill,border==0?a.line:border,radius));v.setBackground(states);return;}
        // Preserve the established Home palette and classic tile appearance.
        if("home".equals(a.screen)||"more".equals(a.screen)||"home_preview".equals(a.screen)){
            if(fill==a.surface)states(v,a.darkStyle()?0xff24476B:0xffffffff,a.darkStyle()?0xff132C49:0xffDCEAF8,a.line,radius);
            else states(v,fill,fill,border,radius);
            return;
        }
        // Secondary surfaces are flat, with a bounded native ripple and disabled state.
        int stroke=fill==a.surface?a.line:border;
        StateListDrawable content=new StateListDrawable();
        content.addState(new int[]{-android.R.attr.state_enabled},shape(a.surface,a.line,radius));
        content.addState(new int[]{android.R.attr.state_focused},shape(fill,NativeLogic.contrast(fill,a.accent)>=3?a.accent:IconColor.text(fill),radius));
        content.addState(new int[]{},shape(fill,stroke,radius));
        int ripple=NativeLogic.contrast(fill,Color.WHITE)>=4.5?0x30ffffff:0x24000000;
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple),content,shape(Color.WHITE,0,radius)));
        v.setElevation(0);
    }
    void colorful(Button b,int id){if(a.highContrast())return;if(a.classicIcons()){background(b,a.surface,a.line,18);b.setTextColor(a.ink);return;}int[] colors=ColorfulArt.colors(id);states(b,colors[0],colors[1],0xff91A9C6,18);b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{a.muted,Color.WHITE}));b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));}
    void customColor(Button b,int color){if(a.highContrast()||a.classicIcons())return;states(b,color,color,0xff91A9C6,18);b.setTextColor(IconColor.text(color));b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));}
    void navigation(Button b,boolean home){if(!a.highContrast()){background(b,home?a.accent:a.surface,0,14);b.setTextColor(home?a.onAccent:a.ink);icon(b,home?R.drawable.ic_home:R.drawable.ic_back,b.getCurrentTextColor());}}
    void emergency(Button b){if(!a.highContrast())states(b,0xffB51D32,0xff781323,0xffFFB4AB,18);Drawable d=ColorfulArt.command(a,R.drawable.ic_sos,a.highContrast()?a.danger:Color.WHITE);d.setBounds(0,0,a.dp(38),a.dp(38));b.setCompoundDrawables(null,d,null,null);b.setContentDescription(a.getString(R.string.ui_sos_help_b82a5c));}
    void hero(View v){if(a.highContrast())v.setBackground(shape(a.surface,a.line,20));else v.setBackground(gradient(0xff1265AD,0xff103C72,0xff72B5F4,20));}
    void keypad(Button b){
        if(!a.highContrast()){
            background(b,NativeLogic.KEY_FILL,0,14);
            b.setTextColor(NativeLogic.KEY_INK);
        }else background(b,a.surface,a.line,14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
    }
    int callFill(){return a.highContrast()||a.prefs.getBoolean("dynamic_colors",false)?a.accent:NativeLogic.CALL_FILL;}
    int callInk(){return a.highContrast()||a.prefs.getBoolean("dynamic_colors",false)?a.onAccent:NativeLogic.CALL_INK;}
    void callAction(Button b){
        background(b,callFill(),0,14);
        b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{a.muted,callInk()}));
        Drawable d=ColorfulArt.command(a,R.drawable.ic_phone,callInk());
        d.setBounds(0,0,a.dp(24),a.dp(24));
        b.setCompoundDrawablesRelative(null,d,null,null);
        b.setCompoundDrawablePadding(a.dp(4));
        b.setGravity(Gravity.CENTER);
        b.setPadding(a.dp(12),a.dp(8),a.dp(12),a.dp(8));
    }
    void row(Button b){background(b,a.surface,a.line,12);b.setPadding(a.dp(16),a.dp(12),a.dp(16),a.dp(12));}
    void setting(Button b){row(b);b.setSingleLine(false);b.setMaxLines(Integer.MAX_VALUE);b.setEllipsize(null);b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);Drawable arrow=ColorfulArt.command(a,R.drawable.ic_chevron_right,a.muted);arrow.setBounds(0,0,a.dp(24),a.dp(24));Drawable leading=b.getCompoundDrawablesRelative()[0];b.setCompoundDrawablesRelative(leading,null,arrow,null);b.setCompoundDrawablePadding(a.dp(12));}
    TextView text(String value,float size,int color,boolean bold){TextView t=new TextView(a);t.setText(value);t.setTextSize(size*a.scale);t.setTextColor(color);t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;}
    Button button(String label,int fill,int fg,Runnable run){Button b=new TileButton(a);b.setText(label);b.setAllCaps(false);b.setTextSize(Typography.LABEL*a.scale);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{a.muted,fg}));b.setMinHeight(a.dp(64));b.setMinimumHeight(a.dp(64));b.setPadding(a.dp(15),a.dp(12),a.dp(15),a.dp(12));b.setGravity(Gravity.CENTER);background(b,fill,fill==a.surface?a.line:0,("home".equals(a.screen)||"more".equals(a.screen)||"home_preview".equals(a.screen))?18:14);b.setStateListAnimator(null);b.setSoundEffectsEnabled(a.prefs.getBoolean("sound",false));bind(b,run);a.installHold(b);return b;}
    void icon(Button b,int id,int color){Drawable d="home".equals(a.screen)||"more".equals(a.screen)?ColorfulArt.icon(a,id,color):ColorfulArt.command(a,id,color);d.setBounds(0,0,a.dp(28),a.dp(28));b.setCompoundDrawablesRelative(d,null,null,null);b.setCompoundDrawablePadding(a.dp(8));}
    Button button(int label,int fill,int fg,Runnable run){
        Button b=button(a.getString(label),fill,fg,run);
        int id=iconFor(label);
        if(id!=0){int tint=id==R.drawable.ic_delete&&fill==a.surface?a.danger:fg;if(tint!=fg)b.setTextColor(tint);icon(b,id,tint);}
        return b;
    }
    int iconFor(int label){
        if(label==R.string.notification_diagnostics)return R.drawable.ic_notification;
        if(label==R.string.native_shortcuts)return R.drawable.ic_shortcut;
        if(label==R.string.senior_icon_style||label==R.string.ui_theme_6ae1bc)return R.drawable.ic_palette;
        if(label==R.string.senior_preview)return R.drawable.ic_home;
        if(label==R.string.ess_backup_restore||label==R.string.senior_backup)return R.drawable.ic_save;
        if(label==R.string.senior_restore||label==R.string.ess_undo_home_layout)return R.drawable.ic_restore;
        if(label==R.string.ess_application_info)return R.drawable.ic_settings;
        if(label==R.string.ui_protection_and_accessibility_a8ec37)return R.drawable.ic_shield;
        if(label==R.string.ui_photos_and_videos_501fcb||label==R.string.ui_contact_photo_size_2a4a48)return R.drawable.ic_photo;
        if(label==R.string.ui_home_columns_c6ec13||label==R.string.ui_choose_home_functions_c74fc7||label==R.string.ui_custom_home_apps_1437b5)return R.drawable.ic_apps;
        if(label==R.string.ui_quick_contacts_on_home_9852ef)return R.drawable.ic_contacts;
        if(label==R.string.ui_reorder_home_buttons_9a11c2)return R.drawable.ic_sort;
        if(label==R.string.ui_essential_home_8_functions_ca03f0||label==R.string.ui_restore_full_home_23a73c)return R.drawable.ic_home;
        for(int i=0;i<COMMAND_LABELS.length;i++)if(COMMAND_LABELS[i]==label)return COMMAND_ICONS[i];
        return 0;
    }
    void bind(Button b,Runnable run){HoldPress.cancel(b);b.setOnClickListener(v->{if(a.prefs.getBoolean("haptic",true))HoldPress.feedback(v,HapticFeedbackConstants.VIRTUAL_KEY);run.run();});}
    /** Detached TextViews need LayoutParams before manual measurement. Once measured,
     *  subsequent text/style updates may invoke TextView.checkForRelayout(). */
    int measureTileHeight(Button b,int width){
        if(b.getParent()!=null)throw new IllegalStateException("Measure detached tile only");
        b.setLayoutParams(new LinearLayout.LayoutParams(width,ViewGroup.LayoutParams.WRAP_CONTENT));
        if(b.length()==0){Drawable d=b.getCompoundDrawables()[1];if(d!=null)resizeTop(b,Math.max(1,Math.min(d.getBounds().width(),width-b.getPaddingLeft()-b.getPaddingRight())));}
        b.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        return b.getMeasuredHeight();
    }
    void prepareIconOnly(Button b,int minHeight){if(b.length()!=0)return;b.setMinHeight(minHeight);b.setMinimumHeight(minHeight);b.setPadding(a.dp(6),a.dp(5),a.dp(6),a.dp(5));b.setMinLines(0);b.setTextSize(0);b.setIncludeFontPadding(false);b.setCompoundDrawablePadding(0);resizeTop(b,a.dp(64));}
    void fitIconOnly(Button b,int width,int height){if(b.length()!=0)return;int size=NativeLogic.iconOnlySize(width,height,b.getPaddingLeft()+b.getPaddingRight(),b.getPaddingTop()+b.getPaddingBottom()+a.dp(4),a.dp(120));resizeTop(b,size);}
    private void resizeTop(Button b,int size){Drawable d=b.getCompoundDrawables()[1];if(d!=null&&size>0){d.setBounds(0,0,size,size);b.setCompoundDrawables(null,d,null,null);}}
    void compactTile(Button b){Drawable[] icons=b.getCompoundDrawables();if(icons[1]!=null){icons[1].setBounds(0,0,a.dp(24),a.dp(24));b.setCompoundDrawables(null,icons[1],null,null);}b.setMinHeight(a.dp(48));b.setMinimumHeight(a.dp(48));b.setPadding(a.dp(4),a.dp(4),a.dp(4),a.dp(4));b.setTextSize(b.length()==0?0:Typography.LABEL*a.scale);}
    void input(EditText e){e.setTextColor(a.ink);e.setHintTextColor(a.muted);e.setTextSize(Typography.LABEL*a.scale);e.setMinHeight(a.dp(56));e.setPadding(a.dp(14),a.dp(10),a.dp(14),a.dp(10));StateListDrawable inputStates=new StateListDrawable();inputStates.addState(new int[]{android.R.attr.state_focused},shape(a.surface,a.accent,14));inputStates.addState(new int[]{},shape(a.surface,a.line,14));e.setBackground(inputStates);}
}
