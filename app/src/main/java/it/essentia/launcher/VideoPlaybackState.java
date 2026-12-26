// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

/** UI-thread playback intent, independent of asynchronous player readiness. */
final class VideoPlaybackState {
    private long epoch;
    private boolean opened, prepared, requested, completed;
    long open(){opened=true;prepared=false;completed=false;return ++epoch;}
    boolean current(long token){return opened&&epoch==token;}
    boolean prepared(long token){if(!current(token))return false;prepared=true;return true;}
    boolean toggle(){requested=!requested;if(requested)completed=false;return requested;}
    boolean opened(){return opened;}
    boolean ready(){return prepared;}
    boolean requested(){return requested;}
    boolean finished(){return completed;}
    void completed(long token){if(current(token)){requested=false;completed=true;}}
    void suspend(){epoch++;opened=false;prepared=false;requested=false;completed=false;}
}
