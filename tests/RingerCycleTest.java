package it.essentia.launcher;
public final class RingerCycleTest {
    private static void eq(int expected,int actual){if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        eq(1,RingerCycle.next(2,true));
        eq(0,RingerCycle.next(1,true));
        eq(2,RingerCycle.next(0,true));
        eq(2,RingerCycle.next(-1,true));
        eq(0,RingerCycle.next(2,false));
        eq(2,RingerCycle.next(0,false));
        eq(0,RingerCycle.next(1,false));
        eq(2,RingerCycle.alternative(1,0,true));
        eq(1,RingerCycle.alternative(0,2,true));
        eq(-1,RingerCycle.alternative(2,1,true));
        eq(-1,RingerCycle.alternative(0,2,false));
        eq(-1,RingerCycle.alternative(2,0,false));
        System.out.println("OK: RingerCycleTest (12 assertions)");
    }
}
