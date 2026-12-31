// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
final class ScreenReadsTest {
    private static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args){
        ScreenReads scope=new ScreenReads();
        AtomicInteger calls=new AtomicInteger();
        ScreenReads.Ticket old=scope.ticket("contacts");
        ScreenReads.Ticket unrelated=scope.ticket("recent");
        ScreenReads.Ticket current=scope.ticket("contacts");
        ScreenReads.Ticket shared=scope.ticket(null);
        check(!old.valid());check(current.valid());check(unrelated.valid());check(shared.valid());
        LinkedBlockingQueue<Runnable> queue=new LinkedBlockingQueue<>();
        queue.add(new ScreenReads.Task(old,()->calls.addAndGet(1000)));
        queue.add(new ScreenReads.Task(current,()->calls.addAndGet(100)));
        queue.add(new ScreenReads.Task(unrelated,()->calls.addAndGet(100)));
        queue.add(()->calls.incrementAndGet()); // mutation must not be discarded
        queue.removeIf(ScreenReads::obsolete);check(queue.size()==3);
        scope.reset();check(!current.valid());check(!unrelated.valid());check(!shared.valid());
        check(scope.ticket("contacts").valid());
        queue.removeIf(ScreenReads::obsolete);check(queue.size()==1);queue.remove().run();check(calls.get()==1);
        new ScreenReads.Task(old,()->calls.addAndGet(1000)).run();check(calls.get()==1);
        new ScreenReads.Task(scope.ticket(null),()->calls.incrementAndGet()).run();check(calls.get()==2);
        ScreenReads.Ticket a=scope.ticket("query");
        AtomicInteger canceled=new AtomicInteger();
        Runnable callback=canceled::incrementAndGet;
        check(a.attach(callback));
        check(a.attach(()->{throw new IllegalStateException("test");}));
        check(a.attach(callback));
        a.detach(callback);
        scope.ticket("query");check(canceled.get()==1);check(!a.attach(callback));
        ScreenReads.Ticket b=scope.ticket(null), c=scope.ticket("another");
        check(b.attach(callback));check(c.attach(callback));scope.reset();check(canceled.get()==3);
        check(!b.attach(callback));check(!c.attach(callback));
        // A quiet data refresh must not share the discardable preview queue.
        ScreenReads.Ticket refresh=scope.ticket("favorite_contacts");
        ScreenReads.Ticket preview=scope.ticket(null);
        check(!ScreenReads.optionalPreview(false,refresh));
        check(!ScreenReads.optionalPreview(true,refresh));
        check(!ScreenReads.optionalPreview(true,preview));
        check(!ScreenReads.optionalPreview(true,null));
        check(!ScreenReads.optionalPreview(false,null));
        check(ScreenReads.optionalPreview(false,preview));
        LinkedBlockingQueue<Runnable> dataQueue=new LinkedBlockingQueue<>();
        LinkedBlockingQueue<Runnable> previewQueue=new LinkedBlockingQueue<>();
        AtomicInteger rendered=new AtomicInteger();
        for(ScreenReads.Ticket t:new ScreenReads.Ticket[]{refresh,preview}) {
            (ScreenReads.optionalPreview(false,t)?previewQueue:dataQueue)
                    .add(new ScreenReads.Task(t,rendered::incrementAndGet));
        }
        check(dataQueue.size()==1&&previewQueue.size()==1);
        previewQueue.clear(); // the real Activity does this on pause outside Home
        check(dataQueue.size()==1);
        dataQueue.remove().run();
        check(rendered.get()==1);
        ScreenReads.Ticket obsoleteRefresh=scope.ticket("favorite_contacts");
        dataQueue.add(new ScreenReads.Task(obsoleteRefresh,rendered::incrementAndGet));
        scope.ticket("favorite_contacts");
        dataQueue.removeIf(ScreenReads::obsolete);
        check(dataQueue.isEmpty());
        System.out.println("ScreenReadsTest: queue, lifecycle, cancellation and preview separation checks passed");
    }
}
