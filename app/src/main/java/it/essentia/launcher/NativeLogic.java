// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
final class NativeLogic {
    private NativeLogic(){}
    // All values use the same units (px in the View, arbitrary units in unit tests).
    // Only the viewport and a session-stable budget determine the keypad size.
    static int dialKeyHeight(int viewport,int fixed,int suggestionRow,int min,int max){
        int available=Math.max(0,viewport-fixed);
        int slack=Math.max(0,available-4*min);
        int reserve=suggestionRow<=0?0:Math.min(2,slack/suggestionRow)*suggestionRow;
        return Math.max(min,Math.min(max,(available-reserve)/4));
    }
    static int controlGap(int requested){return requested<=0?0:Math.max(8,requested);}
    static final int KEY_FILL=0xffe1edf9, KEY_INK=0xff102c51, CALL_FILL=0xff216e45, CALL_INK=0xffffffff;

    static int iconOnlySize(int width,int height,int horizontalPadding,int verticalPadding,int cap){return Math.max(1,Math.min(cap,Math.min(width-horizontalPadding,height-verticalPadding)));}
    static int homeRows(int available,int rowHeight,int gap){if(available<=0||rowHeight<=0||gap<0)return 0;return (int)(available/((long)rowHeight+gap));}
    // Preserve the caller-provided order, including an optional favorites-first layout.
    static int favoriteStart(int functionCount,boolean first){return first?0:functionCount;}
    static int functionIndex(int slot,int favoriteStart,int favoriteCount){return slot<favoriteStart?slot:slot>=favoriteStart+favoriteCount?slot-favoriteCount:-1;}
    static int fittingPrefix(int available,int columns,int gap,int[] heights){
        if(available<=0||columns<=0||gap<0)return 0;
        long used=0;int rowMax=0,count=0;
        for(int i=0;i<heights.length;i++){
            if(heights[i]<=0)break;
            if(i%columns==0){if(i>0)used+=rowMax+gap;rowMax=0;}
            rowMax=Math.max(rowMax,heights[i]);
            if(used+rowMax>available)break;
            count++;
        }
        return count;
    }
    static int[] rowHeights(int available,int columns,int gap,int extraCap,int[] heights,int count){
        if(count<=0||columns<=0)return new int[0];
        int rows=(count+columns-1)/columns;int[] result=new int[rows];long used=(long)(rows-1)*gap;
        for(int i=0;i<count;i++)result[i/columns]=Math.max(result[i/columns],heights[i]);
        for(int h:result)used+=h;
        int spare=(int)Math.max(0,(long)available-used);
        int extra=Math.min(Math.max(0,extraCap),spare/rows);
        for(int i=0;i<rows;i++)result[i]+=extra;
        return result;
    }
    static String overflowLabel(boolean missed,boolean notifications){return missed||notifications?"Altre funzioni · Avvisi":"Altre funzioni";}
    static boolean nonRinging(String mode){return !"Suoneria attiva".equals(mode);}
    static String compactRinger(String mode){return nonRinging(mode)?mode:"Suoneria";}
    static int reliableMissed(int logCount,int noticeCount){return logCount>=0?logCount:Math.max(0,noticeCount);}
    static long chargeMinutes(long ms){return ms<=0?0:1+(ms-1)/60000;}
    static java.util.LinkedHashSet<String> preferredKeys(java.util.Collection<String> available,String saved){java.util.List<String> sorted=new java.util.ArrayList<>(available);java.util.Collections.sort(sorted);java.util.LinkedHashSet<String> result=new java.util.LinkedHashSet<>(orderedKeys(saved,sorted.toArray(new String[0])));result.addAll(sorted);return result;}
    static java.util.List<String> orderedKeys(String saved,String[] known){java.util.Set<String> valid=new java.util.HashSet<>(java.util.Arrays.asList(known));java.util.LinkedHashSet<String> ordered=new java.util.LinkedHashSet<>();if(saved!=null)for(String key:saved.split(","))if(valid.contains(key))ordered.add(key);return new java.util.ArrayList<>(ordered);}
    static String countLabel(String label,int count){return count<=0?label:label+" · "+(count>99?"99+":Integer.toString(count));}
    private static double channel(int v){double n=v/255.0;return n<=0.04045?n/12.92:Math.pow((n+0.055)/1.055,2.4);}
    private static double luminance(int c){return 0.2126*channel((c>>>16)&255)+0.7152*channel((c>>>8)&255)+0.0722*channel(c&255);}
    static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+0.05)/(Math.min(x,y)+0.05);}
    static boolean validDialInput(String input){return input!=null&&input.matches("\\+?[0-9*# ()-]+")&&input.matches(".*[0-9*#].*");}
    static boolean validPhone(String input){if(input==null)return false;String p=input.trim();return p.matches("\\+?[0-9 ()-]+")&&p.replaceAll("[^0-9]","").length()>=2;}
    static final class ContactQuery {
        private final String text, digits;
        ContactQuery(String query) {
            text = ContactMatch.normalize(query);
            digits = text.matches("[+0-9 ()-]+") ? phoneDigits(text) : "";
        }
        boolean matches(String normalizedName, String numberDigits) {
            return text.isEmpty() || normalizedName.contains(text)
                    || (!digits.isEmpty() && numberDigits.contains(digits));
        }
    }
    static String phoneDigits(String number) { return number == null ? "" : number.replaceAll("[^0-9]", ""); }
    static boolean matches(String query,String name,String number) {
        return new ContactQuery(query).matches(ContactMatch.normalize(name), phoneDigits(number));
    }
    static int adaptiveColumns(int preferred,int width,int minimumCell){
        int count=columns(preferred,width);
        int minimum=Math.max(48,minimumCell);
        while(count>1&&width<count*minimum+(count-1)*8)count--;
        return count;
    }
    static int columns(int preferred,int width){int cols=Math.max(1,Math.min(3,preferred));while(cols>1&&width<cols*48+(cols-1)*8)cols--;return cols;}
    static int batteryColor(int percent){return percent<=20?0xffFF8585:percent<50?0xffFFD166:0xff91F0A6;}
    static int contentWidth(int screenWidth,boolean home){int limit=home?900:700;return screenWidth>limit?limit:0;}
}
