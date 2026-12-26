// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.text.Normalizer;
import java.util.Locale;
/** Platform-independent contact and shortcut text matching. */
final class ContactMatch {
    private static final java.util.regex.Pattern LATIN_MARKS=java.util.regex.Pattern.compile("(?<=\\p{IsLatin})\\p{M}+");
    private static final java.util.regex.Pattern SPACES=java.util.regex.Pattern.compile("\\s+");
    static String normalize(String text) {String normalized=Normalizer.normalize((text==null?"":text).toLowerCase(Locale.ROOT),Normalizer.Form.NFD);return SPACES.matcher(LATIN_MARKS.matcher(normalized).replaceAll("").trim()).replaceAll(" ");}
    static int score(String query,String label) {String q=normalize(query),n=normalize(label);if(q.isEmpty())return 0;if(n.equals(q))return 2;return n.contains(q)?1:0;}
    private ContactMatch(){}
}
