// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;
final class UsabilityLogic {
    private UsabilityLogic(){}
    // EU member states: 112 is the common emergency number. Require platform verification separately.
    static boolean general112(String country){
        return country!=null&&country.length()==2&&java.util.Arrays.asList("at","be","bg","hr","cy","cz","dk","ee","fi","fr","de","gr","hu","ie","it","lv","lt","lu","mt","nl","pl","pt","ro","sk","si","es","se").contains(country.toLowerCase(java.util.Locale.ROOT));
    }
}
