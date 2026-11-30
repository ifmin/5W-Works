package com.climatewidget.release;
import android.content.Context;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
/** Named OEM DATC access from Gen5W Climate Mini 0.9.10 by yong1045-code. */
final class VehicleClimate {
 private final Context context;
 VehicleClimate(Context c){context=c.getApplicationContext();}
 static final class State {int driver=-1,ac=-1,climateOn=-1;boolean writable;}
    Object datc() throws Exception {
        Class<?> vmClass = Class.forName("com.hkmc.VehicleInfoManager");
        Method getInstance = vmClass.getMethod("getInstance", Context.class);
        Object instance = getInstance.invoke(null, context);
        Field serviceField = vmClass.getField("DATC_SERVICE");
        Object key = serviceField.get(null);
        Object service = vmClass.getMethod("getService", String.class)
            .invoke(instance, (String) key);
        if (service == null) throw new Exception("차량 DATC 서비스가 응답하지 않습니다");
        return service;
    }

    private static int state(Object manager, int flag) throws Exception {
        Method get = manager.getClass().getMethod("getVRClimateStatus", int.class);
        float value = ((Number) get.invoke(manager, flag)).floatValue();
        if (!Float.isNaN(value) && (value == 0 || value == 1)) return (int) value;
        return -1;
    }

    private static int driver(Object manager) throws Exception {
        int v = ((Number) manager.getClass().getMethod("getDriverOnlyValue")
            .invoke(manager)).intValue();
        return v == 0 || v == 1 ? v : -1;
    }

    static boolean supports(Object manager) {
        try {
            // Verify the named OEM setter exists. Unlike a raw Binder transaction, this
            // cannot accidentally invoke a different method after firmware reordering.
            manager.getClass().getMethod("setFrontClimateControl", int.class, int.class);
            // Some builds expose supportFrontClimateControl on the manager; some only
            // expose it on the underlying Binder service. Do not require the optional
            // manager method to exist, but honor it when present and false.
            try {
                Object supported = manager.getClass().getMethod("supportFrontClimateControl").invoke(manager);
                if (supported instanceof Boolean && !((Boolean) supported)) return false;
            } catch (NoSuchMethodException ignored) { }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

 static boolean diagnosticName(String name){String n=name.toLowerCase(java.util.Locale.US);return n.contains("fan")||n.contains("blow")||n.contains("auto")||n.contains("climate")||n.contains("wind")||n.contains("airflow")||n.contains("airvolume")||n.contains("datc")||n.contains("driveronly")||n.contains("vent")||n.contains("airmode");}
 static boolean diagnosticGetter(Method m){String n=m.getName().toLowerCase(java.util.Locale.US);Class<?> t=m.getReturnType();return (n.startsWith("get")||n.startsWith("is")||n.startsWith("has"))&&diagnosticName(n)&&m.getParameterTypes().length==0&&!java.lang.reflect.Modifier.isStatic(m.getModifiers())&&(t==boolean.class||t==byte.class||t==short.class||t==int.class||t==long.class||t==float.class||t==double.class||Number.class.isAssignableFrom(t)||t==Boolean.class);}
 String captureValues(){StringBuilder b=new StringBuilder();try{Object m=datc();b.append("class=").append(m.getClass().getName());Method status=m.getClass().getMethod("getVRClimateStatus",int.class);for(int flag:new int[]{9,12,22}){b.append(" VR[").append(flag).append("]=");try{b.append(status.invoke(m,flag));}catch(Exception e){b.append("ERR:").append(e.getClass().getSimpleName());}}java.util.TreeMap<String,Method> getters=new java.util.TreeMap<>();for(Method g:m.getClass().getMethods())if(diagnosticGetter(g))getters.put(g.getName(),g);for(Method g:getters.values()){b.append(' ').append(g.getName()).append('=');try{b.append(g.invoke(m));}catch(Exception e){b.append("ERR:").append(e.getClass().getSimpleName());}}}catch(Exception e){b.append(" DATC_ERROR=").append(e.getClass().getSimpleName()).append(':').append(e.getMessage());}return b.toString();}
 String diagnosticMethods(){try{StringBuilder b=new StringBuilder();for(Method m:datc().getClass().getMethods()){String n=m.getName().toLowerCase(java.util.Locale.US);if(diagnosticName(n)){b.append(m.toGenericString()).append("\n");}}return b.toString();}catch(Exception e){return e.toString();}}
 State read(){State s=new State();try{Object m=datc();s.driver=driver(m);s.ac=state(m,9);float op=((Number)m.getClass().getMethod("getVRClimateStatus",int.class).invoke(m,12)).floatValue();s.climateOn=op==1?1:op==2?0:-1;s.writable=supports(m);}catch(Throwable ignored){}return s;}
 void set(boolean driverOnly,int target)throws Exception{if(target!=0&&target!=1)throw new IllegalArgumentException("invalid target");Object m=datc();if(!supports(m))throw new IllegalStateException("DATC unsupported");m.getClass().getMethod("setFrontClimateControl",int.class,int.class).invoke(m,driverOnly?24:9,target);}

}
