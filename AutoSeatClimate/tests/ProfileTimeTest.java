package com.autoseatcomfort.mod;
public class ProfileTimeTest {
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("PASS "+s);}
 public static void main(String[] args){
  int[] a={420,1020,10020},b={600,1260,60};
  check(ProfileTime.mask(a,b,420)==1,"start inclusive");
  check(ProfileTime.mask(a,b,600)==0,"end exclusive");
  check(ProfileTime.mask(a,b,1100)==2,"profile 2 current time");
  check(ProfileTime.mask(a,b,10079)==4&&ProfileTime.mask(a,b,0)==4&&ProfileTime.mask(a,b,60)==0,"Sunday to Monday wrap");
  check(ProfileTime.initial(1,2)==1,"enabled profile preferred");
  check(ProfileTime.initial(-1,4)==2,"time match even when disabled");
  check(ProfileTime.initial(-1,0)==0,"no matching profile opens profile 1");
  check(ProfileTime.initial(2,6)==2,"overlap prefers actual enabled profile");
  check(!ProfileTime.matches(20,20,20),"zero-length interval not matched");
 }
}
