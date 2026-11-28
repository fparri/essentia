package it.baldphone.nativeui;
import java.util.*;
public final class BigLogicTest {
    static int count;
    static void eq(Object a,Object b){count++;if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){
        eq(BigLogic.pageStarts(200,2,10,new int[]{90,90,90,90,90}),List.of(0,4));
        eq(BigLogic.pageStarts(50,2,10,new int[]{90,90,90}),List.of(0,1,2));
        eq(BigLogic.pageStarts(100,1,8,new int[0]),List.of());
        for(int n=1;n<=12;n++){int[] h=new int[n];Arrays.fill(h,70);List<Integer> starts=BigLogic.pageStarts(150,2,8,h);eq(starts.size(),(n+3)/4);eq(starts.get(0),0);}
        eq(BigLogic.pageIndex(-1,3),0);eq(BigLogic.pageIndex(4,3),2);eq(BigLogic.pageIndex(2,0),0);
        eq(BigLogic.pageStep(0,4,9,1),4);eq(BigLogic.pageStep(4,4,9,-1),0);eq(BigLogic.pageStep(7,4,9,1),8);
        eq(BigLogic.edge(2,30,100,100,8),true);eq(BigLogic.edge(98,30,100,100,8),true);eq(BigLogic.edge(50,50,100,100,8),false);eq(BigLogic.edge(2,2,10,10,8),false);eq(BigLogic.edge(2,2,100,100,0),false);
        eq(BigLogic.webUrl("example.org"),"https://example.org");eq(BigLogic.webUrl("https://example.org/a?q=b"),"https://example.org/a?q=b");eq(BigLogic.webUrl("file:///tmp/x"),null);eq(BigLogic.webUrl("javascript:alert(1)"),null);eq(BigLogic.webUrl("https://user@example.org"),null);eq(BigLogic.webUrl(""),null);eq(BigLogic.webUrl("https://example.org/a,b"),"https://example.org/a,b");
        eq(BigLogic.dialDigits("+39 333-123"),"+39333123");eq(BigLogic.dialDigits("*123#"),"*123#");eq(BigLogic.cursorAfterDigits("+39 333",4),5);eq(BigLogic.cursorAfterDigits("123",0),0);eq(BigLogic.cursorAfterDigits("123",8),3);
        System.out.println("BIG logic: "+count+" assertions passed");
    }
}
