// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
final class NativeLogic {
    private NativeLogic(){}
    static final String FORECAST_QUERY="Quali sono le previsioni meteo di oggi e domani?";
    static boolean fullDialLayout(int height,float scale,float fontScale,boolean suggestions){return height>=Math.ceil((suggestions?650:530)+Math.max(0,scale*fontScale-1)*180);}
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
    static java.util.List<String> orderedKeys(String saved,String[] known){java.util.Set<String> valid=new java.util.HashSet<>(java.util.Arrays.asList(known));java.util.LinkedHashSet<String> ordered=new java.util.LinkedHashSet<>();if(saved!=null)for(String key:saved.split(","))if(valid.contains(key))ordered.add(key);return new java.util.ArrayList<>(ordered);}
    static String countLabel(String label,int count){return count<=0?label:label+" · "+(count>99?"99+":Integer.toString(count));}
    private static double channel(int v){double n=v/255.0;return n<=0.04045?n/12.92:Math.pow((n+0.055)/1.055,2.4);}
    private static double luminance(int c){return 0.2126*channel((c>>>16)&255)+0.7152*channel((c>>>8)&255)+0.0722*channel(c&255);}
    static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+0.05)/(Math.min(x,y)+0.05);}
    static boolean validDialInput(String input){return input!=null&&input.matches("\\+?[0-9*# ()-]+")&&input.matches(".*[0-9*#].*");}
    static boolean validPhone(String input){if(input==null)return false;String p=input.trim();return p.matches("\\+?[0-9 ()-]+")&&p.replaceAll("[^0-9]","").length()>=2;}
    static boolean matches(String query,String name,String number){String q=ContactMatch.normalize(query);if(q.isEmpty())return true;if(ContactMatch.normalize(name==null?"":name).contains(q))return true;String digits=q.replaceAll("[^0-9]","");return !digits.isEmpty()&&q.matches("[+0-9 ()-]+")&&number!=null&&number.replaceAll("[^0-9]","").contains(digits);}
    static int columns(int preferred,int width,float scale,float systemScale){int cols=Math.max(1,Math.min(3,preferred));if(width<340||scale>1.2f||systemScale>1.35f)return 1;if(width<400&&cols==3)return 2;return cols;}
    static int contentWidth(int screenWidth,boolean home){int limit=home?900:700;return screenWidth>limit?limit:0;}
    static String voiceFeature(String input){String q=ContactMatch.normalize(input==null?"":input);for(String prefix:new String[]{"apri ","mostra ","vai alla ","vai alle ","vai a "})if(q.startsWith(prefix)){q=q.substring(prefix.length());break;}return switch(q){case "telefono","tastierino"->"phone";case "contatti","rubrica"->"contacts";case "whatsapp","chat"->"chat";case "messaggi","sms"->"message";case "foto","galleria","album","fotografie","video"->"photo";case "fotocamera","camera"->"camera";case "notifiche","avvisi"->"notifications";case "sveglie","sveglia","orologio","timer","cronometro"->"clock";case "meteo","previsioni","previsioni meteo","previsioni meteo di oggi e domani","che tempo fara","che tempo fa domani","qual e il meteo"->"weather";case "torcia"->"torch";case "controlli","controlli rapidi","volume","luminosita"->"controls";case "internet","browser"->"web";case "mappe","mappa"->"maps";case "chiamate recenti","registro chiamate","chiamate perse"->"recent";case "home","schermata iniziale"->"home";case "aiuto","sos"->"sos";case "app","tutte le app","applicazioni"->"apps";default->null;};}
}
