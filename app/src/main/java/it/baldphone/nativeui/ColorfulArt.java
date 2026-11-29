// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
/** Original layered vector artwork and stable function palettes. */
final class ColorfulArt {
    private static final int[] BASE={R.drawable.ic_phone,R.drawable.ic_contacts,R.drawable.ic_chat,R.drawable.ic_message,R.drawable.ic_camera,R.drawable.ic_photo,R.drawable.ic_notification,R.drawable.ic_recent,R.drawable.ic_forecast,R.drawable.ic_voice,R.drawable.ic_clock,R.drawable.ic_torch,R.drawable.ic_settings,R.drawable.ic_apps,R.drawable.ic_web,R.drawable.ic_pin,R.drawable.ic_star,R.drawable.ic_delete,R.drawable.ic_sound,R.drawable.ic_shield};
    private static final int[] ART={R.drawable.art_phone,R.drawable.art_contacts,R.drawable.art_chat,R.drawable.art_message,R.drawable.art_camera,R.drawable.art_photo,R.drawable.art_notification,R.drawable.art_recent,R.drawable.art_forecast,R.drawable.art_voice,R.drawable.art_clock,R.drawable.art_torch,R.drawable.art_settings,R.drawable.art_apps,R.drawable.art_web,R.drawable.art_pin,R.drawable.art_star,R.drawable.art_delete,R.drawable.art_sound,R.drawable.art_shield};
    private static final int[][] COLORS={{0xff18773C,0xff075323},{0xffA75A08,0xff743508},{0xff14784D,0xff07583B},{0xff1266AF,0xff124780},{0xff535DC5,0xff343A8B},{0xff08749E,0xff075276},{0xffA82B66,0xff741C4C},{0xff7343B8,0xff48277D},{0xff295E9B,0xff163F72},{0xff6846B7,0xff452981},{0xffA75A08,0xff743508},{0xffA75A08,0xff743508},{0xff295E9B,0xff163F72},{0xff295E9B,0xff163F72},{0xff1266AF,0xff124780},{0xff08749E,0xff075276},{0xffA75A08,0xff743508},{0xffAB292F,0xff751A24},{0xff295E9B,0xff163F72},{0xff295E9B,0xff163F72}};
    static Drawable icon(MainActivity a,int id,int fallback){for(int i=0;i<BASE.length;i++)if(BASE[i]==id&&!a.highContrast()&&!a.classicIcons())return new OpticalDrawable(a.getDrawable(ART[i]).mutate(),ART[i]);Drawable d=a.getDrawable(id).mutate();d.setTint(fallback);return new OpticalDrawable(d,id);}
    static Drawable command(MainActivity a,int id,int tint){Drawable d=a.getDrawable(id).mutate();d.setTint(tint);return new OpticalDrawable(d,id);}
    static int[] colors(int id){for(int i=0;i<BASE.length;i++)if(BASE[i]==id)return COLORS[i].clone();return new int[]{0xff295E9B,0xff163F72};}
}
