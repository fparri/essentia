// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
/** Android AudioManager modes: normal (2), vibrate (1), silent (0). */
final class RingerCycle {
    private RingerCycle(){}
    static int next(int mode,boolean hasVibrator){
        return mode==2?(hasVibrator?1:0):mode==1?0:2;
    }
    /** A possible explicit recovery choice, not a guarantee that Android allows it. */
    static int alternative(int actual,int requested,boolean hasVibrator){
        if(actual!=2&&requested!=2)return 2;
        if(hasVibrator&&actual!=1&&requested!=1)return 1;
        return -1;
    }
}
