package com.climatewidget.release;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import java.io.*;
import java.util.*;
final class Diagnostics {
 private static LogStore store; private static long session, lastAt; private static String last=""; private static boolean methodsPending; private static volatile boolean recording,maintenance; private static long generation;
 static volatile String status="대기";
 static synchronized LogStore logs(Context c){if(store==null)store=new LogStore(c.getFilesDir());return store;}
 static boolean running(Context c){return recording;}
 static synchronized void recover(Context c)throws IOException{
  SharedPreferences a=c.getSharedPreferences("widget",0), b=c.getSharedPreferences("widget_vent_capture",0);
  if(a.getBoolean("diag16_imported",false))return;
  String general=a.getString("diag_text",""), vent=b.getString("text","");
  if(!general.trim().isEmpty()||!vent.trim().isEmpty()){
   LogStore l=logs(c);l.start("ClimateWidget Release recovered diagnostics / "+new Date());
   try{if(!l.row("GENERAL\n"+general+"\nVENT\n"+vent))throw new IOException("기존 로그 복구 실패");}finally{l.stop();}
  }
  a.edit().putBoolean("diag16_imported",true).putBoolean("diag",false).putString("diag_text","").commit();b.edit().putBoolean("running",false).putString("text","").commit();
 }
 static synchronized void start(Context c)throws IOException{if(running(c))return;if(maintenance)throw new IOException("로그 작업 중");recover(c);logs(c).start("ClimateWidget Release 1.0.0 unified read-only diagnostics"+" / "+new Date());recording=true;generation++;session=SystemClock.elapsedRealtime();lastAt=0;last="";methodsPending=true;status="기록 중";}
 static synchronized void stop(Context c){if(running(c)){record(c,"STOP");logs(c).stop();if(recording)status="기록 종료";recording=false;}}
 static synchronized String detail(Context c){if(maintenance)return "로그 파일 처리 중";LogStore l=logs(c);return status+" / 내부 "+l.files().length+"개 / "+l.bytes()+" bytes";}
 private static String time(){return new java.text.SimpleDateFormat("MM-dd HH:mm:ss.SSS",Locale.KOREA).format(new Date());}
 static synchronized void record(Context c,String msg){if(!running(c))return;if(!logs(c).row(time()+" +"+(SystemClock.elapsedRealtime()-session)+"ms "+msg)){recording=false;status="기록 중단: 저장 오류 또는 용량 제한";}}
 static void sample(Context c,VehicleState s,String extra){long token;boolean first; synchronized(Diagnostics.class){if(!running(c))return;token=generation;first=methodsPending;}
  VehicleClimate api=new VehicleClimate(c);String value=s.summary()+" P="+s.park+" speed="+s.speed+" / "+extra+" / "+api.captureValues();String methods=first?api.diagnosticMethods():"";
  synchronized(Diagnostics.class){if(!running(c)||token!=generation)return;long now=SystemClock.elapsedRealtime();if(first&&methodsPending){methodsPending=false;record(c,"DATC methods:\n"+methods);}if(value.equals(last)&&now-lastAt<3000)return;record(c,"SAMPLE "+value);last=value;lastAt=now;}
 }
 private static synchronized LogStore beginMaintenance(Context c)throws IOException{if(running(c))throw new IOException("기록 먼저 종료");if(maintenance)throw new IOException("로그 작업 중");recover(c);maintenance=true;return logs(c);}
 static int export(Context c,File root)throws IOException{LogStore l=beginMaintenance(c);try{return l.export(root);}finally{maintenance=false;}}
 static int delete(Context c)throws IOException{LogStore l=beginMaintenance(c);try{return l.deleteAll();}finally{maintenance=false;}}
}
