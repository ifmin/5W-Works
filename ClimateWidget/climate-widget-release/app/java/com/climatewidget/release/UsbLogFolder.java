package com.climatewidget.release;
import java.io.*;import java.util.*;
/** The SDK reports existing declared folders. Never create or write to the USB root. */
final class UsbLogFolder {
 static File select(List<String> paths)throws IOException{
  Set<String> found=new LinkedHashSet<>();
  for(String path:paths)if(path!=null&&path.matches("/storage/usb[0-2]/log"))found.add(path);
  if(found.size()!=1)throw new IOException(found.isEmpty()?"USB log 폴더 없음: 설치 ZIP의 log 폴더를 복사해 주세요":"USB 한 개만 연결해 주세요");
  return new File(found.iterator().next());
 }
 static File find(List<String> paths)throws IOException{File dir=select(paths);if(!dir.isDirectory()||!dir.canWrite())throw new IOException("USB log 폴더 쓰기 권한 없음");return dir;}
}
