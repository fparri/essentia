// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.graphics.*;import android.graphics.drawable.Drawable;
final class SignalDrawable extends Drawable {
 private final int level,color;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 SignalDrawable(int level,int color,int w,int h){this.level=level;this.color=color;setBounds(0,0,w,h);}
 @Override public void draw(Canvas c){Rect b=getBounds();p.setColor(color);if(level==-1){p.setAlpha(255);p.setTextSize(b.height());c.drawText("?",b.left,b.bottom,p);return;}float step=b.width()/4f;for(int i=0;i<4;i++){p.setAlpha(i<level?255:70);float h=b.height()*(i+1)/4f;c.drawRoundRect(b.left+i*step,b.bottom-h,b.left+(i+1)*step-1,b.bottom,1,1,p);}if(level==-2){p.setAlpha(255);p.setStrokeWidth(3);c.drawLine(b.left,b.top,b.right,b.bottom,p);}}
 @Override public void setAlpha(int a){p.setAlpha(a);}@Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
