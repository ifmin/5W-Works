package hmgapi.client;
import java.util.*;
public class HmgApi {
 public static Map<String,String> values=new HashMap<String,String>();
 public static int commands; public static String last; public static boolean fail,slow;
 public static HmgApi connect(){return new HmgApi();}
 public HmgApi timeout(int ms){return this;}
 public Map<String,String> vehicle(String... keys){if(slow)android.os.SystemClock.now+=1201;return values;}
 public String command(String name,String... args){commands++;last=name+":"+args[0];if(fail)throw new IllegalStateException("test");return "fake acknowledged";}
}
