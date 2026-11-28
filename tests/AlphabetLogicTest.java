package it.baldphone.nativeui;
import java.util.*;
public class AlphabetLogicTest {
 static int count;static void eq(Object a,Object b){count++;if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
 eq(AlphabetLogic.section(" Èlia"),"E");eq(AlphabetLogic.section("Àngela"),"A");eq(AlphabetLogic.section("Ömer"),"O");eq(AlphabetLogic.section("ñino"),"N");eq(AlphabetLogic.section("ùgo"),"U");eq(AlphabetLogic.section(""),"#");eq(AlphabetLogic.section(null),"#");eq(AlphabetLogic.section("123"),"#");eq(AlphabetLogic.section("!Mario"),"#");eq(AlphabetLogic.section("李"),"#");
 for(char c='A';c<='Z';c++)eq(AlphabetLogic.section(String.valueOf(Character.toLowerCase(c))),String.valueOf(c));
 List<String> names=new ArrayList<>(Arrays.asList("Zeno","Èlia","Anna","!abc","Àngela","Mario","Bruno","123","Elena"));AlphabetLogic.sort(names,x->x);eq(names,Arrays.asList("Àngela","Anna","Bruno","Elena","Èlia","Mario","Zeno","!abc","123"));Map<String,Integer> positions=AlphabetLogic.positions(names);eq(positions.get("A"),0);eq(positions.get("B"),3);eq(positions.get("E"),5);eq(positions.get("M"),8);eq(positions.get("Z"),10);eq(positions.get("#"),12);eq(positions.get("C"),null);
 List<String> large=new ArrayList<>();for(int i=0;i<250;i++)large.add("Anna "+i);large.add("Zeno");AlphabetLogic.sort(large,x->x);eq(AlphabetLogic.positions(large).get("Z"),251);eq(AlphabetLogic.positions(Collections.emptyList()).size(),0);
 System.out.println("AlphabetLogic OK: "+count+" assertions");}
}
