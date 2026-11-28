// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.graphics.*;
import android.graphics.drawable.Drawable;
final class BatteryDrawable extends Drawable {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final int percent,width,height,color;private final boolean charging;
    BatteryDrawable(int percent,int color,int width,int height){this(percent,color,width,height,false);}
    BatteryDrawable(int percent,int color,int width,int height,boolean charging){this.charging=charging;this.percent=Math.max(0,Math.min(100,percent));this.color=color;this.width=width;this.height=height;setBounds(0,0,width,height);}
    public void draw(Canvas c){Rect b=getBounds();float h=b.height(),w=b.width(),stroke=Math.max(1,h/10);paint.setColor(color);paint.setStrokeWidth(stroke);paint.setStyle(Paint.Style.STROKE);c.drawRoundRect(b.left+stroke,b.top+stroke,b.right-w*.12f,b.bottom-stroke,h*.18f,h*.18f,paint);paint.setStyle(Paint.Style.FILL);c.drawRect(b.right-w*.09f,b.top+h*.3f,b.right,b.bottom-h*.3f,paint);float l=b.left+stroke*2,r=b.right-w*.12f-stroke; if(percent>0)c.drawRect(l,b.top+stroke*2,l+(r-l)*percent/100f,b.bottom-stroke*2,paint);if(charging){Path bolt=new Path();bolt.moveTo(b.left+w*.48f,b.top+h*.12f);bolt.lineTo(b.left+w*.28f,b.top+h*.55f);bolt.lineTo(b.left+w*.47f,b.top+h*.55f);bolt.lineTo(b.left+w*.39f,b.bottom-h*.10f);bolt.lineTo(b.left+w*.70f,b.top+h*.42f);bolt.lineTo(b.left+w*.52f,b.top+h*.42f);bolt.close();paint.setColor(0xff102C4D);paint.setStrokeWidth(Math.max(1,stroke));paint.setStyle(Paint.Style.STROKE);c.drawPath(bolt,paint);paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);c.drawPath(bolt,paint);}}
    public void setAlpha(int a){paint.setAlpha(a);}public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}public int getIntrinsicWidth(){return width;}public int getIntrinsicHeight(){return height;}
}
