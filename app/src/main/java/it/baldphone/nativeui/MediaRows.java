// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.util.*;
import java.util.function.Function;
/** Pure row partitioning: headers do not consume image slots. */
final class MediaRows {
    static final class Row<T>{final String header;final List<T> items;Row(String h,List<T> i){header=h;items=i;}}
    static int thumbnailPixels(int requested){return Math.min(1024,Math.max(96,requested));}
    static int cacheBytes(long heapBytes){return (int)Math.max(8L*1024*1024,Math.min(48L*1024*1024,heapBytes/12));}
    static <T> List<Row<T>> group(List<T> items,int columns,boolean headers,Function<T,String> day){
        if(columns<1)throw new IllegalArgumentException("columns");List<Row<T>> result=new ArrayList<>();List<T> row=null;String previous=null;
        for(T item:items){String key=headers?day.apply(item):null;if(headers&&!Objects.equals(key,previous)){result.add(new Row<>(key,Collections.emptyList()));row=null;previous=key;}if(row==null||row.size()==columns){row=new ArrayList<>();result.add(new Row<>(null,row));}row.add(item);}return result;
    }
}
