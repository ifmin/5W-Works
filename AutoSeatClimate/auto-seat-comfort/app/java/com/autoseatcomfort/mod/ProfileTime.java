package com.autoseatcomfort.mod;
/** UI schedule match is independent of ON/OFF; enabled runtime profile wins initial selection. */
final class ProfileTime {
 static boolean matches(int a,int b,int t){return a!=b&&(a<b?t>=a&&t<b:t>=a||t<b);}
 static int mask(int[] starts,int[] ends,int minute){int m=0;for(int i=0;i<starts.length;i++)if(matches(starts[i],ends[i],minute))m|=1<<i;return m;}
 static int initial(int enabled,int mask){if(enabled>=0)return enabled;for(int i=0;i<3;i++)if((mask&(1<<i))!=0)return i;return 0;}
}
