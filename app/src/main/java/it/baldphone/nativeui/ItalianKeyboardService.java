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
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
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
    
    private void palette() {
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        fg = Color.parseColor(dark ? "#F1F7F4" : "#142923");
        fill = Color.parseColor(dark ? "#263A33" : "#FFFFFF");
        base = Color.parseColor(dark ? "#101B19" : "#E5EDE8");
        accent = Color.parseColor(dark ? "#A1DFC7" : "#176653");
        onAccent = Color.parseColor(dark ? "#102D24" : "#FFFFFF");
    }
    
    private void render() {
        if (keyboard == null) return;
        palette();
        keyboard.removeAllViews();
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
            row("n m \u00e0 \u00e8 \u00e9");
            row("\u00ec \u00f2 \u00f9 . , \'");
        }
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        key(r, symbols ? "ABC" : "123", "Cambia lettere e simboli", 1.2F, true, ()->{
            symbols = !symbols;
            render();
        }, null);
        key(r, upper ? "\u21e9" : "\u21e7", "Maiuscole", 1, true, ()->{
            upper = !upper;
            render();
        }, null);
        key(r, "Spazio", "Spazio", 3, false, ()->commit(" "), null);
        key(r, "\u232b", "Cancella", 1.1F, true, this::delete, null);
        key(r, "\u21b5", "Invio", 1.1F, true, this::enter, null);
        keyboard.addView(r);
        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        key(tools, "Cambia tastiera", "Cambia tastiera", 1, false, ()->getSystemService(InputMethodManager.class).showInputMethodPicker(), null);
        key(tools, "Chiudi", "Chiudi tastiera", 1, false, ()->requestHideSelf(0), null);
        keyboard.addView(tools);
    }
    
    private void row(String letters) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (String raw : letters.split(" ")) {
            String s = upper && !symbols ? raw.toUpperCase(Locale.ITALIAN) : raw;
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
        shape.setColor(special ? accent : fill);
        shape.setCornerRadius(dp(9));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(864070042), shape, null));
        b.setOnClickListener((v)->click.run());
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
