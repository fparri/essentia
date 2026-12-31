// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import android.view.View;
import android.widget.AbsListView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** Optional native page scrolling. Keep stable slots only while scrolling is possible. */
final class ScrollButtons {
    private ScrollButtons(){}

    /** Returns a reset callback for new list contents anchored at the top. */
    static Runnable add(MainActivity a, LinearLayout parent, View content) {
        if (!a.prefs.getBoolean("scroll_buttons", false)) {
            parent.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
            return () -> {};
        }

        Button up = button(a, content, -1, R.string.scroll_up, R.drawable.ic_chevron_up);
        Button down = button(a, content, 1, R.string.scroll_down, R.drawable.ic_chevron_down);
        up.setVisibility(View.GONE);
        down.setVisibility(View.GONE);
        LinearLayout.LayoutParams upParams=new LinearLayout.LayoutParams(-1,-2);upParams.bottomMargin=a.dp(8);
        LinearLayout.LayoutParams downParams=new LinearLayout.LayoutParams(-1,-2);downParams.topMargin=a.dp(8);
        parent.addView(up,upParams);
        parent.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        parent.addView(down,downParams);

        Runnable update = () -> {
            if (!content.isAttachedToWindow() || content.getHeight() <= 0 || parent.isLayoutRequested()) return;
            boolean before = content.canScrollVertically(-1);
            boolean after = content.canScrollVertically(1);
            if (!before && !after) {
                // A short or empty list should receive the whole available viewport.
                up.setVisibility(View.GONE);
                down.setVisibility(View.GONE);
            } else {
                // Do not resize the viewport when reaching just one boundary.
                up.setVisibility(before ? View.VISIBLE : View.INVISIBLE);
                down.setVisibility(after ? View.VISIBLE : View.INVISIBLE);
            }
        };
        // Coalesce native layout/scroll notifications; do not change slots in the
        // middle of AbsListView's own layout pass.
        Runnable schedule = () -> {
            content.removeCallbacks(update);
            content.post(update);
        };
        content.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> schedule.run());
        if (content instanceof AbsListView) {
            ((AbsListView) content).setOnScrollListener(new AbsListView.OnScrollListener() {
                public void onScrollStateChanged(AbsListView v, int state) { schedule.run(); }
                public void onScroll(AbsListView v, int first, int visible, int total) { schedule.run(); }
            });
        } else {
            content.setOnScrollChangeListener((v,x,y,ox,oy) -> schedule.run());
        }
        schedule.run();
        return () -> {
            // Re-evaluate the full viewport for a new/filter-reset list at its top;
            // otherwise the controls themselves could create artificial overflow.
            up.setVisibility(View.GONE);
            down.setVisibility(View.GONE);
            schedule.run();
        };
    }

    private static Button button(MainActivity a, View content, int direction, int label, int icon) {
        Button b = a.navButton(label, icon, false, () -> {
            if (!content.canScrollVertically(direction)) return;
            int distance = direction * Math.max(1, content.getHeight() - a.dp(48));
            if (content instanceof AbsListView) ((AbsListView) content).smoothScrollBy(distance, 220);
            else if (content instanceof ScrollView) ((ScrollView) content).smoothScrollBy(0, distance);
        });
        a.compactControl(b, icon, a.getString(label), false);
        b.setMinHeight(a.dp(48));
        b.setMinimumHeight(a.dp(48));
        return b;
    }
}
