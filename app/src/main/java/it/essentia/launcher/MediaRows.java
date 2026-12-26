// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.util.*;
import java.util.function.Function;
/** Pure row partitioning: headers do not consume image slots. */
final class MediaRows {
    static final class Row<T>{final String header;final List<T> items;Row(String h,List<T> i){header=h;items=i;}}
    static int thumbnailPixels(int requested){return Math.min(1024,Math.max(96,requested));}
    /** Aspect-preserving target dimensions, never upscale; use long products. */
    static int[] fitSize(int width,int height,int bound){
        if(width<=0||height<=0||bound<=0)throw new IllegalArgumentException("Invalid dimensions");
        int max=Math.max(width,height);
        if(max<=bound)return new int[]{width,height};
        return new int[]{Math.max(1,(int)((long)width*bound/max)),Math.max(1,(int)((long)height*bound/max))};
    }
    /** EXIF 1..8 as linear transforms; Bitmap.createBitmap translates output bounds. */
    static float[] exifMatrix(int orientation){
        switch(orientation){
            case 2:return new float[]{-1,0,0,0,1,0,0,0,1};
            case 3:return new float[]{-1,0,0,0,-1,0,0,0,1};
            case 4:return new float[]{1,0,0,0,-1,0,0,0,1};
            case 5:return new float[]{0,1,0,1,0,0,0,0,1};
            case 6:return new float[]{0,-1,0,1,0,0,0,0,1};
            case 7:return new float[]{0,-1,0,-1,0,0,0,0,1};
            case 8:return new float[]{0,1,0,-1,0,0,0,0,1};
            default:return null;
        }
    }
    static int cacheBytes(long heapBytes){return (int)Math.max(8L*1024*1024,Math.min(48L*1024*1024,heapBytes/12));}
    static <T> List<Row<T>> group(List<T> items,int columns,boolean headers,Function<T,String> day){
        if(columns<1)throw new IllegalArgumentException("columns");List<Row<T>> result=new ArrayList<>();List<T> row=null;String previous=null;
        for(T item:items){String key=headers?day.apply(item):null;if(headers&&!Objects.equals(key,previous)){result.add(new Row<>(key,Collections.emptyList()));row=null;previous=key;}if(row==null||row.size()==columns){row=new ArrayList<>();result.add(new Row<>(null,row));}row.add(item);}return result;
    }
}
