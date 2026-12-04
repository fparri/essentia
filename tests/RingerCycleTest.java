package it.baldphone.nativeui;
public final class RingerCycleTest {
    public static void main(String[] args){
        if(RingerCycle.next(2)!=1||RingerCycle.next(1)!=0||RingerCycle.next(0)!=2||RingerCycle.next(-1)!=2)throw new AssertionError("Ringer cycle");
        System.out.println("OK: RingerCycleTest");
    }
}
