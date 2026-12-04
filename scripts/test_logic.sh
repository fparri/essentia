#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
javac --release 17 -d "$work" app/src/main/java/it/baldphone/nativeui/ContactMatch.java app/src/main/java/it/baldphone/nativeui/NativeLogic.java app/src/main/java/it/baldphone/nativeui/NeoLogic.java tests/ContactMatchTest.java tests/NativeLogicTest.java tests/NeoLogicTest.java tests/ParetoLogicTest.java app/src/main/java/it/baldphone/nativeui/BigLogic.java tests/BigLogicTest.java app/src/main/java/it/baldphone/nativeui/AlphabetLogic.java tests/AlphabetLogicTest.java app/src/main/java/it/baldphone/nativeui/HoldTiming.java tests/HoldTimingTest.java tests/SeniorLayoutTest.java app/src/main/java/it/baldphone/nativeui/DialMatchLogic.java app/src/main/java/it/baldphone/nativeui/TrashIdentity.java tests/DialGalleryTest.java app/src/main/java/it/baldphone/nativeui/MediaRows.java tests/MediaRowsTest.java app/src/main/java/it/baldphone/nativeui/ShortcutSearchLogic.java tests/ShortcutSearchTest.java app/src/main/java/it/baldphone/nativeui/AssistantLaunchPolicy.java tests/AssistantLaunchPolicyTest.java app/src/main/java/it/baldphone/nativeui/RingerCycle.java tests/RingerCycleTest.java app/src/main/java/it/baldphone/nativeui/ScreenReads.java tests/ScreenReadsTest.java app/src/main/java/it/baldphone/nativeui/IconColor.java tests/IconColorTest.java
java -cp "$work" it.baldphone.nativeui.ContactMatchTest
java -cp "$work" it.baldphone.nativeui.NativeLogicTest

java -cp "$work" it.baldphone.nativeui.NeoLogicTest

java -cp "$work" it.baldphone.nativeui.ParetoLogicTest

java -cp "$work" it.baldphone.nativeui.BigLogicTest

java -cp "$work" it.baldphone.nativeui.AlphabetLogicTest

java -cp "$work" it.baldphone.nativeui.HoldTimingTest

java -cp "$work" it.baldphone.nativeui.SeniorLayoutTest

java -cp "$work" it.baldphone.nativeui.DialGalleryTest

java -cp "$work" it.baldphone.nativeui.MediaRowsTest

java -cp "$work" it.baldphone.nativeui.ShortcutSearchTest

java -cp "$work" it.baldphone.nativeui.AssistantLaunchPolicyTest

java -cp "$work" it.baldphone.nativeui.RingerCycleTest

java -cp "$work" it.baldphone.nativeui.ScreenReadsTest

java -cp "$work" it.baldphone.nativeui.IconColorTest
