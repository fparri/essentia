// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
import java.util.*;
public final class NativeStreamliningTest {
 public static void main(String[] args){
  long[] inputs={-1,0,1,59999,60000,60001,3600000,Long.MAX_VALUE};
  long[] expected={0,0,1,1,1,2,60,153722867280913L};
  for(int i=0;i<inputs.length;i++)if(NativeLogic.chargeMinutes(inputs[i])!=expected[i])throw new AssertionError("charge "+inputs[i]);
  List<String> keys=Arrays.asList("app:b","app:a","site:c");
  List<String> expectedOrder=Arrays.asList("site:c","app:b","app:a");
  for(int i=0;i<100;i++){Collections.shuffle(keys,new Random(i));if(!new ArrayList<>(NativeLogic.preferredKeys(keys,"site:c,missing,app:b,site:c")).equals(expectedOrder))throw new AssertionError("order");}
  System.out.println("NativeStreamliningTest: 108 assertions passed");
 }
}
