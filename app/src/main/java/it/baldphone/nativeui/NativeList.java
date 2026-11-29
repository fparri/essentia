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
    NativeList(MainActivity a,LinearLayout parent){this.a=a;view=new ListView(a);view.setDivider(new android.graphics.drawable.ColorDrawable(a.bg));view.setDividerHeight(a.dp(5));view.setClipToPadding(false);view.setPadding(0,0,0,a.dp(4));parent.addView(view,new LinearLayout.LayoutParams(-1,0,1));
        adapter=new BaseAdapter(){public int getCount(){return rows.size();}public Object getItem(int i){return rows.get(i);}public long getItemId(int i){return i;}
            public View getView(int i,View old,android.view.ViewGroup container){Row row=rows.get(i);Button b=old instanceof Button?(Button)old:a.button("",a.surface,a.ink,()->{});HoldPress.cancel(b);Object tag=new Object();b.setTag(tag);b.setText(row.label);b.setEnabled(row.action!=null);a.design.row(b);b.setTextColor(row.color);b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);b.setContentDescription(row.label);b.setCompoundDrawablesRelative(null,null,null,null);a.design.bind(b,row.action==null?()->{}:row.action);b.setLayoutParams(new AbsListView.LayoutParams(-1,-2));if(row.icon!=null)a.loadQuiet(row.icon,d->{if(d!=null&&b.getTag()==tag){d.setBounds(0,0,a.dp(row.iconSize),a.dp(row.iconSize));b.setCompoundDrawablesRelative(d,null,null,null);b.setCompoundDrawablePadding(a.dp(10));}});return b;}};
        view.setAdapter(adapter);
    }
    void setRows(Collection<Row> items,int first,int top){for(int i=0;i<view.getChildCount();i++)HoldPress.cancel(view.getChildAt(i));rows.clear();rows.addAll(items);adapter.notifyDataSetChanged();if(!rows.isEmpty())view.setSelectionFromTop(Math.min(Math.max(0,first),rows.size()-1),top);}
    int first(){return view.getFirstVisiblePosition();}int top(){View child=view.getChildAt(0);return child==null?0:child.getTop();}
    void jump(int position){if(!rows.isEmpty()){view.setSelectionFromTop(Math.max(0,Math.min(position,rows.size()-1)),0);}}
}
