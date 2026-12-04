// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;

import java.util.HashMap;
import java.util.Map;

/** UI-thread owned scope; tickets can be checked safely by background readers. */
final class ScreenReads {
    static final class Ticket {
        private final Ticket parent;
        private volatile boolean valid = true;
        Ticket(Ticket parent) { this.parent = parent; }
        boolean valid() { return valid && (parent == null || parent.valid()); }
        void cancel() { valid = false; }
    }
    private Ticket screen = new Ticket(null);
    private final Map<String, Ticket> latest = new HashMap<>();
    Ticket ticket(String key) {
        if (key == null) return screen;
        Ticket next = new Ticket(screen);
        Ticket old = latest.put(key, next);
        if (old != null) old.cancel();
        return next;
    }
    void reset() {
        screen.cancel();
        latest.clear();
        screen = new Ticket(null);
    }
    static final class Task implements Runnable {
        final Ticket ticket;
        private final Runnable action;
        Task(Ticket ticket, Runnable action) { this.ticket = ticket; this.action = action; }
        @Override public void run() { if (ticket.valid()) action.run(); }
    }
    static boolean obsolete(Runnable task) {
        return task instanceof Task && !((Task) task).ticket.valid();
    }
}
