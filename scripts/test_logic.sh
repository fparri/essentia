#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
javac --release 17 -d "$work" app/src/main/java/it/essentia/launcher/ContactMatch.java app/src/main/java/it/essentia/launcher/NativeLogic.java app/src/main/java/it/essentia/launcher/NeoLogic.java tests/ContactMatchTest.java tests/NativeLogicTest.java tests/NeoLogicTest.java tests/ParetoLogicTest.java app/src/main/java/it/essentia/launcher/BigLogic.java tests/BigLogicTest.java app/src/main/java/it/essentia/launcher/AlphabetLogic.java tests/AlphabetLogicTest.java app/src/main/java/it/essentia/launcher/HoldTiming.java tests/HoldTimingTest.java tests/SeniorLayoutTest.java app/src/main/java/it/essentia/launcher/DialMatchLogic.java app/src/main/java/it/essentia/launcher/TrashIdentity.java tests/DialGalleryTest.java app/src/main/java/it/essentia/launcher/MediaRows.java tests/MediaRowsTest.java app/src/main/java/it/essentia/launcher/ShortcutSearchLogic.java tests/ShortcutSearchTest.java app/src/main/java/it/essentia/launcher/AssistantLaunchPolicy.java tests/AssistantLaunchPolicyTest.java app/src/main/java/it/essentia/launcher/RingerCycle.java tests/RingerCycleTest.java app/src/main/java/it/essentia/launcher/ScreenReads.java tests/ScreenReadsTest.java app/src/main/java/it/essentia/launcher/IconColor.java tests/IconColorTest.java app/src/main/java/it/essentia/launcher/PhoneIdentity.java app/src/main/java/it/essentia/launcher/CallGrouping.java tests/NativeRefinementTest.java tests/NativeEfficiencyTest.java app/src/main/java/it/essentia/launcher/ContactSnapshot.java app/src/main/java/it/essentia/launcher/VideoPlaybackState.java tests/NativeConsolidationTest.java tests/NativeStreamliningTest.java app/src/main/java/it/essentia/launcher/PhonePreference.java tests/PhonePreferenceTest.java app/src/main/java/it/essentia/launcher/UsabilityLogic.java tests/UsabilityLogicTest.java app/src/main/java/it/essentia/launcher/DialSpeechState.java tests/DialSpeechStateTest.java tests/NativeInteractionTest.java
java -cp "$work" it.essentia.launcher.ContactMatchTest
java -cp "$work" it.essentia.launcher.NativeLogicTest

java -cp "$work" it.essentia.launcher.NeoLogicTest

java -cp "$work" it.essentia.launcher.ParetoLogicTest

java -cp "$work" it.essentia.launcher.BigLogicTest

java -cp "$work" it.essentia.launcher.AlphabetLogicTest

java -cp "$work" it.essentia.launcher.HoldTimingTest

java -cp "$work" it.essentia.launcher.SeniorLayoutTest

java -cp "$work" it.essentia.launcher.DialGalleryTest

java -cp "$work" it.essentia.launcher.MediaRowsTest

java -cp "$work" it.essentia.launcher.ShortcutSearchTest

java -cp "$work" it.essentia.launcher.AssistantLaunchPolicyTest

java -cp "$work" it.essentia.launcher.RingerCycleTest

java -cp "$work" it.essentia.launcher.ScreenReadsTest

java -cp "$work" it.essentia.launcher.IconColorTest

java -cp "$work" it.essentia.launcher.NativeRefinementTest

java -cp "$work" it.essentia.launcher.NativeEfficiencyTest

java -cp "$work" it.essentia.launcher.NativeConsolidationTest

java -cp "$work" it.essentia.launcher.NativeStreamliningTest

java -cp "$work" it.essentia.launcher.PhonePreferenceTest

java -cp "$work" it.essentia.launcher.UsabilityLogicTest

java -cp "$work" it.essentia.launcher.DialSpeechStateTest

java -cp "$work" it.essentia.launcher.NativeInteractionTest
