// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.widget.ImageView;

/** Bounded pinch and drag, plus explicit zoom buttons on the parent screen. */
final class ZoomImageView extends ImageView {
    private final Matrix matrix=new Matrix();
    private float zoom=1f,dx=0,dy=0,lastX,lastY,firstX,firstY;private boolean multi;private long lastTap;private float tapX,tapY;private boolean doubleTap=true;void setDoubleTapEnabled(boolean enabled){doubleTap=enabled;}private java.util.function.IntConsumer swipe;
    void setSwipeListener(java.util.function.IntConsumer listener){swipe=listener;}
    private final ScaleGestureDetector detector;
    ZoomImageView(Context c){super(c);setScaleType(ScaleType.MATRIX);detector=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScale(ScaleGestureDetector d){zoomBy(d.getScaleFactor());return true;}});}
    void zoomBy(float factor){zoom=Math.max(1f,Math.min(5f,zoom*factor));apply();}
    void reset(){zoom=1;dx=dy=0;apply();}
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);apply();}
    private void apply(){Drawable d=getDrawable();if(d==null||getWidth()==0||getHeight()==0)return;int iw=d.getIntrinsicWidth(),ih=d.getIntrinsicHeight();if(iw<=0||ih<=0)return;float fit=Math.min((float)getWidth()/iw,(float)getHeight()/ih),s=fit*zoom;float maxX=Math.max(0,(iw*s-getWidth())/2),maxY=Math.max(0,(ih*s-getHeight())/2);dx=Math.max(-maxX,Math.min(maxX,dx));dy=Math.max(-maxY,Math.min(maxY,dy));matrix.reset();matrix.setScale(s,s);matrix.postTranslate((getWidth()-iw*s)/2+dx,(getHeight()-ih*s)/2+dy);setImageMatrix(matrix);}
    @Override public boolean onTouchEvent(MotionEvent event){detector.onTouchEvent(event);switch(event.getActionMasked()){case MotionEvent.ACTION_DOWN:firstX=lastX=event.getX();firstY=lastY=event.getY();multi=false;getParent().requestDisallowInterceptTouchEvent(true);return true;case MotionEvent.ACTION_MOVE:if(!detector.isInProgress()&&event.getPointerCount()==1){dx+=event.getX()-lastX;dy+=event.getY()-lastY;apply();}lastX=event.getX();lastY=event.getY();return true;case MotionEvent.ACTION_POINTER_DOWN:multi=true;lastTap=0;return true;case MotionEvent.ACTION_POINTER_UP:if(event.getPointerCount()>1){int i=event.getActionIndex()==0?1:0;lastX=event.getX(i);lastY=event.getY(i);}return true;case MotionEvent.ACTION_UP:float x=event.getX()-firstX,y=event.getY()-firstY;if(!multi&&zoom<=1.01f&&Math.abs(x)>getResources().getDisplayMetrics().density*65&&Math.abs(x)>Math.abs(y)*1.5f&&swipe!=null){getParent().requestDisallowInterceptTouchEvent(false);swipe.accept(x<0?1:-1);return true;}if(doubleTap&&!multi&&Math.abs(x)<getResources().getDisplayMetrics().density*12&&Math.abs(y)<getResources().getDisplayMetrics().density*12&&event.getEventTime()-event.getDownTime()<250){if(lastTap>0&&event.getEventTime()-lastTap<android.view.ViewConfiguration.getDoubleTapTimeout()&&Math.hypot(event.getX()-tapX,event.getY()-tapY)<getResources().getDisplayMetrics().density*40){if(zoom>1.01f)reset();else zoomBy(2);lastTap=0;}else{lastTap=event.getEventTime();tapX=event.getX();tapY=event.getY();}}else lastTap=0;performClick();getParent().requestDisallowInterceptTouchEvent(false);return true;case MotionEvent.ACTION_CANCEL:lastTap=0;getParent().requestDisallowInterceptTouchEvent(false);return true;default:return true;}}
    @Override public boolean performClick(){super.performClick();return true;}
}
