package it.essentia.launcher;
public class UsabilityLogicTest {
 public static void main(String[] args){
  for(String c:new String[]{"IT","fr","DE","es","pl","se"})if(!UsabilityLogic.general112(c))throw new AssertionError(c);
  for(String c:new String[]{null,"","US","GB","ZZ","ita","112"})if(UsabilityLogic.general112(c))throw new AssertionError(c);
  System.out.println("UsabilityLogic PASS");
 }
}
