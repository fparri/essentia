// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.net.URI;
import java.util.*;
/** Independent helpers for bounded pages, safe external shortcuts and edge protection. */
final class BigLogic {
    private BigLogic(){}
    static List<Integer> pageStarts(int height,int columns,int gap,int[] heights){
        List<Integer> starts=new ArrayList<>();int offset=0;
        while(offset<heights.length){starts.add(offset);int count=NativeLogic.fittingPrefix(height,columns,gap,Arrays.copyOfRange(heights,offset,heights.length));if(count==0)count=1;offset+=count;}
        return starts;
    }
    static int pageIndex(int requested,int count){return Math.max(0,Math.min(requested,Math.max(0,count-1)));}
    static int pageStep(int first,int visible,int total,int direction){return Math.max(0,Math.min(Math.max(0,total-1),first+Integer.signum(direction)*Math.max(1,visible)));}
    static boolean edge(float x,float y,float width,float height,float margin){return margin>0&&width>2*margin&&height>2*margin&&(x<margin||x>=width-margin||y<margin||y>=height-margin);}
    static String webUrl(String input){try{String s=input==null?"":input.trim();if(!s.contains("://"))s="https://"+s;URI uri=new URI(s);if(!("https".equalsIgnoreCase(uri.getScheme())||"http".equalsIgnoreCase(uri.getScheme()))||uri.getHost()==null||uri.getUserInfo()!=null)return null;return uri.toASCIIString();}catch(Exception e){return null;}}
    static String dialDigits(String value){return value==null?"":value.replaceAll("[^0-9+*#]","");}
    static int cursorAfterDigits(String formatted,int digits){if(digits<=0)return 0;int count=0;for(int i=0;i<formatted.length();i++)if("0123456789+*#".indexOf(formatted.charAt(i))>=0&&++count>=digits)return i+1;return formatted.length();}
}
