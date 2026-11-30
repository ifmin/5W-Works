package com.climatewidget.release;
import hmgapi.client.HmgApi;
public class ChargeLinkTest {
 static int n;static void check(boolean ok){if(!ok)throw new AssertionError("link check "+n);n++;}
 public static void main(String[] args){
  HmgApi.values.put("gear.park","1");HmgApi.values.put("speed","0");HmgApi.values.put("hv.ready","1");
  check(ChargeLink.send(false,()->true));check("charge_door:open".equals(HmgApi.last));
  check(ChargeLink.send(true,()->true));check("charge_door:close".equals(HmgApi.last));check(HmgApi.commands==2);
  ChargeLink.send(true,()->false);check(HmgApi.commands==2);
  final int[] calls={0};ChargeLink.send(true,()->++calls[0]==1);check(HmgApi.commands==2);
  HmgApi.values.put("gear.park","0");ChargeLink.send(true,()->true);check(HmgApi.commands==2);HmgApi.values.put("gear.park","1");
  HmgApi.values.put("speed","NaN");ChargeLink.send(false,()->true);check(HmgApi.commands==2);HmgApi.values.put("speed","0");
  HmgApi.values.remove("hv.ready");ChargeLink.send(true,()->true);check(HmgApi.commands==2);HmgApi.values.put("hv.ready","1");
  HmgApi.slow=true;ChargeLink.send(true,()->true);check(HmgApi.commands==2);HmgApi.slow=false;
  HmgApi.fail=true;check(!ChargeLink.send(true,()->true));check(HmgApi.commands==3);
  System.out.println("PASS "+n+" fake API command checks (not vehicle)");
 }
}
