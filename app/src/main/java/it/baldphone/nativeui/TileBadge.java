// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.Button;
/** Stable compound drawable dimensions: unread counts do not reflow the Home. */
final class TileBadge extends Drawable {
    private final Drawable art;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private int number;
    private TileBadge(Drawable art){this.art=art;setBounds(art.getBounds());}
    static void update(Button b,int count){Drawable top=b.getCompoundDrawables()[1];if(top==null)return;TileBadge badge;if(top instanceof TileBadge)badge=(TileBadge)top;else{badge=new TileBadge(top);b.setCompoundDrawables(null,badge,null,null);}if(badge.number!=count){badge.number=count;b.invalidate();}}
    public void draw(Canvas c){Rect b=getBounds();art.setBounds(b);art.draw(c);if(number<=0)return;String label=number>99?"99+":Integer.toString(number);float h=b.height()*.47f;paint.setTypeface(Typeface.DEFAULT_BOLD);paint.setTextSize(h*.67f);float w=Math.max(h,paint.measureText(label)+h*.27f);RectF r=new RectF(b.right-w,b.top,b.right,b.top+h);paint.setColor(Color.WHITE);c.drawRoundRect(r,h/2,h/2,paint);r.inset(Math.max(1,h*.07f),Math.max(1,h*.07f));paint.setColor(0xffA30C24);c.drawRoundRect(r,h/2,h/2,paint);paint.setColor(Color.WHITE);paint.setTextAlign(Paint.Align.CENTER);c.drawText(label,r.centerX(),r.centerY()-(paint.ascent()+paint.descent())/2,paint);}
    public void setAlpha(int a){art.setAlpha(a);}public void setColorFilter(ColorFilter f){art.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
