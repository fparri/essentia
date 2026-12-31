// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.util.Locale;
/** Display-only ranking; never merges contacts or changes provider data. */
final class PhonePreference {
    private PhonePreference() {}
    static int rank(String accountType, boolean mobile, boolean photo) {
        boolean sim=accountType!=null&&accountType.toLowerCase(Locale.ROOT).contains(".sim");
        return (sim?0:4)+(mobile?2:0)+(photo?1:0);
    }
}
