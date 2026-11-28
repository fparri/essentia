package it.baldphone.nativeui;
public final class ContactMatchTest {
    private static void eq(Object want,Object got){if(!want.equals(got))throw new AssertionError("expected "+want+", got "+got);}
    public static void main(String[] args){eq("niccolo rossi",ContactMatch.normalize("  Niccolò  ROSSI  "));eq(2,ContactMatch.score("Niccolo Rossi","Niccolò Rossi"));eq(1,ContactMatch.score("Mario","Mario Rossi"));eq(0,ContactMatch.score("Mario","Anna"));eq(0,ContactMatch.score("  ","Anna"));eq(2,ContactMatch.score("Мария","МАРИЯ"));eq(2,ContactMatch.score("محمد","محمد"));eq(2,ContactMatch.score("李","李"));eq(2,ContactMatch.score("किरण","किरण"));eq(0,ContactMatch.score("करण","किरण"));eq(0,ContactMatch.score("কল","কাল"));eq(2,ContactMatch.score("İpek","ipek"));eq(2,ContactMatch.score("João","Joao"));System.out.println("13 contact matching assertions passed");}
}
