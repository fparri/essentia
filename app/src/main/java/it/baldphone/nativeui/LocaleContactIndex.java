// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.icu.text.AlphabeticIndex;
import java.util.*;
/** Android ICU supplies the locale's alphabet and collation. Unknown initials share #. */
final class LocaleContactIndex {
 private final AlphabeticIndex.ImmutableIndex<Object> index;
 private final android.icu.text.Collator collator;
 LocaleContactIndex(Locale locale){index=new AlphabeticIndex<Object>(locale).addLabels(Locale.ENGLISH).buildImmutableIndex();collator=android.icu.text.Collator.getInstance(locale);collator.setStrength(android.icu.text.Collator.PRIMARY);}
 private int bucket(String name){String n=name==null?"":name.trim();if(n.isEmpty()||!Character.isLetter(n.codePointAt(0)))return index.getBucketCount();int b=index.getBucketIndex(n);AlphabeticIndex.Bucket<Object> item=index.getBucket(b);return item!=null&&item.getLabelType()==AlphabeticIndex.Bucket.LabelType.NORMAL?b:index.getBucketCount();}
 String section(String name){int b=bucket(name);return b==index.getBucketCount()?"#":index.getBucket(b).getLabel();}
 List<String> labels(){LinkedHashSet<String> result=new LinkedHashSet<>();for(int i=0;i<index.getBucketCount();i++){AlphabeticIndex.Bucket<Object> b=index.getBucket(i);if(b.getLabelType()==AlphabeticIndex.Bucket.LabelType.NORMAL)result.add(b.getLabel());}result.add("#");return new ArrayList<>(result);}
 <T> void sort(List<T> rows,java.util.function.Function<T,String> name){rows.sort(Comparator.comparingInt((T r)->bucket(name.apply(r))).thenComparing(r->Objects.toString(name.apply(r),""),collator));}
}
