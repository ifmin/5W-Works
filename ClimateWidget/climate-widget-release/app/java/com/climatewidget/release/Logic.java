package com.climatewidget.release;
final class Logic {
 static final int UNKNOWN=-1;
 static int parse(String s,int max){try{int v=Integer.parseInt(s);return v>=0&&v<=max?v:UNKNOWN;}catch(Exception e){return UNKNOWN;}}
 static int nextSeat(int current,boolean driver){return current<0||current>3?UNKNOWN:(current+3)%4;}
 static String level(int value){return value==0?"off":value==1?"low":value==2?"medium":value==3?"high":null;}
 static int toggle(int v){return v==0?1:v==1?0:UNKNOWN;}
 static boolean mapGate(boolean navigation,Boolean stock,int draw){return navigation&&draw==1&&!Boolean.FALSE.equals(stock);}
 static boolean tap(long elapsed,boolean moved,boolean drag){return elapsed<650&&!moved&&!drag;}
 static boolean ledOn(int value,int n){return value>=n&&value<=3&&n>=1&&n<=3;}
 static boolean moved(float dx,float dy){return Math.hypot(dx,dy)>=8;}
 static boolean canOpenCharge(int ready,int park,double speed){return ready==1&&park==1&&speed>=0&&speed<=.1;}
 static String chargeCommand(boolean lastOpen){return lastOpen?"close":"open";}
 static boolean chargeDisplay(boolean lastOpen,boolean sent){return sent?!lastOpen:lastOpen;}
 static boolean canDrag(int index){return index==4;}
}
