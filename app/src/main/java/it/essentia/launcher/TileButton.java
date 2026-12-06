// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.widget.Button;
/** A fixed label band and independently centered artwork, even when labels wrap. */
final class TileButton extends Button {
    boolean tile;
    TileButton(android.content.Context context){super(context);}
    @Override protected void onDraw(Canvas canvas){
        Drawable d=getCompoundDrawables()[1];
        if((!tile&&length()!=0)||d==null){super.onDraw(canvas);return;}
        float left=getPaddingLeft(), right=getWidth()-getPaddingRight(), top=getPaddingTop(), bottom=getHeight()-getPaddingBottom();
        Layout layout=getLayout(); boolean labeled=length()>0&&layout!=null;
        float band=labeled?Math.min(Math.max(layout.getHeight(),getLineHeight()*2),Math.max(0,(bottom-top)*.65f)):0;
        float imageBottom=bottom-band-(labeled?getCompoundDrawablePadding():0);
        float w=d.getBounds().width(),h=d.getBounds().height();
        if(w>0&&h>0&&imageBottom>top&&right>left){float scale=Math.min(1f,Math.min((right-left)/w,(imageBottom-top)/h));int save=canvas.save();canvas.translate((left+right-w*scale)/2,(top+imageBottom-h*scale)/2);canvas.scale(scale,scale);canvas.translate(-d.getBounds().left,-d.getBounds().top);d.draw(canvas);canvas.restoreToCount(save);}
        if(labeled){int save=canvas.save();canvas.clipRect(left,bottom-band,right,bottom);canvas.translate(getCompoundPaddingLeft(),bottom-band+Math.max(0,(band-layout.getHeight())/2));layout.getPaint().setColor(getCurrentTextColor());layout.draw(canvas);canvas.restoreToCount(save);}
    }
}
