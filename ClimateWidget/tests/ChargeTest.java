package com.climatewidget.release;
public class ChargeTest {
 static int n;static void check(boolean ok){if(!ok)throw new AssertionError("charge check "+n);n++;}
 public static void main(String[] args){
  check("open".equals(Logic.chargeCommand(false)));check("close".equals(Logic.chargeCommand(true)));
  check(Logic.chargeDisplay(false,true));check(!Logic.chargeDisplay(true,true));check(!Logic.chargeDisplay(false,false));check(Logic.chargeDisplay(true,false));
  System.out.println("PASS "+n+" charge toggle/display checks");
 }
}
