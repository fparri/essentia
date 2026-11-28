// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.util.*;
/** Stable section keys for the displayed name, independent of Android. */
final class AlphabetLogic {
 static final String LETTERS="ABCDEFGHIJKLMNOPQRSTUVWXYZ#";
 static String section(String name){String n=ContactMatch.normalize(name);if(n.isEmpty())return "#";char c=Character.toUpperCase(n.charAt(0));return c>='A'&&c<='Z'?String.valueOf(c):"#";}
 static int rank(String name){return LETTERS.indexOf(section(name));}
 static <T> void sort(List<T> rows,java.util.function.Function<T,String> name){java.text.Collator collator=java.text.Collator.getInstance(Locale.ITALIAN);collator.setStrength(java.text.Collator.PRIMARY);rows.sort(Comparator.comparingInt((T row)->rank(name.apply(row))).thenComparing(name,collator));}
 static Map<String,Integer> positions(List<String> names){Map<String,Integer> index=new LinkedHashMap<>();int row=0;String last="";for(String name:names){String letter=section(name);if(!letter.equals(last)){index.putIfAbsent(letter,row++);last=letter;}row++;}return index;}
 private AlphabetLogic(){}
}
