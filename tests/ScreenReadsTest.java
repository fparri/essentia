// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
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
        System.out.println("ScreenReadsTest: queue, lifecycle and cancellation checks passed");
    }
}
