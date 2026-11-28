// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
/** Shared visual primitives; no libraries or platform-specific resources. */
final class NativeDesign {
    private final MainActivity a;
    NativeDesign(MainActivity activity){a=activity;}
    GradientDrawable shape(int fill,int border,int radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(a.dp(radius));if(border!=0)d.setStroke(a.dp(1),border);return d;}
    void background(View v,int fill,int border,int radius){
        if(a.prefs.getBoolean("reduce_motion",false)){StateListDrawable states=new StateListDrawable();int pressed=Color.rgb((Color.red(fill)*4+Color.red(a.accent))/5,(Color.green(fill)*4+Color.green(a.accent))/5,(Color.blue(fill)*4+Color.blue(a.accent))/5);states.addState(new int[]{android.R.attr.state_pressed},shape(pressed,a.accent,radius));states.addState(new int[]{},shape(fill,border,radius));v.setBackground(states);}
        else v.setBackground(new RippleDrawable(ColorStateList.valueOf(864070042),shape(fill,border,radius),null));
    }
    TextView text(String value,float size,int color,boolean bold){TextView t=new TextView(a);t.setText(value);t.setTextSize(size*a.scale);t.setTextColor(color);t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;}
    Button button(String label,int fill,int fg,Runnable run){Button b=new Button(a);b.setText(label);b.setAllCaps(false);b.setTextSize(20*a.scale);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setTextColor(fg);b.setMinHeight(a.dp(64));b.setMinimumHeight(a.dp(64));b.setPadding(a.dp(15),a.dp(12),a.dp(15),a.dp(12));b.setGravity(Gravity.CENTER);background(b,fill,fill==a.surface?a.line:0,18);b.setStateListAnimator(null);b.setSoundEffectsEnabled(a.prefs.getBoolean("sound",false));bind(b,run);if(a.prefs.getInt("hold_ms",0)>0)a.installHold(b);return b;}
    void bind(Button b,Runnable run){b.setOnClickListener(v->{if(a.prefs.getBoolean("haptic",true))v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);run.run();});}
    /** Detached TextViews need LayoutParams before manual measurement. Once measured,
     *  subsequent text/style updates may invoke TextView.checkForRelayout(). */
    int measureTileHeight(Button b,int width){
        if(b.getParent()!=null)throw new IllegalStateException("Measure detached tile only");
        b.setLayoutParams(new LinearLayout.LayoutParams(width,ViewGroup.LayoutParams.WRAP_CONTENT));
        b.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        return b.getMeasuredHeight();
    }
    void compactTile(Button b){b.setCompoundDrawablesRelative(null,null,null,null);b.setMinHeight(a.dp(48));b.setMinimumHeight(a.dp(48));b.setPadding(a.dp(4),a.dp(4),a.dp(4),a.dp(4));b.setTextSize(17*a.scale);}
    void input(EditText e){e.setTextColor(a.ink);e.setHintTextColor(a.muted);e.setTextSize(18*a.scale);e.setMinHeight(a.dp(56));e.setPadding(a.dp(14),a.dp(10),a.dp(14),a.dp(10));e.setBackground(shape(a.surface,a.line,14));}
}
