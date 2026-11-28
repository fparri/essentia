// SPDX-License-Identifier: Apache-2.0
// Independent native reimplementation inspired by BaldPhone; see NOTICE and README.
package it.baldphone.nativeui;

import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.*;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.text.InputType;
import java.util.Locale;

/**
 * Optional offline Italian keyboard. Never retains entered text. 
 */
public class ItalianKeyboardService extends InputMethodService {
    private boolean upper = false;
    private boolean symbols = false;
    private boolean numeric = false;
    private LinearLayout keyboard;
    private int fg;
    private int fill;
    private int base;
    private int accent;
    private int onAccent;
    
    private int dp(float n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
    
    @Override
    public View onCreateInputView() {
        HoldPress.cancelAll();
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);keyboard.setMotionEventSplittingEnabled(false);
        keyboard.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        keyboard.setPadding(dp(4), dp(6), dp(4), dp(6));
        render();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.addView(keyboard);
        return scroll;
    }
    
    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        int kind = info.inputType & InputType.TYPE_MASK_CLASS;
        numeric = kind == InputType.TYPE_CLASS_NUMBER || kind == InputType.TYPE_CLASS_PHONE || kind == InputType.TYPE_CLASS_DATETIME;
        symbols = numeric;
        upper = !numeric && (info.inputType & InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) != 0;
        render();
    }
    
    @Override public void onFinishInputView(boolean finishingInput){HoldPress.cancelAll();super.onFinishInputView(finishingInput);}
    @Override public void onWindowHidden(){HoldPress.cancelAll();super.onWindowHidden();}
    private void palette() {
        String mode=getSharedPreferences("local",MODE_PRIVATE).getString("theme","dark");
        boolean dark = "dark".equals(mode)||"contrast".equals(mode)||("system".equals(mode)&&(getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);
        fg = Color.parseColor(dark ? "#F5F9FF" : "#142C4A");
        fill = Color.parseColor(dark ? "#24476B" : "#FFFFFF");
        base = Color.parseColor(dark ? "#081D35" : "#DCEAF8");
        accent = Color.parseColor(dark ? "#B8DFFF" : "#12589B");
        onAccent = Color.parseColor(dark ? "#102C4D" : "#FFFFFF");
        if("contrast".equals(mode)){fg=Color.WHITE;fill=Color.BLACK;base=Color.BLACK;accent=Color.YELLOW;onAccent=Color.BLACK;}
    }
    
    private void render() {
        if (keyboard == null) return;
        palette();
        HoldPress.cancelAll();keyboard.removeAllViews();
        keyboard.setBackgroundColor(base);
        if (symbols) {
            row("1 2 3 4 5");
            row("6 7 8 9 0");
            row("@ # \u20ac % & + -");
            row(". , ! ? : ; /");
            row("( ) * = \' _ \" ");
        } else {
            row("q w e r t y");
            row("u i o p a s");
            row("d f g h j k");
            row("l z x c v b");
            String lang=getResources().getConfiguration().getLocales().get(0).getLanguage();
            switch(lang){
                case "es":row("n m ñ á é í");row("ó ú ü . , '");break;
                case "fr":row("n m à é è ç");row("ù ê ô . , '");break;
                case "de":row("n m ä ö ü ß");row(". , ' -");break;
                case "pt":row("n m ã õ ç á");row("é í ó ú â ê");break;
                case "it":row("n m à è é");row("ì ò ù . , '");break;
                default:row("n m . , '");break;
            }
        }
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        key(r, symbols ? "ABC" : "123", getString(R.string.ui_switch_letters_and_symbols_151aca), 1.2F, true, ()->{
            symbols = !symbols;
            render();
        }, null);
        key(r, upper ? "\u21e9" : "\u21e7", getString(R.string.ui_uppercase_f20f2f), 1, true, ()->{
            upper = !upper;
            render();
        }, null);
        key(r, getString(R.string.ui_space_47169f), getString(R.string.ui_space_47169f), 3, false, ()->commit(" "), null);
        key(r, "\u232b", getString(R.string.ui_delete_5e9fdf), 1.1F, true, this::delete, null);
        key(r, "\u21b5", getString(R.string.ui_enter_43313c), 1.1F, true, this::enter, null);
        keyboard.addView(r);
        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        key(tools, getString(R.string.ui_keyboard_voice_e6467d), getString(R.string.ui_switch_keyboard_or_use_an_available_voice_16e3ba), 1, false, ()->getSystemService(InputMethodManager.class).showInputMethodPicker(), null);
        key(tools, getString(R.string.ui_close_a3be8a), getString(R.string.ui_close_keyboard_e54a8b), 1, false, ()->requestHideSelf(0), null);
        keyboard.addView(tools);
    }
    
    private void row(String letters) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (String raw : letters.split(" ")) {
            String s = upper && !symbols ? raw.toUpperCase(getResources().getConfiguration().getLocales().get(0)) : raw;
            key(r, s, s, 1, false, ()->{
                commit(s);
                if (upper && !symbols) {
                    upper = false;
                    render();
                }
            }, null);
        }
        keyboard.addView(r);
    }
    
    private void key(LinearLayout row, String text, String description, float weight, boolean special, Runnable click, Runnable longClick) {
        Button b = new Button(this);
        b.setText(text);
        b.setContentDescription(description);
        b.setAllCaps(false);
        b.setTextSize(text.length() > 3 ? 14 : 22);
        b.setTextColor(special ? onAccent : fg);
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setMinimumHeight(dp(getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 40 : 48));
        b.setPadding(dp(1), 0, dp(1), 0);
        b.setStateListAnimator(null);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(special ? accent : fill);if(!"contrast".equals(getSharedPreferences("local",MODE_PRIVATE).getString("theme","dark"))&&!special){shape.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);shape.setColors(fg==Color.parseColor("#F5F9FF")?new int[]{0xff24476B,0xff142F4D}:new int[]{0xffffffff,0xffDCEAF8});}
        shape.setCornerRadius(dp(9));
        android.content.SharedPreferences prefs=getSharedPreferences("local",MODE_PRIVATE);
        b.setBackground(prefs.getBoolean("reduce_motion",false)?shape:new RippleDrawable(ColorStateList.valueOf(864070042), shape, null));
        b.setSoundEffectsEnabled(prefs.getBoolean("keyboard_sound",false));
        b.setOnClickListener((v)->{if(prefs.getBoolean("keyboard_haptic",false))HoldPress.feedback(v,HapticFeedbackConstants.KEYBOARD_TAP);click.run();});
        HoldPress.bind(b,()->prefs.getInt("hold_ms",0),accent);
        if (longClick != null) b.setOnLongClickListener((v)->{
            longClick.run();
            return true;
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, weight);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(b, p);
    }
    
    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }
    
    private void delete() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence selected = ic.getSelectedText(0);
        if (selected != null && selected.length() > 0) ic.commitText("", 1); else ic.deleteSurroundingTextInCodePoints(1, 0);
    }
    
    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        EditorInfo info = getCurrentInputEditorInfo();
        if (info != null) {
            int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
            if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0) {
                ic.performEditorAction(action);
                return;
            }
        }
        ic.commitText("\n", 1);
    }
}
