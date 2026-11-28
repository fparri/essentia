package it.baldphone.nativeui;
import java.util.*;
public final class NeoLogicTest {
    private static int count;
    private static void eq(Object expected,Object actual){count++;if(!Objects.equals(expected,actual))throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        NeoLogic.TouchWindow t=new NeoLogic.TouchWindow();eq(false,t.record(0));eq(false,t.record(100));eq(false,t.record(200));eq(true,t.record(300));eq(false,t.record(400));t.reset();eq(false,t.record(0));eq(false,t.record(4000));eq(false,t.record(4100));eq(false,t.record(4200));eq(true,t.record(4300));
        eq(true,NeoLogic.missed("com.google.android.dialer",null,"missed_call",null,0,0,false));eq(true,NeoLogic.missed("com.miui.dialer",null,null,"TelecomMissedCalls",0,0,false));eq(true,NeoLogic.missed("example.dialer","example.dialer",null,null,3,0,false));eq(true,NeoLogic.missed("com.android.phone",null,null,null,0,3,false));eq(false,NeoLogic.missed("com.android.phone",null,"missed_call",null,3,1,true));eq(false,NeoLogic.missed("com.random.app",null,"missed_call",null,3,1,false));eq(false,NeoLogic.missed("com.google.android.dialer.fake",null,"missed_call",null,3,1,false));eq(false,NeoLogic.missed("com.android.phone",null,"call",null,1,0,false));
        eq(0,NeoLogic.priority("call",false));eq(0,NeoLogic.priority("msg",true));eq(1,NeoLogic.priority("alarm",false));eq(2,NeoLogic.priority("msg",false));eq(3,NeoLogic.priority(null,false));
        eq(Arrays.asList("phone","app:a/b","chat"),NeoLogic.keys("phone,app:a/b,invalid,chat,app:a/b",new String[]{"phone","chat"},Collections.singleton("app:a/b")));eq(Arrays.asList("phone"),NeoLogic.keys("app:a/b,phone",new String[]{"phone"},Collections.emptyList()));
        System.out.println(count+" Neo logic assertions passed");
    }
}
