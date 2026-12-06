// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.util.Locale;
import java.util.function.BiFunction;
/** Never guess an international prefix from UI language or strip dial extensions/service codes. */
final class PhoneIdentity {
    private PhoneIdentity(){}
    /** A single read uses a stable region and a small, short-lived cache. */
    static final class Normalizer {
        private final String region;
        private final BiFunction<String,String,String> formatter;
        private final java.util.LinkedHashMap<String,String> cache=new java.util.LinkedHashMap<>(64,.75f,true){
            @Override protected boolean removeEldestEntry(java.util.Map.Entry<String,String> entry){return size()>256;}
        };
        Normalizer(String region,BiFunction<String,String,String> formatter){this.region=region;this.formatter=formatter;}
        String key(String number){
            String raw=localKey(number);
            String cached=cache.get(raw);
            if(cached!=null)return cached;
            String canonical=international(raw,region,formatter);
            String value=canonical!=null?canonical:raw;
            cache.put(raw,value);
            return value;
        }
    }
    static String region(String sim,String network){String s=iso(sim),n=iso(network);return !s.isEmpty()&&!n.isEmpty()&&!s.equals(n)?"":!s.isEmpty()?s:n;}
    private static String iso(String s){return s!=null&&s.matches("[A-Za-z]{2}")?s.toUpperCase(Locale.ROOT):"";}
    static String localKey(String number){if(number==null)return "";String raw=number.trim();StringBuilder out=new StringBuilder();boolean digit=false;for(int i=0;i<raw.length();){int cp=raw.codePointAt(i);i+=Character.charCount(cp);int d=Character.digit(cp,10);if(d>=0){out.append((char)('0'+d));digit=true;}else if(cp=='+'&&out.length()==0)out.append('+');else if(!(Character.isWhitespace(cp)||Character.isSpaceChar(cp)||cp=='('||cp==')'||cp=='.'||cp=='-'))return raw;}return digit?out.toString():raw;}
    static String international(String number,String region,BiFunction<String,String,String> formatter){String clean=localKey(number);if(!clean.matches("\\+?[0-9]+"))return null;if(!clean.startsWith("+")&&region.isEmpty())return null;try{String result=formatter.apply(clean,region.isEmpty()?"ZZ":region);return result!=null&&result.matches("\\+[1-9][0-9]{1,14}")?result:null;}catch(RuntimeException e){return null;}}
}
