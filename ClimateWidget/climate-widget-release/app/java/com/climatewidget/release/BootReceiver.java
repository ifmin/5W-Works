package com.climatewidget.release;
import android.content.*;
import android.util.Log;
public final class BootReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(i==null)return;
  String action=i.getAction();
  if(Intent.ACTION_BOOT_COMPLETED.equals(action)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)){
   Log.i("ClimateWidget", "Restore request: "+action);
   WidgetStartup.restore(c);
  }
 }
}
