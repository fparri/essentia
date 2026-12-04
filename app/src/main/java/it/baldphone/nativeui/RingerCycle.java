// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
/** Android AudioManager modes: normal (2), vibrate (1), silent (0). */
final class RingerCycle {
    private RingerCycle(){}
    static int next(int mode){return mode==2?1:mode==1?0:2;}
}
