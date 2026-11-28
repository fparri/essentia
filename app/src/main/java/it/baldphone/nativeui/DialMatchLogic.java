// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.util.*;
/** Strict prefix matching; never matches service codes or changes the typed number. */
final class DialMatchLogic {
    static String key(String number){if(number==null||!number.matches("[+0-9 ().-]+"))return "";String s=number.replaceAll("[^+0-9]","");if(!s.matches("\\+?[0-9]+"))return "";return s.startsWith("00")?"+"+s.substring(2):s;}
    static int score(String query,Collection<String> variants){String q=key(query);if(q.replace("+","").length()<3)return 0;int result=0;for(String variant:variants){String v=key(variant);if(v.equals(q))return 2;if(v.startsWith(q))result=1;}return result;}
    private DialMatchLogic(){}
}
