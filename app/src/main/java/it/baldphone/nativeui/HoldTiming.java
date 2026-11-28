// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
/** Timing only; platform gesture cancellation and rendering live in HoldPress. */
final class HoldTiming {
    private long start;private int delay;private boolean armed;
    static boolean within(float x,float y,float px,float py,int w,int h,float slop){return px>=0&&py>=0&&px<w&&py<h&&Math.abs(px-x)<=slop&&Math.abs(py-y)<=slop;}
    void begin(long now,int delay){this.start=now;this.delay=Math.max(1,delay);armed=true;}
    void cancel(){armed=false;}
    boolean fire(long now){if(!armed||now-start<delay)return false;armed=false;return true;}
    float fraction(long now){return Math.max(0f,Math.min(1f,(float)(now-start)/delay));}
    long remaining(long now){return Math.max(0,delay-(now-start));}
}
