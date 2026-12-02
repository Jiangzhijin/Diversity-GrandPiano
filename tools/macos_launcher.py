#!/usr/bin/env python3
"""Build a local development app after ./gradlew testClasses prepareClientRun."""
from pathlib import Path
import json, plistlib, shlex, subprocess, sys
p=Path(__file__).resolve().parents[1]
smoke='--smoke' in sys.argv
app=p/('Grand Piano Smoke.app' if smoke else 'Grand Piano Test.app')
a=app/'Contents';(a/'MacOS').mkdir(parents=True,exist_ok=True)
(a/'Info.plist').write_bytes(plistlib.dumps({'CFBundleIdentifier':'dev.weiran.grandpiano.'+('smoke' if smoke else 'test'),'CFBundleName':app.stem,'CFBundleExecutable':'GrandPiano','CFBundlePackageType':'APPL','NSHighResolutionCapable':True}))
java=Path('/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home')
roots=[p/'build/classes/java/main',p/'build/resources/main']
if smoke:roots.append(p/'build/classes/java/test')
artifacts=p/'build/moddev/artifacts'
cp=roots+[artifacts/'neoforge-21.1.265.jar',artifacts/'neoforge-21.1.265-client-extra-aka-minecraft-resources.jar']
cp += [Path(s) for s in (p/'build/moddev/clientLegacyClasspath.txt').read_text().splitlines()]
args=[str(a/'MacOS/GrandPiano'),'-Djava.home='+str(java),'-Dfml.modFolders='+':'.join('grandpiano%%'+str(r) for r in roots)]
if smoke:args+=['-Dgrandpiano.smoke=true']
if '--preview' in sys.argv:args+=['-Dgrandpiano.preview=true']
args+=shlex.split((p/'build/moddev/clientRunVmArgs.txt').read_text(),comments=True)
args+=['-cp',':'.join(map(str,cp))]+shlex.split((p/'build/moddev/clientRunProgramArgs.txt').read_text(),comments=True)
if smoke:
 world=next((p/'run/saves').iterdir()).name
 args+=['--quickPlaySingleplayer',world]
src='''#include <dlfcn.h>
#include <unistd.h>
#include <stdio.h>
typedef int (*Launch)(int,char**,int,const char**,int,const char**,const char*,const char*,const char*,const char*,unsigned char,unsigned char,unsigned char,int);
int main(){chdir(RUN);void*h=dlopen(__JLI__,2);if(!h){puts(dlerror());return 1;}Launch launch=(Launch)dlsym(h,"JLI_Launch");char*args[]={ARGS};return launch(COUNT,args,0,0,0,0,"21","21","java","java",0,1,0,0);}
'''.replace('RUN',json.dumps(str(p/'run'))).replace('__JLI__',json.dumps(str(java/'lib/libjli.dylib'))).replace('ARGS',','.join(json.dumps(x) for x in args)).replace('COUNT',str(len(args)))
c=p/'build/launcher.c';c.write_text(src)
subprocess.run(['clang',str(c),'-o',str(a/'MacOS/GrandPiano')],check=True)
print(app)
