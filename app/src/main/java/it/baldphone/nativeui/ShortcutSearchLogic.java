// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
/** Search normalized indexed names; all typed words must occur, in any order. */
final class ShortcutSearchLogic {static boolean matches(String index,String query){if(query==null||query.trim().isEmpty())return true;for(String token:query.trim().split("\\s+"))if(!index.contains(token))return false;return true;}}
