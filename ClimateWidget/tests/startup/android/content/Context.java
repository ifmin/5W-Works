package android.content;
public class Context {
 public boolean enabled=false,fail=false,missing=false; public int starts=0;
 public SharedPreferences getSharedPreferences(String name,int mode){return (key,def)->enabled;}
 public ComponentName startService(Intent i){starts++;if(fail)throw new SecurityException();return missing?null:new ComponentName();}
}
