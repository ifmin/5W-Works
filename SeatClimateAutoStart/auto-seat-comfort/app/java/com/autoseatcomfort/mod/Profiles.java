package com.autoseatcomfort.mod;
import org.json.JSONObject;
import java.util.*;
final class Profiles {
 static int count(JSONObject j){return 3;}
 static int start(JSONObject j,int n){return j.optInt("start"+n,n==0?0:n==1?8220:420);}
 static int end(JSONObject j,int n){return j.optInt("end"+n,n==0?8220:n==1?10020:540);}
 static boolean on(JSONObject j,int n){return j.optBoolean("on"+n,n<2);}
 static boolean contains(int a,int b,int t){return a!=b&&(a<b?t>=a&&t<b:t>=a||t<b);}
 static boolean valid(JSONObject j){for(int n=0;n<count(j);n++){int a=start(j,n),b=end(j,n);if(a<0||a>=10080||b<0||b>=10080||a==b)return false;}for(int t=0;t<10080;t++){int hits=0;for(int n=0;n<count(j);n++)if(on(j,n)&&contains(start(j,n),end(j,n),t))hits++;if(hits>1)return false;}return true;}
 static boolean overlap(JSONObject j,int a,int b){for(int t=0;t<10080;t++)if(contains(start(j,a),end(j,a),t)&&contains(start(j,b),end(j,b),t))return true;return false;}
 // Keep edited interval; trim both conflicting profiles in one transaction. Fully covered profiles become OFF; split arcs require manual editing.
 static JSONObject adjusted(JSONObject source,int n)throws Exception{JSONObject j=new JSONObject(source.toString());if(!on(j,n))return j;for(int k=0;k<count(j);k++){if(k==n||!on(j,k)||!overlap(j,n,k))continue;int first=-1,transitions=0,remaining=0;for(int t=0;t<10080;t++){int prev=(t+10079)%10080;boolean yes=contains(start(j,k),end(j,k),t)&&!contains(start(j,n),end(j,n),t);boolean before=contains(start(j,k),end(j,k),prev)&&!contains(start(j,n),end(j,n),prev);if(yes){remaining++;if(!before){first=t;transitions++;}}}if(remaining==0){j.put("on"+k,false);continue;}if(transitions!=1)return null;j.put("start"+k,first);j.put("end"+k,(first+remaining)%10080);}return valid(j)?j:null;}
 static int nowMinute(){Calendar c=Calendar.getInstance(TimeZone.getTimeZone("Asia/Seoul"));return ((c.get(Calendar.DAY_OF_WEEK)+5)%7)*1440+c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);}
 static int index(JSONObject j){return indexAt(j,nowMinute());}
 static int timeMask(JSONObject j,int t){int[] a=new int[3],b=new int[3];for(int i=0;i<3;i++){a[i]=start(j,i);b[i]=end(j,i);}return ProfileTime.mask(a,b,t);}
 static int indexAt(JSONObject j,int t){int found=-1;for(int n=0;n<count(j);n++)if(on(j,n)&&contains(start(j,n),end(j,n),t)){if(found!=-1)return -1;found=n;}return found<0?-1:slot(found);}
 static int slot(int n){return n==2?4:n;}
 static int group(int i){return i>=4?2:i%2;}
 static int seat(JSONObject j,int i,String s){return Math.max(-3,Math.min(3,j.optInt("p"+i+s,i>=2||s.equals("p")?3:1)));}
 static boolean flag(JSONObject j,int i,String s){return j.optBoolean("p"+i+s,true);}
 static int minutes(JSONObject j,int i){if(!flag(j,i,"occupancy"))return 0;int n=j.optInt("p"+i+"minutes",1);return n==0||n==3||n==5?n:1;}
 static String level(int v){return v==0?"off":Math.abs(v)==1?"low":Math.abs(v)==2?"medium":"high";}
}
