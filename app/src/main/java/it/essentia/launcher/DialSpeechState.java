// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import java.util.ArrayDeque;

// Main-thread-only state; no persisted digits or Android dependencies.
final class DialSpeechState {
    enum Phase { IDLE, INITIALIZING, READY, FAILED }
    static final int MAX_PENDING = 16;
    private final ArrayDeque<String> pending = new ArrayDeque<>();
    private Phase phase = Phase.IDLE;
    private int generation;

    Phase phase() { return phase; }
    int begin() {
        phase = Phase.INITIALIZING;
        return ++generation;
    }
    boolean isInitializing(int token) {
        return phase == Phase.INITIALIZING && token == generation;
    }
    boolean complete(int token, boolean ready) {
        if (!isInitializing(token)) return false;
        phase = ready ? Phase.READY : Phase.FAILED;
        return true;
    }
    void enqueue(String digit) {
        if (phase != Phase.INITIALIZING) return;
        if (pending.size() == MAX_PENDING) pending.removeFirst();
        pending.addLast(digit);
    }
    String poll() { return pending.pollFirst(); }
    String fail(String fallback) {
        // On failure acknowledge at most the latest waiting key, not a burst of tones.
        if (!pending.isEmpty()) fallback = pending.peekLast();
        pending.clear();
        phase = Phase.FAILED;
        return fallback;
    }
    void reset() {
        generation++;
        pending.clear();
        phase = Phase.IDLE;
    }
}
