// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.graphics.*;
import android.graphics.drawable.Drawable;
/** Center-cropped circular contact image, never stretched. */
final class PortraitDrawable extends Drawable {
    private final Bitmap bitmap;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    PortraitDrawable(Bitmap b){bitmap=b;}
    public void draw(Canvas c){Rect b=getBounds();float r=Math.min(b.width(),b.height())/2f;float cx=b.exactCenterX(),cy=b.exactCenterY();BitmapShader shader=new BitmapShader(bitmap,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);float s=2*r/Math.min(bitmap.getWidth(),bitmap.getHeight());Matrix m=new Matrix();m.setScale(s,s);m.postTranslate(cx-bitmap.getWidth()*s/2,cy-bitmap.getHeight()*s/2);shader.setLocalMatrix(m);paint.setShader(shader);c.drawCircle(cx,cy,r,paint);paint.setShader(null);paint.setColor(Color.WHITE);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1,r*.06f));c.drawCircle(cx,cy,r-paint.getStrokeWidth()/2,paint);paint.setStyle(Paint.Style.FILL);}
    public void setAlpha(int a){paint.setAlpha(a);}public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
