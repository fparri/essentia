package it.baldphone.nativeui;
import java.util.*;
public final class ParetoLogicTest {
    private static int count;
    private static void eq(Object want,Object got){count++;if(!Objects.equals(want,got))throw new AssertionError("expected "+want+", got "+got);}
    private static void rows(int available,int cols,int gap,int cap,int[] heights,int expected){
        int n=NativeLogic.fittingPrefix(available,cols,gap,heights);eq(expected,n);
        int[] rows=NativeLogic.rowHeights(available,cols,gap,cap,heights,n);
        eq((n+cols-1)/cols,rows.length);
        long used=Arrays.stream(rows).asLongStream().sum()+(long)Math.max(0,rows.length-1)*gap;
        eq(true,used<=available);for(int i=0;i<n;i++)eq(true,rows[i/cols]>=heights[i]);
    }
    public static void main(String[] args){
        rows(344,2,8,40,new int[]{80,80,80,80,80,80,80,80,150},8);
        rows(256,2,8,40,new int[]{80,80,80,80,80,80,150},6);
        rows(168,2,8,40,new int[]{80,80,80,80,200},4);
        rows(110,2,8,40,new int[]{84,120,84},1);
        rows(50,2,8,40,new int[]{84,84},0);
        rows(176,1,8,40,new int[]{84,84,84},2);
        rows(176,3,8,40,new int[]{84,84,84,84,84,84,300},6);
        rows(300,2,8,40,new int[0],0);
        eq(0,NativeLogic.fittingPrefix(100,0,8,new int[]{84}));eq(0,NativeLogic.fittingPrefix(100,2,-1,new int[]{84}));
        eq(0,NativeLogic.fittingPrefix(0,2,8,new int[]{84}));
        eq("Altre funzioni",NativeLogic.overflowLabel(false,false));eq("Altre funzioni · Avvisi",NativeLogic.overflowLabel(true,false));eq("Altre funzioni · Avvisi",NativeLogic.overflowLabel(false,true));eq("Altre funzioni · Avvisi",NativeLogic.overflowLabel(true,true));
        eq("Suoneria",NativeLogic.compactRinger("Suoneria attiva"));eq("Silenzioso",NativeLogic.compactRinger("Silenzioso"));eq("Vibrazione",NativeLogic.compactRinger("Vibrazione"));eq(false,NativeLogic.nonRinging("Suoneria attiva"));eq(true,NativeLogic.nonRinging("Silenzioso"));eq(true,NativeLogic.nonRinging("Vibrazione"));
        eq(3,NativeLogic.reliableMissed(3,3));eq(0,NativeLogic.reliableMissed(0,3));eq(3,NativeLogic.reliableMissed(-1,3));eq(0,NativeLogic.reliableMissed(-1,-1));
        eq(true,NativeLogic.validDialInput("+39 333 1234567"));eq(true,NativeLogic.validDialInput("*#06#"));eq(true,NativeLogic.validDialInput("112"));eq(false,NativeLogic.validDialInput("+"));eq(false,NativeLogic.validDialInput(" -- "));eq(false,NativeLogic.validDialInput("1+2"));eq(false,NativeLogic.validDialInput(null));
        System.out.println(count+" Pareto logic assertions passed");
    }
}
