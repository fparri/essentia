// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
/** Small deterministic sRGB palette selector. No Android or external dependencies. */
final class IconColor {
    static final int FALLBACK=0xff24476b;
    static final int[] MANUAL={0xff24476b,0xff174b32,0xff70242b,0xff49306d,0xff72410f,0xff14546a,0xff333942,0xff70264e};
    static int text(int bg){return NativeLogic.contrast(bg,0xffffffff)>=NativeLogic.contrast(bg,0xff000000)?0xffffffff:0xff000000;}
    static boolean valid(int bg){return (bg>>>24)==255&&NativeLogic.contrast(bg,text(bg))>=7;}
    private static int mix(int color,int target,double amount){int r=(int)Math.round(((color>>16)&255)*(1-amount)+target*amount),g=(int)Math.round(((color>>8)&255)*(1-amount)+target*amount),b=(int)Math.round((color&255)*(1-amount)+target*amount);return 0xff000000|r<<16|g<<8|b;}
    static int darken(int color){for(int i=0;i<=10;i++){int c=mix(color,0,i/10.0);if(NativeLogic.contrast(c,0xffffffff)>=7)return c;}return 0xff000000;}
    static int choose(int[] pixels){
        int[] counts=new int[64],r=new int[64],g=new int[64],b=new int[64];int visible=0;
        for(int p:pixels){if((p>>>24)<160)continue;visible++;int x=(p>>16)&255,y=(p>>8)&255,z=p&255;int max=Math.max(x,Math.max(y,z)),min=Math.min(x,Math.min(y,z));if(max-min<32||max<45)continue;int i=(x>>6)*16+(y>>6)*4+(z>>6);counts[i]++;r[i]+=x;g[i]+=y;b[i]+=z;}
        if(visible==0)return FALLBACK;int best=0;for(int i=1;i<64;i++)if(counts[i]>counts[best])best=i;
        int hue=counts[best]*20>=visible?0xff000000|(r[best]/counts[best])<<16|(g[best]/counts[best])<<8|b[best]/counts[best]:0xff777777;
        int result=FALLBACK;double bestScore=-1;
        int[] bases={hue,0xff777777};
        for(int j=0;j<bases.length;j++)for(int target:new int[]{0,255})for(int step=4;step<=10;step++){
            int candidate=mix(bases[j],target,step/10.0);if(!valid(candidate))continue;
            int contrast=0;for(int p:pixels)if((p>>>24)>=160&&NativeLogic.contrast(p,candidate)>=3)contrast++;
            double score=(double)contrast/visible+(j==0?.09:0)-step*.003;
            if(score>bestScore){bestScore=score;result=candidate;}
        }
        return result;
    }
}
