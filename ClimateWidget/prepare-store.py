#!/usr/bin/env python3
"""Change only the outer NEMESIS descriptor; keep the signed MOD and APK intact."""
import copy, hashlib, io, json, pathlib, sys, zipfile
ID='hmgapi.climate-widget-release'
INNER='packages/'+ID+'.zip'
VALUES={'name':'Climate Widget','short-desc':'"Seat heating, ventilation and A/C map widget"',
'detailed-desc':'"Map overlay: seat heating, ventilation, heated steering wheel, A/C, DRIVER ONLY and charge door. Korean UI. Early IONIQ 5 (KR, Gen5W) target. Requires HMG-API 1.1.0-rc.10 or later. Other vehicles untested."',
'os':'"NEEV.KOR.*.*"','depends':'"hmgapi@>=1.0.99.10"'}
def require(ok,msg):
 if not ok: raise ValueError(msg)
def check(z):
 names=z.namelist(); require(len(names)==len(set(names)) and z.testzip() is None,'Bad ZIP');return names
def sha(b):return hashlib.sha256(b).hexdigest()
def replace(raw,changes):
 with zipfile.ZipFile(io.BytesIO(raw)) as z:
  names=check(z); require(set(changes)<=set(names),'Missing entry'); b=io.BytesIO()
  with zipfile.ZipFile(b,'w') as out:
   out.comment=z.comment
   for item in z.infolist():out.writestr(copy.copy(item),changes.get(item.filename,z.read(item.filename)))
  result=b.getvalue()
  with zipfile.ZipFile(io.BytesIO(result)) as out:
   require(check(out)==names,'Entry list changed')
   for n in names:
    require(out.read(n)==changes.get(n,z.read(n)),'Unexpected change: '+n)
    require(out.getinfo(n).external_attr==z.getinfo(n).external_attr,'File mode changed: '+n)
 return result
def prepare(raw):
 with zipfile.ZipFile(io.BytesIO(raw)) as z:
  check(z);require(z.read('mod/id').strip()==b'climate-widget-release','Wrong mod id'); signed=z.read('mod/package.zip')
  with zipfile.ZipFile(io.BytesIO(signed)) as mod:
   check(mod);m=json.loads(mod.read('mod.json'));manifest=json.loads(mod.read('META-HMGAPI/manifest.json'))
   require(m['id']=='climate-widget-release' and m['version']=='1.0.0' and m['hmgapi']=='>=1.1.0' and m['usb']==['log'],'Wrong MOD metadata')
   require(m['apps'][0]['package']=='com.climatewidget.release','Wrong APK id')
   require(manifest['id']==m['id'] and manifest['version']==m['version'] and mod.read('META-HMGAPI/signature'),'Missing signature/manifest')
   for n,d in manifest['files'].items():require(sha(mod.read(n))==d,'Signed file hash mismatch: '+n)
   print('Signed MOD SHA256:',sha(signed));print('APK SHA256:',sha(mod.read(m['apps'][0]['apk'])))
  desc=z.read('NEMESIS.data').decode('utf-8')
 section='';seen={};out=[]
 for line in desc.splitlines():
  if line.startswith('['):section=line
  if section=='[nemesis]' and '=' in line:
   k,v=line.split('=',1);require(k not in seen,'Duplicate descriptor field '+k);seen[k]=v
   if k in VALUES:line=k+'='+VALUES[k]
  out.append(line)
 require(seen.get('id')==ID and seen.get('package-version')=='1.0.0' and seen.get('version')=='1.1','Wrong descriptor')
 require(set(VALUES)<=set(seen),'Missing descriptor field')
 require(len(VALUES['short-desc'].strip('"'))<=64 and len(VALUES['detailed-desc'].strip('"'))<=256,'Description too long')
 return replace(raw,{'NEMESIS.data':('\n'.join(out)+'\n').encode()})
def main():
 store,usb=map(pathlib.Path,sys.argv[1:]);raw=store.read_bytes();u=usb.read_bytes()
 with zipfile.ZipFile(io.BytesIO(u)) as z:
  check(z);require(z.read(INNER)==raw,'USB and Store package differ before metadata update');require(z.getinfo('log/').is_dir(),'USB log missing')
 updated=prepare(raw);usb_updated=replace(u,{INNER:updated})
 store.write_bytes(updated);usb.write_bytes(usb_updated)
 print('PASS: same signed MOD/APK; matching USB and Store descriptors; CRC and permissions checked')
 with zipfile.ZipFile(store) as z:print(z.read('NEMESIS.data').decode())
if __name__=='__main__':main()
