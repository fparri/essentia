// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import java.util.concurrent.ConcurrentHashMap;
/** Normalizes transparent margins of native vector artwork without stretching it. */
final class OpticalDrawable extends Drawable {
    private static final int N=96;
    private static final ConcurrentHashMap<Integer,Rect> bounds=new ConcurrentHashMap<>();
    private final Drawable source;private final Rect visible;
    OpticalDrawable(Drawable source,int id){this.source=source;Rect cached=bounds.get(id);if(cached==null){cached=measure(source);bounds.putIfAbsent(id,cached);}visible=cached;}
    OpticalDrawable(Drawable source){this.source=source;visible=measure(source);}
    private static Rect measure(Drawable source){Bitmap b=Bitmap.createBitmap(N,N,Bitmap.Config.ARGB_8888);Rect old=new Rect(source.getBounds());try{source.setBounds(0,0,N,N);source.draw(new Canvas(b));int[] pixels=new int[N*N];b.getPixels(pixels,0,N,0,0,N,N);int l=N,t=N,r=0,bt=0;for(int y=0;y<N;y++)for(int x=0;x<N;x++)if((pixels[y*N+x]>>>24)>24){l=Math.min(l,x);t=Math.min(t,y);r=Math.max(r,x+1);bt=Math.max(bt,y+1);}return r>l&&bt>t?new Rect(l,t,r,bt):new Rect(0,0,N,N);}finally{source.setBounds(old);b.recycle();}}
    @Override public void draw(Canvas c){Rect b=getBounds();float s=.88f*Math.min((float)b.width()/visible.width(),(float)b.height()/visible.height());if(s<=0)return;int save=c.save();c.translate(b.exactCenterX()-visible.exactCenterX()*s,b.exactCenterY()-visible.exactCenterY()*s);c.scale(s,s);source.setBounds(0,0,N,N);source.draw(c);c.restoreToCount(save);}
    @Override public void setAlpha(int alpha){source.setAlpha(alpha);invalidateSelf();}@Override public void setColorFilter(ColorFilter f){source.setColorFilter(f);invalidateSelf();}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}@Override public int getIntrinsicWidth(){return source.getIntrinsicWidth();}@Override public int getIntrinsicHeight(){return source.getIntrinsicHeight();}
}
