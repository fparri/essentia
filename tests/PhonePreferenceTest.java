// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
final class PhonePreferenceTest {
    public static void main(String[] args) {
        check(PhonePreference.rank("vnd.sec.contact.SIM",true,true)<PhonePreference.rank("com.google",false,false));
        check(PhonePreference.rank(null,true,false)>PhonePreference.rank(null,false,true));
        check(PhonePreference.rank(null,true,true)>PhonePreference.rank(null,true,false));
        check(PhonePreference.rank("com.google",true,true)==PhonePreference.rank("local",true,true));
        check(PhonePreference.rank("com.android.contacts.sim",false,false)==0);
        System.out.println("PhonePreferenceTest: 5 assertions passed");
    }
    private static void check(boolean value){if(!value)throw new AssertionError();}
}
