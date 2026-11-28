package it.baldphone.nativeui;
final class SeniorLayoutTest {
    private static int count;
    private static void check(boolean ok){count++;if(!ok)throw new AssertionError("Senior layout test "+count);}
    public static void main(String[] args){check(NativeLogic.iconOnlySize(150,90,12,14,120)==76);check(NativeLogic.iconOnlySize(68,180,12,14,120)==56);check(NativeLogic.iconOnlySize(200,200,12,14,120)==120);check(NativeLogic.iconOnlySize(10,10,12,14,120)==1);for(boolean first:new boolean[]{false,true})for(int keys=0;keys<=8;keys++)for(int favorites=0;favorites<=6;favorites++){int start=NativeLogic.favoriteStart(keys,first);int n=0,f=0;for(int slot=0;slot<keys+favorites;slot++){int i=NativeLogic.functionIndex(slot,start,favorites);if(i<0)f++;else check(i==n++);}check(n==keys);check(f==favorites);check(start==(first?0:keys));}System.out.println(count+" senior layout assertions passed");}
}
