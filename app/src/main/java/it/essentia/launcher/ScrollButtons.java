// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.view.View;
import android.widget.*;
/** Optional native page scrolling, with stable control positions. */
final class ScrollButtons {
    private ScrollButtons(){}
    static void add(MainActivity a, LinearLayout parent, View content){
        if(!a.prefs.getBoolean("scroll_buttons",false)){
            parent.addView(content,new LinearLayout.LayoutParams(-1,0,1));return;
        }
        Button up=button(a,content,-1,R.string.scroll_up,R.drawable.ic_chevron_up);
        Button down=button(a,content,1,R.string.scroll_down,R.drawable.ic_chevron_down);
        // Reserve stable slots while enabled: hiding a boundary must not change the viewport.
        up.setVisibility(View.GONE);down.setVisibility(View.GONE);
        parent.addView(up,new LinearLayout.LayoutParams(-1,-2));
        parent.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        parent.addView(down,new LinearLayout.LayoutParams(-1,-2));
        Runnable update=()->{boolean before=content.canScrollVertically(-1),after=content.canScrollVertically(1);
            if(!before&&!after&&up.getVisibility()==View.GONE&&down.getVisibility()==View.GONE)return;
            up.setVisibility(before?View.VISIBLE:View.INVISIBLE);down.setVisibility(after?View.VISIBLE:View.INVISIBLE);};
        content.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->update.run());
        if(content instanceof AbsListView){((AbsListView)content).setOnScrollListener(new AbsListView.OnScrollListener(){
            public void onScrollStateChanged(AbsListView v,int state){update.run();}
            public void onScroll(AbsListView v,int first,int visible,int total){update.run();}
        });}else content.setOnScrollChangeListener((v,x,y,ox,oy)->update.run());
        content.post(update);
    }
    private static Button button(MainActivity a,View content,int direction,int label,int icon){
        Button b=a.navButton(label,icon,false,()->{
            if(!content.canScrollVertically(direction))return;
            int distance=direction*Math.max(1,content.getHeight()-a.dp(48));
            if(content instanceof AbsListView)((AbsListView)content).smoothScrollBy(distance,220);
            else if(content instanceof ScrollView)((ScrollView)content).smoothScrollBy(0,distance);
        });
        a.compactControl(b,icon,a.getString(label),false);
        b.setMinHeight(a.dp(48));b.setMinimumHeight(a.dp(48));return b;
    }
}
