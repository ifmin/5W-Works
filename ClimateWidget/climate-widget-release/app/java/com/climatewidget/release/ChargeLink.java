package com.climatewidget.release;
import hmgapi.client.HmgApi;
import android.os.SystemClock;
import java.util.Map;
/** Command-only toggle. No door-state query, automatic retry or lock changes. */
final class ChargeLink {
 interface Gate { boolean allowed(); }
 static boolean send(boolean close, Gate gate){
  try {
   if(!gate.allowed())return false;
   long at=SystemClock.elapsedRealtime();
   Map<String,String> s=HmgApi.connect().timeout(1000).vehicle("gear.park","speed","hv.ready");
   double speed=Double.parseDouble(s.get("speed"));
   if(SystemClock.elapsedRealtime()-at>1200||!Logic.canOpenCharge(Logic.parse(s.get("hv.ready"),1),Logic.parse(s.get("gear.park"),1),speed)||!gate.allowed())return false;
   HmgApi.connect().timeout(1800).command("charge_door",Logic.chargeCommand(close));
   return true;
  }catch(Exception e){return false;}
 }
}
