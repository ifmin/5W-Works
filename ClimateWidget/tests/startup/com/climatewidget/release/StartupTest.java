package com.climatewidget.release;
import android.content.*;
public class StartupTest {
 static int n;static void check(boolean b){if(!b)throw new AssertionError("startup "+n);n++;}
 public static void main(String[] args){Context c=new Context();BootReceiver r=new BootReceiver();
 r.onReceive(c,new Intent(Intent.ACTION_MY_PACKAGE_REPLACED));check(c.starts==0&&!c.enabled);
 r.onReceive(c,new Intent(Intent.ACTION_BOOT_COMPLETED));check(c.starts==0&&!c.enabled);
 c.enabled=true;r.onReceive(c,new Intent(Intent.ACTION_MY_PACKAGE_REPLACED));check(c.starts==1&&c.enabled);
 r.onReceive(c,new Intent(Intent.ACTION_BOOT_COMPLETED));check(c.starts==2&&c.enabled);
 OverlayService.active=true;WidgetStartup.restore(c);check(c.starts==2&&c.enabled);
 OverlayService.active=false;WidgetStartup.restore(c);check(c.starts==3&&c.enabled);
 r.onReceive(c,new Intent("other"));r.onReceive(c,null);check(c.starts==3);
 c.fail=true;WidgetStartup.restore(c);check(c.starts==4&&c.enabled&&OverlayService.info.contains("SecurityException"));
 c.fail=false;c.missing=true;WidgetStartup.restore(c);check(c.starts==5&&c.enabled&&OverlayService.info.contains("서비스 없음"));
 c.enabled=false;WidgetStartup.restore(c);check(c.starts==5&&!c.enabled);
 System.out.println("PASS "+n+" fake Android startup checks (not device)");
 }
}
