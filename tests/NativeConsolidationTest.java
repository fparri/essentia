// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

final class NativeConsolidationTest {
    private static int assertions;
    private static void check(boolean value){assertions++;if(!value)throw new AssertionError("case "+assertions);}
    private static boolean previous(String query,String name,String number){
        String q=ContactMatch.normalize(query);
        if(q.isEmpty())return true;
        if(ContactMatch.normalize(name).contains(q))return true;
        String digits=q.replaceAll("[^0-9]","");
        return !digits.isEmpty()&&q.matches("[+0-9 ()-]+")&&number!=null&&number.replaceAll("[^0-9]","").contains(digits);
    }
    public static void main(String[] args){
        ContactSnapshot<String> cache=new ContactSnapshot<>(4096);
        long old=cache.generation();
        List<String> rows=new ArrayList<>(List.of("a","b"));
        check(cache.get()==null);check(cache.publish(old,rows));
        rows.clear();check(cache.get().size()==2);
        try{cache.get().clear();throw new AssertionError("mutable snapshot");}catch(UnsupportedOperationException expected){assertions++;}
        cache.invalidate();check(cache.get()==null);check(!cache.publish(old,List.of("old")));
        List<String> large=new ArrayList<>();
        for(int i=0;i<50000;i++)large.add("contact "+i);
        check(cache.publish(cache.generation(),large));check(cache.get()==null);check(large.size()==50000);
        check(cache.publish(cache.generation(),large.subList(0,4096)));check(cache.get().size()==4096);
        cache.invalidate();check(cache.get()==null);
        for(String q:new String[]{"","  ","josé","JOSE","rene","333 12","+39","0","*123#","-","محمد","日本","42","é","a b"})
            for(String n:new String[]{"José","René","José  B","محمد","日本","A B",null})
                for(String v:new String[]{"+39 333-123","42","*123#",null,""})
                    check(previous(q,n,v)==new NativeLogic.ContactQuery(q).matches(ContactMatch.normalize(n),NativeLogic.phoneDigits(v)));
        NativeLogic.ContactQuery query=new NativeLogic.ContactQuery("49999");
        int found=0;for(String n:large)if(query.matches(n,""))found++;
        check(found==1);
        ScreenReads reads=new ScreenReads();
        AtomicInteger canceled=new AtomicInteger();
        ScreenReads.Ticket a=reads.ticket("contacts"),b=reads.ticket("recent");
        check(a.attach(canceled::incrementAndGet));reads.cancel("contacts");
        check(!a.valid()&&b.valid()&&canceled.get()==1);
        reads.cancel("contacts");check(canceled.get()==1);
        VideoPlaybackState video=new VideoPlaybackState();
        long first=video.open();check(video.current(first)&&!video.ready()&&!video.requested());
        check(video.toggle());check(video.toggle()==false);check(video.prepared(first)&&!video.requested());
        check(video.toggle());video.suspend();check(!video.current(first)&&!video.requested()&&!video.ready());
        check(!video.prepared(first));check(video.toggle());long second=video.open();
        check(!video.current(first)&&video.current(second)&&video.requested());
        video.completed(first);check(video.requested());check(video.prepared(second)&&video.ready());
        video.completed(second);check(!video.requested()&&video.finished());video.suspend();check(!video.opened()&&!video.requested());
        check(java.util.Arrays.equals(MediaRows.fitSize(4000,3000,400),new int[]{400,300}));
        check(java.util.Arrays.equals(MediaRows.fitSize(3000,4000,400),new int[]{300,400}));
        check(java.util.Arrays.equals(MediaRows.fitSize(20,30,400),new int[]{20,30}));
        check(java.util.Arrays.equals(MediaRows.fitSize(1,Integer.MAX_VALUE,400),new int[]{1,400}));
        check(MediaRows.exifMatrix(1)==null&&MediaRows.exifMatrix(0)==null&&MediaRows.exifMatrix(9)==null);
        int[][] expected={{-3,2},{-3,-2},{3,-2},{2,3},{-2,3},{-2,-3},{2,-3}};
        for(int i=2;i<=8;i++){
            float[] m=MediaRows.exifMatrix(i);
            check(m[0]*3+m[1]*2==expected[i-2][0]&&m[3]*3+m[4]*2==expected[i-2][1]);
            check(Math.abs(m[0]*m[4]-m[1]*m[3])==1);
        }
        // Existing RingerCycle cases remain in the dedicated test; no policy changes.
        System.out.println("NativeConsolidationTest: "+assertions+" assertions (snapshot, search parity, large dataset, cancellation, video state, orientation geometry)");
    }
}
