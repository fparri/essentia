// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.time.*;
/** Day boundaries use the device timezone, including DST. */
final class CallGrouping {
    private CallGrouping(){}
    static boolean atOrBefore(long date,long id,long anchorDate,long anchorId){
        return date<anchorDate||(date==anchorDate&&id<=anchorId);
    }
    static LocalDate day(long ms,ZoneId zone){return Instant.ofEpochMilli(ms).atZone(zone).toLocalDate();}
    static boolean same(String a,String b,int ta,int tb,long da,long db,ZoneId zone,boolean callable,boolean sameAccount){return callable&&sameAccount&&!a.isEmpty()&&a.equals(b)&&ta==tb&&day(da,zone).equals(day(db,zone));}
}
