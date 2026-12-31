// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/** UI-thread owned scope; tickets can be checked safely by background readers. */
final class ScreenReads {
    static final class Ticket {
        private final Ticket parent;
        private volatile boolean valid = true;
        Ticket(Ticket parent) { this.parent = parent; }
        boolean valid() { return valid && (parent == null || parent.valid()); }
        private final List<Runnable> cancellation = new ArrayList<>();
        synchronized boolean attach(Runnable callback) {
            if (!valid()) return false;
            cancellation.add(callback);
            return true;
        }
        synchronized void detach(Runnable callback) { cancellation.remove(callback); }
        void cancel() {
            List<Runnable> callbacks;
            synchronized (this) {
                valid = false;
                callbacks = new ArrayList<>(cancellation);
                cancellation.clear();
            }
            for (Runnable callback : callbacks) {
                try { callback.run(); } catch (RuntimeException ignored) { /* Cancellation is best effort. */ }
            }
        }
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
    void cancel(String key) {
        Ticket old = latest.remove(key);
        if (old != null) old.cancel();
    }
    void reset() {
        screen.cancel();
        for (Ticket ticket : latest.values()) ticket.cancel();
        latest.clear();
        screen = new Ticket(null);
    }
    static final class Task implements Runnable {
        final Ticket ticket;
        private final Runnable action;
        Task(Ticket ticket, Runnable action) { this.ticket = ticket; this.action = action; }
        @Override public void run() { if (ticket.valid()) action.run(); }
    }
    /** Only unkeyed, silent visual previews may be dropped under load or on pause.
     * Keyed reads refresh screen data; silent error handling is independent of scheduling. */
    static boolean optionalPreview(boolean report, Ticket ticket) {
        return !report && ticket != null && ticket.parent == null;
    }
    static boolean obsolete(Runnable task) {
        return task instanceof Task && !((Task) task).ticket.valid();
    }
}
