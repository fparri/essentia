// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.Callable;
/** Recycled native rows; async icon results are applied only to the current binding. */
final class NativeList {
    static final class Row {
        final String label;final int color;final Runnable action;final Callable<Drawable> icon;final int iconSize;
        Row(String label,int color,Runnable action){this(label,color,action,null,0);}
        Row(String label,int color,Runnable action,Callable<Drawable> icon,int iconSize){this.label=label;this.color=color;this.action=action;this.icon=icon;this.iconSize=iconSize;}
    }
    final ListView view;private final MainActivity a;private final ArrayList<Row> rows=new ArrayList<>();private final BaseAdapter adapter;
    private Button prev,next;private final TextView status;
    NativeList(MainActivity a,LinearLayout parent){this.a=a;view=new ListView(a);view.setDivider(new android.graphics.drawable.ColorDrawable(a.bg));view.setDividerHeight(a.dp(5));view.setClipToPadding(false);view.setPadding(0,0,0,a.dp(4));parent.addView(view,new LinearLayout.LayoutParams(-1,0,1));
        adapter=new BaseAdapter(){public int getCount(){return rows.size();}public Object getItem(int i){return rows.get(i);}public long getItemId(int i){return i;}
            public View getView(int i,View old,android.view.ViewGroup container){Row row=rows.get(i);Button b=old instanceof Button?(Button)old:a.button("",a.surface,a.ink,()->{});Object tag=new Object();b.setTag(tag);b.setText(row.label);a.design.row(b);b.setTextColor(row.color);b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);b.setContentDescription(row.label);b.setCompoundDrawablesRelative(null,null,null,null);a.design.bind(b,row.action);b.setLayoutParams(new AbsListView.LayoutParams(-1,-2));if(row.icon!=null)a.loadQuiet(row.icon,d->{if(d!=null&&b.getTag()==tag){d.setBounds(0,0,a.dp(row.iconSize),a.dp(row.iconSize));b.setCompoundDrawablesRelative(d,null,null,null);b.setCompoundDrawablePadding(a.dp(10));}});return b;}};
        view.setAdapter(adapter);status=a.text("",15,a.muted,false);status.setGravity(Gravity.CENTER);if(a.prefs.getBoolean("list_page_buttons",true)){LinearLayout nav=a.horizontal();prev=a.button(a.getString(R.string.ui_previous_c4ae4b),a.surface,a.ink,()->step(-1));next=a.button(a.getString(R.string.ui_next_5f6405),a.surface,a.ink,()->step(1));a.addNav(nav,prev,0);a.addNav(nav,next,6);a.add(parent,nav,0);a.add(parent,status,0);parent.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{boolean keyboard=android.os.Build.VERSION.SDK_INT>=30&&v.getRootWindowInsets()!=null&&v.getRootWindowInsets().isVisible(WindowInsets.Type.ime());boolean shortArea=b-t<a.dp(240);int vis=keyboard||shortArea?View.GONE:View.VISIBLE;if(nav.getVisibility()!=vis){nav.setVisibility(vis);status.setVisibility(vis);}});}
        view.setOnScrollListener(new AbsListView.OnScrollListener(){public void onScrollStateChanged(AbsListView v,int state){}public void onScroll(AbsListView v,int first,int visible,int total){update();}});
    }
    void setRows(Collection<Row> items,int first,int top){rows.clear();rows.addAll(items);adapter.notifyDataSetChanged();if(!rows.isEmpty())view.setSelectionFromTop(Math.min(Math.max(0,first),rows.size()-1),top);view.post(this::update);}
    int first(){return view.getFirstVisiblePosition();}int top(){View child=view.getChildAt(0);return child==null?0:child.getTop();}
    void jump(int position){if(!rows.isEmpty()){view.setSelectionFromTop(Math.max(0,Math.min(position,rows.size()-1)),0);view.post(this::update);}}
    private void step(int direction){view.smoothScrollBy(direction*Math.max(a.dp(48),view.getHeight()-a.dp(64)),180);}
    private void update(){int total=rows.size();status.setText(total==0?a.getString(R.string.ui_no_items_0afbcf):(first()+1)+"–"+Math.min(total,Math.max(first()+1,view.getLastVisiblePosition()+1))+a.getString(R.string.ui_of_1c7910)+total+a.getString(R.string.ui_rows_902e01));if(prev!=null){prev.setEnabled(view.canScrollVertically(-1));next.setEnabled(view.canScrollVertically(1));}}
}
