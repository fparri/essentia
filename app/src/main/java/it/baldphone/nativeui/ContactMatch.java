// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.text.Normalizer;
import java.util.Locale;
/** Platform-independent text matching used by the voice assistant. */
final class ContactMatch {
    static String normalize(String text) {return Normalizer.normalize((text==null?"":text).toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("(?<=\\p{IsLatin})\\p{M}+","").trim().replaceAll("\\s+"," ");}
    static int score(String query,String label) {String q=normalize(query),n=normalize(label);if(q.isEmpty())return 0;if(n.equals(q))return 2;return n.contains(q)?1:0;}
    private ContactMatch(){}
}
