package it.baldphone.nativeui;
public final class NativeLogicTest {
    private static int count;
    private static void eq(Object want,Object got){count++;if(!java.util.Objects.equals(want,got))throw new AssertionError("expected "+want+", got "+got);}
    public static void main(String[] args){
        eq(true,NativeLogic.validPhone("+39 333-1234567"));eq(true,NativeLogic.validPhone("112"));eq(false,NativeLogic.validPhone("++"));eq(false,NativeLogic.validPhone("12+34"));eq(false,NativeLogic.validPhone(null));eq(false,NativeLogic.validPhone("--"));eq(false,NativeLogic.validPhone("-1"));
        eq(true,NativeLogic.matches("Niccolo","Niccolò Rossi","123"));eq(true,NativeLogic.matches("333123","Mario","333 1234567"));eq(false,NativeLogic.matches("mario123","Anna","123"));eq(true,NativeLogic.matches("","Anna","123"));eq(false,NativeLogic.matches("Luca","Anna","123"));
        eq(1,NativeLogic.columns(3,320,1f,1f));eq(2,NativeLogic.columns(3,380,1f,1f));eq(3,NativeLogic.columns(3,800,1f,1f));eq(1,NativeLogic.columns(3,800,1.3f,1f));eq(1,NativeLogic.columns(2,800,1f,1.5f));eq(1,NativeLogic.columns(0,800,1f,1f));eq(3,NativeLogic.columns(4,800,1f,1f));
        eq(0,NativeLogic.contentWidth(390,false));eq(700,NativeLogic.contentWidth(900,false));eq(900,NativeLogic.contentWidth(1200,true));eq(0,NativeLogic.contentWidth(800,true));
        eq("contacts",NativeLogic.voiceFeature("Mostra rubrica"));eq("photo",NativeLogic.voiceFeature("Vai alla galleria"));eq("recent",NativeLogic.voiceFeature("Chiamate perse"));eq("controls",NativeLogic.voiceFeature("Luminosità"));eq("clock",NativeLogic.voiceFeature("Timer"));eq("apps",NativeLogic.voiceFeature("Apri applicazioni"));eq("home",NativeLogic.voiceFeature("Schermata iniziale"));eq("sos",NativeLogic.voiceFeature("Aiuto"));eq("message",NativeLogic.voiceFeature("SMS"));eq("chat",NativeLogic.voiceFeature("Apri WhatsApp"));eq(null,NativeLogic.voiceFeature("Chiama 112"));eq(null,NativeLogic.voiceFeature("Spegni torcia"));eq(null,NativeLogic.voiceFeature(null));eq(null,NativeLogic.voiceFeature(" "));
        eq(null,NativeLogic.voiceFeature("Meteo"));eq(null,NativeLogic.voiceFeature("Che tempo farà"));
        eq(0,NativeLogic.homeRows(0,84,8));eq(0,NativeLogic.homeRows(91,84,8));eq(1,NativeLogic.homeRows(92,84,8));eq(3,NativeLogic.homeRows(367,84,8));eq(4,NativeLogic.homeRows(368,84,8));eq(2,NativeLogic.homeRows(300,120,10));eq(0,NativeLogic.homeRows(300,0,10));eq(0,NativeLogic.homeRows(300,84,-1));
        eq(java.util.List.of("phone","chat","photo"),NativeLogic.orderedKeys("phone,unknown,chat,phone,photo",new String[]{"phone","chat","photo"}));eq(java.util.List.of(),NativeLogic.orderedKeys(null,new String[]{"phone"}));eq(java.util.List.of("chat","phone"),NativeLogic.orderedKeys("chat,phone",new String[]{"phone","chat"}));
        eq("Notifiche",NativeLogic.countLabel("Notifiche",0));eq("Chiamate · 3",NativeLogic.countLabel("Chiamate",3));eq("Notifiche · 99+",NativeLogic.countLabel("Notifiche",100));
        eq(true,NativeLogic.contrast(0xFFFFFF,0x000000)>20.9);eq(true,NativeLogic.contrast(0x142923,0xFFFFFF)>=4.5);eq(true,NativeLogic.contrast(0x465D54,0xFFFFFF)>=4.5);eq(true,NativeLogic.contrast(0xF1F7F4,0x1B2A27)>=4.5);eq(true,NativeLogic.contrast(0xB6C9C2,0x1B2A27)>=4.5);eq(true,NativeLogic.contrast(0x176653,0xFFFFFF)>=4.5);eq(true,NativeLogic.contrast(0xA1DFC7,0x1B2A27)>=4.5);eq(true,NativeLogic.contrast(0xB3261E,0xFFFFFF)>=4.5);eq(true,NativeLogic.contrast(0xFFB4AB,0x1B2A27)>=4.5);
        System.out.println(count+" native logic assertions passed");
    }
}
