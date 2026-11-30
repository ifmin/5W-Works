package com.climatewidget.release;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
/** Saved intent and actual service state are separate. Never changes saved preference. */
final class WidgetStartup {
 static boolean enabled(Context c){return c.getSharedPreferences("widget",0).getBoolean("enabled",false);}
 static void restore(Context c){
  if(!enabled(c)||OverlayService.active)return;
  try {
   if(c.startService(new Intent(c,OverlayService.class))==null){
    OverlayService.info="위젯 실행 실패: 서비스 없음";
    Log.e("ClimateWidget",OverlayService.info);
   }
  }catch(RuntimeException e){
   OverlayService.info="위젯 실행 실패: "+e.getClass().getSimpleName();
   Log.e("ClimateWidget","Service start failed",e);
  }
 }
}
