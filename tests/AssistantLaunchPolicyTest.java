// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
final class AssistantLaunchPolicyTest {
    private static int count;
    private static void check(boolean value){count++;if(!value)throw new AssertionError("Assistant policy assertion "+count);}
    public static void main(String[] args){
        String[] actions=AssistantLaunchPolicy.actions();
        check(actions.length==3);
        check(actions[0].equals("android.intent.action.VOICE_ASSIST"));
        check(actions[1].equals("android.intent.action.VOICE_COMMAND"));
        check(actions[2].equals("android.intent.action.ASSIST"));
        for(int candidates=0;candidates<=5;candidates++)for(boolean preferred:new boolean[]{false,true}){
            check(!AssistantLaunchPolicy.mayTryPackage(false,candidates,preferred));
            check(AssistantLaunchPolicy.mayTryPackage(true,candidates,preferred)==(candidates<=1||preferred));
        }
        check(!AssistantLaunchPolicy.mayTryPackage(true,-1,true));
        check(AssistantLaunchPolicy.googleClassicFamily(AssistantLaunchPolicy.GOOGLE));
        check(AssistantLaunchPolicy.googleClassicFamily(AssistantLaunchPolicy.GOOGLE_ASSISTANT));
        check(!AssistantLaunchPolicy.googleClassicFamily(AssistantLaunchPolicy.GEMINI));
        check(!AssistantLaunchPolicy.googleClassicFamily(null));
        check(!AssistantLaunchPolicy.googleClassicFamily("other.assistant"));
        System.out.println("AssistantLaunchPolicyTest: "+count+" assertions passed");
    }
}
