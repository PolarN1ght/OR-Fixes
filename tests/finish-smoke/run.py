"""Run the compiled JAR under a hidden offline Minecraft 26.3 client in an isolated game directory."""
import json, os, shutil, subprocess, sys, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT))
import build

here=Path(__file__).resolve().parent
work=ROOT/'build'/('verify-'+build.version())
jar=Path(os.getenv("ORFIX_TEST_JAR", ROOT/"build/loom/libs"/f"OR-Fixes-{build.version()}-fabric-26.3-26.4.jar"))
if not jar.is_file():
    sys.exit("Run Gradle build first or set ORFIX_TEST_JAR to the mod JAR.")
case, backend, mode, *args=sys.argv[1:]
assert backend in ('vk','gl') and mode in ('active','reload','off','nopack','bare','plus','views')
template=Path(os.getenv("ORFIX_TEST_TEMPLATE",build.VERSION_DIR))
game=work/case
if game.resolve().parent != work.resolve() or game.exists() or case in ("fixture", "probe-classes"):
    sys.exit("Use a new, single-directory case name.")
mods=game/'mods'
for d in (mods,game/'config',game/'resourcepacks',game/'shaderpacks'):
    d.mkdir(exist_ok=True,parents=True)
cp=build.classpath()
cp=list(dict.fromkeys([str(Path(p)) for p in cp if 'fabric-loader' not in p or 'libraries' in p]))
classes=game/'probe-classes'
classes.mkdir(parents=True,exist_ok=True)
subprocess.run([build.JAVAC,'-encoding','UTF-8','-proc:none','-d',str(classes),'-cp',os.pathsep.join([str(jar)]+cp),
                str(here/'OeProbeMixin.java'),str(here/'FinishProbe.java'),str(here/'ViewProbe.java'),str(here/'FinishProbeMixin.java'),
                str(ROOT/'tests/smoke-driver/src/main/java/com/orrecipebookfix/smoke/mixin/WindowHiddenMixin.java')],check=True)
with zipfile.ZipFile(mods/'probe.jar','w') as z:
    for p in classes.rglob('*.class'):
        z.write(p,p.relative_to(classes).as_posix())
    z.writestr('fabric.mod.json',json.dumps(dict(schemaVersion=1,id='orfix_probe',version='1.0.0',environment='client',mixins=['orfix-probe.mixins.json'])))
    z.writestr('orfix-probe.mixins.json',json.dumps(dict(required=True,package='com.orrecipebookfix.smoke.mixin',compatibilityLevel='JAVA_25',client=['FinishProbeMixin','WindowHiddenMixin']+(['OeProbeMixin'] if os.environ.get('ORFIX_TEST_OE') else []),injectors={'defaultRequire':1})))
shutil.copyfile(jar,mods/'orfix.jar')
if mode!='bare':
    for pattern in ('*iris-fabric*.jar','*sodium-fabric*.jar'):
        shutil.copy(next((template/'mods').glob(pattern)),mods)
    shader=args[0] if args else 'BSL_v8.2.09p2.zip'
    shutil.copy(template/'shaderpacks'/shader,game/'shaderpacks')
    (game/'config/iris.properties').write_text('disableUpdateMessage=true\nenableShaders='+str(mode!='off').lower()+'\nshaderPack='+shader+'\n',encoding='utf8')
if os.environ.get('ORFIX_TEST_OE'):
    shutil.copyfile(Path(os.environ['ORFIX_TEST_OE']),mods/'oe.jar')
if mode=='plus':
    for pattern in ('*fabric-api*.jar','*modmenu*.jar'):
        shutil.copy(next((template/'mods').glob(pattern)),mods)
    shutil.copyfile(Path(os.environ['ORFIX_TEST_PLUS']),mods/'orqol.jar')
packs=[]
if mode in ('active','off','reload','views'):
    fixture=game/'fixture'
    subprocess.run([build.JAVA, str(here/'Fixture.java'),os.environ['ORFIX_SERVER_PACK'],str(fixture),mode],check=True)
    with zipfile.ZipFile(game/'resourcepacks/test.zip','w') as z:
        z.writestr('pack.mcmeta','{"pack":{"description":"Offline shader test","min_format":[97,1],"max_format":[97,1]}}')
        if mode == 'views':
            z.writestr('assets/minecraft/atlases/items.json', json.dumps(
                dict(sources=[dict(type='directory',source='custom',prefix='custom/')])))
        for p in fixture.rglob('*'):
            if p.is_file():
                z.write(p,p.relative_to(fixture).as_posix())
    packs.append('file/test.zip')
graphics = "vulkan" if backend == "vk" else "opengl"
options=['version:5023',f'preferredGraphicsBackend:"{graphics}"','lang:en_us','onboardAccessibility:false',
         'maxFps:45','enableVsync:true','renderDistance:5']
(game/'options.txt').write_text('\n'.join(options+['resourcePacks:'+json.dumps(packs),'soundCategory_master:0.0','']),encoding='utf8')
gamejar=cp.pop(0)
cmd=[build.JAVA,'-Xmx2500M','-Dstdout.encoding=UTF-8','-Dstderr.encoding=UTF-8','--enable-native-access=ALL-UNNAMED',
     '-Dorfix.testMode='+mode,'-cp',os.pathsep.join(cp+[gamejar,'.']),'net.fabricmc.loader.impl.launch.knot.KnotClient',
     '--username','LocalTest','--version','26.3','--gameDir',str(game),'--assetsDir',str(Path(build.MC_HOME)/'assets'),
     '--assetIndex','34','--accessToken','0','--uuid','00000000000040008000000000000001','--width','854','--height','480']
log=work/(case+'.log')
with log.open('wb') as out:
    proc=subprocess.run(cmd,cwd=game,stdout=out,stderr=subprocess.STDOUT,timeout=120,creationflags=getattr(subprocess,"CREATE_NO_WINDOW",0))
lines=log.read_text('utf8',errors='replace').splitlines()
print(case,'exit', proc.returncode)
for l in lines:
    if any(k in l for k in ['FIXTEST','OR-Fixes','/FATAL','Stopping!','Using graphics backend']):
        print(l[:400])
if proc.returncode!=0 or not any('FIXTEST PASS '+mode in l for l in lines):
    print('\n'.join(lines[-14:]))
    sys.exit(1)
