// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.*;
import java.util.concurrent.Callable;

/** Recycled native rows; async icon results apply only to the current binding. */
final class NativeList {
    static final class Row {
        final String label;
        private String searchKey;
        final int color;
        final Runnable action;
        final Callable<Drawable> icon;
        final int iconSize;

        String searchKey(){if(searchKey==null)searchKey=ContactMatch.normalize(label);return searchKey;}
        Row(String label,int color,Runnable action){this(label,color,action,null,0);}
        Row(String label,int color,Runnable action,Callable<Drawable> icon,int iconSize){
            this.label=label;this.color=color;this.action=action;this.icon=icon;this.iconSize=iconSize;
        }
    }

    final ListView view;
    private final MainActivity a;
    private List<Row> rows=Collections.emptyList();
    private final BaseAdapter adapter;
    private final Runnable resetScrollControls;

    NativeList(MainActivity a, LinearLayout parent) {
        this.a=a;
        view=new ListView(a);
        view.setDivider(new ColorDrawable(a.bg));
        view.setDividerHeight(a.dp(8));
        view.setClipToPadding(false);
        view.setPadding(0,0,0,a.dp(4));
        resetScrollControls=ScrollButtons.add(a,parent,view);
        adapter=new BaseAdapter() {
            public int getCount(){return rows.size();}
            public Object getItem(int i){return rows.get(i);}
            public long getItemId(int i){return i;}
            @Override public boolean areAllItemsEnabled(){return false;}
            @Override public boolean isEnabled(int i){return rows.get(i).action!=null;}
            @Override public int getViewTypeCount(){return 2;}
            @Override public int getItemViewType(int i){return isEnabled(i)?0:1;}
            public View getView(int i, View old, ViewGroup container) {
                Row row=rows.get(i);
                if (row.action==null) {
                    TextView status=old instanceof TextView&&!(old instanceof Button)?(TextView)old:a.text("",Typography.LABEL,a.muted,false);
                    status.setText(row.label);
                    status.setTextColor(row.color);
                    status.setPadding(a.dp(16),a.dp(12),a.dp(16),a.dp(12));
                    status.setLayoutParams(new AbsListView.LayoutParams(-1,-2));
                    return status;
                }
                Button b=old instanceof Button?(Button)old:a.button("",a.surface,a.ink,()->{});
                HoldPress.cancel(b);
                Object tag=new Object();
                b.setTag(tag);
                int lineBreak=row.label==null?-1:row.label.indexOf('\n');
                if(lineBreak>0){
                    android.text.SpannableString label=new android.text.SpannableString(row.label);
                    label.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,lineBreak,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    b.setText(label);
                }else b.setText(row.label);
                b.setEnabled(true);
                a.design.row(b);
                b.setTextColor(row.color);
                b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
                b.setContentDescription(null);
                b.setCompoundDrawablesRelative(null,null,null,null);
                b.setCompoundDrawablePadding(0);
                a.design.bind(b,row.action);
                b.setLayoutParams(new AbsListView.LayoutParams(-1,-2));
                if (row.icon!=null) {
                    // Reserve the final icon footprint before decoding; text and touch
                    // targets must not jump when an asynchronous icon appears.
                    int size=a.dp(row.iconSize);
                    Drawable placeholder=new ColorDrawable(Color.TRANSPARENT);
                    placeholder.setBounds(0,0,size,size);
                    b.setCompoundDrawablesRelative(placeholder,null,null,null);
                    b.setCompoundDrawablePadding(a.dp(10));
                    a.loadQuiet(row.icon,d->{
                        if(d!=null&&b.getTag()==tag){
                            d.setBounds(0,0,size,size);
                            b.setCompoundDrawablesRelative(d,null,null,null);
                        }
                    });
                }
                return b;
            }
        };
        view.setAdapter(adapter);
    }

    void setRows(Collection<Row> items,int first,int top){replaceRows(new ArrayList<>(items),first,top);}

    /** Construct display rows only when the native adapter requests them. */
    void setLazyRows(int count, java.util.function.IntFunction<Row> factory, int first, int top) {
        replaceRows(new AbstractList<Row>() {
            @Override public int size(){return count;}
            @Override public Row get(int index){return factory.apply(index);}
        },first,top);
    }

    private void replaceRows(List<Row> next,int first,int top) {
        for(int i=0;i<view.getChildCount();i++){
            View child=view.getChildAt(i);
            HoldPress.cancel(child);
            child.setTag(null);
        }
        rows=next;
        // A new query at the top may fit without navigation slots.
        if(first<=0&&top>=0)resetScrollControls.run();
        adapter.notifyDataSetChanged();
        if(!rows.isEmpty())view.setSelectionFromTop(Math.min(Math.max(0,first),rows.size()-1),top);
    }

    int first(){return view.getFirstVisiblePosition();}
    int top(){View child=view.getChildAt(0);return child==null?0:child.getTop();}
    void jump(int position){if(!rows.isEmpty())view.setSelectionFromTop(Math.max(0,Math.min(position,rows.size()-1)),0);}
}
