"""Escreve um mundo plano do 1.21.1 que roda a cena pedida quando o jogador entra: mundo.py cena.mcfunction"""
import struct,gzip,os,shutil,json,sys
B=lambda v:(1,struct.pack('>b',v)); I=lambda v:(3,struct.pack('>i',v)); L=lambda v:(4,struct.pack('>q',v))
def s(t): b=t.encode(); return struct.pack('>H',len(b))+b
S=lambda t:(8,s(t))
def C(**k): return (10,b''.join(bytes([v[0]])+s(n.replace('__',':'))+v[1] for n,v in k.items())+b'\0')
def A(*v): return (9,bytes([v[0][0]])+struct.pack('>i',len(v))+b''.join(x[1] for x in v))
def noise(st,pre): return C(type=S('minecraft:noise'),settings=S('minecraft:'+st),biome_source=pre)
layer=lambda b,h:C(block=S('minecraft:'+b),height=I(h))
data=C(DataVersion=I(3955),version=I(19133),LevelName=S('ref'),GameType=I(1),allowCommands=B(1),hardcore=B(0),initialized=B(1),
 Difficulty=B(2),SpawnX=I(0),SpawnY=I(-60),SpawnZ=I(4),DayTime=L(6000),Time=L(0),LastPlayed=L(0),
 Version=C(Id=I(3955),Name=S('1.21.1'),Series=S('main'),Snapshot=B(0)),
 GameRules=C(doMobSpawning=S('false'),doDaylightCycle=S('false'),doWeatherCycle=S('false'),spawnRadius=S('0')),
 WorldGenSettings=C(seed=L(1),generate_features=B(0),bonus_chest=B(0),dimensions=C(
  minecraft__overworld=C(type=S('minecraft:overworld'),generator=C(type=S('minecraft:flat'),settings=C(biome=S('minecraft:plains'),features=B(0),lakes=B(0),layers=A(layer('bedrock',1),layer('dirt',2),layer('grass_block',1))))),
  minecraft__the_nether=C(type=S('minecraft:the_nether'),generator=noise('nether',C(type=S('minecraft:multi_noise'),preset=S('minecraft:nether')))),
  minecraft__the_end=C(type=S('minecraft:the_end'),generator=noise('end',C(type=S('minecraft:the_end')))))))
cena=open(sys.argv[1]).read(); os.chdir(os.path.expanduser('~/create-dev/ref121'))
w='game/saves/ref'; shutil.rmtree(w,ignore_errors=True)
def put(p,t):
    os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'wb').write(t if isinstance(t,bytes) else t.encode())
put(w+'/level.dat',gzip.compress(b'\x0a\0\0'+C(Data=data)[1]))
put(w+'/datapacks/p/pack.mcmeta','{"pack":{"pack_format":48,"description":"p"}}')
put(w+'/datapacks/p/data/minecraft/tags/function/tick.json','{"values":["p:tick"]}')
put(w+'/datapacks/p/data/p/function/tick.mcfunction','execute as @a[tag=!done] at @s run function p:scene\n')
put(w+'/datapacks/p/data/p/function/scene.mcfunction','tag @s add done\n'+cena)
put('game/options.txt','version:3955\npauseOnLostFocus:false\nrenderDistance:4\ntutorialStep:none\nonboardAccessibility:false\nskipMultiplayerWarning:true\nguiScale:2\nfov:0.0\nsoundCategory_master:0.0\nbobView:false\n')
