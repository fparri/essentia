// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.time.*;
import java.util.function.BiFunction;
public final class NativeRefinementTest {
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
    public static void main(String[] args){
        check(PhoneIdentity.region("it","IT").equals("IT"),"matching country");
        check(PhoneIdentity.region("it","fr").isEmpty(),"roaming ambiguity");
        check(PhoneIdentity.region("","fr").equals("FR"),"network fallback");
        check(PhoneIdentity.region(null,"unknown").isEmpty(),"no region");
        BiFunction<String,String,String> fake=(n,c)->n.equals("3331234567")&&c.equals("IT")||n.equals("00393331234567")&&c.equals("IT")||n.equals("+393331234567")?"+393331234567":null;
        check("+393331234567".equals(PhoneIdentity.international("333 123-4567","IT",fake)),"national format adapter");
        check("+393331234567".equals(PhoneIdentity.international("0039 333 1234567","IT",fake)),"international dial prefix adapter");
        check("+393331234567".equals(PhoneIdentity.international("+39 333 1234567","",fake)),"explicit country");
        check(PhoneIdentity.international("3331234567","",fake)==null,"no country guessing");
        check(PhoneIdentity.international("*123#","IT",fake)==null,"service code");
        check(PhoneIdentity.international("3331234567,1","IT",fake)==null,"post-dial preserved");
        check(PhoneIdentity.localKey("333 1234567,1").equals("333 1234567,1"),"postdial fallback");
        check(PhoneIdentity.international("3331234567","IT",(n,c)->"+12bad")==null,"reject invalid formatter result");
        check(PhoneIdentity.localKey("+39 (333) 1234567").equals("+393331234567"),"format fallback");
        check(PhoneIdentity.localKey("٣٣٣ ١٢٣٤٥٦٧").equals("3331234567"),"international decimal digits and spaces");
        ZoneId zone=ZoneId.of("Europe/Rome");long first=Instant.parse("2026-03-29T01:10:00Z").toEpochMilli(),second=Instant.parse("2026-03-29T00:30:00Z").toEpochMilli(),prior=Instant.parse("2026-03-28T22:59:00Z").toEpochMilli();
        check(CallGrouping.same("a","a",3,3,first,second,zone,true,true),"same day across DST");
        check(!CallGrouping.same("a","a",3,3,first,prior,zone,true,true),"midnight");
        check(!CallGrouping.same("a","b",3,3,first,second,zone,true,true),"distinct number");
        check(!CallGrouping.same("a","a",1,3,first,second,zone,true,true),"distinct direction");
        check(!CallGrouping.same("a","a",3,3,first,second,zone,false,true),"restricted number");
        check(!CallGrouping.same("a","a",3,3,first,second,zone,true,false),"different SIM/account");
        check(!CallGrouping.same("","",3,3,first,second,zone,true,true),"empty key");
        System.out.println("Native refinement logic OK (phone policy and group boundaries)");
    }
}
