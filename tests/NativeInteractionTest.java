// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

final class NativeInteractionTest {
    private static int checks;
    private static void check(boolean value) {
        checks++;
        if(!value)throw new AssertionError("interaction check "+checks);
    }
    public static void main(String[] args) {
        check(NativeLogic.controlGap(0)==0);
        check(NativeLogic.controlGap(-1)==0);
        check(NativeLogic.controlGap(4)==8);
        check(NativeLogic.controlGap(6)==8);
        check(NativeLogic.controlGap(8)==8);
        check(NativeLogic.controlGap(12)==12);
        check(NativeLogic.dialKeyHeight(0,200,72,56,100)==56);
        check(NativeLogic.dialKeyHeight(200,280,72,56,100)==56);
        check(NativeLogic.dialKeyHeight(1200,240,72,56,100)==100);
        check(NativeLogic.dialKeyHeight(464,240,72,56,100)==56);
        check(NativeLogic.dialKeyHeight(536,240,72,56,100)==56);
        check(NativeLogic.dialKeyHeight(608,240,72,56,100)==56);
        check(NativeLogic.dialKeyHeight(720,240,0,56,100)==100);
        for(int viewport=240;viewport<=1300;viewport+=13){
            for(int reserve:new int[]{0,72,144}){
                int actual=NativeLogic.dialKeyHeight(viewport,240,reserve,56,100);
                check(actual>=56&&actual<=100);
                if(viewport>=464)check(4*actual<=viewport-240);
            }
        }
        check(NativeLogic.contrast(NativeLogic.KEY_FILL,NativeLogic.KEY_INK)>=4.5);
        check(NativeLogic.contrast(NativeLogic.CALL_FILL,NativeLogic.CALL_INK)>=4.5);
        check(NativeLogic.validPhone("+39 333 1234567"));
        check(!NativeLogic.validPhone("*123#"));
        check(!NativeLogic.validPhone("+"));
        check(!NativeLogic.validPhone("123;456"));
        check(NativeLogic.validDialInput("*123#")); // service codes still dialable, not saved
        System.out.println("NativeInteractionTest PASS ("+checks+" assertions)");
    }
}
