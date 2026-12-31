// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

public final class DialSpeechStateTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        DialSpeechState s = new DialSpeechState();
        check(s.phase() == DialSpeechState.Phase.IDLE, "initial idle");
        int first = s.begin();
        s.enqueue("7");
        check(s.phase() == DialSpeechState.Phase.INITIALIZING, "first digit waits, no fallback");
        s.enqueue("7"); s.enqueue("0");
        check(s.complete(first, true), "ready");
        check("7".equals(s.poll()) && "7".equals(s.poll()) && "0".equals(s.poll()) && s.poll() == null,
                "FIFO, including repeated digits");
        check(!s.complete(first, false), "duplicate callback ignored");

        s.reset();
        int paused = s.begin(); s.enqueue("1"); s.reset();
        check(s.poll() == null && !s.complete(paused, true), "pause discards and invalidates");
        int resumed = s.begin(); s.enqueue("2");
        check(!s.complete(paused, false) && s.isInitializing(resumed), "stale callback cannot affect new engine");
        check(s.complete(resumed, true) && "2".equals(s.poll()), "new session independent");

        s.reset();
        int failure = s.begin(); s.enqueue("3"); s.enqueue("4");
        check(s.complete(failure, false), "initialization failure accepted");
        check("4".equals(s.fail(null)) && s.poll() == null && s.phase() == DialSpeechState.Phase.FAILED,
                "one fallback, clear queue");
        s.enqueue("5");
        check(s.poll() == null, "failed session never queues");
        s.reset(); int timeout = s.begin(); s.enqueue("6");
        check("6".equals(s.fail(null)) && !s.complete(timeout, true), "timeout rejects late success");
        s.reset(); int overflow = s.begin();
        for (int i = 0; i < DialSpeechState.MAX_PENDING + 2; i++) s.enqueue(Integer.toString(i % 10));
        check(s.complete(overflow, true), "overflow can complete");
        for (int i = 2; i < DialSpeechState.MAX_PENDING + 2; i++)
            check(Integer.toString(i % 10).equals(s.poll()), "bounded queue preserves newest FIFO");
        check(s.poll() == null, "bounded size");
        check("8".equals(s.fail("8")), "speak rejection fallback");
        s.reset(); int warm = s.begin();
        check(s.complete(warm, true) && s.poll() == null, "prewarm never emits a digit");
        s.reset(); s.reset();
        check(s.phase() == DialSpeechState.Phase.IDLE && s.poll() == null, "idempotent cleanup");
        System.out.println("DialSpeechStateTest PASS");
    }
}
