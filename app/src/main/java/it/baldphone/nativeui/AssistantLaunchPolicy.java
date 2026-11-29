// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;

/** Pure policy: no provider override and no arbitrary choice among visible handlers. */
final class AssistantLaunchPolicy {
    static final String VOICE_ASSIST = "android.intent.action.VOICE_ASSIST";
    static final String VOICE_COMMAND = "android.intent.action.VOICE_COMMAND";
    static final String ASSIST = "android.intent.action.ASSIST";
    static final String GOOGLE = "com.google.android.googlequicksearchbox";
    static final String GOOGLE_ASSISTANT = "com.google.android.apps.googleassistant";
    static final String GEMINI = "com.google.android.apps.bard";
    static String[] actions() { return new String[]{VOICE_ASSIST, VOICE_COMMAND, ASSIST}; }
    static boolean googleClassicFamily(String pkg) {
        return GOOGLE.equals(pkg) || GOOGLE_ASSISTANT.equals(pkg);
    }
    // A known system package can be tried despite incomplete package visibility.
    // A visible ambiguous result must not be sent to Android's resolver.
    static boolean mayTryPackage(boolean known, int count, boolean hasPreferred) {
        return known && count >= 0 && (count <= 1 || hasPreferred);
    }
    private AssistantLaunchPolicy() {}
}
