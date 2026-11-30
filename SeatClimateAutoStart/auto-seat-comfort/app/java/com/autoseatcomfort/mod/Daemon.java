package com.autoseatcomfort.mod;
import hmgapi.client.HmgApi;import org.json.JSONObject;import java.util.Map;import android.os.SystemClock;import java.io.*;
public final class Daemon {
 static void log(String s){System.out.println("[auto-seat-comfort] "+s);}
 static void seat(HmgApi a,String target,int v)throws Exception{a.command(v<0?"seat_vent":"seat_heat",target,Profiles.level(v));}
 static Journal journal;
 static void publish(HmgApi a,String s){log("STATE|"+s);journal.record("STATE "+s);}
 public static void main(String[] args){journal=new Journal();journal.record("SERVICE START");OccupantSignalProbe probe=new OccupantSignalProbe();int previous=0,stable=0,last=0,revision=-1,selected=-1,applied=0,empty=0,minutes=1;long start=0;boolean pending=false,sessionSeen=false;String result="waiting";
 while(true){try{Thread.sleep(3000);int ign=probe.readIgnStatusFast(),sleep=probe.readMobisSleepingFast();int mode=ign==1&&sleep==0?1:0;
 HmgApi a=HmgApi.connect().timeout(3000);JSONObject j=a.settings();boolean diag=j.optBoolean("diagnostics",false);boolean wasDiag=journal.enabled;journal.enabled=diag;if(diag&&!wasDiag)journal.record("DIAG_START normal ignition seat control");
 journal.request(a,j);log("JOURNAL|"+journal.size()+"|"+journal.ack+"|"+journal.message+" / DIAG "+(diag?"ON":"OFF"));
 if(mode==last)stable++;else{last=mode;stable=1;}
 if(mode==0){previous=0;sessionSeen=false;selected=-1;pending=false;log("STATE|0|unknown|unknown|-1|0|waiting");continue;}
 if(stable<2)continue;
 Map<String,String> m=a.vehicle("hv.ready","gear.park","seat_heat.passenger","seat_vent.passenger","seat_heat.driver","seat_vent.driver","wheel_heat");journal.record("VEHICLE "+m);if(!"1".equals(m.get("hv.ready")))continue;
 int rev=j.optInt("revision",0);if(!sessionSeen){sessionSeen=true;selected=Profiles.index(j);previous=0;}if(!j.optBoolean("enabled",true)||selected<0||!Profiles.on(j,Profiles.group(selected))){pending=false;previous=mode;result="disabled/no profile";}else if(mode!=previous){previous=mode;revision=rev;pending=false;int i=selected;int d=Profiles.seat(j,i,"d"),p=Profiles.seat(j,i,"p");minutes=Profiles.minutes(j,i);result="applied";journal.record("APPLY profile="+i+" driver="+d+" passenger="+p+" wheel="+Profiles.flag(j,i,"wheel"));try{seat(a,"driver",d);}catch(Exception e){result="driver error";log(result+e);journal.record(result+e);}try{seat(a,"passenger",p);applied=p;pending=minutes>0&&p!=0;}catch(Exception e){result="passenger error";log(result+e);journal.record(result+e);}try{a.command("wheel_heat",Profiles.flag(j,i,"wheel")?"on":"off");}catch(Exception e){result="wheel error";log(result+e);journal.record(result+e);}start=SystemClock.elapsedRealtime();empty=0;}
 OccupantSignalProbe.PassengerPresence p=probe.readPassengerPresence();boolean vacant=!p.occupied&&(p.hscanOccupancy==1||p.sysClassStatus==1);long remaining=0;
 if(pending){long elapsed=SystemClock.elapsedRealtime()-start;remaining=Math.max(0,minutes*60-(elapsed/1000));if(p.occupied){pending=false;result="occupied";}else if(elapsed>=6000&&!(Integer.toString(Math.max(0,applied)).equals(m.get("seat_heat.passenger"))&&Integer.toString(Math.max(0,-applied)).equals(m.get("seat_vent.passenger")))){pending=false;result="manual/change";}else{empty=vacant?empty+1:0;if(elapsed>=minutes*60000L&&empty>=3){pending=false;seat(a,"passenger",0);result="auto off";}}}
 publish(a,mode+"|"+(p.occupied?"occupied":vacant?"empty":"unknown")+"|"+p.encode()+"|"+p.asstBelt+"|"+(pending?remaining:0)+"|"+result);
 }catch(Throwable e){journal.record("ERROR "+e);log("STATE|0|unknown|unknown|-1|0|error "+e.toString().replace('\n',' '));}}
 }
}
