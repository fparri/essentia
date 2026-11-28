package it.baldphone.nativeui;
import java.util.*;
final class MediaRowsTest {
    static int count;
    static void check(boolean b){count++;if(!b)throw new AssertionError("MediaRows check "+count);}
    public static void main(String[] args){
        List<String> items=Arrays.asList("a1","a2","a3","a4","b1","b2","c1");
        List<MediaRows.Row<String>> rows=MediaRows.group(items,3,true,x->x.substring(0,1));
        check(rows.size()==7);check("a".equals(rows.get(0).header));check(rows.get(1).items.size()==3);check(rows.get(2).items.equals(Collections.singletonList("a4")));check("b".equals(rows.get(3).header));check(rows.get(4).items.size()==2);check("c".equals(rows.get(5).header));check(rows.get(6).items.size()==1);
        check(MediaRows.group(items,3,false,x->"").size()==3);check(MediaRows.group(Collections.emptyList(),2,true,x->"").isEmpty());
        List<Integer> many=new ArrayList<>();for(int i=0;i<10000;i++)many.add(i);
        for(int c=1;c<=4;c++){List<MediaRows.Row<Integer>> rr=MediaRows.group(many,c,true,x->String.valueOf(x/137));List<Integer> flat=new ArrayList<>();for(MediaRows.Row<Integer> r:rr){check(r.header!=null?r.items.isEmpty():r.items.size()<=c&&!r.items.isEmpty());flat.addAll(r.items);}check(flat.equals(many));}
        check(MediaRows.thumbnailPixels(40)==96);check(MediaRows.thumbnailPixels(350)==350);check(MediaRows.thumbnailPixels(1600)==1024);check(MediaRows.cacheBytes(64L*1024*1024)==8*1024*1024);check(MediaRows.cacheBytes(256L*1024*1024)>8*1024*1024);check(MediaRows.cacheBytes(1024L*1024*1024)==48*1024*1024);
        System.out.println("MediaRows: "+count+" assertions passed");
    }
}
