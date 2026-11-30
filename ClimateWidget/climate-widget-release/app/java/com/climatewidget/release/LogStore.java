package com.climatewidget.release;
import java.io.*;import java.text.SimpleDateFormat;import java.util.*;
/** Private session logs; never removes data automatically. All operations serialized. */
final class LogStore {
 static final String PREFIX="log_ClimateWidgetRelease_";static final long MAX_FILE=8L*1024*1024,MAX_TOTAL=64L*1024*1024;
 private final File dir;private PrintWriter writer;private File current;private int rows;
 LogStore(File dir){this.dir=dir;}
 static String name(long ms){return PREFIX+new SimpleDateFormat("yyyyMMdd_HHmmss",Locale.US).format(new Date(ms))+".txt";}
 static boolean recognized(String n){return n.matches("log_ClimateWidgetRelease_[0-9]{8}_[0-9]{6}(_[0-9]+)?\\.txt");}
 static File unique(File dir,String name){File f=new File(dir,name);for(int i=1;f.exists();i++)f=new File(dir,name.substring(0,name.length()-4)+"_"+i+".txt");return f;}
 synchronized File[] files(){File[] a=dir.listFiles(f->f.isFile()&&recognized(f.getName()));if(a==null)return new File[0];Arrays.sort(a,(x,y)->Long.compare(x.lastModified(),y.lastModified()));return a;}
 synchronized long bytes(){long n=0;for(File f:files())n+=f.length();return n;}
 synchronized boolean running(){return writer!=null;}
 synchronized void start(String header)throws IOException{if(writer!=null)return;if(bytes()>=MAX_TOTAL)throw new IOException("내부 로그 용량 제한");File f=unique(dir,name(System.currentTimeMillis()));PrintWriter w=new PrintWriter(new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), "UTF-8")));w.println(header);w.flush();if(w.checkError()){w.close();throw new IOException("로그 시작 실패");}current=f;writer=w;rows=0;}
 synchronized boolean row(String row){if(writer==null)return false;writer.println(row);if(++rows>0&&(writer.checkError()||current.length()>=MAX_FILE||bytes()>=MAX_TOTAL)){stop();return false;}return true;}
 synchronized void stop(){if(writer!=null){writer.close();writer=null;current=null;}}
 synchronized int deleteAll()throws IOException{if(running())throw new IOException("기록 먼저 종료");int n=0;for(File f:files()){if(!f.delete())throw new IOException("삭제 실패: "+f.getName());n++;}return n;}
 static String exportName(File src){return src.getName().startsWith(PREFIX)?src.getName():name(src.lastModified());}
 static boolean equal(File a,File b)throws IOException{if(!b.isFile()||a.length()!=b.length())return false;try(InputStream x=new BufferedInputStream(new FileInputStream(a));InputStream y=new BufferedInputStream(new FileInputStream(b))){int u,v;while((u=x.read())!=-1){v=y.read();if(u!=v)return false;}return y.read()==-1;}}
 static boolean alreadyExported(File src,File root,String name)throws IOException{String stem=name.substring(0,name.length()-4);File[] candidates=root.listFiles(f->f.isFile()&&(f.getName().equals(name)||f.getName().matches(java.util.regex.Pattern.quote(stem)+"_[0-9]+\\.txt")));if(candidates==null)throw new IOException("USB 파일 조회 실패");for(File f:candidates)if(equal(src,f))return true;return false;}
 synchronized int export(File root)throws IOException{if(running())throw new IOException("기록 먼저 종료");if(!root.isDirectory()||!root.canWrite()||!root.getName().equals("log"))throw new IOException("USB log 폴더 없음 또는 쓰기 불가");File[] sources=files();if(sources.length==0)throw new IOException("기록 없음");int n=0;for(File src:sources){String name=exportName(src);if(alreadyExported(src,root,name))continue;File dst=unique(root,name);File tmp=File.createTempFile(".cwlog_",".part",root);try{try(InputStream in=new FileInputStream(src);FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[16384];int k;while((k=in.read(b))!=-1)out.write(b,0,k);out.getFD().sync();}if(!equal(src,tmp))throw new IOException("USB 복사 내용 검증 실패");if(dst.exists()||!tmp.renameTo(dst))throw new IOException("USB 파일 저장 실패");n++;}finally{if(tmp.exists())tmp.delete();}}return n;}
}
