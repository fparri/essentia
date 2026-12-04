// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.app.AlertDialog;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;
/** Shared accessible native letter grid for contacts and installed apps. */
final class AlphabetPicker {
    private AlphabetPicker(){}
    static void show(MainActivity a,EditText search,List<String> letters,Map<String,Integer> positions,String hint,String emptySuffix,Consumer<String> select){
        if(search!=null){InputMethodManager ime=a.getSystemService(InputMethodManager.class);if(ime!=null)ime.hideSoftInputFromWindow(search.getWindowToken(),0);search.clearFocus();}
        ScrollView scroll=new ScrollView(a);LinearLayout content=a.vertical();content.setPadding(a.dp(12),a.dp(8),a.dp(12),a.dp(8));scroll.addView(content);
        if(hint!=null)a.add(content,a.text(hint,17,a.ink,false),8);
        AlertDialog dialog=a.dialog().setTitle(a.getString(R.string.ui_choose_a_letter_7b69ab)).setView(scroll).setNegativeButton(a.getString(R.string.ui_back_83c968),null).create();
        int cols=a.getResources().getConfiguration().screenWidthDp<350||a.scale*a.getResources().getConfiguration().fontScale>1.5f?3:4;
        for(int i=0;i<letters.size();i+=cols){LinearLayout row=a.horizontal();for(int k=0;k<cols;k++){
            int pos=i+k;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginStart(k==0?0:a.dp(5));
            if(pos>=letters.size()){row.addView(new View(a),lp);continue;}
            String letter=letters.get(pos);boolean enabled=positions.containsKey(letter);
            Button b=a.button(letter,enabled?a.accent:a.surface,enabled?a.onAccent:a.muted,()->{dialog.dismiss();select.accept(letter);});
            b.setTextSize(26*a.scale);b.setPadding(a.dp(2),a.dp(4),a.dp(2),a.dp(4));b.setMinHeight(a.dp(52));b.setMinimumHeight(a.dp(52));b.setEnabled(enabled);b.setAlpha(enabled?1f:.48f);b.setContentDescription(letter+(enabled?a.getString(R.string.ui_go_to_section_d7a7cc):emptySuffix));row.addView(b,lp);
        }a.add(content,row,5);}dialog.show();
    }
}
