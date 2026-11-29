// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.app.AlertDialog;
import android.view.*;
import android.widget.*;
/** Applies the same touch protection to native dialog buttons and choice lists. */
final class ProtectedDialog extends AlertDialog.Builder {
    private final MainActivity a;
    ProtectedDialog(MainActivity a,int theme){super(a,theme);this.a=a;}
    @Override public AlertDialog create(){AlertDialog d=super.create();d.setOnShowListener(ignored->{if(d.getWindow()!=null&&d.getWindow().getDecorView() instanceof ViewGroup)((ViewGroup)d.getWindow().getDecorView()).setMotionEventSplittingEnabled(false);for(int which:new int[]{-1,-2,-3}){Button b=d.getButton(which);if(b!=null){HoldPress.bind(b,()->a.prefs.getInt("hold_ms",0),a.accent);HoldPress.setHaptic(b,()->a.prefs.getBoolean("haptic",true));b.setMinHeight(a.dp(48));b.setMinimumHeight(a.dp(48));b.setAllCaps(false);b.setTextSize(Typography.LABEL*a.scale);int art=a.design.iconFor(b.getText().toString());if(art!=0)a.design.icon(b,art,a.accent);if(art==R.drawable.ic_delete)a.design.colorful(b,art);}}ListView list=d.getListView();if(list!=null)HoldPress.bindList(list,()->a.prefs.getInt("hold_ms",0),a.accent,a.prefs.getBoolean("haptic",true));});return d;}
}
