package com.climatewidget.release;
import android.content.Context;
import android.os.SystemClock;
import hmgapi.client.HmgApi;
import java.util.Map;
final class VehicleState {
 int park=-1; double speed=-1; int ready=-1,dh=-1,dv=-1,ph=-1,pv=-1,wheel=-1; long at; VehicleClimate.State datc=new VehicleClimate.State();
 static VehicleState read(Context c){VehicleState s=new VehicleState();s.at=SystemClock.elapsedRealtime();try{Map<String,String> m=HmgApi.connect().timeout(1500).vehicle("hv.ready","gear.park","speed","seat_heat.driver","seat_vent.driver","seat_heat.passenger","seat_vent.passenger","wheel_heat");s.park=Logic.parse(m.get("gear.park"),1);try{s.speed=Double.parseDouble(m.get("speed"));}catch(Exception ignored){}s.ready=Logic.parse(m.get("hv.ready"),1);s.dh=Logic.parse(m.get("seat_heat.driver"),3);s.dv=Logic.parse(m.get("seat_vent.driver"),3);s.ph=Logic.parse(m.get("seat_heat.passenger"),3);s.pv=Logic.parse(m.get("seat_vent.passenger"),3);s.wheel=Logic.parse(m.get("wheel_heat"),1);}catch(Exception ignored){} s.datc=new VehicleClimate(c).read();return s;}
 String summary(){return "READY="+ready+" 운전석 열선/통풍="+dh+"/"+dv+" 조수석="+ph+"/"+pv+" 핸들="+wheel+" A/C="+datc.ac+" DRIVER ONLY="+datc.driver;}
 int value(int i,boolean summer){switch(i){case 0:return summer?dv:dh;case 1:return summer?datc.ac:wheel;case 2:return datc.driver;case 3:return summer?pv:ph;default:return -1;}}
 boolean allowed(int i,boolean summer){return ready==1&&value(i,summer)>=0&&((i==2||(i==1&&summer))?datc.climateOn==1&&datc.writable:true);}
 boolean fresh(){return at>0&&SystemClock.elapsedRealtime()-at<2200;}
 void send(Context c,int i,boolean summer,int target)throws Exception{if(!allowed(i,summer))throw new IllegalStateException("state not available");if(i==0||i==3){String level=Logic.level(target);if(level==null)throw new IllegalArgumentException();HmgApi.connect().timeout(1800).command(summer?"seat_vent":"seat_heat",i==0?"driver":"passenger",level);}else if(i==1&&!summer){if(target!=0&&target!=1)throw new IllegalArgumentException();HmgApi.connect().timeout(1800).command("wheel_heat",target==1?"on":"off");}else if(i==2||(i==1&&summer)){new VehicleClimate(c).set(i==2,target);}else throw new IllegalArgumentException();}
}
