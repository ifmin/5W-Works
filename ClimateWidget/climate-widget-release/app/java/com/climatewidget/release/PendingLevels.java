package com.climatewidget.release;
/** Main-thread optimistic targets, keyed by actual control (heat/vent separate), never interpreted as confirmed. */
final class PendingLevels {
 private final int[] target=new int[7];private final long[] seq=new long[7],deadline=new long[7],sentAt=new long[7];private long serial;
 static int key(int i,boolean summer){return i==2?6:i==0?(summer?1:0):i==1?(summer?3:2):(summer?5:4);}
 static int button(int k){return k==6?2:k<2?0:k<4?1:3;}
 static boolean summer(int k){return k<6&&(k&1)!=0;}
 long request(int k,int value,long now){target[k]=value;seq[k]=++serial;deadline[k]=now+4500;sentAt[k]=0;return seq[k];}
 boolean active(int k,long now){return seq[k]!=0&&now<deadline[k];}
 int display(int k,int actual,long now){return active(k,now)?target[k]:actual;}
 void sent(int k,long token,boolean success,long now){if(seq[k]!=token)return;if(!success){seq[k]=0;return;}sentAt[k]=now;deadline[k]=now+1800;}
 void observe(int k,int actual,long readStarted,long now){if(!active(k,now)||sentAt[k]>0&&readStarted>=sentAt[k]&&actual==target[k])seq[k]=0;}
 boolean any(long now){for(int k=0;k<7;k++)if(active(k,now))return true;return false;}
 void clear(){java.util.Arrays.fill(seq,0);}
}
