// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
/** A MediaStore row ID alone is not a stable deletion identity. */
final class TrashIdentity {
    static String record(String uri,long added,long generation){if(uri==null||uri.isEmpty()||uri.indexOf('\n')>=0||added<0||generation<0)throw new IllegalArgumentException("Media identity");return uri+"\n"+added+"\n"+generation;}
    static String uri(String record){int split=record.indexOf('\n');return split<0?record:record.substring(0,split);}
    static boolean matches(String record,String uri,long added,long generation){return record.equals(record(uri,added,generation));}
    private TrashIdentity(){}
}
