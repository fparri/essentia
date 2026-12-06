// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public final class NativeEfficiencyTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        AtomicInteger calls = new AtomicInteger();
        PhoneIdentity.Normalizer normalizer = new PhoneIdentity.Normalizer("IT", (number, country) -> {
            calls.incrementAndGet();
            return country.equals("IT") && number.equals("3331234567") ? "+393331234567" : null;
        });
        check(normalizer.key("333 1234567").equals("+393331234567"), "native key");
        check(normalizer.key("333-1234567").equals("+393331234567"), "canonical cache key");
        check(calls.get() == 1, "same number normalized once");
        check(normalizer.key("*123#").equals("*123#"), "preserve service code");
        check(normalizer.key("3331234567,1").equals("3331234567,1"), "preserve extension");
        for (int i = 0; i < 300; i++) normalizer.key("800" + i);
        int before = calls.get();
        normalizer.key("3331234567");
        check(calls.get() == before + 1, "bounded cache eviction");
        PhoneIdentity.Normalizer ambiguous = new PhoneIdentity.Normalizer("", (number, country) -> { throw new AssertionError("must not guess country"); });
        check(ambiguous.key("3331234567").equals("3331234567"), "ambiguous region remains local");

        check(CallGrouping.atOrBefore(100, 4, 100, 4), "anchor included");
        check(CallGrouping.atOrBefore(100, 3, 100, 4), "equal timestamp, older id");
        check(!CallGrouping.atOrBefore(100, 5, 100, 4), "equal timestamp, newer id");
        check(CallGrouping.atOrBefore(99, 900, 100, 4), "older date wins");
        check(!CallGrouping.atOrBefore(101, 1, 100, 4), "newer date wins");

        String uri = "content://media/external_primary/images/media/42";
        String record = TrashIdentity.record(uri, 10, 20);
        String reused = TrashIdentity.record(uri, 11, 21);
        Set<String> owned = new HashSet<>();
        TrashIdentity.reconcileObserved(owned, record, uri, 10, 20, false, true);
        check(owned.isEmpty(), "cancelled move not owned");
        TrashIdentity.reconcileObserved(owned, record, uri, 11, 21, true, true);
        check(owned.isEmpty(), "reused media ID not adopted");
        TrashIdentity.reconcileObserved(owned, record, uri, 10, 20, true, true);
        check(owned.equals(Set.of(record)), "observed completed move");
        TrashIdentity.reconcileObserved(owned, uri, uri, 10, 20, true, false);
        check(owned.contains(record), "cancelled restore retains record");
        owned.add(reused);
        TrashIdentity.reconcileObserved(owned, uri, uri, 10, 20, false, false);
        check(owned.equals(Set.of(reused)), "restore removes only exact identity");
        System.out.println("Native efficiency logic: 17 assertions passed (cache, call anchors, trash recovery)");
    }
}
