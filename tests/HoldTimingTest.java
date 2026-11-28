package it.baldphone.nativeui;
final class HoldTimingTest {
    private static int count;
    private static void check(boolean ok){count++;if(!ok)throw new AssertionError("Hold timing test "+count);}
    public static void main(String[] args){HoldTiming h=new HoldTiming();for(int delay:new int[]{500,1000,1500}){h.begin(100,delay);check(!h.fire(100));check(!h.fire(99+delay));check(h.fraction(100+delay/2)==.5f);check(h.fire(100+delay));check(!h.fire(100+delay*2));h.begin(100,delay);h.cancel();check(!h.fire(100+delay));h.begin(100,delay);check(h.fire(100+delay+10));check(!h.fire(100+delay+20));}System.out.println(count+" hold timing assertions passed");}
}
