// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Activity-local, bounded retention. A stale or incomplete read never populates the cache. */
final class ContactSnapshot<T> {
    private final int limit;
    private long generation;
    private List<T> rows;
    ContactSnapshot(int limit) { this.limit = limit; }
    synchronized long generation() { return generation; }
    synchronized List<T> get() { return rows; }
    synchronized void invalidate() { generation++; rows = null; }
    synchronized boolean publish(long token, List<T> complete) {
        if (token != generation) return false;
        rows = complete.size() <= limit
                ? Collections.unmodifiableList(new ArrayList<>(complete)) : null;
        return true;
    }
}
