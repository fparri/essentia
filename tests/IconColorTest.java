// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.util.Arrays;
import java.util.Random;
final class IconColorTest {
    private static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    public static void main(String[] args){
        int[] pixels=new int[1024];check(IconColor.choose(pixels)==IconColor.FALLBACK,"transparent fallback");
        for(int p:IconColor.MANUAL)check(IconColor.valid(p),"manual palette contrast");
        for(int p:new int[]{0xff000000,0xffffffff,0xff25d366,0xffff0000,0xff229ed9,0xffff9400,0xff777777,0xff001122}){
            Arrays.fill(pixels,p);int bg=IconColor.choose(pixels);check(IconColor.valid(bg),"7:1 text");check(NativeLogic.contrast(p,bg)>=3,"solid icon contrast");check(IconColor.choose(pixels)==bg,"deterministic");check(IconColor.valid(IconColor.darken(p)),"legacy palette contrast");
        }
        Arrays.fill(pixels,0xffffffff);Arrays.fill(pixels,0,320,0xffff0000);check(IconColor.valid(IconColor.choose(pixels)),"white background and red symbol");
        Random rng=new Random(23);for(int i=0;i<100;i++){for(int j=0;j<pixels.length;j++)pixels[j]=rng.nextInt();int bg=IconColor.choose(pixels);check(IconColor.valid(bg),"random palette text contrast");}
        check(!IconColor.valid(0x00112233),"reject transparent backup color");check(!IconColor.valid(0xff777777),"reject weak backup contrast");
        System.out.println("IconColorTest: fallback, solid icons, deterministic colors, manual palette and 100 randomized samples passed");
    }
}
