// SPDX-License-Identifier: Apache-2.0
package it.baldphone.nativeui;
import java.util.*;
final class DialGalleryTest {
    private static int count;
    private static void check(boolean value){count++;if(!value)throw new AssertionError("Check "+count);}
    public static void main(String[] args){
        List<String> variants=Arrays.asList("+393331234567","3331234567");
        check(DialMatchLogic.score("33",variants)==0);
        check(DialMatchLogic.score("333",variants)==1);
        check(DialMatchLogic.score("333 123",variants)==1);
        check(DialMatchLogic.score("333 1234567",variants)==2);
        check(DialMatchLogic.score("0039 333 1234567",variants)==2);
        check(DialMatchLogic.score("+39 333",variants)==1);
        check(DialMatchLogic.score("1234567",variants)==0);
        check(DialMatchLogic.score("*333#",variants)==0);
        check(DialMatchLogic.score("333,123",variants)==0);
        check(DialMatchLogic.score("33312345678",variants)==0);
        check(DialMatchLogic.score(null,variants)==0);
        check(DialMatchLogic.score("++333",variants)==0);
        check(DialMatchLogic.score("333",Arrays.asList("333","3331234567"))==2);
        check(DialMatchLogic.score("333",Arrays.asList("3471234567"))==0);
        check(DialMatchLogic.key("+39 (333) 123-4567").equals("+393331234567"));
        check(NativeLogic.fullDialLayout(720,1,1,true));
        check(NativeLogic.fullDialLayout(580,1,1,false));
        check(!NativeLogic.fullDialLayout(580,1,1,true));
        check(!NativeLogic.fullDialLayout(720,1.3f,1.5f,true));
        String uri="content://media/external_primary/images/media/123";
        String id=TrashIdentity.record(uri,100,200);
        check(TrashIdentity.uri(id).equals(uri));
        check(TrashIdentity.matches(id,uri,100,200));
        check(!TrashIdentity.matches(id,uri,100,201));
        check(!TrashIdentity.matches(id,uri,101,200));
        check(!TrashIdentity.matches(id,uri+"4",100,200));
        check(!TrashIdentity.matches(uri,uri,100,200));
        System.out.println(count+" dial and gallery identity assertions passed");
    }
}
